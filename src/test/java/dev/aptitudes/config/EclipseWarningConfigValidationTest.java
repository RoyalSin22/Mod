package dev.aptitudes.config;

import dev.aptitudes.event.EclipseCountdownRules;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** DET-2 (F6): aviso del Eclipse convocado, 60 s por defecto (decisión del autor), 0 = al instante, como mucho 300 s. */
class EclipseWarningConfigValidationTest {
	@Test void defaultIsSixtySeconds() {
		assertEquals(60, AptitudesConfig.validated(new AptitudesConfig()).eclipseSummonWarningSeconds);
	}

	@Test void zeroIsAllowedAndTheTopIsClamped() {
		AptitudesConfig c = new AptitudesConfig();
		c.eclipseSummonWarningSeconds = 0;
		assertEquals(0, AptitudesConfig.validated(c).eclipseSummonWarningSeconds);
		c = new AptitudesConfig();
		c.eclipseSummonWarningSeconds = 10_000;
		assertEquals(EclipseCountdownRules.MAX_SECONDS, AptitudesConfig.validated(c).eclipseSummonWarningSeconds);
	}
}
