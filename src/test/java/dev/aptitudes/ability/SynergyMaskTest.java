package dev.aptitudes.ability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SynergyMaskTest {
	@Test
	void completesOnlyWithAllRemainingSynergies() {
		int mask = 0;
		for (int index : new int[] {0, 1, 3}) mask = SynergyMask.add(mask, index);
		assertFalse(SynergyMask.complete(mask));
		assertEquals(3, SynergyMask.count(mask));
		mask = SynergyMask.add(mask, 4);
		assertTrue(SynergyMask.complete(mask));
		assertEquals(SynergyMask.COUNT, SynergyMask.count(mask));
	}

	@Test
	void retiredSlotNeverCounts() {
		assertFalse(SynergyMask.valid(SynergyMask.RETIRED));
		assertEquals(0, SynergyMask.add(0, SynergyMask.RETIRED));
		assertFalse(SynergyMask.has(1 << SynergyMask.RETIRED, SynergyMask.RETIRED));
		assertEquals(0, SynergyMask.count(1 << SynergyMask.RETIRED));
	}

	@Test
	void ignoresOutOfRangeAndRepeats() {
		assertEquals(0, SynergyMask.add(0, -1));
		assertEquals(0, SynergyMask.add(0, SynergyMask.SLOTS));
		int mask = SynergyMask.add(0, 3);
		assertEquals(mask, SynergyMask.add(mask, 3));
		assertTrue(SynergyMask.has(mask, 3));
		assertFalse(SynergyMask.has(mask, 4));
	}
}
