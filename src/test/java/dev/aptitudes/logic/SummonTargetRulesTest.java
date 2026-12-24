package dev.aptitudes.logic;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SummonTargetRulesTest {
	private record Target(boolean dummy, double distance) {}

	private static Target first(Target... targets) {
		return List.of(targets).stream().min(SummonTargetRules.order(Target::dummy, Target::distance)).orElse(null);
	}

	@Test
	void realEnemyBeatsCloserDummy() {
		Target real = new Target(false, 100);
		assertEquals(real, first(new Target(true, 1), real));
	}

	@Test
	void nearestAmongRealEnemies() {
		Target near = new Target(false, 4);
		assertEquals(near, first(new Target(false, 9), near, new Target(true, 1)));
	}

	@Test
	void dummyOnlyAsLastResort() {
		Target near = new Target(true, 4);
		assertEquals(near, first(new Target(true, 9), near));
	}
}
