package dev.aptitudes.role;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** V103 (fase 4): qué suprema sustituye a la definitiva del Chamán. */
class SupremeTest {
	private static Supreme of(String active, List<String> placed, Map<String, Integer> levels) {
		return Supreme.of(active, placed, e -> levels.getOrDefault(e, 2));
	}

	@Test
	void theActiveElementDecides() {
		List<String> placed = List.of("earth", "fire", "wind", "light", "shadow");
		for (String base : List.of("earth", "fire", "wind")) assertEquals(Supreme.DISINTEGRATION, of(base, placed, Map.of()));
		for (String base : List.of("light", "shadow")) assertEquals(Supreme.DUALITY, of(base, placed, Map.of()));
		assertEquals(Supreme.CELESTIAL_FLOOD, of("wind", List.of("water", "lightning", "wind"), Map.of()));
	}

	@Test
	void everyBaseMustBePlacedAtLevelTwo() {
		assertNull(of("earth", List.of("earth", "fire", "water"), Map.of()));
		assertNull(of("earth", List.of("earth", "fire", "wind"), Map.of("wind", 1)));
		assertNull(of("light", List.of("light"), Map.of()));
		assertNull(of(null, List.of("light", "shadow"), Map.of()));
	}

	@Test
	void threeBaseSlotsNeverAllowTwoBaseSupremes() {
		Set<String> both = new HashSet<>(Supreme.DISINTEGRATION.bases());
		both.addAll(Supreme.CELESTIAL_FLOOD.bases());
		assertTrue(both.size() > ElementSlotsRules.slotsFor("fire", 50));
	}
}
