package dev.aptitudes.event;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** GEN-2: el alba disuelve a los Errantes naturales bajo el cielo abierto. */
class ErranteDawnRulesTest {
	@Test void onlyNaturalErrantesUnderTheOpenSkyAtDay() {
		// Natural, de día y a cielo abierto: se disuelve.
		assertTrue(FogErranteRules.dissolvesAtDawn(false, false, false, true, true));
		// De noche, bajo los árboles o en una cueva: sigue.
		assertFalse(FogErranteRules.dissolvesAtDawn(false, false, false, false, true));
		assertFalse(FogErranteRules.dissolvesAtDawn(false, false, false, true, false));
		// Los de la Niebla tienen su retirada; los del Gran Osario los retira su jefe.
		assertFalse(FogErranteRules.dissolvesAtDawn(true, false, false, true, true));
		assertFalse(FogErranteRules.dissolvesAtDawn(false, true, false, true, true));
		// Uno que ya se está retirando no vuelve a empezar.
		assertFalse(FogErranteRules.dissolvesAtDawn(false, false, true, true, true));
	}

	@Test void onlyNaturalOnesRetireThemselves() {
		assertTrue(FogErranteRules.selfRetires(false));
		assertFalse(FogErranteRules.selfRetires(true));
	}

	@Test void removalIsStaggeredWithinTheWindow() {
		long now = 1000;
		long min = Long.MAX_VALUE, max = Long.MIN_VALUE;
		var seen = new java.util.HashSet<Long>();
		for (int i = 0; i < 400; i++) {
			UUID id = new UUID(i * 7919L, i * 104729L);
			long at = FogErranteRules.dawnRemovalAt(id, now);
			assertEquals(at, FogErranteRules.dawnRemovalAt(id, now), "determinista");
			min = Math.min(min, at);
			max = Math.max(max, at);
			seen.add(at);
		}
		assertTrue(min >= now + FogErranteRules.DAWN_MIN_DELAY);
		assertTrue(max <= now + FogErranteRules.MAX_DELAY);
		assertTrue(seen.size() > 10, "no se van todos a la vez");
	}
}
