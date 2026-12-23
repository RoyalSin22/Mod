package dev.aptitudes.ability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** FIX-07: el bono Y4 sigue a la armadura puesta, sin cambiar de valor ni avisar cada segundo. */
class ArmorSynergyRulesTest {
	private static final float ACTIVE = 1.10f;
	private static final float INACTIVE = 1.0f;

	@Test
	void valueIsTheSameAsBefore() {
		assertEquals(1.10f - 1.0, ArmorSynergyRules.modifierValue(ACTIVE), 0.0);
		assertEquals(0.0, ArmorSynergyRules.modifierValue(INACTIVE), 0.0);
		assertEquals(0.0, ArmorSynergyRules.modifierValue(0.5f), 0.0);
	}

	@Test
	void followsTheArmorAndMarksOnlyOnActivation() {
		// Un segundo por posición: sin set, se pone, lo lleva, lo lleva, se lo quita, sin set, se lo vuelve a poner.
		float[] worn = {INACTIVE, ACTIVE, ACTIVE, ACTIVE, INACTIVE, INACTIVE, ACTIVE};
		double current = 0.0;
		boolean marked = false;
		int writes = 0;
		int marks = 0;
		for (float bonus : worn) {
			double wanted = ArmorSynergyRules.modifierValue(bonus);
			if (ArmorSynergyRules.shouldMark(current, wanted, marked)) {
				marked = true;
				marks++;
			}
			if (ArmorSynergyRules.needsUpdate(current, wanted)) {
				current = wanted;
				writes++;
			}
			assertEquals(wanted, current, 0.0);
		}
		assertEquals(3, writes); // poner, quitar, poner
		assertEquals(2, marks);  // cada activación, no cada segundo
	}

	@Test
	void marksAfterReconnectingWithTheModifierAlreadySaved() {
		double saved = ArmorSynergyRules.modifierValue(ACTIVE);
		assertTrue(ArmorSynergyRules.shouldMark(saved, saved, false));
		assertFalse(ArmorSynergyRules.shouldMark(saved, saved, true));
		assertFalse(ArmorSynergyRules.needsUpdate(saved, saved));
	}

	@Test
	void changingTheConfiguredValueRewritesWithoutMarking() {
		double current = ArmorSynergyRules.modifierValue(ACTIVE);
		double wanted = ArmorSynergyRules.modifierValue(1.25f);
		assertTrue(ArmorSynergyRules.needsUpdate(current, wanted));
		assertFalse(ArmorSynergyRules.shouldMark(current, wanted, true));
	}
}
