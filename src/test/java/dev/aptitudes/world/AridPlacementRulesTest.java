package dev.aptitudes.world;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.aptitudes.world.AridPlacementRules.BiomeProbe;
import dev.aptitudes.world.AridPlacementRules.Tier;
import org.junit.jupiter.api.Test;

class AridPlacementRulesTest {
	private static final long SEED = 123456789L;
	private static final String KIND = "custodian_temple";
	private static final int SIZE = 32;

	private static final BiomeProbe ALL_ARID = (x, z) -> Tier.ARID;
	private static final BiomeProbe NONE = (x, z) -> Tier.OTHER;

	@Test
	void desertAndBadlandsAreArid() {
		for (String id : new String[] {"minecraft:desert", "minecraft:badlands", "minecraft:eroded_badlands", "minecraft:wooded_badlands", "desert"}) {
			assertEquals(Tier.ARID, AridPlacementRules.tierOf(id), id);
		}
	}

	@Test
	void everythingElseIsNotArid() {
		for (String id : new String[] {"minecraft:savanna", "minecraft:plains", "minecraft:forest", "minecraft:snowy_plains", "minecraft:ocean", "minecraft:beach", null, ""}) {
			assertEquals(Tier.OTHER, AridPlacementRules.tierOf(id), String.valueOf(id));
		}
		assertEquals(Tier.OTHER, AridPlacementRules.tierOf("othermod:desert"), "otro espacio de nombres");
		assertEquals(Tier.ARID, AridPlacementRules.tierOf("MINECRAFT:Desert"), "no distingue mayúsculas");
	}

	@Test
	void modBiomesCountThroughTags() {
		assertEquals(Tier.ARID, AridPlacementRules.tierOf("terralith:sandstone_valley", true), "etiqueta de desierto o badlands");
		assertEquals(Tier.OTHER, AridPlacementRules.tierOf("terralith:alpine_grove", false));
		assertEquals(Tier.ARID, AridPlacementRules.tierOf("minecraft:desert", false), "el id de vanilla sigue valiendo sin etiquetas");
	}

	@Test
	void candidatesAreInsideTheRegionAndDeterministic() {
		for (int rx = -3; rx <= 3; rx++) {
			for (int rz = -3; rz <= 3; rz++) {
				for (int k = 0; k < AridPlacementRules.CANDIDATES; k++) {
					int[] c = AridPlacementRules.candidate(SEED, KIND, rx, rz, SIZE, k);
					assertEquals(rx, StructureLocateRules.regionOf(c[0] - AridPlacementRules.REACH, SIZE), "el templo se sale por el oeste");
					assertEquals(rx, StructureLocateRules.regionOf(c[0] + AridPlacementRules.REACH, SIZE), "el templo se sale por el este");
					assertEquals(rz, StructureLocateRules.regionOf(c[1] - AridPlacementRules.REACH, SIZE), "el templo se sale por el norte");
					assertEquals(rz, StructureLocateRules.regionOf(c[1] + AridPlacementRules.REACH, SIZE), "el templo se sale por el sur");
					assertArrayEquals(c, AridPlacementRules.candidate(SEED, KIND, rx, rz, SIZE, k));
				}
			}
		}
	}

	@Test
	void candidatesDifferFromEachOther() {
		java.util.Set<String> seen = new java.util.HashSet<>();
		for (int k = 0; k < AridPlacementRules.CANDIDATES; k++) {
			int[] c = AridPlacementRules.candidate(SEED, KIND, 4, -2, SIZE, k);
			seen.add(c[0] + "," + c[1]);
		}
		assertTrue(seen.size() >= AridPlacementRules.CANDIDATES - 3, "los candidatos no se reparten: " + seen.size());
	}

	@Test
	void candidateZeroIsTheClassicDesignatedChunk() {
		for (int rx = -3; rx <= 3; rx++) {
			for (int rz = -3; rz <= 3; rz++) {
				assertArrayEquals(StructureLocateRules.designatedChunk(SEED, KIND, rx, rz, SIZE), AridPlacementRules.candidate(SEED, KIND, rx, rz, SIZE, 0));
			}
		}
	}

	@Test
	void fullyAridRegionPicksTheClassicChunk() {
		int[] w = AridPlacementRules.winner(SEED, KIND, 1, 1, SIZE, ALL_ARID);
		assertArrayEquals(StructureLocateRules.designatedChunk(SEED, KIND, 1, 1, SIZE), w);
	}

	@Test
	void regionWithoutAridBiomeHasNoTemple() {
		assertNull(AridPlacementRules.winner(SEED, KIND, 0, 0, SIZE, NONE));
	}

	@Test
	void onlyAridCandidatesCanWin() {
		int[] target = AridPlacementRules.candidate(SEED, KIND, 2, 3, SIZE, 5);
		BiomeProbe probe = (x, z) -> x == target[0] && z == target[1] ? Tier.ARID : Tier.OTHER;
		int[] w = AridPlacementRules.winner(SEED, KIND, 2, 3, SIZE, probe);
		assertNotNull(w);
		assertArrayEquals(target, w);
	}

	@Test
	void exactlyOneOriginPerRegionAndTheFootprintStaysInside() {
		BiomeProbe stripes = (x, z) -> ((x >> 2) & 1) == 0 ? Tier.ARID : Tier.OTHER; // bandas de desierto
		for (int rx = -2; rx <= 2; rx++) {
			for (int rz = -2; rz <= 2; rz++) {
				java.util.Set<String> origins = new java.util.HashSet<>();
				for (int x = rx * SIZE; x < (rx + 1) * SIZE; x++) {
					for (int z = rz * SIZE; z < (rz + 1) * SIZE; z++) {
						int[] o = AridPlacementRules.templeOrigin(SEED, KIND, x, z, SIZE, stripes);
						if (o != null) origins.add(o[0] + "," + o[1]);
					}
				}
				int[] w = AridPlacementRules.winner(SEED, KIND, rx, rz, SIZE, stripes);
				assertEquals(w != null ? 1 : 0, origins.size(), "región " + rx + "," + rz);
			}
		}
	}

	@Test
	void originOfAnyWinnerCoversExactlyItsFootprint() {
		int[] w = {100, 200};
		assertArrayEquals(new int[] {100 << 4, 200 << 4}, AridPlacementRules.originOf(w, 100 + AridPlacementRules.REACH, 200 - AridPlacementRules.REACH));
		assertNull(AridPlacementRules.originOf(w, 100 + AridPlacementRules.REACH + 1, 200));
		assertNull(AridPlacementRules.originOf(w, 100, 200 - AridPlacementRules.REACH - 1));
		assertNull(AridPlacementRules.originOf(null, 100, 200), "región sin ganador");
	}

	@Test
	void chunksFarFromEveryCandidateNeverConsultTheBiome() {
		BiomeProbe boom = (x, z) -> {
			throw new AssertionError("consultó el bioma lejos de los candidatos");
		};
		int checked = 0;
		for (int x = 0; x < SIZE; x++) {
			for (int z = 0; z < SIZE; z++) {
				boolean near = false;
				for (int k = 0; k < AridPlacementRules.CANDIDATES; k++) {
					int[] c = AridPlacementRules.candidate(SEED, KIND, 0, 0, SIZE, k);
					near |= Math.abs(x - c[0]) <= AridPlacementRules.REACH && Math.abs(z - c[1]) <= AridPlacementRules.REACH;
				}
				if (near) continue;
				checked++;
				assertNull(AridPlacementRules.templeOrigin(SEED, KIND, x, z, SIZE, boom));
			}
		}
		assertTrue(checked > 100, "pocos chunks comprobados: " + checked);
	}

	@Test
	void differentSeedsGiveDifferentCandidates() {
		int[] a = AridPlacementRules.candidate(1L, KIND, 0, 0, SIZE, 0);
		int[] b = AridPlacementRules.candidate(2L, KIND, 0, 0, SIZE, 0);
		int[] c = AridPlacementRules.candidate(3L, KIND, 0, 0, SIZE, 0);
		assertTrue(!java.util.Arrays.equals(a, b) || !java.util.Arrays.equals(b, c), "tres semillas con el mismo candidato");
	}
}
