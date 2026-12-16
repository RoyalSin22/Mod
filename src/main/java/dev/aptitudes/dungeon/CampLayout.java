package dev.aptitudes.dungeon;

/** Cuatro plantas de campamento V90, combinables con siete temáticas. Coordenadas relativas al origen. */
public final class CampLayout {
	public static final int R = 14, BOTTOM = -2, TOP = 9;
	public static final int SCENE_WIDTH = CampScene.WIDTH, SCENE_DEPTH = CampScene.DEPTH, SCENE_TOP = CampScene.TOP;
	public enum Shape { CIRCLE, PALISADE, ROAD, TERRACE }
	/** El orden también identifica los siete objetivos de contrato; solo se añaden tipos al final. */
	public enum Kind { HUNTER, WARLOCK, BANDIT, RAIDED_MERCHANT, DESERTER, VEIL_CULTIST, RELIC_SEEKER }
	public enum Cell { AIR, FLOOR, FOUNDATION, WALL, WOOD, WOOL, RAMPART, STAIR, LADDER, TENT,
		CAMPFIRE, ALTAR, WORKBENCH, CARGO, CHEST, HIDDEN_CHEST, STASH_COVER, LANTERN, RUBBLE,
		TARGET, SMOKER, BREWING, CAGE, BARRICADE, CANDLE, ARMORY,
		PATH, TENT_FLOOR, POST, BENCH_NORTH, BENCH_SOUTH, HAY, BANNER, CARTOGRAPHY, BEDROLL,
		WAGON_DECK, WAGON_WHEEL, STONEWORK, BEAM_X, DRYING_HIDE, FLETCHING, CAULDRON,
		BLAST_FURNACE, FLUE, DAMAGED_ANVIL, RITUAL_TILE, SOUL_LANTERN, EXPOSED_BONE,
		PATH_GRAVEL, PATH_STONE, PATH_EDGE, NATURAL_GROUND, TENT_CANVAS, TENT_PATCH, TENT_SILL, TENT_FOOTING,
		HANGING_LANTERN, SUPPLY_TRAY, STAIR_EAST, STAIR_WEST,
		COLD_CAMPFIRE, INGREDIENT_SHELF, POTTED_MUSHROOM, OFFERING_POT }
	private record Tent(int x, int z, int halfWidth, int halfDepth, boolean opensSouth) {
		boolean contains(int px, int pz) {
			return Math.abs(px - x) <= halfWidth && Math.abs(pz - z) <= halfDepth;
		}

		boolean corner(int px, int pz) {
			return Math.abs(px - x) == halfWidth && Math.abs(pz - z) == halfDepth;
		}

		boolean sill(int px, int pz) {
			return Math.abs(px - x) <= 1 && pz == z + (opensSouth ? halfDepth + 1 : -halfDepth - 1);
		}

		Cell cell(int px, int dy, int pz) {
			if (dy < 0 || dy > halfWidth + 2) return null;
			int offset = Math.abs(px - x);
			int front = z + (opensSouth ? halfDepth : -halfDepth);
			int back = z - (opensSouth ? halfDepth : -halfDepth);
			if (dy < 2 && corner(px, pz)) return Cell.POST;
			int slope = halfWidth - Math.max(0, dy - 2);
			if (pz == front && dy < 2 && offset <= 1) return null;
			if (dy == 2 && (pz == front || pz == back) && offset < halfWidth) return Cell.BEAM_X;
			if (offset == slope || (pz == front || pz == back) && offset < slope) {
				if (dy >= 2 && pz == front) return Cell.TENT;
				return dy >= 2 && pz == z ? Cell.TENT_PATCH : Cell.TENT_CANVAS;
			}
			return null;
		}
	}

	private static final Tent[] CIRCLE_TENTS = {
			new Tent(-8, -5, 2, 2, true), new Tent(8, -5, 2, 2, true),
			new Tent(0, -11, 2, 2, true), new Tent(0, 8, 2, 2, false)
	};
	private static final Tent[] PALISADE_TENTS = {
			new Tent(-8, -6, 2, 3, true), new Tent(6, -8, 2, 1, true)
	};
	private static final Tent[] ROAD_TENTS = {new Tent(-7, -5, 2, 2, true)};
	private static final Tent[] NO_TENTS = {};
	private final Shape shape;
	private final Kind kind;
	private final long seed;
	private final Tent[] tents;
	private final CampScene scene;

	public CampLayout(Shape shape, Kind kind, long seed) {
		this.shape = shape;
		this.kind = kind;
		this.seed = seed;
		this.scene = CampScene.forKind(kind);
		this.tents = switch (shape) {
			case CIRCLE -> CIRCLE_TENTS;
			case PALISADE -> PALISADE_TENTS;
			case ROAD -> ROAD_TENTS;
			case TERRACE -> NO_TENTS;
		};
	}
	public Shape shape() { return shape; }
	public Kind kind() { return kind; }
	public static boolean inside(int x, int z) { return Math.abs(x) <= R && Math.abs(z) <= R; }
	public int[] entrance() { return new int[] {0, 0, 13}; }
	public int[] captain() { return shape == Shape.TERRACE ? new int[] {3, 3, -9} : new int[] {0, 0, -8}; }
	public int[] encounter(int index) {
		int[][] positions = {{0, 5}, {3, 6}, {-4, 1}, {4, 0}, {-3, -6}, {3, -6}, {-1, 7}, {1, -3}};
		if (index < 0 || index >= positions.length) throw new IllegalArgumentException("encuentro " + index);
		int x = positions[index][0], z = positions[index][1];
		if (shape == Shape.CIRCLE && index == 0) z = 12;
		if (shape == Shape.CIRCLE && index == 6) { x = 0; z = 8; }
		if (shape == Shape.PALISADE && index == 1) return new int[] {11, 7, -11};
		if (shape == Shape.TERRACE) {
			if (index == 3) z = 1;
			if (index == 4) { x = -5; z = -7; }
			if (index == 7) x = 8;
		}
		return new int[] {x, elevation(x, z), z};
	}
	public int[] visibleChest() { return new int[] {-8, elevation(-8, visibleChestZ()), visibleChestZ()}; }
	private int visibleChestZ() { return shape == Shape.ROAD ? 3 : 0; }
	public int[] hiddenChest() { return new int[] {sceneX() + scene.stashX, -1, sceneZ() + scene.stashZ}; }
	public int sceneX() { return shape == Shape.ROAD ? 4 : -9; }
	public int sceneZ() { return shape == Shape.ROAD ? 6 : 5; }
	/** Brazos de las barras conectados en el plano, también al exportar sin actualizaciones de vecinos. */
	public boolean cageAt(int x, int y, int z) {
		return scene.cell(x - sceneX(), y, z - sceneZ()) == Cell.CAGE;
	}
	public int elevation(int x, int z) {
		return shape == Shape.TERRACE ? CampTerrace.elevation(x, z) : 0;
	}

	/** Solo se puede dejar un árbol en un margen sin sendero, objetos ni puestos de encuentro. */
	public boolean canKeepTree(int x, int z) {
		if (Math.max(Math.abs(x), Math.abs(z)) < 10 || Math.abs(z) <= 3 || Math.abs(x) <= 3 && z > 0)
			return false;
		Cell floor = cell(x, -1, z);
		if (floor != Cell.NATURAL_GROUND && floor != Cell.FLOOR) return false;
		for (int y = 0; y <= TOP; y++) {
			Cell c = cell(x, y, z);
			if (c != null && c != Cell.AIR) return false;
		}
		return true;
	}

	private boolean ground(int x, int z) {
		int ax = Math.abs(x);
		return switch (shape) {
			case CIRCLE -> x * x + z * z <= R * R;
			case PALISADE -> z <= 3 || ax <= 11 && z <= 10 || ax <= 2;
			case ROAD -> Math.abs(z) <= 3 || ax <= 10 && z >= -8 && z <= 10
					|| ax <= 7 && z == 11 || ax <= 2 && z >= 12;
			case TERRACE -> Math.abs(z) <= 2 || ax <= 12 && z >= -12 && z <= 11 || ax <= 2 && z >= 12;
		};
	}
	/** Restos locales de defensa; ninguna forma queda encerrada por un anillo de vallas. */
	private Cell edgeDetail(int x, int y, int z, int level) {
		// Restos de jambas: marcan tres accesos de tres bloques sin cerrar el perímetro.
		boolean gatePost = z == 13 && Math.abs(x) == 2
				|| Math.abs(x) == 13 && Math.abs(z) == 2;
		if (gatePost) {
			if (y == level || y == level + 1) return Cell.POST;
			if (y == level + 2 && (x == -2 || z == 2)) return Cell.LANTERN;
		}
		boolean barricade = shape == Shape.PALISADE && (
				x == -13 && z >= -12 && z <= -8
				|| z == -13 && (x >= -9 && x <= -6 || x >= 5 && x <= 8));
		if (barricade && (y == level || y == level + 1 && Math.floorMod(x + z, 4) != 0)) {
			return Cell.POST;
		}
		return null;
	}

	/** Los postes ocupan los bordes o descansos, fuera del eje de paso. */
	private boolean trailLamp(int x, int z) {
		return switch (shape) {
			case CIRCLE -> Math.abs(x) == 6 && z == 2 || x == -4 && z == 10 || x == 4 && z == -8;
			case PALISADE -> Math.abs(x) == 6 && z == 2 || x == 2 && z == 9
					|| x == -4 && z == -4 || x == 10 && z == -8;
			case ROAD -> Math.abs(x) == 7 && z == 3 || x == 2 && z == 9 || x == 2 && z == -5;
			case TERRACE -> Math.abs(x) == 6 && z == 2 || x == 2 && z == 9
					|| x == -9 && z == 0 || x == -5 && z == -8
					|| x == 11 && z == -4 || x == 7 && z == -5;
		};
	}

	private Tent tentAt(int x, int z) {
		for (Tent tent : tents) if (tent.contains(x, z)) return tent;
		return null;
	}

	private boolean path(int x, int z) {
		int ax = Math.abs(x);
		return switch (shape) {
			case CIRCLE -> Math.abs(z) <= 1 || ax <= 1 && z >= -9 && (z <= 5 || z >= 11)
					|| ax >= 2 && ax <= 3 && z >= 4 && z <= 11
					|| ax <= 3 && (z == 5 || z == 11);
			case PALISADE -> Math.abs(z) <= 1 || ax <= 1 && z >= -8
					|| z >= -10 && z <= -8 && x >= 6 && x <= 11;
			case ROAD -> Math.abs(z) <= 2 || ax <= 1 && z >= 2;
			case TERRACE -> CampTerrace.trail(x, z);
		};
	}

	private Cell trailSurface(int x, int z, int level) {
		int wear = Math.floorMod(hash(x, z), 100);
		int borderWear = Math.floorMod(hash(Math.floorDiv(x, 2), Math.floorDiv(z, 2)), 100);
		if (path(x, z)) {
			if (Math.abs(x) == R || z == R) return Cell.PATH;
			boolean core = path(x - 1, z) && path(x + 1, z) && path(x, z - 1) && path(x, z + 1);
			if (!core && borderWear < 44) return Cell.PATH_EDGE;
			if (wear < 15) return Cell.PATH_STONE;
			return wear < 43 ? Cell.PATH_GRAVEL : Cell.PATH;
		}
		boolean verge = path(x - 1, z) || path(x + 1, z) || path(x, z - 1) || path(x, z + 1);
		if (verge && borderWear < 41) return Cell.PATH_EDGE;
		return level == 0 && borderWear >= 28 ? Cell.NATURAL_GROUND : Cell.FLOOR;
	}

	private boolean stoneFloor(int x, int z) {
		return switch (shape) {
			case CIRCLE -> x * x + z * z <= 25;
			case PALISADE -> x >= -5 && x <= 5 && z >= -9 && z <= -3;
			case ROAD, TERRACE -> false;
		};
	}

	private Cell cartDetail(int x, int y, int z, int level) {
		if (shape != Shape.ROAD && (kind != Kind.RAIDED_MERCHANT || x < 0)) return null;
		int along, across;
		if (shape == Shape.ROAD) {
			along = Math.abs(Math.abs(x) - 7);
			across = Math.abs(z - (x < 0 ? 6 : -5));
		} else {
			along = Math.abs(Math.abs(x) - 6);
			across = Math.abs(z - 7);
		}
		if (along > 2 || across > 2) return null;
		if (y == level && across == 2 && along == 1) return Cell.WAGON_WHEEL;
		if (across > 1) return null;
		if (y == level) return Cell.WAGON_DECK;
		if (y == level + 1 && along == 0 && across == 0) return Cell.CARGO;
		if (kind == Kind.RAIDED_MERCHANT) {
			boolean tornEnd = (shape != Shape.ROAD || x < 0) && z >= 7
					&& along >= 1 && across >= 1;
			if (tornEnd) return null;
			if (y == level + 1 && along == 2 && across == 1) return Cell.POST;
			if (y == level + 2) return Cell.TENT;
		}
		return null;
	}
	private boolean watchtower(int x, int z) { return shape == Shape.PALISADE && x >= 9 && x <= 13 && z >= -13 && z <= -9; }
	private long hash(int x, int z) {
		long h = seed ^ (x * 0x9e3779b97f4a7c15L) ^ (z * 0xc2b2ae3d27d4eb4fL);
		h ^= h >>> 30; h *= 0xbf58476d1ce4e5b9L; h ^= h >>> 27;
		return h;
	}
	/** null deja el terreno intacto; los marcadores de cofre quedan en el suelo o sobre él. */
	public Cell cell(int x, int y, int z) {
		if (!inside(x, z) || y < BOTTOM || y > TOP || !ground(x, z)) return null;
		int level = elevation(x, z);
		Cell terraceStair = shape == Shape.TERRACE ? CampTerrace.stair(x, z) : null;
		Tent tent = tentAt(x, z);
		int sceneOffsetX = x - sceneX(), sceneOffsetZ = z - sceneZ();
		if (sceneOffsetX == scene.stashX && sceneOffsetZ == scene.stashZ) {
			if (y == -1) return Cell.HIDDEN_CHEST;
			if (y == 0) return Cell.STASH_COVER;
		}
		Cell detail = scene.cell(sceneOffsetX, y, sceneOffsetZ);
		if (detail != null) return detail;
		if (y < level - 1) {
			if (tent != null && tent.corner(x, z) && y == level - 2) return Cell.TENT_FOOTING;
			return Cell.FOUNDATION;
		}
		if (y == level - 1) {
			if (shape == Shape.TERRACE) {
				if (terraceStair != null) return Cell.STONEWORK;
				Cell pavement = CampTerrace.floor(x, z, level);
				if (pavement != null) return pavement;
			}
			if (tent != null) return tent.corner(x, z) ? Cell.TENT_FOOTING : Cell.TENT_FLOOR;
			for (Tent candidate : tents) if (candidate.sill(x, z)) return Cell.TENT_SILL;
			if (stoneFloor(x, z)) return Cell.STONEWORK;
			if (sceneOffsetX >= 0 && sceneOffsetX < CampScene.WIDTH && sceneOffsetZ >= 0 && sceneOffsetZ < CampScene.DEPTH)
				return Cell.PATH_EDGE;
			return trailSurface(x, z, level);
		}
		if (y == level && terraceStair != null) return terraceStair;
		if (y == level && x == -8 && z == visibleChestZ()) return Cell.CHEST;
		if (watchtower(x, z)) {
			if (x == 10 && z == -12 && y <= 7) return Cell.LADDER;
			boolean side = x == 9 || x == 13;
			boolean end = z == -13 || z == -9;
			if (side || end) {
				if (x == 11 && z == -9 && y <= 2) return Cell.AIR;
				if (y == 8) return side && end || x == 11 || z == -11 ? Cell.RAMPART : Cell.AIR;
				if (y == 4 || y == 5) {
					if (side && z == -11 || end && x == 11) return Cell.AIR;
				}
				if (y <= 7) return side && end ? Cell.POST : Cell.WALL;
			}
			if (y == 3 || y == 6) return Cell.WOOD;
			return y <= 7 ? Cell.AIR : null;
		}
		Cell edge = edgeDetail(x, y, z, level);
		if (edge != null) return edge;
		if (shape == Shape.TERRACE) {
			Cell terrace = CampTerrace.detail(x, y, z, level);
			if (terrace != null) return terrace;
		}
		if (tent != null) {
			Cell fabric = tent.cell(x, y - level, z);
			if (fabric == Cell.TENT_CANVAS && Math.floorMod(hash(x, z), 9) == 0) return Cell.TENT_PATCH;
			if (fabric != null) return fabric;
		}
		Cell cart = cartDetail(x, y, z, level);
		if (cart != null) return cart;
		if (trailLamp(x, z)) {
			if (y == level || y == level + 1) return Cell.POST;
			if (y == level + 2) return Cell.LANTERN;
		}
		if (y == level) {
			Cell furniture = gatheringFurniture(x, z);
			if (furniture != null) return furniture;
		}
		return y <= Math.max(level + 3, 4) ? Cell.AIR : null;
	}

	private Cell gatheringFurniture(int x, int z) {
		return switch (shape) {
			case CIRCLE -> x == 0 && z == 0 ? Cell.CAMPFIRE
					: z == -2 && x >= -3 && x <= -2 ? Cell.BENCH_NORTH
					: z == 2 && x >= 2 && x <= 3 ? Cell.BENCH_SOUTH : null;
			case PALISADE -> x == 5 && z == -4 ? Cell.CAMPFIRE
					: x >= 4 && x <= 5 && z == -5 ? Cell.BENCH_NORTH
					: x >= 4 && x <= 5 && z == -3 ? Cell.BENCH_SOUTH : null;
			case ROAD -> x == -3 && z == 3 ? Cell.CAMPFIRE
					: z == 4 && x >= -4 && x <= -3 ? Cell.BENCH_SOUTH : null;
			case TERRACE -> null;
		};
	}

}
