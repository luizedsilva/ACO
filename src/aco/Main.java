package aco;

import java.awt.EventQueue;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;
import java.util.StringJoiner;

/**
 * Ponto de entrada.
 *
 * <ul>
 *   <li>Sem argumentos: abre a interface gráfica.
 *   <li>{@code --cli <arquivo> [semente]}: executa no terminal com os parâmetros padrão.
 * </ul>
 */
public final class Main {

  private Main() {}

  public static void main(String[] args) throws IOException {
    if (args.length > 0 && args[0].equals("--cli")) {
      executarNoTerminal(args);
    } else if (GraphicsEnvironment.isHeadless()) {
      System.err.println("Ambiente sem interface gráfica. Use: --cli <arquivo> [semente]");
      System.exit(1);
    } else {
      EventQueue.invokeLater(() -> new JanelaACO().setVisible(true));
    }
  }

  private static void executarNoTerminal(String[] args) throws IOException {
    if (args.length < 2) {
      System.err.println("Uso: --cli <arquivo> [semente]");
      System.exit(1);
    }
    Mapa mapa = Mapa.carregar(Path.of(args[1]));
    Random rnd = args.length > 2 ? new Random(Long.parseLong(args[2])) : new Random();
    Parametros parametros = Parametros.PADRAO;
    System.out.println("MAPA: " + args[1] + " (" + mapa.numCidades() + " cidades)\n");
    System.out.print(parametros.descricao(mapa));
    System.out.println();

    long inicio = System.nanoTime();
    Formiga melhor =
        new ColoniaFormigas(mapa, parametros, rnd)
            .executar(
                pr ->
                    System.out.printf(
                        "Iteracao %d/%d - melhor = %.2f%n",
                        pr.tentativa(), pr.totalTentativas(), pr.melhorComprimento()),
                () -> false);
    System.out.print(formatarResultado(mapa, melhor, (System.nanoTime() - inicio) / 1e9));
  }

  static String formatarResultado(Mapa mapa, Formiga melhor, double segundos) {
    StringJoiner roteiro = new StringJoiner(", ", "", ".");
    for (int c : melhor.tour) {
      roteiro.add(mapa.cidade(c).nome());
    }
    return String.format(
        "%nMELHOR ROTEIRO:%nTamanho= %.2f%nTempo= %.2f s%nRoteiro= %s%n",
        melhor.comprimento(), segundos, roteiro);
  }
}
