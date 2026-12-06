package aco;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Conjunto de cidades e matriz de distâncias.
 *
 * <p>Formato do arquivo: a primeira linha contém o número de cidades; em seguida, para cada cidade,
 * três linhas: x, y e nome.
 */
public final class Mapa {

  private final List<Cidade> cidades;
  private final double[][] distancia;
  private final int minX, maxX, minY, maxY;

  public Mapa(List<Cidade> cidades) {
    if (cidades.size() < 2) {
      throw new IllegalArgumentException("O mapa precisa de pelo menos 2 cidades");
    }
    this.cidades = List.copyOf(cidades);
    int n = cidades.size();
    distancia = new double[n][n];
    for (int i = 0; i < n; i++) {
      for (int j = i + 1; j < n; j++) {
        double d = cidades.get(i).distanciaAte(cidades.get(j));
        distancia[i][j] = d;
        distancia[j][i] = d;
      }
    }
    minX = cidades.stream().mapToInt(Cidade::x).min().orElse(0);
    maxX = cidades.stream().mapToInt(Cidade::x).max().orElse(0);
    minY = cidades.stream().mapToInt(Cidade::y).min().orElse(0);
    maxY = cidades.stream().mapToInt(Cidade::y).max().orElse(0);
  }

  public static Mapa carregar(Path arquivo) throws IOException {
    try (BufferedReader in = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
      int n = Integer.parseInt(proximaLinha(in, arquivo).trim());
      List<Cidade> cidades = new ArrayList<>(n);
      for (int i = 0; i < n; i++) {
        int x = Integer.parseInt(proximaLinha(in, arquivo).trim());
        int y = Integer.parseInt(proximaLinha(in, arquivo).trim());
        String nome = proximaLinha(in, arquivo).trim();
        cidades.add(new Cidade(nome, x, y));
      }
      return new Mapa(cidades);
    } catch (NumberFormatException e) {
      throw new IOException("Formato inválido em " + arquivo + ": " + e.getMessage(), e);
    }
  }

  private static String proximaLinha(BufferedReader in, Path arquivo) throws IOException {
    String linha = in.readLine();
    if (linha == null) {
      throw new IOException("Fim inesperado do arquivo " + arquivo);
    }
    return linha;
  }

  /** Para cada cidade, os índices das {@code k} cidades mais próximas (em ordem crescente). */
  public int[][] vizinhosMaisProximos(int k) {
    int n = numCidades();
    int kEfetivo = Math.min(k, n - 1);
    int[][] lista = new int[n][];
    for (int i = 0; i < n; i++) {
      final int origem = i;
      lista[i] =
          IntStream.range(0, n)
              .filter(j -> j != origem)
              .boxed()
              .sorted(Comparator.comparingDouble(j -> distancia[origem][j]))
              .limit(kEfetivo)
              .mapToInt(Integer::intValue)
              .toArray();
    }
    return lista;
  }

  /** Comprimento de um roteiro fechado (tour[n] == tour[0]). */
  public double comprimento(int[] tour) {
    double total = 0.0;
    for (int i = 0; i < tour.length - 1; i++) {
      total += distancia[tour[i]][tour[i + 1]];
    }
    return total;
  }

  /** Comprimento do roteiro guloso: parte da cidade 0 e vai sempre à mais próxima não visitada. */
  public double comprimentoVizinhoMaisProximo() {
    int n = numCidades();
    boolean[] visitada = new boolean[n];
    int atual = 0;
    visitada[0] = true;
    double total = 0.0;
    for (int passo = 1; passo < n; passo++) {
      int proxima = -1;
      for (int j = 0; j < n; j++) {
        if (!visitada[j] && (proxima < 0 || distancia[atual][j] < distancia[atual][proxima])) {
          proxima = j;
        }
      }
      total += distancia[atual][proxima];
      visitada[proxima] = true;
      atual = proxima;
    }
    return total + distancia[atual][0];
  }

  public int numCidades() {
    return cidades.size();
  }

  public Cidade cidade(int i) {
    return cidades.get(i);
  }

  public List<Cidade> cidades() {
    return Collections.unmodifiableList(cidades);
  }

  public double distancia(int i, int j) {
    return distancia[i][j];
  }

  public int minX() {
    return minX;
  }

  public int maxX() {
    return maxX;
  }

  public int minY() {
    return minY;
  }

  public int maxY() {
    return maxY;
  }
}
