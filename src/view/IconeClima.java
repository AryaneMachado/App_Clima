package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.ImageIcon;

import model.CondicaoTempo.Categoria;

// Desenha ícones de clima em tempo de execução com Java2D (sem depender de imagens externas).
public final class IconeClima {

	private static final int TAMANHO = 64;
	private static final Map<Categoria, ImageIcon> CACHE = new EnumMap<>(Categoria.class);

	private IconeClima() {
	}

	public static ImageIcon para(Categoria categoria) {
		return CACHE.computeIfAbsent(categoria, IconeClima::desenhar);
	}

	private static ImageIcon desenhar(Categoria categoria) {
		BufferedImage img = new BufferedImage(TAMANHO, TAMANHO, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		switch (categoria) {
			case SOL -> desenhaSol(g);
			case NUBLADO -> desenhaNuvem(g, 1.0f);
			case PARCIALMENTE_NUBLADO -> {
				desenhaSol(g);
				desenhaNuvem(g, 0.85f);
			}
			case CHUVA -> {
				desenhaNuvem(g, 0.9f);
				desenhaChuva(g);
			}
			case TEMPESTADE -> {
				desenhaNuvem(g, 0.9f);
				desenhaRaio(g);
			}
			case NEVE -> {
				desenhaNuvem(g, 0.9f);
				desenhaNeve(g);
			}
			case NEVOEIRO -> desenhaNevoeiro(g);
			case GEADA -> {
				desenhaNuvem(g, 0.9f);
				desenhaNeve(g);
			}
			default -> desenhaIndefinido(g);
		}

		g.dispose();
		return new ImageIcon(img);
	}

	private static void desenhaSol(Graphics2D g) {
		g.setColor(new Color(255, 178, 0));
		g.setStroke(new BasicStroke(3f));
		int cx = TAMANHO / 2, cy = TAMANHO / 2, r = 14;
		for (int i = 0; i < 8; i++) {
			double ang = Math.toRadians(i * 45);
			int x1 = (int) (cx + Math.cos(ang) * (r + 4));
			int y1 = (int) (cy + Math.sin(ang) * (r + 4));
			int x2 = (int) (cx + Math.cos(ang) * (r + 14));
			int y2 = (int) (cy + Math.sin(ang) * (r + 14));
			g.drawLine(x1, y1, x2, y2);
		}
		g.fillOval(cx - r, cy - r, r * 2, r * 2);
	}

	private static void desenhaNuvem(Graphics2D g, float escala) {
		g.setColor(new Color(176, 188, 200));
		int baseY = (int) (38 * escala) + 8;
		g.fillOval(14, baseY, 24, 20);
		g.fillOval(26, baseY - 8, 24, 24);
		g.fillOval(40, baseY, 20, 18);
		g.fillRect(18, baseY + 10, 38, 12);
	}

	private static void desenhaChuva(Graphics2D g) {
		g.setColor(new Color(64, 140, 220));
		g.setStroke(new BasicStroke(3f));
		int[][] linhas = { { 22, 56, 18, 62 }, { 32, 58, 28, 64 }, { 42, 56, 38, 62 } };
		for (int[] l : linhas) {
			g.drawLine(l[0], l[1], l[2], l[3]);
		}
	}

	private static void desenhaRaio(Graphics2D g) {
		g.setColor(new Color(240, 196, 25));
		int[] xs = { 34, 26, 32, 24 };
		int[] ys = { 46, 60, 56, 62 };
		g.fillPolygon(xs, ys, xs.length);
	}

	private static void desenhaNeve(Graphics2D g) {
		g.setColor(Color.WHITE);
		int[][] pontos = { { 22, 58 }, { 32, 60 }, { 42, 58 } };
		for (int[] p : pontos) {
			g.drawLine(p[0] - 3, p[1], p[0] + 3, p[1]);
			g.drawLine(p[0], p[1] - 3, p[0], p[1] + 3);
		}
	}

	private static void desenhaNevoeiro(Graphics2D g) {
		g.setColor(new Color(176, 188, 200));
		g.setStroke(new BasicStroke(4f));
		for (int i = 0; i < 4; i++) {
			int y = 22 + i * 8;
			g.drawLine(10, y, 54, y);
		}
	}

	private static void desenhaIndefinido(Graphics2D g) {
		g.setColor(Color.GRAY);
		g.setFont(g.getFont().deriveFont(36f));
		g.drawString("?", 22, 44);
	}
}
