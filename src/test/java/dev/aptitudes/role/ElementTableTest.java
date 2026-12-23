package dev.aptitudes.role;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** V103: elementos base, ciclo de ventaja y parejas de fusión del Chamán. */
class ElementTableTest {
	@ParameterizedTest
	@CsvSource({"fire, wind", "wind, lightning", "lightning, earth", "earth, water", "water, fire"})
	void cycleGivesAdvantageOneWayAndPenaltyTheOther(String strong, String weak) {
		assertEquals(1.20, ElementTable.multiplier(strong, weak), 1e-9);
		assertEquals(0.85, ElementTable.multiplier(weak, strong), 1e-9);
	}

	@Test
	void otherMatchesAreNeutral() {
		assertEquals(1, ElementTable.multiplier("fire", "fire"), 1e-9);
		assertEquals(1, ElementTable.multiplier("fire", "lightning"), 1e-9);
		assertEquals(1, ElementTable.multiplier("light", "water"), 1e-9);
		assertEquals(1, ElementTable.multiplier("fire", null), 1e-9);
	}

	@Test
	void fusionUsesTheAverageOfItsBases() {
		// Magma contra agua: Tierra gana (1,20) y Fuego pierde (0,85).
		assertEquals(1.025, ElementTable.multiplier(Fusion.MAGMA, "water"), 1e-9);
		assertEquals(1, ElementTable.multiplier(Fusion.MAGMA, null), 1e-9);
	}

	@Test
	void everyPairOfBaseElementsHasExactlyOneFusionInAnyOrder() {
		Set<Fusion> seen = new HashSet<>();
		for (String a : ElementTable.BASES) {
			assertNull(Fusion.of(a, a));
			for (String b : ElementTable.BASES) {
				if (a.equals(b)) continue;
				assertNotNull(Fusion.of(a, b), a + "+" + b);
				assertEquals(Fusion.of(a, b), Fusion.of(b, a));
				seen.add(Fusion.of(a, b));
			}
		}
		assertEquals(10, seen.size());
		for (Fusion f : Fusion.values()) {
			boolean advanced = ElementTable.isAdvanced(f.first()) || ElementTable.isAdvanced(f.second());
			assertEquals(!advanced, seen.contains(f), f.name());
		}
	}

	@ParameterizedTest
	@CsvSource({
			"fire, earth, MAGMA", "fire, water, CALDERA", "fire, wind, WILDFIRE", "fire, lightning, PLASMA",
			"water, wind, ICE", "water, earth, WOOD", "water, lightning, DISCHARGE", "wind, earth, AVALANCHE",
			"wind, lightning, TEMPEST", "earth, lightning, MAGNET",
			"light, fire, HOLY_FLAME", "light, water, HOLY_WATER", "shadow, earth, PIT", "shadow, wind, WHISPER"})
	void pairsMatchTheDesign(String a, String b, Fusion expected) {
		assertEquals(expected, Fusion.of(a, b));
	}

	@Test
	void unknownOrUnpairedElementsDoNotFuse() {
		assertNull(Fusion.of("light", "shadow"));
		assertNull(Fusion.of("light", "earth"));
		assertNull(Fusion.of("shadow", "fire"));
		assertNull(Fusion.of(null, "fire"));
		assertNull(Fusion.of("fire", null));
	}

	@Test
	void basesLightAndShadowCanBeChosen() {
		assertTrue(ElementTable.selectable("fire"));
		assertTrue(ElementTable.selectable("light"));
		assertFalse(ElementTable.selectable("magma"));
		assertFalse(ElementTable.selectable(null));
		assertTrue(ElementTable.isAdvanced("shadow"));
		assertFalse(ElementTable.isAdvanced("fire"));
	}
}
