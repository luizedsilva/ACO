package aco;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;

/** Janela principal do aplicativo. */
public final class JanelaACO extends JFrame {

  private final PainelMapa painelMapa = new PainelMapa();
  private final JTextArea status = new JTextArea(10, 60);
  private final JTextField campoArquivo = new JTextField("20cidades.txt", 14);
  private final JButton botaoLerMapa = new JButton("Ler Mapa");
  private final JButton botaoIniciar = new JButton("Iniciar");

  private final JTextField campoFormigas = new JTextField();
  private final JTextField campoIteracoes = new JTextField();
  private final JTextField campoFeromonio = new JTextField();
  private final JTextField campoPassos = new JTextField();
  private final JTextField campoAlpha = new JTextField();
  private final JTextField campoBeta = new JTextField();
  private final JTextField campoRho = new JTextField();
  private final JTextField campoQ0 = new JTextField();
  private final JTextField campoVizinhos = new JTextField();

  private Mapa mapa;
  private SwingWorker<Formiga, ColoniaFormigas.Progresso> execucao;

  public JanelaACO() {
    super("ACO para o Caixeiro Viajante");
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    preencherParametros(Parametros.PADRAO);
    montarLayout();
    botaoLerMapa.addActionListener(e -> lerMapa());
    botaoIniciar.addActionListener(e -> iniciarOuCancelar());
    botaoIniciar.setEnabled(false);
    pack();
    setMinimumSize(getSize());
    setLocationRelativeTo(null);
  }

  private void montarLayout() {
    JPanel parametros = new JPanel(new GridLayout(0, 2, 4, 4));
    parametros.setBorder(BorderFactory.createTitledBorder("Parâmetros"));
    adicionar(parametros, "Número de formigas", campoFormigas);
    adicionar(parametros, "Número de iterações", campoIteracoes);
    adicionar(parametros, "Feromônio inicial", campoFeromonio);
    adicionar(parametros, "Máximo de passos", campoPassos);
    adicionar(parametros, "Alpha", campoAlpha);
    adicionar(parametros, "Beta", campoBeta);
    adicionar(parametros, "Rho", campoRho);
    adicionar(parametros, "q_0", campoQ0);
    adicionar(parametros, "Número de vizinhos", campoVizinhos);

    JButton botaoProcurar = new JButton("...");
    botaoProcurar.setToolTipText("Escolher arquivo de mapa");
    botaoProcurar.addActionListener(e -> escolherArquivo());

    JPanel arquivo = new JPanel(new FlowLayout(FlowLayout.LEFT));
    arquivo.add(campoArquivo);
    arquivo.add(botaoProcurar);
    JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
    botoes.add(botaoLerMapa);
    botoes.add(botaoIniciar);
    JPanel acoes = new JPanel(new GridLayout(2, 1));
    acoes.add(arquivo);
    acoes.add(botoes);

    JPanel direita = new JPanel(new BorderLayout());
    direita.add(parametros, BorderLayout.NORTH);
    direita.add(acoes, BorderLayout.SOUTH);

    status.setEditable(false);
    status.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
    JScrollPane rolagem = new JScrollPane(status);
    rolagem.setBorder(BorderFactory.createTitledBorder("Status"));
    rolagem.setPreferredSize(new Dimension(900, 200));

    getContentPane().setLayout(new BorderLayout(8, 8));
    getContentPane().add(painelMapa, BorderLayout.CENTER);
    getContentPane().add(direita, BorderLayout.EAST);
    getContentPane().add(rolagem, BorderLayout.SOUTH);
  }

  private static void adicionar(JPanel painel, String rotulo, JTextField campo) {
    painel.add(new JLabel(rotulo));
    painel.add(campo);
  }

  private void preencherParametros(Parametros p) {
    campoFormigas.setText(String.valueOf(p.numFormigas()));
    campoIteracoes.setText(String.valueOf(p.numTentativas()));
    campoFeromonio.setText(p.feromonioAutomatico() ? "auto" : String.valueOf(p.feromonioInicial()));
    campoPassos.setText(String.valueOf(p.maxPassos()));
    campoAlpha.setText(String.valueOf(p.alpha()));
    campoBeta.setText(String.valueOf(p.beta()));
    campoRho.setText(String.valueOf(p.rho()));
    campoQ0.setText(String.valueOf(p.q0()));
    campoVizinhos.setText(String.valueOf(p.numVizinhos()));
  }

  private Parametros lerParametros() {
    try {
      return new Parametros(
          Integer.parseInt(campoFormigas.getText().trim()),
          Integer.parseInt(campoIteracoes.getText().trim()),
          Integer.parseInt(campoPassos.getText().trim()),
          lerFeromonio(),
          Double.parseDouble(campoAlpha.getText().trim()),
          Double.parseDouble(campoBeta.getText().trim()),
          Double.parseDouble(campoRho.getText().trim()),
          Double.parseDouble(campoQ0.getText().trim()),
          Integer.parseInt(campoVizinhos.getText().trim()));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Valor numérico inválido: " + e.getMessage(), e);
    }
  }

  private double lerFeromonio() {
    String texto = campoFeromonio.getText().trim();
    return texto.equalsIgnoreCase("auto") ? Parametros.AUTOMATICO : Double.parseDouble(texto);
  }

  private void escolherArquivo() {
    JFileChooser seletor = new JFileChooser(new File(System.getProperty("user.dir")));
    if (seletor.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
      campoArquivo.setText(seletor.getSelectedFile().getPath());
      lerMapa();
    }
  }

  private void lerMapa() {
    Path caminho = Path.of(campoArquivo.getText().trim());
    try {
      mapa = Mapa.carregar(caminho);
    } catch (IOException e) {
      erro("Não foi possível ler o mapa:\n" + e.getMessage());
      return;
    }
    painelMapa.mostrarMapa(mapa);
    botaoIniciar.setEnabled(true);
    status.append("\nMAPA: " + caminho.getFileName() + " (" + mapa.numCidades() + " cidades)\n");
    if (mapa.numCidades() <= 60) {
      mapa.cidades().forEach(c -> status.append(c + "\n"));
    }
  }

  private void iniciarOuCancelar() {
    if (execucao != null && !execucao.isDone()) {
      execucao.cancel(false);
      return;
    }
    Parametros parametros;
    try {
      parametros = lerParametros();
    } catch (IllegalArgumentException e) {
      erro(e.getMessage());
      return;
    }
    status.append("\n" + parametros.descricao(mapa));
    ColoniaFormigas colonia = new ColoniaFormigas(mapa, parametros, new Random());
    long inicio = System.nanoTime();

    execucao =
        new SwingWorker<>() {
          @Override
          protected Formiga doInBackground() {
            return colonia.executar(this::publish, this::isCancelled);
          }

          @Override
          protected void process(List<ColoniaFormigas.Progresso> lote) {
            ColoniaFormigas.Progresso ultimo = lote.get(lote.size() - 1);
            painelMapa.mostrarRoteiro(ultimo.melhorTour());
            for (ColoniaFormigas.Progresso pr : lote) {
              status.append(
                  String.format(
                      "Iteracao %d/%d - melhor = %.2f%n",
                      pr.tentativa(), pr.totalTentativas(), pr.melhorComprimento()));
            }
          }

          @Override
          protected void done() {
            botaoIniciar.setText("Iniciar");
            botaoLerMapa.setEnabled(true);
            if (isCancelled()) {
              status.append("Execução cancelada.\n");
              return;
            }
            try {
              Formiga melhor = get();
              double segundos = (System.nanoTime() - inicio) / 1e9;
              status.append(Main.formatarResultado(mapa, melhor, segundos));
              painelMapa.mostrarRoteiro(melhor.tour());
            } catch (Exception e) {
              erro("Erro durante a execução:\n" + e);
            }
          }
        };
    botaoIniciar.setText("Cancelar");
    botaoLerMapa.setEnabled(false);
    execucao.execute();
  }

  private void erro(String mensagem) {
    status.append("ERRO: " + mensagem + "\n");
    JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
  }
}
