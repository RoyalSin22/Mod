package dev.aptitudes.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** V103: sector de la rueda de elementos bajo el puntero (0 arriba, sentido horario). */
class ElementWheelRulesTest {
	@Test
	void centreSelectsNothing() {
		assertEquals(-1, ElementWheelRules.sector(3, 3, 3));
		assertEquals(-1, ElementWheelRules.sector(0, -50, 0));
	}

	@Test
	void sectorsGoClockwiseFromTheTop() {
		assertEquals(0, ElementWheelRules.sector(0, -50, 4));
		assertEquals(1, ElementWheelRules.sector(50, 0, 4));
		assertEquals(2, ElementWheelRules.sector(0, 50, 4));
		assertEquals(3, ElementWheelRules.sector(-50, 0, 4));
		assertEquals(0, ElementWheelRules.sector(-5, -50, 3));
	}

	@Test
	void everyCentreFallsInItsOwnSector() {
		for (int n = 1; n <= 7; n++) {
			for (int i = 0; i < n; i++) {
				double a = ElementWheelRules.angle(i, n);
				assertEquals(i, ElementWheelRules.sector(Math.cos(a) * 60, Math.sin(a) * 60, n));
			}
		}
	}
}
