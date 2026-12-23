package dev.aptitudes.mob;

import dev.aptitudes.event.EmberMobRules;
import dev.aptitudes.guide.BestiaryRules;
import dev.aptitudes.temple.CryptRules;
import org.junit.jupiter.api.Test;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** GEN-2: tabla única de apariciones y su escala. */
class SpawnTableRulesTest {
	/** Con la escala al 100 %, cada fuente elige exactamente lo mismo que antes de GEN-2, tirada a tirada. */
	@Test void defaultScaleKeepsEverySourceIdentical() {
		for (int roll = -5; roll < 105; roll++) {
			assertEquals(FogMobRules.choose(roll), FogMobRules.choose(roll, 100), "niebla " + roll);
			assertEquals(CryptRules.choose(roll), CryptRules.choose(roll, 100), "cripta " + roll);
			assertEquals(EmberMobRules.choose(roll), EmberMobRules.choose(roll, 100), "brasas " + roll);
		}
		assertEquals(100, EmberMobRules.total(100));
		// Las cifras de siempre, ahora en la tabla.
		assertEquals(10, OsarioRules.PERCENT);
		assertEquals(10, FogMobRules.ERRANTE_PERCENT);
		assertEquals(30, CryptRules.ERRANTE_PERCENT);
		assertEquals(25, CryptRules.OSARIO_PERCENT);
		assertEquals(10, EmberMobRules.weight(EmberMobRules.EmberMob.ESCORIFICADOR));
	}

	@Test void scaleZeroRemovesModMobsAndKeepsVanilla() {
		for (int roll = 0; roll < 100; roll++) {
			assertEquals(FogMobRules.Variant.VANILLA, FogMobRules.choose(roll, 0));
			assertEquals(CryptRules.Variant.VANILLA, CryptRules.choose(roll, 0));
		}
		assertEquals(90, EmberMobRules.total(0));
		for (int roll = 0; roll < 90; roll++) {
			assertNotEquals(EmberMobRules.EmberMob.ESCORIFICADOR, EmberMobRules.choose(roll, 0));
		}
	}

	/** FIX-03: el aviso coincide con lo que de verdad elige la Niebla; el límite (4) es el que citan los textos. */
	@Test void fogMaterialsNeedAScaleOfAtLeastFive() {
		for (int scale = 0; scale <= 200; scale++) {
			boolean osario = false, errante = false;
			for (int roll = 0; roll < 100; roll++) {
				FogMobRules.Variant v = FogMobRules.choose(roll, scale);
				osario |= v == FogMobRules.Variant.OSARIO;
				errante |= v == FogMobRules.Variant.ERRANTE;
			}
			assertEquals(osario && errante, SpawnTableRules.fogMaterialsAvailable(scale), "escala " + scale);
			assertEquals(scale >= 5, SpawnTableRules.fogMaterialsAvailable(scale), "escala " + scale);
		}
	}

	@Test void doubleScaleDoublesTheModShare() {
		int osario = 0, errante = 0;
		for (int roll = 0; roll < 100; roll++) {
			switch (FogMobRules.choose(roll, 200)) {
				case OSARIO -> osario++;
				case ERRANTE -> errante++;
				default -> { }
			}
		}
		assertEquals(20, osario);
		assertEquals(20, errante);
		assertEquals(110, EmberMobRules.total(200));
		// Cripta: 60 + 50 pasaría de 100; se reparte en proporción y el resto vanilla nunca es negativo.
		int[] p = SpawnTableRules.sharedPercents(30, 25, 200);
		assertEquals(100, p[0] + p[1]);
		assertEquals(55, p[0]);
	}

	@Test void scaleIsClampedAndRounded() {
		assertEquals(0, SpawnTableRules.clampScale(-10));
		assertEquals(200, SpawnTableRules.clampScale(999));
		assertEquals(5, SpawnTableRules.scaled(10, 50));
		assertEquals(2, SpawnTableRules.scaled(3, 50)); // 1,5 redondea a 2
		assertEquals(0, SpawnTableRules.scaled(-4, 100));
		assertEquals(20, SpawnTableRules.scaled(10, Integer.MAX_VALUE));
	}

	/** Apariciones naturales: el Escorificador de siempre y las nuevas del Osario y el Errante, todas de criaturas con carta. */
	@Test void naturalSpawnsAreWellFormed() {
		Set<String> carded = BestiaryRules.entries().stream().map(BestiaryRules.Entry::entity)
				.filter(Objects::nonNull).collect(Collectors.toSet());
		for (SpawnTableRules.Natural n : SpawnTableRules.NATURAL) {
			assertTrue(carded.contains(n.entity()), n.entity());
			for (String biome : n.biomes()) assertTrue(biome.startsWith("minecraft:"), biome);
		}
		var escorificador = SpawnTableRules.NATURAL.get(0);
		assertEquals(SpawnTableRules.ESCORIFICADOR, escorificador.entity());
		assertEquals(SpawnTableRules.Where.NETHER, escorificador.where());
		assertEquals(6, escorificador.weight());
		assertEquals(1, escorificador.min());
		assertEquals(2, escorificador.max());
		// El Custodio es guardián: nunca aparece de forma natural.
		assertTrue(SpawnTableRules.NATURAL.stream().noneMatch(n -> n.entity().equals("aptitudes:custodio_cuatro_llaves")));
		// Los nuevos son raros: menos que la bruja (5).
		for (SpawnTableRules.Natural n : SpawnTableRules.NATURAL) {
			if (n.where() == SpawnTableRules.Where.OVERWORLD) assertTrue(n.weight() < 5, n.entity());
		}
		assertThrows(IllegalArgumentException.class,
				() -> new SpawnTableRules.Natural("x", SpawnTableRules.Where.NETHER, java.util.List.of(), 0, 1, 1));
		assertThrows(IllegalArgumentException.class,
				() -> new SpawnTableRules.Natural("x", SpawnTableRules.Where.NETHER, java.util.List.of(), 1, 2, 1));
	}
}
