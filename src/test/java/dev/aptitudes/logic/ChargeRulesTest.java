package dev.aptitudes.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChargeRulesTest {
	@Test void stillMeansBarelyMovingOrSneaking() {
		assertTrue(ChargeRules.still(0, 0, false));
		assertTrue(ChargeRules.still(0.03, 0.03, false));
		assertFalse(ChargeRules.still(0.2, 0, false), "andando");
		assertTrue(ChargeRules.still(0.2, 0, true), "agachado no descarga");
	}

	@Test void chargeGrowsWhileStillAndCapsAtTheThreshold() {
		int c = 0;
		for (int i = 0; i < 25; i++) c = ChargeRules.next(c, true, true, false, 20);
		assertEquals(20, c);
		assertTrue(ChargeRules.ready(c, 20));
		assertFalse(ChargeRules.ready(19, 20));
	}

	@Test void movingDroppingTheWeaponOrGettingHurtResetsTheCharge() {
		assertEquals(0, ChargeRules.next(15, true, false, false, 20), "se mueve");
		assertEquals(0, ChargeRules.next(15, false, true, false, 20), "sin arma");
		assertEquals(0, ChargeRules.next(15, true, true, true, 20), "recibe daño");
		assertEquals(1, ChargeRules.next(-4, true, true, false, 20), "carga negativa = 0");
	}

	@Test void justReadyFiresOnce() {
		assertTrue(ChargeRules.justReady(19, 20, 20));
		assertFalse(ChargeRules.justReady(20, 20, 20));
		assertFalse(ChargeRules.justReady(10, 11, 20));
	}

	@Test void aChargedStrikeNeedsChargeAndAFullSwing() {
		assertTrue(ChargeRules.charged(20, 20, 1f));
		assertFalse(ChargeRules.charged(20, 20, 0.5f), "ataque sin recargar");
		assertFalse(ChargeRules.charged(19, 20, 1f), "sin carga");
	}

	@Test void configIsClamped() {
		assertEquals(ChargeRules.MIN_CHARGE_TICKS, ChargeRules.chargeTicks(0));
		assertEquals(ChargeRules.MAX_CHARGE_TICKS, ChargeRules.chargeTicks(Integer.MAX_VALUE));
		assertEquals(1.35f, ChargeRules.multiplier(0.35), 1e-6);
		assertEquals(2f, ChargeRules.multiplier(9), 1e-6);
		assertEquals(1f, ChargeRules.multiplier(-1), 1e-6);
		assertEquals(1f, ChargeRules.multiplier(Double.NaN), 1e-6);
		assertEquals(ChargeRules.MAX_CHARGE_TICKS, ChargeRules.next(Integer.MAX_VALUE - 1, true, true, false, Integer.MAX_VALUE), "sin desbordar");
	}
}
