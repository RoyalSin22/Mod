package dev.aptitudes.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** MEC-1: la opción mobPosture viene activada (decisión del autor) y la validación respeta lo que elija el servidor. */
class MobPostureConfigValidationTest {
	@Test void enabledByDefault() {
		assertTrue(new AptitudesConfig().mobPosture);
		assertTrue(AptitudesConfig.validated(new AptitudesConfig()).mobPosture);
	}

	@Test void validationKeepsTheServerChoice() {
		AptitudesConfig c = new AptitudesConfig();
		c.mobPosture = false;
		assertFalse(AptitudesConfig.validated(c).mobPosture);
	}
}
