package dev.aptitudes.role;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** V103: carga y ventana de la mezcla al vuelo. */
class MixRulesTest {
	@Test
	void windowIsFourSecondsPlusOnePerTideRank() {
		assertEquals(80, MixRules.windowTicks(0));
		assertEquals(140, MixRules.windowTicks(3));
		assertEquals(80, MixRules.windowTicks(-1));
	}

	@Test
	void fusesOnlyInsideTheWindowAndWithAnotherElement() {
		assertEquals(Fusion.MAGMA, MixRules.fuse("fire", 100, 100, "earth", "elemental_bolt"));
		assertNull(MixRules.fuse("fire", 100, 101, "earth", "elemental_bolt"));
		assertNull(MixRules.fuse("fire", 100, 50, "fire", "elemental_bolt"));
		assertNull(MixRules.fuse(null, 100, 50, "fire", "elemental_bolt"));
	}

	@Test
	void onlyTheFourMixingAbilitiesFuse() {
		for (String id : new String[]{"elemental_bolt", "elemental_burst", "elemental_barrage", "elementalist_n3"}) {
			assertTrue(MixRules.mixes(id));
			assertTrue(MixRules.charges(id));
		}
		assertNull(MixRules.fuse("fire", 100, 50, "earth", "elemental_aura"));
		assertTrue(MixRules.charges("elemental_aura"));
		assertFalse(MixRules.charges("elementalist_n8"));
		assertFalse(MixRules.charges("elementalist_n10"));
		assertFalse(MixRules.charges("elementalist_n11"));
	}
}
