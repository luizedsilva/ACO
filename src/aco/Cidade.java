package aco;

/** Uma cidade do mapa, com nome e coordenadas inteiras. */
public record Cidade(String nome, int x, int y) {

  public double distanciaAte(Cidade outra) {
    return Math.hypot(x - outra.x, y - outra.y);
  }

  @Override
  public String toString() {
    return nome + " (" + x + "," + y + ")";
  }
}
