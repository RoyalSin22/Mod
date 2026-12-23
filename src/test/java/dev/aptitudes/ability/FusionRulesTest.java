package dev.aptitudes.ability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** V103: cifras de las fusiones del Chamán. */
class FusionRulesTest {
	@Test
	void valuesByRank() {
		assertEquals(1.5f, FusionRules.poolDamage(1), 1e-6);
		assertEquals(2.5f, FusionRules.poolDamage(3), 1e-6);
		assertEquals(2.5f, FusionRules.stormDamage(1), 1e-6);
		assertEquals(3.5f, FusionRules.stormDamage(3), 1e-6);
		assertEquals(5f, FusionRules.woodHeal(3), 1e-6);
	}

	@Test
	void plasmaFocusesOneTarget() {
		assertEquals(1.6f, FusionRules.plasma(true), 1e-6);
		assertEquals(0.75f, FusionRules.plasma(false), 1e-6);
	}

	@Test
	void holyFlameDoublesAgainstUndead() {
		assertEquals(2f, FusionRules.holyFlame(true), 1e-6);
		assertEquals(1f, FusionRules.holyFlame(false), 1e-6);
		assertEquals(5f, FusionRules.holyHeal(3), 1e-6);
	}

	@Test
	void steadyFusionCannotBePermanent() {
		assertTrue(FusionRules.STEADY_COOLDOWN_TICKS > ElementalistRules.STEADY_TICKS);
	}
}
