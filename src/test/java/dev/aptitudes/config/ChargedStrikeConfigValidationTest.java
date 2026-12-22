package dev.aptitudes.config;

import dev.aptitudes.logic.ChargeRules;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** INT-2 (fase B): opciones del golpe cargado con valor por defecto seguro y límites. */
class ChargedStrikeConfigValidationTest {
	@Test void defaults() {
		AptitudesConfig c = AptitudesConfig.validated(new AptitudesConfig());
		assertTrue(c.chargedStrikeEnabled);
		assertEquals(20, c.chargedStrikeTicks);
		assertEquals(0.35, c.chargedStrikeBonus, 1e-9);
	}

	@Test void upperBoundsAreClamped() {
		AptitudesConfig c = new AptitudesConfig();
		c.chargedStrikeTicks = Integer.MAX_VALUE;
		c.chargedStrikeBonus = 1e9;
		c = AptitudesConfig.validated(c);
		assertEquals(ChargeRules.MAX_CHARGE_TICKS, c.chargedStrikeTicks);
		assertEquals(ChargeRules.MAX_BONUS, c.chargedStrikeBonus, 1e-9);
	}

	@Test void tooSmallValuesAreRaisedAndNegativesGoBackToDefault() {
		AptitudesConfig c = new AptitudesConfig();
		c.chargedStrikeTicks = 1;
		c.chargedStrikeBonus = 0;
		c = AptitudesConfig.validated(c);
		assertEquals(ChargeRules.MIN_CHARGE_TICKS, c.chargedStrikeTicks);
		assertEquals(0.0, c.chargedStrikeBonus, 1e-9, "0 = sin daño extra: es válido");
		c.chargedStrikeTicks = -5;
		c.chargedStrikeBonus = -1;
		c = AptitudesConfig.validated(c);
		assertEquals(20, c.chargedStrikeTicks);
		assertEquals(0.35, c.chargedStrikeBonus, 1e-9);
	}

	@Test void combatChainsIsOnByDefault() {
		assertTrue(AptitudesConfig.validated(new AptitudesConfig()).combatChains);
	}
}
