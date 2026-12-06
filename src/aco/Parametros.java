package aco;

/**
 * Parâmetros do ACO.
 *
 * @param numFormigas número de formigas
 * @param numTentativas número de tentativas independentes (o feromônio é reiniciado a cada uma)
 * @param maxPassos número de ciclos de construção de soluções em cada tentativa
 * @param feromonioInicial valor inicial das trilhas de feromônio; {@link #AUTOMATICO} (0) usa
 *     1/(n·L), onde L é o comprimento do roteiro guloso do vizinho mais próximo
 * @param alpha peso do feromônio
 * @param beta peso da heurística (1/distância)
 * @param rho taxa de evaporação, em [0, 1]
 * @param q0 probabilidade de escolha gulosa do melhor vizinho, em [0, 1]
 * @param numVizinhos tamanho da lista de vizinhos mais próximos
 */
public record Parametros(
    int numFormigas,
    int numTentativas,
    int maxPassos,
    double feromonioInicial,
    double alpha,
    double beta,
    double rho,
    double q0,
    int numVizinhos) {

  /** Valor de {@code feromonioInicial} que pede o cálculo automático a partir do mapa. */
  public static final double AUTOMATICO = 0.0;

  public static final Parametros PADRAO =
      new Parametros(15, 3, 100, AUTOMATICO, 1, 2, 0.5, 0.0, 5);

  public Parametros {
    exigir(numFormigas >= 1, "Número de formigas deve ser >= 1");
    exigir(numTentativas >= 1, "Número de iterações deve ser >= 1");
    exigir(maxPassos >= 1, "Máximo de passos deve ser >= 1");
    exigir(feromonioInicial >= 0, "Feromônio inicial deve ser > 0, ou 0/auto para cálculo automático");
    exigir(rho >= 0 && rho <= 1, "Rho deve estar em [0, 1]");
    exigir(q0 >= 0 && q0 <= 1, "q_0 deve estar em [0, 1]");
    exigir(numVizinhos >= 1, "Número de vizinhos deve ser >= 1");
  }

  private static void exigir(boolean condicao, String mensagem) {
    if (!condicao) {
      throw new IllegalArgumentException(mensagem);
    }
  }

  public boolean feromonioAutomatico() {
    return feromonioInicial == AUTOMATICO;
  }

  /** Feromônio inicial efetivo para o mapa dado. */
  public double feromonioInicialPara(Mapa mapa) {
    if (!feromonioAutomatico()) {
      return feromonioInicial;
    }
    return 1.0 / (mapa.numCidades() * Math.max(mapa.comprimentoVizinhoMaisProximo(), 1e-9));
  }

  public String descricao(Mapa mapa) {
    String fer =
        feromonioAutomatico()
            ? String.format("auto (%.3g)", feromonioInicialPara(mapa))
            : String.valueOf(feromonioInicial);
    return String.format(
        """
        PARAMETROS:
        Numero de Formigas...........: %d
        Numero de Iteracoes..........: %d
        Numero Maximo de Passos......: %d
        Valor Inicial de Feromonio...: %s
        Parametro Alpha..............: %s
        Parametro Beta...............: %s
        Parametro Rho................: %s
        Parametro q_0................: %s
        Numero Vizinhos mais proximos: %d
        """,
        numFormigas, numTentativas, maxPassos, fer, alpha, beta, rho, q0, numVizinhos);
  }
}
