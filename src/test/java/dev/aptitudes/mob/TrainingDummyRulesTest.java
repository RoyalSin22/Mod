package dev.aptitudes.mob;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrainingDummyRulesTest {
	@Test void accumulatesHitsAndTotal() {
		var c = new TrainingDummyRules.Counter();
		c.addHit(0, 10);
		c.addHit(5, 15);
		assertEquals(25.0, c.total(), 1e-9);
		assertEquals(2, c.hits());
	}

	@Test void ignoresNonPositiveOrNonFiniteAmounts() {
		var c = new TrainingDummyRules.Counter();
		c.addHit(0, 0);
		c.addHit(0, -5);
		c.addHit(0, Double.NaN);
		c.addHit(0, Double.POSITIVE_INFINITY);
		assertEquals(0, c.total(), 1e-9);
		assertEquals(0, c.hits());
	}

	@Test void dpsOnlyCountsTheLastWindow() {
		var c = new TrainingDummyRules.Counter();
		c.addHit(0, 100); // sale de la ventana de 100 ticks al llegar a tick 150
		c.addHit(100, 20);
		assertEquals(120, c.windowDamage(100), 1e-9);
		assertEquals(20, c.windowDamage(150), 1e-9);
		assertEquals(20.0 / (TrainingDummyRules.WINDOW_TICKS / 20.0), c.dps(150), 1e-9);
	}

	@Test void idleGapStartsANewSession() {
		var c = new TrainingDummyRules.Counter();
		c.addHit(0, 50);
		c.addHit(1000, 10); // más de IDLE_TICKS después: sesión nueva
		assertEquals(10, c.total(), 1e-9);
		assertEquals(1, c.hits());
	}

	@Test void resetClearsEverything() {
		var c = new TrainingDummyRules.Counter();
		c.addHit(0, 50);
		c.reset();
		assertEquals(0, c.total(), 1e-9);
		assertEquals(0, c.hits());
		assertEquals(0, c.windowDamage(0), 1e-9);
	}
}
