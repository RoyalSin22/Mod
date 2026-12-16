package dev.aptitudes.dungeon;

import dev.aptitudes.dungeon.CampLayout.Cell;
import dev.aptitudes.dungeon.CampLayout.Kind;

/** Puestos temáticos de seis bloques de ancho por cinco de fondo. Cada capa se lee de norte a sur. */
final class CampScene {
	static final int WIDTH = 6, DEPTH = 5, TOP = 3;

	private static final CampScene HUNTER = new CampScene(4, 0,
			layer(0, "pShp..", "c...hh", "WNN.hh", "bF....", "......"),
			layer(1, "pd.p..", "l....T", "....T.", "......", "......"),
			layer(2, "bbbb..", "......", "......", "......", "......"));
	private static final CampScene WARLOCK = new CampScene(5, 3,
			layer(-1, "wwwwww", "wwwwww", "wwwwww", "w....w", "......"),
			layer(0, "pcwQcp", "N...c.", "p.a.kp", "......", "......"),
			layer(1, "p.qa.p", "....m.", "p....p", "......", "......"),
			layer(2, "p....p", "...*..", "p....p", "......", "......"),
			layer(3, "tttttt", "tttttt", "tttttt", "......", "......"));
	private static final CampScene BANDIT = new CampScene(5, 3,
			layer(-1, "www...", "www...", "www...", "......", "......"),
			layer(0, "gggWcc", "g.gucc", "g.g.NN", "....#.", "...#.."),
			layer(1, "ggg.c.", "g.g..l", "g.g...", "......", "......"),
			layer(2, "www...", "www...", "www...", "......", "......"));
	private static final CampScene MERCHANT = new CampScene(4, 3,
			layer(-1, "......", "......", ".G....", "G...G.", ".GGG.."),
			layer(0, "p.cc.p", "p.c..p", "uA..h.", "c..h..", "u....."),
			layer(1, "p.c..p", "p...*p", "......", "......", "......"),
			layer(2, "tttttt", "ttt.tt", "......", "......", "......"));
	private static final CampScene DESERTER = new CampScene(3, 3,
			layer(-1, "sss.oo", "sss...", "sss...", "...www", "...www"),
			layer(0, "#f#...", "iM...u", "Nc.N.K", "....rr", "...crr"),
			layer(1, ".v....", "......", ".l....", "......", "......"),
			layer(2, ".v....", "......", "......", "......", "......"));
	private static final CampScene CULTIST = new CampScene(2, 2,
			layer(-1, ".nnn..", "nnnnn.", "nnnnn.", "nnnnn.", "..n..."),
			layer(0, "B.a.B.", "s.X.s.", "R...R.", "Oa.aO.", "......"),
			layer(1, "......", "j...j.", "......", "......", "......"));
	private static final CampScene RELIC_SEEKER = new CampScene(4, 4,
			layer(-2, "......", ".e....", "......", "......", "......"),
			layer(-1, "......", ".oLo..", ".ooo..", "......", "......"),
			layer(0, ".p.p.K", ".....c", "....sW", "....RR", "......"),
			layer(1, ".p*p..", ".....l", "....e.", "......", "......"),
			layer(2, ".bbb..", "......", "......", "......", "......"));

	private final Cell[][] layers = new Cell[TOP - CampLayout.BOTTOM + 1][];
	final int stashX;
	final int stashZ;

	private CampScene(int stashX, int stashZ, Layer... layers) {
		this.stashX = stashX;
		this.stashZ = stashZ;
		for (Layer layer : layers) this.layers[layer.y() - CampLayout.BOTTOM] = layer.cells();
		if (stashX < 0 || stashX >= WIDTH || stashZ < 0 || stashZ >= DEPTH
				|| cell(stashX, -1, stashZ) == Cell.AIR || cell(stashX, -1, stashZ) == Cell.LADDER
				|| cell(stashX, 0, stashZ) != null || cell(stashX, 1, stashZ) != null)
			throw new IllegalArgumentException("El alijo debe quedar junto al puesto, con suelo y espacio libre");
	}

	static CampScene forKind(Kind kind) {
		return switch (kind) {
			case HUNTER -> HUNTER;
			case WARLOCK -> WARLOCK;
			case BANDIT -> BANDIT;
			case RAIDED_MERCHANT -> MERCHANT;
			case DESERTER -> DESERTER;
			case VEIL_CULTIST -> CULTIST;
			case RELIC_SEEKER -> RELIC_SEEKER;
		};
	}

	Cell cell(int x, int y, int z) {
		if (y < CampLayout.BOTTOM || y > TOP || x < 0 || x >= WIDTH || z < 0 || z >= DEPTH) return null;
		Cell[] layer = layers[y - CampLayout.BOTTOM];
		return layer == null ? null : layer[z * WIDTH + x];
	}

	private record Layer(int y, Cell[] cells) {}

	private static Layer layer(int y, String... rows) {
		if (rows.length != DEPTH) throw new IllegalArgumentException("Fondo de escena incorrecto");
		Cell[] cells = new Cell[WIDTH * DEPTH];
		for (int z = 0; z < DEPTH; z++) {
			if (rows[z].length() != WIDTH) throw new IllegalArgumentException("Ancho de escena incorrecto: " + rows[z]);
			for (int x = 0; x < WIDTH; x++) cells[z * WIDTH + x] = material(rows[z].charAt(x));
		}
		return new Layer(y, cells);
	}

	private static Cell material(char glyph) {
		return switch (glyph) {
			case '.' -> null;
			case 'o' -> Cell.AIR;
			case 'p' -> Cell.POST;
			case 'b' -> Cell.BEAM_X;
			case 't' -> Cell.TENT;
			case 'w' -> Cell.WOOD;
			case 's' -> Cell.STONEWORK;
			case '#' -> Cell.BARRICADE;
			case 'd' -> Cell.DRYING_HIDE;
			case 'S' -> Cell.SMOKER;
			case 'h' -> Cell.HAY;
			case 'c' -> Cell.CARGO;
			case 'F' -> Cell.FLETCHING;
			case 'T' -> Cell.TARGET;
			case 'q' -> Cell.BREWING;
			case 'a' -> Cell.CANDLE;
			case 'k' -> Cell.CAULDRON;
			case 'g' -> Cell.CAGE;
			case 'l' -> Cell.LANTERN;
			case '*' -> Cell.HANGING_LANTERN;
			case 'N' -> Cell.BENCH_NORTH;
			case 'R' -> Cell.BENCH_SOUTH;
			case 'u' -> Cell.SUPPLY_TRAY;
			case 'Q' -> Cell.INGREDIENT_SHELF;
			case 'm' -> Cell.POTTED_MUSHROOM;
			case 'A' -> Cell.COLD_CAMPFIRE;
			case 'G' -> Cell.PATH_GRAVEL;
			case 'O' -> Cell.OFFERING_POT;
			case 'f' -> Cell.BLAST_FURNACE;
			case 'v' -> Cell.FLUE;
			case 'i' -> Cell.DAMAGED_ANVIL;
			case 'M' -> Cell.ARMORY;
			case 'r' -> Cell.BEDROLL;
			case 'n' -> Cell.RITUAL_TILE;
			case 'B' -> Cell.BANNER;
			case 'X' -> Cell.ALTAR;
			case 'j' -> Cell.SOUL_LANTERN;
			case 'e' -> Cell.EXPOSED_BONE;
			case 'L' -> Cell.LADDER;
			case 'K' -> Cell.CARTOGRAPHY;
			case 'W' -> Cell.WORKBENCH;
			default -> throw new IllegalArgumentException("Símbolo de escena: " + glyph);
		};
	}
}
