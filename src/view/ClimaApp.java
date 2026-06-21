package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import model.Cidade;
import model.CondicaoTempo;
import model.ListaCidades;
import model.Previsao;
import model.PrevisaoCidade;
import model.parse.XStreamParser;
import model.service.WeatherForecastService;

public class ClimaApp extends JFrame {

	private static final Color ROSA_CLARO = new Color(255, 240, 246);
	private static final Color ROSA_MEDIO = new Color(244, 194, 213);
	private static final Color ROSA_FORTE = new Color(214, 51, 132);
	private static final Color ROSA_ESCURO = new Color(157, 23, 90);
	private static final DateTimeFormatter FORMATO_DATA_API = DateTimeFormatter.ISO_LOCAL_DATE;
	private static final DateTimeFormatter FORMATO_DATA_EXIBICAO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	private final JTextField campoCidade = new JTextField(20);
	private final JButton botaoBuscar = new JButton("Buscar");
	private final JComboBox<Cidade> comboCidades = new JComboBox<>();
	private final JLabel tituloPrevisoes = new JLabel("Previsão do tempo para os próximos dias:");
	private final JPanel painelPrevisoes = new JPanel();
	private final JLabel statusLabel = new JLabel(" ");

	public ClimaApp() {
		super("Previsão do Tempo - INPE/CPTEC");
		montarLayout();
		configurarEventos();

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setMinimumSize(new Dimension(720, 480));
		setLocationRelativeTo(null);
	}

	private void montarLayout() {
		setLayout(new BorderLayout(8, 8));
		getContentPane().setBackground(ROSA_CLARO);

		JPanel linhaBusca = new JPanel(new FlowLayout(FlowLayout.LEFT));
		linhaBusca.setBackground(ROSA_MEDIO);
		linhaBusca.add(new JLabel("Cidade:"));
		linhaBusca.add(campoCidade);
		botaoBuscar.setBackground(ROSA_FORTE);
		botaoBuscar.setForeground(Color.WHITE);
		botaoBuscar.setFocusPainted(false);
		linhaBusca.add(botaoBuscar);

		JPanel linhaResultados = new JPanel(new FlowLayout(FlowLayout.LEFT));
		linhaResultados.setBackground(ROSA_MEDIO);
		linhaResultados.add(new JLabel("Resultados:"));
		comboCidades.setPreferredSize(new Dimension(260, comboCidades.getPreferredSize().height));
		linhaResultados.add(comboCidades);

		JPanel topo = new JPanel();
		topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
		topo.setBackground(ROSA_MEDIO);
		topo.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
		topo.add(linhaBusca);
		topo.add(linhaResultados);
		add(topo, BorderLayout.NORTH);

		JPanel conteudo = new JPanel(new BorderLayout(0, 8));
		conteudo.setBackground(ROSA_CLARO);
		conteudo.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

		tituloPrevisoes.setFont(tituloPrevisoes.getFont().deriveFont(Font.BOLD, 16f));
		tituloPrevisoes.setForeground(ROSA_ESCURO);
		tituloPrevisoes.setVisible(false);
		conteudo.add(tituloPrevisoes, BorderLayout.NORTH);

		painelPrevisoes.setLayout(new GridLayout(0, 1, 0, 8));
		painelPrevisoes.setBackground(ROSA_CLARO);
		JScrollPane scroll = new JScrollPane(painelPrevisoes);
		scroll.getViewport().setBackground(ROSA_CLARO);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		conteudo.add(scroll, BorderLayout.CENTER);

		add(conteudo, BorderLayout.CENTER);

		statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
		statusLabel.setOpaque(true);
		statusLabel.setBackground(ROSA_MEDIO);
		statusLabel.setForeground(ROSA_ESCURO);
		add(statusLabel, BorderLayout.SOUTH);
	}

	private void configurarEventos() {
		botaoBuscar.addActionListener(e -> buscarCidades());
		campoCidade.addActionListener(e -> buscarCidades());
		comboCidades.addActionListener(e -> {
			Cidade selecionada = (Cidade) comboCidades.getSelectedItem();
			if (selecionada != null) {
				buscarPrevisao(selecionada);
			}
		});
	}

	private void buscarCidades() {
		String nome = campoCidade.getText().trim();
		if (nome.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Informe o nome de uma cidade.",
					"Campo obrigatório", JOptionPane.WARNING_MESSAGE);
			return;
		}

		setCarregando(true, "Buscando cidades...");
		comboCidades.removeAllItems();
		painelPrevisoes.removeAll();
		painelPrevisoes.revalidate();
		painelPrevisoes.repaint();

		new SwingWorker<List<Cidade>, Void>() {
			@Override
			protected List<Cidade> doInBackground() throws Exception {
				String xml = WeatherForecastService.cidades(nome);
				XStreamParser<PrevisaoCidade, ListaCidades> parser = new XStreamParser<>();
				ListaCidades lista = parser.cidades(xml);
				return lista.getCidades();
			}

			@Override
			protected void done() {
				try {
					List<Cidade> cidades = get();
					if (cidades == null || cidades.isEmpty()) {
						setCarregando(false, "Nenhuma cidade encontrada para \"" + nome + "\".");
						return;
					}
					for (Cidade c : cidades) {
						comboCidades.addItem(c);
					}
					setCarregando(false, cidades.size() + " cidade(s) encontrada(s).");
					comboCidades.setSelectedIndex(0);
				} catch (Exception ex) {
					setCarregando(false, "Erro ao buscar cidades.");
					mostrarErro(ex);
				}
			}
		}.execute();
	}

	private void buscarPrevisao(Cidade cidade) {
		setCarregando(true, "Carregando previsão para " + cidade.getNome() + "/" + cidade.getUf() + "...");

		new SwingWorker<PrevisaoCidade, Void>() {
			@Override
			protected PrevisaoCidade doInBackground() throws IOException {
				String xml = WeatherForecastService.previsoesParaSeteDias(cidade.getId());
				XStreamParser<PrevisaoCidade, ListaCidades> parser = new XStreamParser<>();
				return parser.previsao(xml);
			}

			@Override
			protected void done() {
				try {
					PrevisaoCidade previsaoCidade = get();
					exibirPrevisao(previsaoCidade);
					setCarregando(false, "Previsão atualizada em " + formatarData(previsaoCidade.getAtualizacao()) + ".");
				} catch (Exception ex) {
					setCarregando(false, "Erro ao buscar previsão.");
					mostrarErro(ex);
				}
			}
		}.execute();
	}

	private void exibirPrevisao(PrevisaoCidade previsaoCidade) {
		painelPrevisoes.removeAll();

		for (Previsao previsao : previsaoCidade.getPrevisoes()) {
			painelPrevisoes.add(criarCardPrevisao(previsao));
		}

		tituloPrevisoes.setVisible(!previsaoCidade.getPrevisoes().isEmpty());
		painelPrevisoes.revalidate();
		painelPrevisoes.repaint();
	}

	private JPanel criarCardPrevisao(Previsao previsao) {
		CondicaoTempo condicao = CondicaoTempo.porSigla(previsao.getTempo());

		JPanel card = new JPanel(new BorderLayout(12, 0));
		card.setBackground(Color.WHITE);
		card.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(ROSA_MEDIO, 2),
				BorderFactory.createEmptyBorder(10, 12, 10, 12)));

		JLabel icone = new JLabel(IconeClima.para(condicao.getCategoria()));
		card.add(icone, BorderLayout.WEST);

		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setBackground(Color.WHITE);

		JLabel diaLabel = new JLabel(formatarData(previsao.getDia()));
		diaLabel.setFont(diaLabel.getFont().deriveFont(Font.BOLD, 14f));
		diaLabel.setForeground(ROSA_ESCURO);

		JLabel descricaoLabel = new JLabel(condicao.getDescricao() + " (" + previsao.getTempo() + ")");

		JLabel temperaturaLabel = new JLabel(
				"Mín: " + previsao.getMinima() + "°C   Máx: " + previsao.getMaxima() + "°C");

		info.add(diaLabel);
		info.add(Box.createVerticalStrut(4));
		info.add(descricaoLabel);
		info.add(Box.createVerticalStrut(2));
		info.add(temperaturaLabel);

		if (previsao.getIuv() != null && !previsao.getIuv().isBlank()) {
			JLabel iuvLabel = new JLabel("Índice UV: " + previsao.getIuv());
			info.add(Box.createVerticalStrut(2));
			info.add(iuvLabel);
		}

		card.add(info, BorderLayout.CENTER);
		return card;
	}

	// Converte a data ISO (yyyy-MM-dd) da API para o formato dd/MM/yyyy.
	private String formatarData(String data) {
		try {
			return LocalDate.parse(data, FORMATO_DATA_API).format(FORMATO_DATA_EXIBICAO);
		} catch (DateTimeParseException | NullPointerException ex) {
			return data;
		}
	}

	private void setCarregando(boolean carregando, String mensagem) {
		botaoBuscar.setEnabled(!carregando);
		campoCidade.setEnabled(!carregando);
		comboCidades.setEnabled(!carregando);
		statusLabel.setText(mensagem);
		statusLabel.setHorizontalAlignment(SwingConstants.LEFT);
	}

	private void mostrarErro(Exception ex) {
		Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
		causa.printStackTrace();
		JOptionPane.showMessageDialog(this,
				"Não foi possível completar a operação:\n" + causa.getMessage(),
				"Erro", JOptionPane.ERROR_MESSAGE);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new ClimaApp().setVisible(true));
	}
}
