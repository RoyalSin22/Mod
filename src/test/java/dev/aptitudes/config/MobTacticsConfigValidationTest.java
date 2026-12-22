package dev.aptitudes.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** IA-2: la opción mobTactics viene activada y la validación respeta lo que elija el servidor. */
class MobTacticsConfigValidationTest {
	@Test void enabledByDefault() {
		assertTrue(new AptitudesConfig().mobTactics);
		assertTrue(AptitudesConfig.validated(new AptitudesConfig()).mobTactics);
	}

	@Test void validationKeepsTheServerChoice() {
		AptitudesConfig c = new AptitudesConfig();
		c.mobTactics = false;
		assertFalse(AptitudesConfig.validated(c).mobTactics);
	}
}
