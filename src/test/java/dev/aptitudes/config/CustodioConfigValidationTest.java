package dev.aptitudes.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** MOB-1: la vida extra del Custodio empieza en 0 (sin cambio de balance) y queda acotada a 0–200 %. */
class CustodioConfigValidationTest {
	@Test
	void defaultAddsNoHealth() {
		assertEquals(0, AptitudesConfig.validated(new AptitudesConfig()).custodioHealthBonus);
	}

	@Test
	void valuesAreClamped() {
		AptitudesConfig c = new AptitudesConfig();
		c.custodioHealthBonus = 150;
		assertEquals(150, AptitudesConfig.validated(c).custodioHealthBonus);
		c = new AptitudesConfig();
		c.custodioHealthBonus = Integer.MAX_VALUE;
		assertEquals(200, AptitudesConfig.validated(c).custodioHealthBonus);
		c = new AptitudesConfig();
		c.custodioHealthBonus = Integer.MIN_VALUE;
		assertEquals(0, AptitudesConfig.validated(c).custodioHealthBonus);
	}

	@Test
	void oldConfigurationGetsTheDefault() {
		AptitudesConfig c = AptitudesConfig.validated(new com.google.gson.Gson().fromJson("{\"lifeVesselMax\":3}", AptitudesConfig.class));
		assertEquals(0, c.custodioHealthBonus);
		assertEquals(3, c.lifeVesselMax);
	}
}
