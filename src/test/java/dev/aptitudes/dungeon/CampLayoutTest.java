package dev.aptitudes.dungeon;

import org.junit.jupiter.api.Test;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class CampLayoutTest {
	private static String key(int x, int y, int z) { return x + "," + y + "," + z; }
	private static boolean free(CampLayout.Cell c) { return c == null || c == CampLayout.Cell.AIR || c == CampLayout.Cell.LADDER; }
	private static boolean stand(CampLayout l, int x, int y, int z) {
		return CampLayout.inside(x, z) && y > CampLayout.BOTTOM && y < CampLayout.TOP
				&& free(l.cell(x, y, z)) && free(l.cell(x, y + 1, z)) && !free(l.cell(x, y - 1, z));
	}
	private static Set<String> walk(CampLayout l) {
		Set<String> seen = new HashSet<>();
		ArrayDeque<int[]> queue = new ArrayDeque<>();
		queue.add(l.entrance());
		while (!queue.isEmpty()) {
			int[] p = queue.removeFirst();
			if (!seen.add(key(p[0], p[1], p[2]))) continue;
			for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
				int x = p[0] + d[0], z = p[2] + d[1];
				if (l.cell(x, p[1], z) == CampLayout.Cell.LADDER) queue.add(new int[] {x, p[1], z});
				for (int dy = -1; dy <= 1; dy++) {
					int y = p[1] + dy;
					if (stand(l, x, y, z) && (dy <= 0 || free(l.cell(p[0], p[1] + 2, p[2]))))
						queue.add(new int[] {x, y, z});
				}
			}
			if (l.cell(p[0], p[1], p[2]) == CampLayout.Cell.LADDER)
				for (int dy : new int[] {-1, 1})
					if (p[1] + dy > CampLayout.BOTTOM && p[1] + dy < CampLayout.TOP)
						queue.add(new int[] {p[0], p[1] + dy, p[2]});
		}
		return seen;
	}

	private static boolean canStandBeside(Set<String> reached, int x, int y, int z) {
		return reached.contains(key(x - 1, y, z)) || reached.contains(key(x + 1, y, z))
				|| reached.contains(key(x, y, z - 1)) || reached.contains(key(x, y, z + 1));
	}

	@Test void allTwentyEightCombinationsHaveReachableCaptainAndLoot() {
		for (var shape : CampLayout.Shape.values()) for (var kind : CampLayout.Kind.values()) {
			var l = new CampLayout(shape, kind, 75);
			var reach = walk(l);
			int[] boss = l.captain(), chest = l.visibleChest(), hidden = l.hiddenChest();
			assertTrue(reach.contains(key(boss[0], boss[1], boss[2])), shape + " " + kind + " captain");
			assertEquals(CampLayout.Cell.CHEST, l.cell(chest[0], chest[1], chest[2]));
			assertTrue(canStandBeside(reach, chest[0], chest[1], chest[2]), shape + " " + kind + " cofre visible");
			assertTrue(free(l.cell(chest[0], chest[1] + 1, chest[2])), shape + " " + kind + " tapa del cofre visible");
			assertEquals(CampLayout.Cell.HIDDEN_CHEST, l.cell(hidden[0], hidden[1], hidden[2]));
			assertEquals(CampLayout.Cell.STASH_COVER, l.cell(hidden[0], hidden[1] + 1, hidden[2]));
			assertTrue(canStandBeside(reach, hidden[0], hidden[1] + 1, hidden[2]), shape + " " + kind + " baldosa oculta");
			assertTrue(free(l.cell(hidden[0], hidden[1] + 2, hidden[2])), shape + " " + kind + " espacio para retirar la baldosa");
			assertNull(l.cell(15, 0, 0));
			assertNull(l.cell(0, 10, 0));
			if (shape == CampLayout.Shape.PALISADE)
				assertTrue(reach.contains(key(11, 7, -11)), kind + " vigía");
		}
	}

	@Test void themedStashHasOneCoverAndCanBeApproachedInEveryVariant() {
		for (long seed : new long[] {0, 75, 293}) for (var shape : CampLayout.Shape.values()) {
			for (var kind : CampLayout.Kind.values()) {
				var layout = new CampLayout(shape, kind, seed);
				int[] hidden = layout.hiddenChest();
				String variant = shape + " " + kind + " semilla " + seed;
				assertTrue(hidden[0] >= layout.sceneX() && hidden[0] < layout.sceneX() + CampLayout.SCENE_WIDTH
						&& hidden[2] >= layout.sceneZ() && hidden[2] < layout.sceneZ() + CampLayout.SCENE_DEPTH, variant);
				assertEquals(CampLayout.Cell.HIDDEN_CHEST, layout.cell(hidden[0], -1, hidden[2]), variant);
				assertEquals(CampLayout.Cell.STASH_COVER, layout.cell(hidden[0], 0, hidden[2]), variant);
				assertTrue(free(layout.cell(hidden[0], 1, hidden[2])), variant + " cubierta retirable");
				assertTrue(canStandBeside(walk(layout), hidden[0], 0, hidden[2]), variant + " acceso a pie");
				int covers = 0, stashes = 0;
				for (int x = -CampLayout.R; x <= CampLayout.R; x++) for (int z = -CampLayout.R; z <= CampLayout.R; z++) {
					if (layout.cell(x, 0, z) == CampLayout.Cell.STASH_COVER) covers++;
					if (layout.cell(x, -1, z) == CampLayout.Cell.HIDDEN_CHEST) stashes++;
				}
				assertEquals(1, covers, variant);
				assertEquals(1, stashes, variant);
			}
		}
	}
	@Test void sameSeedMakesSamePlan() {
		for (var shape : CampLayout.Shape.values()) for (var kind : CampLayout.Kind.values()) {
			var a = new CampLayout(shape, kind, 82);
			var b = new CampLayout(shape, kind, 82);
			for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++)
				for (int y = -2; y <= 9; y++) assertEquals(a.cell(x, y, z), b.cell(x, y, z));
		}
	}
	@Test void everyThemeHasAnAccessibleSceneWithItsLandmark() {
		for (var shape : CampLayout.Shape.values()) for (var kind : CampLayout.Kind.values()) {
			var layout = new CampLayout(shape, kind, 75);
			int x = layout.sceneX(), z = layout.sceneZ();
			var reach = walk(layout);
			assertTrue(reach.contains(key(x + 2, 0, z + 4)), shape + " " + kind + " acceso a la escena");

			switch (kind) {
				case HUNTER -> {
					assertEquals(CampLayout.Cell.DRYING_HIDE, layout.cell(x + 1, 1, z));
					assertEquals(CampLayout.Cell.BEAM_X, layout.cell(x + 1, 2, z));
					assertEquals(CampLayout.Cell.TARGET, layout.cell(x + 5, 1, z + 1));
					assertEquals(CampLayout.Cell.WORKBENCH, layout.cell(x, 0, z + 2));
					assertEquals(CampLayout.Cell.BEAM_X, layout.cell(x, 0, z + 3));
					assertTrue(canStandBeside(reach, x, 0, z + 2), shape + " mesa del ahumadero");
				}
				case WARLOCK -> {
					assertEquals(CampLayout.Cell.CAULDRON, layout.cell(x + 4, 0, z + 2));
					assertEquals(CampLayout.Cell.BREWING, layout.cell(x + 2, 1, z));
					assertEquals(CampLayout.Cell.INGREDIENT_SHELF, layout.cell(x + 3, 0, z));
					assertEquals(CampLayout.Cell.CARGO, layout.cell(x + 4, 0, z + 1));
					assertEquals(CampLayout.Cell.POTTED_MUSHROOM, layout.cell(x + 4, 1, z + 1));
					assertTrue(reach.contains(key(x + 2, 0, z + 1)), shape + " taller de pociones");
				}
				case BANDIT -> {
					assertTrue(layout.cageAt(x, 0, z + 2));
					assertTrue(layout.cageAt(x + 2, 0, z + 2));
					assertEquals(CampLayout.Cell.WORKBENCH, layout.cell(x + 3, 0, z));
					assertEquals(CampLayout.Cell.SUPPLY_TRAY, layout.cell(x + 3, 0, z + 1));
					assertTrue(canStandBeside(reach, x + 3, 0, z + 1), shape + " mesa de reparto");
					assertTrue(reach.contains(key(x + 1, 0, z + 1)), shape + " puerta de la jaula");
				}
				case RAIDED_MERCHANT -> {
					assertEquals(CampLayout.Cell.CARGO, layout.cell(x + 2, 0, z));
					assertEquals(CampLayout.Cell.TENT, layout.cell(x + 2, 2, z + 1));
					assertEquals(CampLayout.Cell.COLD_CAMPFIRE, layout.cell(x + 1, 0, z + 2));
					assertEquals(CampLayout.Cell.PATH_GRAVEL, layout.cell(x + 2, -1, z + 4));
					assertEquals(CampLayout.Cell.AIR, layout.cell(x + 3, 2, z + 1), shape + " lona rota");
				}
				case DESERTER -> {
					assertEquals(CampLayout.Cell.BLAST_FURNACE, layout.cell(x + 1, 0, z));
					assertEquals(CampLayout.Cell.FLUE, layout.cell(x + 1, 1, z));
					assertEquals(CampLayout.Cell.CARTOGRAPHY, layout.cell(x + 5, 0, z + 2));
					assertEquals(CampLayout.Cell.CARGO, layout.cell(x + 3, 0, z + 4));
					assertTrue(canStandBeside(reach, x + 3, 0, z + 4), shape + " petates");
					assertEquals(CampLayout.Cell.AIR, layout.cell(x + 4, -1, z), shape + " zanja");
				}
				case VEIL_CULTIST -> {
					assertEquals(CampLayout.Cell.ALTAR, layout.cell(x + 2, 0, z + 1));
					assertEquals(CampLayout.Cell.CANDLE, layout.cell(x + 1, 0, z + 3));
					assertEquals(CampLayout.Cell.SOUL_LANTERN, layout.cell(x, 1, z + 1));
					for (int side : new int[] {0, 4}) {
						assertEquals(CampLayout.Cell.RITUAL_TILE, layout.cell(x + side, -1, z + 3));
						assertEquals(CampLayout.Cell.OFFERING_POT, layout.cell(x + side, 0, z + 3));
					}
				}
				case RELIC_SEEKER -> {
					assertEquals(CampLayout.Cell.EXPOSED_BONE, layout.cell(x + 1, -2, z + 1));
					assertTrue(reach.contains(key(x + 2, -1, z + 2)), shape + " fondo de la cata");
					assertEquals(CampLayout.Cell.CARTOGRAPHY, layout.cell(x + 5, 0, z));
					assertEquals(CampLayout.Cell.STONEWORK, layout.cell(x + 4, 0, z + 2));
					assertEquals(CampLayout.Cell.EXPOSED_BONE, layout.cell(x + 4, 1, z + 2));
					assertTrue(canStandBeside(reach, x + 4, 0, z + 2), shape + " mesa de clasificacion");
				}
			}
		}
	}
	@Test void openPerimetersInEveryVariant() {
		for (var shape : CampLayout.Shape.values()) for (var kind : CampLayout.Kind.values()) {
			var l = new CampLayout(shape, kind, 75);
			var reach = walk(l);
			for (int[] exit : new int[][] {{0, 14}, {-14, 0}, {14, 0}}) {
				assertEquals(CampLayout.Cell.PATH, l.cell(exit[0], -1, exit[1]),
						shape + " " + kind + " ruta visible " + exit[0] + "," + exit[1]);
				assertTrue(stand(l, exit[0], 0, exit[1]), shape + " " + kind + " salida libre");
				assertTrue(reach.contains(key(exit[0], 0, exit[1])),
						shape + " " + kind + " salida alcanzable " + exit[0] + "," + exit[1]);
			}
			for (int x : new int[] {-2, 2}) {
				assertEquals(CampLayout.Cell.POST, l.cell(x, 0, 13), shape + " " + kind + " jamba sur");
				assertEquals(CampLayout.Cell.POST, l.cell(x < 0 ? -13 : 13, 0, -2),
						shape + " " + kind + " jamba lateral");
			}
			assertEquals(CampLayout.Cell.AIR, l.cell(0, 0, 13), shape + " " + kind + " entrada");
		}
	}

	@Test void routeLightsMarkAllAccessesAndSceneLightsHaveSupports() {
		for (var shape : CampLayout.Shape.values()) for (var kind : CampLayout.Kind.values()) {
			var l = new CampLayout(shape, kind, 75);
			String variant = shape + " " + kind;
			for (int[] access : new int[][] {{-2, 13}, {-13, 2}, {13, 2}}) {
				assertEquals(CampLayout.Cell.LANTERN, l.cell(access[0], 2, access[1]), variant + " acceso");
			}
			boolean litScene = false;
			for (int x = -CampLayout.R; x <= CampLayout.R; x++) for (int z = -CampLayout.R; z <= CampLayout.R; z++) {
				for (int y = 0; y <= CampLayout.TOP; y++) {
					var cell = l.cell(x, y, z);
					if (cell == CampLayout.Cell.LANTERN) {
						var support = l.cell(x, y - 1, z);
						assertTrue(support == CampLayout.Cell.POST || support == CampLayout.Cell.CARGO,
								variant + " farol de pie en " + key(x, y, z));
					} else if (cell == CampLayout.Cell.HANGING_LANTERN) {
						var support = l.cell(x, y + 1, z);
						assertTrue(support == CampLayout.Cell.TENT || support == CampLayout.Cell.BEAM_X,
								variant + " farol colgante en " + key(x, y, z));
					} else if (cell == CampLayout.Cell.SOUL_LANTERN) {
						assertEquals(CampLayout.Cell.STONEWORK, l.cell(x, y - 1, z), variant + " pedestal");
					} else {
						continue;
					}
					if (x >= l.sceneX() && x < l.sceneX() + CampLayout.SCENE_WIDTH
							&& z >= l.sceneZ() && z < l.sceneZ() + CampLayout.SCENE_DEPTH) litScene = true;
				}
			}
			assertTrue(litScene, variant + " iluminación del puesto");
		}
	}

	@Test void playersCanReachTheLandmarksOfEveryShape() {
		for (var kind : CampLayout.Kind.values()) {
			var circle = new CampLayout(CampLayout.Shape.CIRCLE, kind, 75);
			var circleReach = walk(circle);
			for (int[] tent : new int[][] {{-8, -5}, {8, -5}, {0, -11}, {0, 8}}) {
				assertTrue(circleReach.contains(key(tent[0], 0, tent[1])), kind + " tienda radial");
			}

			var road = new CampLayout(CampLayout.Shape.ROAD, kind, 75);
			var roadReach = walk(road);
			for (int x = -CampLayout.R; x <= CampLayout.R; x++) {
				assertTrue(roadReach.contains(key(x, 0, 0)), kind + " camino principal");
			}
			assertTrue(roadReach.contains(key(-7, 0, 4)), kind + " acceso al carro sur");
			assertTrue(roadReach.contains(key(7, 0, -3)), kind + " acceso al carro norte");

			var terrace = new CampLayout(CampLayout.Shape.TERRACE, kind, 75);
			var terraceReach = walk(terrace);
			assertTrue(terraceReach.contains(key(-7, 1, 1)), kind + " acceso al patio");
			assertTrue(terraceReach.contains(key(-5, 1, -7)), kind + " descanso oeste");
			assertTrue(terraceReach.contains(key(-3, 3, -7)), kind + " subida oeste");
			assertTrue(terraceReach.contains(key(11, 1, -8)), kind + " descanso este");
			assertTrue(terraceReach.contains(key(9, 3, -8)), kind + " subida este");
			assertTrue(terraceReach.contains(key(3, 3, -9)), kind + " mirador de la terraza");
		}
	}

	@Test void wornRoadVariesItsSurfaceWithoutLeavingHoles() {
		for (long seed : new long[] {0, 75, 293}) {
			var road = new CampLayout(CampLayout.Shape.ROAD, CampLayout.Kind.HUNTER, seed);
			Set<CampLayout.Cell> surfaces = new HashSet<>();
			for (int x = -CampLayout.R; x <= CampLayout.R; x++) {
				assertTrue(stand(road, x, 0, 0), "centro del camino " + x);
				surfaces.add(road.cell(x, -1, 0));
				surfaces.add(road.cell(x, -1, 2));
			}
			assertTrue(surfaces.containsAll(Set.of(CampLayout.Cell.PATH, CampLayout.Cell.PATH_GRAVEL,
					CampLayout.Cell.PATH_STONE, CampLayout.Cell.PATH_EDGE)), surfaces.toString());
		}
	}

	@Test void terraceHasSideStairsAndAnOpenLitLookout() {
		var terrace = new CampLayout(CampLayout.Shape.TERRACE, CampLayout.Kind.VEIL_CULTIST, 75);
		assertEquals(CampLayout.Cell.STAIR_EAST, terrace.cell(-3, 2, -7));
		assertEquals(CampLayout.Cell.STAIR_WEST, terrace.cell(9, 2, -8));
		assertEquals(CampLayout.Cell.STONEWORK, terrace.cell(-7, 0, 0));
		for (int x : new int[] {1, 5}) {
			assertEquals(CampLayout.Cell.HANGING_LANTERN, terrace.cell(x, 5, -7));
			assertEquals(CampLayout.Cell.BEAM_X, terrace.cell(x, 6, -7));
		}
		for (int x = 1; x <= 5; x++) assertTrue(stand(terrace, x, 3, -7), "frente del mirador " + x);
	}

	@Test void tallRoadTentHasAUsableEntranceAndGroundedPosts() {
		var road = new CampLayout(CampLayout.Shape.ROAD, CampLayout.Kind.HUNTER, 75);
		assertEquals(CampLayout.Cell.TENT_FOOTING, road.cell(-9, -1, -7));
		assertEquals(CampLayout.Cell.POST, road.cell(-9, 0, -7));
		assertEquals(CampLayout.Cell.POST, road.cell(-9, 1, -7));
		assertEquals(CampLayout.Cell.TENT_SILL, road.cell(-7, -1, -2));
		assertTrue(walk(road).contains(key(-7, 0, -5)), "interior de la tienda de camino");
	}

	@Test void encountersReserveSpaceEvenForGiantSpidersAndWitherSkeletons() {
		for (var shape : CampLayout.Shape.values()) for (var kind : CampLayout.Kind.values()) {
			var l = new CampLayout(shape, kind, 75);
			for (int i = -1; i < 8; i++) {
				int[] p = i < 0 ? l.captain() : l.encounter(i);
				int mobIndex = Math.max(0, i);
				boolean spider = kind == CampLayout.Kind.RELIC_SEEKER && mobIndex % 3 == 0;
				boolean witherSkeleton = kind == CampLayout.Kind.VEIL_CULTIST && mobIndex % 2 == 0;
				int width = spider ? 1 : 0;
				int height = spider ? 2 : witherSkeleton ? 4 : 3;
				String label = shape + " " + kind + " encuentro " + i;
				for (int dx = -width; dx <= width; dx++) for (int dz = -width; dz <= width; dz++) {
					for (int dy = 0; dy < height; dy++) {
						var cell = l.cell(p[0] + dx, p[1] + dy, p[2] + dz);
						assertTrue(free(cell), label + " invade " + key(dx, dy, dz) + " con " + cell);
					}
				}
				assertFalse(free(l.cell(p[0], p[1] - 1, p[2])), label + " sin suelo");
			}
		}
	}

	@Test void treesStayOffTheRouteAndTheEncounterSpaces() {
		for (var shape : CampLayout.Shape.values()) for (var kind : CampLayout.Kind.values()) {
			var plan = new CampLayout(shape, kind, 75);
			assertFalse(plan.canKeepTree(0, 13));
			assertFalse(plan.canKeepTree(-13, 0));
			assertFalse(plan.canKeepTree(13, 0));
			for (int i = 0; i < 8; i++) {
				int[] p = plan.encounter(i);
				for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++)
					assertFalse(plan.canKeepTree(p[0] + dx, p[2] + dz));
			}
		}
		assertTrue(new CampLayout(CampLayout.Shape.CIRCLE, CampLayout.Kind.WARLOCK, 75).canKeepTree(-5, -11));
	}

	@Test void entranceSentryHasAnOpenSightlineToTheSouthGate() {
		for (var shape : CampLayout.Shape.values()) for (var kind : CampLayout.Kind.values()) {
			var l = new CampLayout(shape, kind, 75);
			int[] guard = l.encounter(0);
			int[] entrance = l.entrance();
			assertEquals(entrance[0], guard[0]);
			for (int z = guard[2]; z <= entrance[2]; z++) {
				assertTrue(free(l.cell(guard[0], 1, z)), shape + " " + kind + " visión sur en z=" + z);
			}
		}
	}
}
