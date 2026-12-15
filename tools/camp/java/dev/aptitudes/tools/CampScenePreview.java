package dev.aptitudes.tools;

import dev.aptitudes.dungeon.CampLayout;
import dev.aptitudes.dungeon.CampLayout.Cell;
import dev.aptitudes.dungeon.CampLayout.Kind;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Dibuja las escenas desde el plano del juego, con colores planos para leer el volumen. */
final class CampScenePreview {
	private static final int CARD_WIDTH = 252, CARD_HEIGHT = 252;
	private static final int WIDTH = CampLayout.SCENE_WIDTH, DEPTH = CampLayout.SCENE_DEPTH;
	private static final int HIGHEST = CampLayout.SCENE_TOP;
	private static final int HALF = 15, SLOPE = 7, HEIGHT = 16;
	private static final Color TEXT = new Color(245, 234, 211);

	private CampScenePreview() {}

	static void write(Path file, long seed) throws IOException {
		BufferedImage image = new BufferedImage(4 * CARD_WIDTH, 2 * CARD_HEIGHT, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		g.setColor(new Color(24, 31, 27));
		g.fillRect(0, 0, image.getWidth(), image.getHeight());
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		int index = 0;
		for (Kind kind : Kind.values()) {
			drawCard(g, new CampLayout(CampLayout.Shape.PALISADE, kind, seed),
					index % 4 * CARD_WIDTH, index / 4 * CARD_HEIGHT);
			index++;
		}
		g.dispose();
		ImageIO.write(image, "png", file.toFile());
	}

	private static void drawCard(Graphics2D g, CampLayout layout, int left, int top) {
		g.setColor(new Color(40, 49, 41));
		g.fillRoundRect(left + 5, top + 5, CARD_WIDTH - 10, CARD_HEIGHT - 10, 16, 16);
		String title = switch (layout.kind()) {
			case HUNTER -> "Cazadores";
			case WARLOCK -> "Brujos";
			case BANDIT -> "Bandidos";
			case RAIDED_MERCHANT -> "Mercaderes asaltados";
			case DESERTER -> "Desertores";
			case VEIL_CULTIST -> "Cultistas del Velo";
			case RELIC_SEEKER -> "Buscadores de reliquias";
		};
		String detail = switch (layout.kind()) {
			case HUNTER -> "Secadero y campo de tiro";
			case WARLOCK -> "Taller de pociones";
			case BANDIT -> "Jaula y mercancía robada";
			case RAIDED_MERCHANT -> "Puesto saqueado";
			case DESERTER -> "Fragua de campaña";
			case VEIL_CULTIST -> "Santuario de campaña";
			case RELIC_SEEKER -> "Cata y mesa de mapas";
		};
		g.setColor(TEXT);
		g.setFont(new Font("SansSerif", Font.BOLD, 16));
		g.drawString(title, left + 18, top + 29);
		g.setFont(new Font("SansSerif", Font.PLAIN, 13));
		g.drawString(detail, left + 18, top + CARD_HEIGHT - 19);
		for (int depth = CampLayout.BOTTOM; depth <= WIDTH + DEPTH + HIGHEST - 2; depth++) {
			for (int y = CampLayout.BOTTOM; y <= HIGHEST; y++) {
				for (int x = 0; x < WIDTH; x++) {
					int z = depth - x - y;
					if (z < 0 || z >= DEPTH) continue;
					Cell cell = layout.cell(layout.sceneX() + x, y, layout.sceneZ() + z);
					if (cell == null || cell == Cell.AIR) continue;
					int px = left + 120 + (x - z) * HALF;
					int py = top + 95 + (x + z) * SLOPE - y * HEIGHT;
					drawBlock(g, px, py, color(cell, layout.kind()), cell);
				}
			}
		}
	}

	private static void drawBlock(Graphics2D g, int x, int y, Color color, Cell cell) {
		int h = switch (cell) {
			case BEDROLL -> 3;
			case CANDLE, LANTERN, HANGING_LANTERN, SOUL_LANTERN, BREWING -> 9;
			default -> HEIGHT;
		};
		if (cell != Cell.HANGING_LANTERN) y += HEIGHT - h;
		int x0 = x - HALF, x1 = x + HALF, ym = y + SLOPE, y1 = y + 2 * SLOPE;
		drawFace(g, color.darker(), new int[] {x, x1, x1, x}, new int[] {y1, ym, ym + h, y1 + h});
		drawFace(g, color.darker().darker(), new int[] {x0, x, x, x0}, new int[] {ym, y1, y1 + h, ym + h});
		drawFace(g, color, new int[] {x, x1, x, x0}, new int[] {y, ym, y1, ym});
	}

	private static void drawFace(Graphics2D g, Color color, int[] x, int[] y) {
		var face = new Polygon(x, y, x.length);
		g.setColor(color);
		g.fillPolygon(face);
		g.setColor(new Color(20, 22, 23, 70));
		g.drawPolygon(face);
	}

	private static Color color(Cell cell, Kind kind) {
		return switch (cell) {
			case FLOOR -> new Color(110, 88, 64);
			case PATH -> new Color(145, 135, 113);
			case FOUNDATION, STONEWORK, BARRICADE, FLUE -> new Color(129, 131, 123);
			case WOOD, POST, BEAM_X, BENCH_NORTH, BENCH_SOUTH, SUPPLY_TRAY -> new Color(154, 111, 66);
			case DRYING_HIDE, CARGO, FLETCHING, WORKBENCH, CARTOGRAPHY, LADDER -> new Color(183, 127, 66);
			case HAY -> new Color(202, 162, 55);
			case TARGET -> new Color(239, 217, 186);
			case CANDLE, LANTERN, HANGING_LANTERN -> new Color(249, 175, 64);
			case SOUL_LANTERN -> new Color(72, 191, 186);
			case EXPOSED_BONE -> new Color(222, 217, 179);
			case TENT -> kind == Kind.WARLOCK ? new Color(154, 104, 173) : new Color(202, 167, 73);
			case CAGE -> new Color(181, 186, 180);
			case ALTAR -> new Color(124, 75, 160);
			case RITUAL_TILE, BANNER -> new Color(75, 72, 84);
			default -> new Color(112, 109, 105);
		};
	}
}
