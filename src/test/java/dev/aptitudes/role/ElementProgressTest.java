package dev.aptitudes.role;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ElementProgressTest {
	private static ElementProgress read(String json) {
		return ElementProgress.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
	}

	@Test
	void phaseOneDataLoadsWithoutAffinity() {
		ElementProgress p = read("{\"swaps_used\":2}");
		assertEquals(2, p.swapsUsed());
		assertEquals(0, p.points("fire"));
		assertEquals(1, p.level("fire"));
		assertEquals(-1, p.lastRainDay());
	}

	@Test
	void roundTripKeepsEverything() {
		ElementProgress p = ElementProgress.EMPTY.withSwapUsed().withPoints("fire", 150.5).withRainDay(7);
		assertEquals(p, ElementProgress.CODEC.parse(JsonOps.INSTANCE,
				ElementProgress.CODEC.encodeStart(JsonOps.INSTANCE, p).getOrThrow()).getOrThrow());
	}

	@Test
	void corruptPointsAreClamped() {
		assertEquals(600, read("{\"affinity\":{\"fire\":99999}}").points("fire"));
		assertEquals(0, read("{\"affinity\":{\"fire\":-3}}").points("fire"));
	}

	@Test
	void swappingKeepsAffinity() {
		assertEquals(80, ElementProgress.EMPTY.withPoints("water", 80).withSwapUsed().points("water"));
	}
}
