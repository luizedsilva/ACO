package aco;

import java.util.Arrays;

/** Uma formiga: roteiro fechado (tour[n] == tour[0]), cidades visitadas e comprimento. */
public final class Formiga {

  final int[] tour;
  final boolean[] visitada;
  double comprimento = Double.POSITIVE_INFINITY;

  public Formiga(int numCidades) {
    tour = new int[numCidades + 1];
    visitada = new boolean[numCidades];
  }

  void reiniciar(int cidadeInicial) {
    Arrays.fill(visitada, false);
    tour[0] = cidadeInicial;
    visitada[cidadeInicial] = true;
  }

  void visitar(int passo, int cidade) {
    tour[passo] = cidade;
    visitada[cidade] = true;
  }

  void copiarDe(Formiga outra) {
    System.arraycopy(outra.tour, 0, tour, 0, tour.length);
    System.arraycopy(outra.visitada, 0, visitada, 0, visitada.length);
    comprimento = outra.comprimento;
  }

  public int[] tour() {
    return tour.clone();
  }

  public double comprimento() {
    return comprimento;
  }
}
