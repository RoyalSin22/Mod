package dev.aptitudes.logic;

import static dev.aptitudes.logic.HudResourceRules.Resource.counter;
import static dev.aptitudes.logic.HudResourceRules.Resource.ready;
import static dev.aptitudes.logic.HudResourceRules.Resource.save;
import static dev.aptitudes.logic.HudResourceRules.Resource.timer;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class HudResourceRulesTest {
	@Test
	void secondsRoundUpAndNeverShowExpired() {
		assertEquals(0, HudResourceRules.seconds(100, 100));
		assertEquals(0, HudResourceRules.seconds(100, 0));
		assertEquals(1, HudResourceRules.seconds(100, 101));
		assertEquals(1, HudResourceRules.seconds(100, 120));
		assertEquals(2, HudResourceRules.seconds(100, 121));
	}

	@Test
	void topOrdersByKindAndCutsAtThree() {
		var out = HudResourceRules.top(List.of(save("s", true), timer("t", 5), counter("c", 2, 5), ready("r")));
		assertEquals(List.of("r", "c", "t"), out.stream().map(HudResourceRules.Resource::node).toList());
	}

	@Test
	void topKeepsInputOrderOnTies() {
		var out = HudResourceRules.top(List.of(timer("b", 1), timer("a", 9)));
		assertEquals(List.of("b", "a"), out.stream().map(HudResourceRules.Resource::node).toList());
	}

	@Test
	void topDropsEmptyCountersAndTimersButKeepsSpentSaves() {
		var out = HudResourceRules.top(List.of(counter("c", 0, 5), timer("t", 0), save("s", false)));
		assertEquals(List.of("s"), out.stream().map(HudResourceRules.Resource::node).toList());
		assertEquals(0, out.get(0).value());
		assertEquals(1, out.get(0).max());
	}

	@Test
	void rowsWrapWhenTheNextEntryDoesNotFit() {
		assertArrayEquals(new int[] {0, 0}, HudResourceRules.rows(new int[] {82, 82}, 6, 170));
		assertArrayEquals(new int[] {0, 1}, HudResourceRules.rows(new int[] {82, 83}, 6, 170));
		assertArrayEquals(new int[] {0, 1, 2}, HudResourceRules.rows(new int[] {30, 200, 30}, 6, 170));
		assertArrayEquals(new int[] {0, 1}, HudResourceRules.rows(new int[] {200, 30}, 6, 170));
		assertArrayEquals(new int[0], HudResourceRules.rows(new int[0], 6, 170));
	}
}
