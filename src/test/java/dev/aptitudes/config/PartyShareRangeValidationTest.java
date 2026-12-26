package dev.aptitudes.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PartyShareRangeValidationTest {
	@Test void defaultsTo64AndIsClamped() {
		AptitudesConfig c = new AptitudesConfig();
		assertEquals(64, AptitudesConfig.validated(c).partyShareRange);
		c.partyShareRange = 0;
		assertEquals(0, AptitudesConfig.validated(c).partyShareRange, "0 = sin límite");
		c.partyShareRange = -5;
		assertEquals(64, AptitudesConfig.validated(c).partyShareRange, "un negativo vuelve al valor por defecto");
		c.partyShareRange = 5000;
		assertEquals(1024, AptitudesConfig.validated(c).partyShareRange);
	}
}
