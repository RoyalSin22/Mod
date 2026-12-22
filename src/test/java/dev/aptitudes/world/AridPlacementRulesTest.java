package dev.aptitudes.world;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
	void savannaIsTheFallbackAndTheRestIsNot() {
		for (String id : new String[] {"minecraft:savanna", "minecraft:savanna_plateau", "minecraft:windswept_savanna"}) {
			assertEquals(Tier.DRY, AridPlacementRules.tierOf(id), id);
		}
		for (String id : new String[] {"minecraft:plains", "minecraft:forest", "minecraft:snowy_plains", "minecraft:ocean", "minecraft:beach", null, ""}) {
			assertEquals(Tier.OTHER, AridPlacementRules.tierOf(id), String.valueOf(id));
		}
		assertEquals(Tier.OTHER, AridPlacementRules.tierOf("othermod:desert"), "otro espacio de nombres");
		assertEquals(Tier.ARID, AridPlacementRules.tierOf("MINECRAFT:Desert"), "no distingue mayúsculas");
	}

	@Test
	void modBiomesCountThroughTags() {
		assertEquals(Tier.ARID, AridPlacementRules.tierOf("terralith:sandstone_valley", true, false), "etiqueta de desierto o badlands");
		assertEquals(Tier.DRY, AridPlacementRules.tierOf("terralith:savanna_slopes", false, true), "etiqueta de sabana");
		assertEquals(Tier.OTHER, AridPlacementRules.tierOf("terralith:alpine_grove", false, false));
		assertEquals(Tier.ARID, AridPlacementRules.tierOf("minecraft:desert", false, false), "el id de vanilla sigue valiendo sin etiquetas");
		assertEquals(Tier.ARID, AridPlacementRules.tierOf("minecraft:savanna", true, true), "el árido manda sobre el seco");
		assertEquals(Tier.DRY, AridPlacementRules.tierOf("minecraft:savanna", false, false));
	}

	@Test
	void candidatesAreInsideTheRegionAndDeterministic() {
		for (int rx = -3; rx <= 3; rx++) {
			for (int rz = -3; rz <= 3; rz++) {
				for (int k = 0; k < AridPlacementRules.CANDIDATES; k++) {
					int[] c = AridPlacementRules.candidate(SEED, KIND, rx, rz, SIZE, k);
					assertEquals(rx, StructureLocateRules.regionOf(c[0], SIZE));
					assertEquals(rz, StructureLocateRules.regionOf(c[1], SIZE));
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
	void fullyAridRegionPicksTheFirstCandidate() {
		int[] w = AridPlacementRules.winner(SEED, KIND, 1, 1, SIZE, ALL_ARID);
		assertArrayEquals(AridPlacementRules.candidate(SEED, KIND, 1, 1, SIZE, 0), w);
	}

	@Test
	void regionWithoutAridOrDryBiomeHasNoTemple() {
		assertNull(AridPlacementRules.winner(SEED, KIND, 0, 0, SIZE, NONE));
	}

	@Test
	void onlyAridCandidatesCanWin() {
		// Solo el candidato 5 es desierto: debe ganar aunque los anteriores sean sabana.
		int[] target = AridPlacementRules.candidate(SEED, KIND, 2, 3, SIZE, 5);
		BiomeProbe probe = (x, z) -> x == target[0] && z == target[1] ? Tier.ARID : Tier.DRY;
		assertArrayEquals(target, AridPlacementRules.winner(SEED, KIND, 2, 3, SIZE, probe));
	}

	@Test
	void dryFallbackOnlyWhenThereIsNoAridCandidate() {
		int[] first = AridPlacementRules.candidate(SEED, KIND, -1, 2, SIZE, 0);
		// Sin ningún árido: gana el primer candidato seco.
		BiomeProbe dryOnly = (x, z) -> Tier.DRY;
		int[] w = AridPlacementRules.winner(SEED, KIND, -1, 2, SIZE, dryOnly);
		assertNotNull(w);
		assertArrayEquals(first, w);
		// Con un candidato árido en cualquier posición, el árido gana al seco.
		int[] arid = AridPlacementRules.candidate(SEED, KIND, -1, 2, SIZE, 9);
		BiomeProbe mixed = (x, z) -> x == arid[0] && z == arid[1] ? Tier.ARID : Tier.DRY;
		assertArrayEquals(arid, AridPlacementRules.winner(SEED, KIND, -1, 2, SIZE, mixed));
	}

	@Test
	void exactlyOneWinnerPerRegionAndNeverOutsideIt() {
		BiomeProbe stripes = (x, z) -> ((x >> 2) & 1) == 0 ? Tier.ARID : Tier.OTHER; // bandas de desierto
		for (int rx = -4; rx <= 4; rx++) {
			for (int rz = -4; rz <= 4; rz++) {
				int winners = 0;
				for (int x = rx * SIZE; x < (rx + 1) * SIZE; x++) {
					for (int z = rz * SIZE; z < (rz + 1) * SIZE; z++) {
						if (AridPlacementRules.isWinner(SEED, KIND, x, z, SIZE, stripes)) winners++;
					}
				}
				assertTrue(winners <= 1, "región " + rx + "," + rz + " con " + winners + " templos");
				int[] w = AridPlacementRules.winner(SEED, KIND, rx, rz, SIZE, stripes);
				assertEquals(w != null ? 1 : 0, winners, "isWinner y winner no coinciden en " + rx + "," + rz);
			}
		}
	}

	@Test
	void nonCandidateChunksNeverConsultTheBiome() {
		int[] c0 = AridPlacementRules.candidate(SEED, KIND, 0, 0, SIZE, 0);
		int[] notCandidate = {c0[0] + 1 < SIZE ? c0[0] + 1 : c0[0] - 1, c0[1]};
		boolean isCandidate = false;
		for (int k = 0; k < AridPlacementRules.CANDIDATES; k++) {
			int[] c = AridPlacementRules.candidate(SEED, KIND, 0, 0, SIZE, k);
			isCandidate |= c[0] == notCandidate[0] && c[1] == notCandidate[1];
		}
		if (isCandidate) return; // casualidad improbable: el chunk de al lado también es candidato
		BiomeProbe boom = (x, z) -> {
			throw new AssertionError("consultó el bioma de un chunk que no es candidato");
		};
		assertFalse(AridPlacementRules.isWinner(SEED, KIND, notCandidate[0], notCandidate[1], SIZE, boom));
	}

	@Test
	void differentSeedsGiveDifferentCandidates() {
		int[] a = AridPlacementRules.candidate(1L, KIND, 0, 0, SIZE, 0);
		int[] b = AridPlacementRules.candidate(2L, KIND, 0, 0, SIZE, 0);
		int[] c = AridPlacementRules.candidate(3L, KIND, 0, 0, SIZE, 0);
		assertTrue(!java.util.Arrays.equals(a, b) || !java.util.Arrays.equals(b, c), "tres semillas con el mismo candidato");
	}
}
