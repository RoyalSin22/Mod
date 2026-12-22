package dev.aptitudes.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** EST-1: la mecánica de las posturas viene activada (decisión del autor) y se puede desactivar. */
class StanceConfigValidationTest {
	@Test void stanceMechanicsIsOnByDefault() {
		assertTrue(AptitudesConfig.validated(new AptitudesConfig()).stanceMechanics);
	}

	@Test void stanceMechanicsCanBeTurnedOff() {
		AptitudesConfig c = new AptitudesConfig();
		c.stanceMechanics = false;
		assertFalse(AptitudesConfig.validated(c).stanceMechanics);
	}
}
