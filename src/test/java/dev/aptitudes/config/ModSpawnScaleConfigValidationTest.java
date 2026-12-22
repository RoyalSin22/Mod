package dev.aptitudes.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** GEN-2: modSpawnScale viene al 100 %, se acota a 200 y un negativo vuelve al valor por defecto. */
class ModSpawnScaleConfigValidationTest {
	@Test void defaultIsOneHundred() {
		assertEquals(100, AptitudesConfig.validated(new AptitudesConfig()).modSpawnScale);
	}

	@Test void outOfRangeIsClamped() {
		AptitudesConfig c = new AptitudesConfig();
		c.modSpawnScale = Integer.MAX_VALUE;
		assertEquals(200, AptitudesConfig.validated(c).modSpawnScale);
		// Como en el resto de la configuración, un número negativo vuelve al valor por defecto.
		c.modSpawnScale = Integer.MIN_VALUE;
		assertEquals(100, AptitudesConfig.validated(c).modSpawnScale);
		// El 0 sí se respeta: quita los mobs del mod de esas fuentes.
		c.modSpawnScale = 0;
		assertEquals(0, AptitudesConfig.validated(c).modSpawnScale);
		c.modSpawnScale = 150;
		assertEquals(150, AptitudesConfig.validated(c).modSpawnScale);
	}
}
