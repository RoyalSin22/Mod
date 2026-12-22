package dev.aptitudes.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** MEC-2: la opción elementAffinities viene activada (decisión del autor) y la validación respeta lo que elija el servidor. */
class ElementAffinityConfigValidationTest {
	@Test void enabledByDefault() {
		assertTrue(new AptitudesConfig().elementAffinities);
		assertTrue(AptitudesConfig.validated(new AptitudesConfig()).elementAffinities);
	}

	@Test void validationKeepsTheServerChoice() {
		AptitudesConfig c = new AptitudesConfig();
		c.elementAffinities = false;
		assertFalse(AptitudesConfig.validated(c).elementAffinities);
	}
}
