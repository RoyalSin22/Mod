package dev.aptitudes.dungeon;

import dev.aptitudes.dungeon.CampLayout.Cell;

/** Dos bancales bajos y un mirador abierto en el lado norte del campamento. */
final class CampTerrace {
	private CampTerrace() {}

	static int elevation(int x, int z) {
		// Huella achaflanada del mirador, con la esquina norte fuera del eje del patio.
		if (z >= -11 && z <= -6 && x >= -2 && x <= 8
				|| z == -12 && x >= 0 && x <= 6
				|| z == -5 && x >= -1 && x <= 7
				|| z == -4 && x >= 2 && x <= 5) return 3;
		if (westUpper(x, z)) return x + 5;
		if (eastUpper(x, z)) return 11 - x;
		if (z >= -7 && z <= -1 && x >= -9 && x <= 5
				|| z == -8 && x >= -8 && x <= -3
				|| z == 0 && x >= -8 && x <= -3
				|| z >= -10 && z <= -4 && x >= 9 && x <= 11) return 1;
		return 0;
	}

	static Cell stair(int x, int z) {
		if (westUpper(x, z)) return Cell.STAIR_EAST;
		if (eastUpper(x, z)) return Cell.STAIR_WEST;
		if (z == 1 && x >= -8 && x <= -6 || z == -3 && x >= 10 && x <= 11) return Cell.STAIR;
		return null;
	}

	private static boolean westUpper(int x, int z) { return x >= -4 && x <= -3 && z >= -8 && z <= -6; }
	private static boolean eastUpper(int x, int z) { return x >= 9 && x <= 10 && z >= -10 && z <= -8; }

	static boolean trail(int x, int z) {
		return Math.abs(z) <= 1 || Math.abs(x) <= 1 && z >= 0
				|| x >= -8 && x <= -6 && z >= -5 && z <= 2
				|| x >= -7 && x <= -3 && z >= -8 && z <= -6
				|| x >= 10 && x <= 11 && z >= -9 && z <= 0;
	}

	static Cell floor(int x, int z, int elevation) {
		if (elevation == 3 && x >= 0 && x <= 6 && z >= -11 && z <= -7) {
			return post(x, z) ? Cell.STONEWORK : Cell.TENT_FLOOR;
		}
		if (elevation == 3 || elevation == 1 && (elevation(x - 1, z) < elevation
				|| elevation(x + 1, z) < elevation || elevation(x, z + 1) < elevation)) return Cell.STONEWORK;
		return null;
	}

	private static boolean post(int x, int z) {
		return (x == 0 || x == 6) && (z == -11 || z == -7);
	}

	static Cell detail(int x, int y, int z, int elevation) {
		if (elevation == 3 && x >= 0 && x <= 6 && z >= -11 && z <= -7) {
			int distance = Math.abs(x - 3);
			if (y >= 3 && y <= 5 && post(x, z)) return Cell.POST;
			if (y == 5 && z == -7 && (x == 1 || x == 5)) return Cell.HANGING_LANTERN;
			if (y == 6 && (z == -11 || z == -7)) return Cell.BEAM_X;
			if (y == 6 && distance >= 2 || y == 7 && distance <= 1) {
				if (x == 3 || z == -7) return Cell.TENT;
				return z == -9 ? Cell.TENT_PATCH : Cell.TENT_CANVAS;
			}
			if (y == 3 && z == -11 && (x == 1 || x == 5)) return Cell.CARGO;
		}
		if (y == 3 && z == -5 && x >= 2 && x <= 4) return Cell.BENCH_NORTH;
		if (y != 1 || elevation != 1) return null;
		if (x == -6 && z == -4) return Cell.CAMPFIRE;
		if (x >= -7 && x <= -6 && z == -2) return Cell.BENCH_SOUTH;
		if (x >= -7 && x <= -6 && z == -6) return Cell.BENCH_NORTH;
		if (x == -8 && z == -5) return Cell.CARGO;
		return null;
	}
}
