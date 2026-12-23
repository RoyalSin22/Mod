package dev.aptitudes.role;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** V103: casillas, cambios ganados y conversión de los elementos guardados antes del rediseño. */
class ElementSlotsRulesTest {
	@ParameterizedTest
	@CsvSource({"0,0", "1,1", "9,1", "10,2", "19,2", "20,3", "50,3"})
	void baseSlotsByLevel(int level, int expected) {
		assertEquals(expected, ElementSlotsRules.slots(level));
	}

	@ParameterizedTest
	@CsvSource({"39,0", "40,1", "49,1", "50,2"})
	void advancedSlotsByLevel(int level, int expected) {
		assertEquals(expected, ElementSlotsRules.advancedSlots(level));
	}

	@Test
	void nextSlotLevel() {
		assertEquals(1, ElementSlotsRules.nextSlotLevel(0));
		assertEquals(10, ElementSlotsRules.nextSlotLevel(9));
		assertEquals(20, ElementSlotsRules.nextSlotLevel(10));
		assertEquals(40, ElementSlotsRules.nextSlotLevel(20));
		assertEquals(50, ElementSlotsRules.nextSlotLevel(40));
		assertEquals(0, ElementSlotsRules.nextSlotLevel(50));
	}

	@Test
	void lightAndShadowUseTheirOwnSlots() {
		assertEquals(0, ElementSlotsRules.slotsFor("light", 39));
		assertEquals(1, ElementSlotsRules.slotsFor("shadow", 40));
		assertEquals(2, ElementSlotsRules.slotsFor("light", 50));
		assertEquals(3, ElementSlotsRules.slotsFor("fire", 50));
	}

	@Test
	void swapsStayInsideTheSameGroup() {
		assertTrue(ElementSlotsRules.canSwap("light", "shadow"));
		assertTrue(ElementSlotsRules.canSwap("fire", "water"));
		assertFalse(ElementSlotsRules.canSwap("fire", "light"));
		assertFalse(ElementSlotsRules.canSwap("shadow", "earth"));
		assertFalse(ElementSlotsRules.canSwap("fire", "magma"));
	}

	@ParameterizedTest
	@CsvSource({"4,0,0", "5,0,1", "50,0,10", "50,3,7", "10,5,0", "0,0,0", "10,-4,2"})
	void oneSwapEveryFiveLevels(int level, int used, int left) {
		assertEquals(left, ElementSlotsRules.swapsLeft(level, used));
	}

	@ParameterizedTest
	@CsvSource({
			"fire, fire", "water, water", "wind, wind", "lightning, lightning", "earth, earth",
			"magma, fire", "ice, water", "plant, earth", "light, light", "shadow, shadow", "void, shadow", "FIRE, fire"})
	void everyOldElementWithAnHeirIsConverted(String old, String expected) {
		assertEquals(expected, ElementSlotsRules.convertKey(old));
	}

	@ParameterizedTest
	@CsvSource({"poison", "crystal", "sound", "invented", "''"})
	void elementsWithoutHeirBecomeAFreeChoice(String old) {
		assertNull(ElementSlotsRules.convertKey(old));
		assertEquals(List.of(), ElementSlotsRules.convert(List.of(old), 0, 50).elements());
	}

	@Test
	void duplicatesFreeASlotAndKeepTheActiveElement() {
		var out = ElementSlotsRules.convert(List.of("fire", "magma", "ice"), 2, 50);
		assertEquals(List.of("fire", "water"), out.elements());
		assertEquals(1, out.active()); // el hielo activo es ahora agua, en otra posición
		assertEquals(0, ElementSlotsRules.convert(List.of("fire", "magma", "ice"), 1, 50).active());
	}

	@Test
	void removedActiveElementFallsBackToTheFirst() {
		var out = ElementSlotsRules.convert(List.of("wind", "sound"), 1, 50);
		assertEquals(List.of("wind"), out.elements());
		assertEquals(0, out.active());
	}

	@Test
	void lightAndShadowNeedTheirLevel() {
		assertEquals(List.of("fire"), ElementSlotsRules.convert(List.of("light", "fire"), 0, 39).elements());
		assertEquals(List.of("light", "fire"), ElementSlotsRules.convert(List.of("light", "fire", "void"), 0, 40).elements());
		assertEquals(List.of("light", "fire", "shadow"),
				ElementSlotsRules.convert(List.of("light", "fire", "void"), 0, 50).elements());
	}

	@Test
	void slotsAreTrimmedToTheLevel() {
		assertEquals(List.of("fire"), ElementSlotsRules.convert(List.of("fire", "water", "wind"), 0, 5).elements());
	}

	@Test
	void convertingTwiceChangesNothing() {
		var once = ElementSlotsRules.convert(List.of("plant", "void", "ice"), 2, 50);
		assertEquals(once, ElementSlotsRules.convert(once.elements(), once.active(), 50));
	}

	@Test
	void emptyAndOutOfRangeAreSafe() {
		assertEquals(new ElementSlotsRules.Converted(List.of(), 0), ElementSlotsRules.convert(List.of(), 7, 50));
		assertEquals(1, ElementSlotsRules.convert(List.of("fire", "water"), -1, 50).active());
	}
}
