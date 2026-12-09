package dev.aptitudes.mob.ai;

import dev.aptitudes.mob.ai.TelegraphedMove.Area;
import dev.aptitudes.mob.ai.TelegraphedMove.Hit;
import dev.aptitudes.mob.ai.TelegraphedMove.Reach;
import dev.aptitudes.mob.ai.TelegraphedMove.Timing;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MoveSelectorRulesTest {
	private static TelegraphedMove move(String id, double min, double max, double preferred, int weight) {
		return new TelegraphedMove(id, id, new Timing(4, 10, 11, 8, 20, 40), Area.cone(3, 45, 0, 2),
				new Reach(min, max, preferred, 45, weight, 1), new Hit(1, 0, 0));
	}

	private static final TelegraphedMove NEAR = move("near", 0, 2.5, 1.5, 1);
	private static final TelegraphedMove FAR = move("far", 3, 6, 4.5, 1);
	private static final List<TelegraphedMove> MOVES = List.of(NEAR, FAR);

	private static MoveSelectorRules.Context at(double distance) {
		return new MoveSelectorRules.Context(distance, 0, true, Map.of(), 0, 100, null, 0);
	}

	@Test
	void noTargetGivesNothing() {
		assertNull(MoveSelectorRules.choose(MOVES, at(Double.NaN), 1));
		assertNull(MoveSelectorRules.choose(MOVES, at(-1), 1));
		assertNull(MoveSelectorRules.choose(List.of(), at(1), 1));
		assertNull(MoveSelectorRules.choose(null, at(1), 1));
	}

	@Test
	void targetOutOfEveryRangeGivesNothing() {
		assertNull(MoveSelectorRules.choose(MOVES, at(2.8), 1)); // hueco entre 2,5 y 3
		assertNull(MoveSelectorRules.choose(MOVES, at(7), 1));
	}

	@Test
	void distancePicksTheMoveInRange() {
		for (long sample = 0; sample < 50; sample++) {
			assertSame(NEAR, MoveSelectorRules.choose(MOVES, at(1), sample));
			assertSame(FAR, MoveSelectorRules.choose(MOVES, at(5), sample));
		}
	}

	@Test
	void ownAndGlobalCooldownsBlock() {
		var own = new MoveSelectorRules.Context(1, 0, true, Map.of("near", 101L), 0, 100, null, 0);
		assertNull(MoveSelectorRules.choose(MOVES, own, 1));
		var ownDone = new MoveSelectorRules.Context(1, 0, true, Map.of("near", 100L), 0, 100, null, 0);
		assertSame(NEAR, MoveSelectorRules.choose(MOVES, ownDone, 1));
		var global = new MoveSelectorRules.Context(1, 0, true, Map.of(), 101, 100, null, 0);
		assertNull(MoveSelectorRules.choose(MOVES, global, 1));
	}

	@Test
	void unseenOrBehindGivesNothing() {
		assertNull(MoveSelectorRules.choose(MOVES, new MoveSelectorRules.Context(1, 0, false, Map.of(), 0, 100, null, 0), 1));
		assertNull(MoveSelectorRules.choose(MOVES, new MoveSelectorRules.Context(1, 60, true, Map.of(), 0, 100, null, 0), 1));
	}

	@Test
	void equalWeightsAreDeterministicAndBothReachable() {
		var a = move("a", 0, 3, 1.5, 2);
		var b = move("b", 0, 3, 1.5, 2);
		var moves = List.of(a, b);
		assertEquals(MoveSelectorRules.weight(a, at(1.5)), MoveSelectorRules.weight(b, at(1.5)));
		Set<String> seen = new HashSet<>();
		for (long sample = 0; sample < 200; sample++) {
			var first = MoveSelectorRules.choose(moves, at(1.5), sample);
			assertSame(first, MoveSelectorRules.choose(moves, at(1.5), sample), "misma tirada, mismo ataque");
			seen.add(first.id());
		}
		assertEquals(Set.of("a", "b"), seen);
	}

	@Test
	void repeatsArePenalisedThenExcluded() {
		var a = move("a", 0, 3, 1.5, 1);
		var b = move("b", 0, 3, 1.5, 1);
		var once = new MoveSelectorRules.Context(1.5, 0, true, Map.of(), 0, 100, "a", 1);
		assertTrue(MoveSelectorRules.weight(a, once) < MoveSelectorRules.weight(b, once));
		var twice = new MoveSelectorRules.Context(1.5, 0, true, Map.of(), 0, 100, "a", 2);
		assertEquals(0, MoveSelectorRules.weight(a, twice));
		for (long sample = 0; sample < 50; sample++) assertSame(b, MoveSelectorRules.choose(List.of(a, b), twice, sample));
		// Si el único ataque está excluido por repetición, no se ataca (espera a que cambie el contexto).
		assertNull(MoveSelectorRules.choose(List.of(a), twice, 1));
	}

	@Test
	void preferredDistanceWeighsMoreWithAFloor() {
		int ideal = MoveSelectorRules.weight(NEAR, at(1.5));
		int edge = MoveSelectorRules.weight(NEAR, at(0));
		assertTrue(ideal > edge);
		assertTrue(edge >= Math.round(MoveSelectorRules.MIN_DISTANCE_FACTOR * 100));
	}

	@Test
	void readyAtMapIsNotModified() {
		Map<String, Long> ready = new HashMap<>();
		MoveSelectorRules.choose(MOVES, new MoveSelectorRules.Context(1, 0, true, ready, 0, 100, null, 0), 3);
		assertTrue(ready.isEmpty());
	}
}
