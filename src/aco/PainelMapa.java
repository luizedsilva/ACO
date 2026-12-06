package aco;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Desenha as cidades do mapa e o melhor roteiro encontrado. */
public final class PainelMapa extends JPanel {

  private static final int MARGEM = 25;
  private static final int RAIO = 3;

  private Mapa mapa;
  private int[] roteiro;

  public PainelMapa() {
    setBorder(BorderFactory.createTitledBorder("Mapa"));
    setBackground(Color.WHITE);
    setPreferredSize(new Dimension(600, 500));
  }

  public void mostrarMapa(Mapa mapa) {
    this.mapa = mapa;
    this.roteiro = null;
    repaint();
  }

  public void mostrarRoteiro(int[] roteiro) {
    this.roteiro = roteiro;
    repaint();
  }

  /** Converte coordenadas reais da cidade em posição no painel. */
  private Point projetar(Cidade c) {
    double largura = Math.max(1, mapa.maxX() - mapa.minX());
    double altura = Math.max(1, mapa.maxY() - mapa.minY());
    int x = MARGEM + (int) Math.round((c.x() - mapa.minX()) * (getWidth() - 2 * MARGEM) / largura);
    int y = MARGEM + (int) Math.round((c.y() - mapa.minY()) * (getHeight() - 2 * MARGEM) / altura);
    return new Point(x, y);
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (mapa == null) {
      return;
    }
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    if (roteiro != null) {
      g2.setColor(new Color(0x1f77b4));
      g2.setStroke(new BasicStroke(1.5f));
      for (int i = 0; i < roteiro.length - 1; i++) {
        Point a = projetar(mapa.cidade(roteiro[i]));
        Point b = projetar(mapa.cidade(roteiro[i + 1]));
        g2.drawLine(a.x, a.y, b.x, b.y);
      }
    }

    boolean mostrarNomes = mapa.numCidades() <= 60;
    g2.setColor(Color.BLACK);
    for (Cidade c : mapa.cidades()) {
      Point p = projetar(c);
      g2.fillOval(p.x - RAIO, p.y - RAIO, 2 * RAIO, 2 * RAIO);
      if (mostrarNomes) {
        g2.drawString(c.nome(), p.x + RAIO + 1, p.y - RAIO - 1);
      }
    }
    g2.dispose();
  }
}
