package aco;

import java.util.Arrays;
import java.util.Random;
import java.util.function.BooleanSupplier;

/**
 * Ant System para o Problema do Caixeiro Viajante, com lista de vizinhos mais próximos e regra
 * pseudo-aleatória proporcional (parâmetro q_0).
 *
 * <p>Independente da interface gráfica: pode ser usado pela GUI ou pela linha de comando.
 */
public final class ColoniaFormigas {

  /** Notificação enviada ao final de cada tentativa. */
  public record Progresso(int tentativa, int totalTentativas, double melhorComprimento, int[] melhorTour) {}

  /** Recebe notificações de progresso. */
  @FunctionalInterface
  public interface Observador {
    void aoProgredir(Progresso progresso);
  }

  private final Mapa mapa;
  private final Parametros p;
  private final Random rnd;
  private final int n;
  private final int[][] vizinhos;
  private final double[][] heuristica; // (1/d)^beta, pré-calculada
  private final double[][] feromonio;
  private final double[][] total; // feromonio^alpha * heuristica^beta
  private final double[] probSelecao;
  private final double feromonioInicial;
  private final Formiga[] formigas;
  private final Formiga melhorGlobal;

  public ColoniaFormigas(Mapa mapa, Parametros parametros, Random rnd) {
    this.mapa = mapa;
    this.p = parametros;
    this.rnd = rnd;
    this.n = mapa.numCidades();
    this.vizinhos = mapa.vizinhosMaisProximos(parametros.numVizinhos());
    this.heuristica = new double[n][n];
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        // cidades coincidentes (d = 0) recebem a maior atratividade possível
        heuristica[i][j] =
            i == j ? 0.0 : Math.pow(1.0 / Math.max(mapa.distancia(i, j), 1e-9), p.beta());
      }
    }
    this.feromonioInicial = parametros.feromonioInicialPara(mapa);
    this.feromonio = new double[n][n];
    this.total = new double[n][n];
    this.probSelecao = new double[vizinhos[0].length];
    this.formigas = new Formiga[p.numFormigas()];
    for (int k = 0; k < formigas.length; k++) {
      formigas[k] = new Formiga(n);
    }
    this.melhorGlobal = new Formiga(n);
  }

  /** Executa todas as tentativas e devolve a melhor formiga encontrada. */
  public Formiga executar(Observador observador, BooleanSupplier cancelado) {
    for (int t = 0; t < p.numTentativas() && !cancelado.getAsBoolean(); t++) {
      iniciarFeromonio();
      for (int passo = 0; passo < p.maxPassos() && !cancelado.getAsBoolean(); passo++) {
        construirSolucoes();
        atualizarMelhor();
        atualizarFeromonio();
      }
      if (observador != null) {
        observador.aoProgredir(
            new Progresso(t + 1, p.numTentativas(), melhorGlobal.comprimento, melhorGlobal.tour()));
      }
    }
    return melhorGlobal;
  }

  public Formiga executar() {
    return executar(null, () -> false);
  }

  private void iniciarFeromonio() {
    for (int i = 0; i < n; i++) {
      Arrays.fill(feromonio[i], feromonioInicial);
    }
    recalcularTotal();
  }

  private void recalcularTotal() {
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        total[i][j] = Math.pow(feromonio[i][j], p.alpha()) * heuristica[i][j];
      }
    }
  }

  private void construirSolucoes() {
    for (Formiga f : formigas) {
      f.reiniciar(rnd.nextInt(n));
      for (int passo = 1; passo < n; passo++) {
        f.visitar(passo, escolherProxima(f, f.tour[passo - 1]));
      }
      f.tour[n] = f.tour[0];
      f.comprimento = mapa.comprimento(f.tour);
    }
  }

  private int escolherProxima(Formiga f, int atual) {
    if (p.q0() > 0 && rnd.nextDouble() < p.q0()) {
      return melhorVizinho(f, atual);
    }
    int[] viz = vizinhos[atual];
    double soma = 0.0;
    for (int i = 0; i < viz.length; i++) {
      probSelecao[i] = f.visitada[viz[i]] ? 0.0 : total[atual][viz[i]];
      soma += probSelecao[i];
    }
    if (soma <= 0.0) {
      return melhorDentreTodas(f, atual); // todos os vizinhos já foram visitados
    }
    // roleta
    double sorteio = rnd.nextDouble() * soma;
    double acumulado = 0.0;
    int ultimoValido = -1;
    for (int i = 0; i < viz.length; i++) {
      if (probSelecao[i] > 0.0) {
        ultimoValido = i;
        acumulado += probSelecao[i];
        if (acumulado > sorteio) {
          return viz[i];
        }
      }
    }
    return viz[ultimoValido]; // proteção contra erro de arredondamento
  }

  private int melhorVizinho(Formiga f, int atual) {
    int escolhida = -1;
    double melhor = -1;
    for (int c : vizinhos[atual]) {
      if (!f.visitada[c] && total[atual][c] > melhor) {
        melhor = total[atual][c];
        escolhida = c;
      }
    }
    return escolhida >= 0 ? escolhida : melhorDentreTodas(f, atual);
  }

  private int melhorDentreTodas(Formiga f, int atual) {
    int escolhida = -1;
    double melhor = -1;
    for (int c = 0; c < n; c++) {
      if (!f.visitada[c] && total[atual][c] > melhor) {
        melhor = total[atual][c];
        escolhida = c;
      }
    }
    return escolhida;
  }

  private void atualizarMelhor() {
    Formiga melhorDoPasso = formigas[0];
    for (Formiga f : formigas) {
      if (f.comprimento < melhorDoPasso.comprimento) {
        melhorDoPasso = f;
      }
    }
    if (melhorDoPasso.comprimento < melhorGlobal.comprimento) {
      melhorGlobal.copiarDe(melhorDoPasso);
    }
  }

  /** Evaporação seguida de depósito (cada formiga deposita 1/L em cada aresta do seu roteiro). */
  private void atualizarFeromonio() {
    double fatorEvaporacao = 1.0 - p.rho();
    for (int i = 0; i < n; i++) {
      for (int j = 0; j < n; j++) {
        feromonio[i][j] *= fatorEvaporacao;
      }
    }
    for (Formiga f : formigas) {
      double deposito = 1.0 / Math.max(f.comprimento, 1e-9);
      for (int i = 0; i < n; i++) {
        int a = f.tour[i], b = f.tour[i + 1];
        feromonio[a][b] += deposito;
        feromonio[b][a] += deposito;
      }
    }
    recalcularTotal();
  }
}
