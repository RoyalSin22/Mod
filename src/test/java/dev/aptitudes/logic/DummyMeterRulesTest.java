package dev.aptitudes.logic;

import dev.aptitudes.logic.DummyMeterRules.Meter;
import dev.aptitudes.logic.DummyMeterRules.Reading;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Lectura de daño del muñeco de entrenamiento. */
class DummyMeterRulesTest {
	@Test
	void sustainedHitsGiveStableDps() {
		Meter m = new Meter();
		assertEquals(10.0, m.hit(0, 10f).dps(), 1e-6);
		assertEquals(10.0, m.hit(20, 10f).dps(), 1e-6);
		Reading r = m.hit(30, 5f);
		assertEquals(5f, r.last());
		assertEquals(25f, r.total());
		assertEquals(10.0, r.dps(), 1e-6);
	}

	@Test
	void armorCyclesThroughPresets() {
		assertEquals(10, DummyMeterRules.nextArmor(0));
		assertEquals(20, DummyMeterRules.nextArmor(10));
		assertEquals(0, DummyMeterRules.nextArmor(20));
		// Un valor puesto por comando vuelve al ciclo.
		assertEquals(0, DummyMeterRules.nextArmor(7));
	}

	@Test
	void idleWindowResets() {
		Meter m = new Meter();
		m.hit(0, 10f);
		assertEquals(14f, m.hit(99, 4f).total());
		assertEquals(4f, m.hit(199, 4f).total());
	}
}
