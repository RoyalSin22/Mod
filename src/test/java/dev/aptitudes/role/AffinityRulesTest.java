package dev.aptitudes.role;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AffinityRulesTest {
	@Test
	void levelsChangeExactlyAtTheThresholds() {
		assertEquals(1, AffinityRules.level(0));
		assertEquals(1, AffinityRules.level(149.5));
		assertEquals(2, AffinityRules.level(150));
		assertEquals(2, AffinityRules.level(599.9));
		assertEquals(3, AffinityRules.level(600));
	}

	@Test
	void nextThresholdFollowsTheLevel() {
		assertEquals(150, AffinityRules.nextThreshold(0));
		assertEquals(600, AffinityRules.nextThreshold(150));
		assertEquals(0, AffinityRules.nextThreshold(600));
	}

	@Test
	void pointsStayBetweenZeroAndTheCap() {
		assertEquals(0, AffinityRules.clamp(-5));
		assertEquals(0, AffinityRules.clamp(Double.NaN));
		assertEquals(600, AffinityRules.clamp(Double.POSITIVE_INFINITY));
		assertEquals(42.5, AffinityRules.clamp(42.5));
	}

	@Test
	void fusionSplitsThePointBetweenItsBases() {
		assertEquals(1.0, AffinityRules.gain(false, 1));
		assertEquals(0.5, AffinityRules.gain(true, 1));
	}

	@Test
	void repeatingTheSameTargetPaysLess() {
		assertEquals(1.0, AffinityRules.gain(false, 10));
		assertEquals(0.5, AffinityRules.gain(false, 20));
		assertEquals(0.1, AffinityRules.gain(false, 100000), 1e-9);
	}

	@Test
	void fusionUsesTheLowerLevel() {
		assertEquals(1, AffinityRules.fusionLevel(3, 1));
		assertEquals(3, AffinityRules.fusionLevel(3, 3));
	}

	@Test
	void rainOncePerDay() {
		assertTrue(AffinityRules.canCallRain(0, -1));
		assertFalse(AffinityRules.canCallRain(4, 4));
		assertTrue(AffinityRules.canCallRain(5, 4));
	}

	@Test
	void everyElementHasItsOwnColorPerLevel() {
		for (String element : new String[]{"fire", "water", "wind", "lightning", "earth", "light", "shadow"}) {
			assertEquals(7, ElementTable.color(element, 1, 7), element);
			assertNotEquals(7, ElementTable.color(element, 2, 7), element);
			assertNotEquals(ElementTable.color(element, 2, 7), ElementTable.color(element, 3, 7), element);
		}
		assertEquals(7, ElementTable.color("magma", 3, 7));
	}
}
