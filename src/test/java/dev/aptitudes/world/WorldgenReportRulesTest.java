package dev.aptitudes.world;

import org.junit.jupiter.api.Test;

import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class WorldgenReportRulesTest {
	private static long at(int x, int z) {
		return StructureLocateRules.pack(x, 64, z);
	}

	@Test
	void radiusIncludesTheEdgeAndIsEuclidean() {
		long[] positions = {at(100, 0), at(101, 0), at(60, 80), at(71, 71), at(0, -100), at(-100, 0)};
		assertArrayEquals(new long[] {at(100, 0), at(60, 80), at(0, -100), at(-100, 0)},
				WorldgenReportRules.withinRadius(positions, 0, 0, 100));
	}

	@Test
	void radiusWorksWithNegativeAndExtremeCoordinates() {
		long[] positions = {at(-30_000_000, -30_000_000), at(30_000_000, 30_000_000), at(-29_999_990, -30_000_000)};
		assertArrayEquals(new long[] {at(-30_000_000, -30_000_000), at(-29_999_990, -30_000_000)},
				WorldgenReportRules.withinRadius(positions, -30_000_000, -30_000_000, 100_000));
		assertArrayEquals(new long[] {at(30_000_000, 30_000_000)},
				WorldgenReportRules.withinRadius(positions, 30_000_000, 30_000_000, 16));
	}

	@Test
	void meanNearestNeedsTwoPoints() {
		assertFalse(WorldgenReportRules.meanNearestDistance(new long[0]).isPresent());
		assertFalse(WorldgenReportRules.meanNearestDistance(new long[] {at(5, 5)}).isPresent());
		assertEquals(OptionalDouble.of(5.0), WorldgenReportRules.meanNearestDistance(new long[] {at(0, 0), at(-3, -4)}));
	}

	@Test
	void coincidentPointsAreAtDistanceZero() {
		long[] positions = {at(7, 7), StructureLocateRules.pack(7, -20, 7)};
		assertEquals(OptionalDouble.of(0.0), WorldgenReportRules.meanNearestDistance(positions));
	}

	@Test
	void meanNearestWithExtremeCoordinates() {
		long[] positions = {at(-30_000_000, 0), at(30_000_000, 0)};
		assertEquals(60_000_000.0, WorldgenReportRules.meanNearestDistance(positions).getAsDouble(), 1e-6);
	}

	@Test
	void meanNearestMatchesBruteForce() {
		Random random = new Random(20261223L);
		// Disperso, muy agrupado (muchos empates en X) y una sola columna.
		int[][] spreads = {{100_000, 100_000}, {8, 5000}, {1, 1000}, {20, 20}};
		for (int[] spread : spreads) {
			int n = 600;
			int[] xs = new int[n], zs = new int[n];
			long[] positions = new long[n];
			for (int i = 0; i < n; i++) {
				xs[i] = random.nextInt(spread[0]) - spread[0] / 2;
				zs[i] = random.nextInt(spread[1]) - spread[1] / 2;
				positions[i] = at(xs[i], zs[i]);
			}
			double sum = 0;
			for (int i = 0; i < n; i++) {
				double best = Double.MAX_VALUE;
				for (int j = 0; j < n; j++) {
					if (i != j) best = Math.min(best, Math.hypot(xs[i] - xs[j], zs[i] - zs[j]));
				}
				sum += best;
			}
			assertEquals(sum / n, WorldgenReportRules.meanNearestDistance(positions).getAsDouble(), 1e-6);
		}
	}

	@Test
	void percentilesUseNearestRank() {
		assertEquals(OptionalLong.of(7), WorldgenReportRules.percentile(new long[] {7}, 50));
		assertEquals(OptionalLong.of(7), WorldgenReportRules.percentile(new long[] {7}, 95));
		long[] even = {40, 10, 30, 20};
		assertEquals(OptionalLong.of(20), WorldgenReportRules.percentile(even, 50));
		assertEquals(OptionalLong.of(40), WorldgenReportRules.percentile(even, 95));
		assertArrayEquals(new long[] {40, 10, 30, 20}, even); // no ordena la entrada
		long[] odd = {50, 10, 40, 20, 30};
		assertEquals(OptionalLong.of(30), WorldgenReportRules.percentile(odd, 50));
		assertEquals(OptionalLong.of(50), WorldgenReportRules.percentile(odd, 95));
		long[] twenty = new long[20];
		for (int i = 0; i < 20; i++) twenty[i] = i + 1;
		assertEquals(OptionalLong.of(19), WorldgenReportRules.percentile(twenty, 95));
	}

	@Test
	void percentilesIgnoreMissingSamples() {
		assertFalse(WorldgenReportRules.percentile(new long[0], 50).isPresent());
		assertFalse(WorldgenReportRules.percentile(new long[] {0, 0}, 95).isPresent());
		assertEquals(OptionalLong.of(5), WorldgenReportRules.percentile(new long[] {0, 9, 0, 5}, 50));
	}

	@Test
	void summaryOnlyCountsWhatIsInsideTheRadius() {
		long[] positions = {at(0, 0), at(30, 40), at(10_000, 0), at(0, 10)};
		long[] nanos = {4_000_000L, 2_000_000L, 9_000_000L, 0L};
		WorldgenReportRules.Summary s = WorldgenReportRules.summarize("camp", positions, p -> {
			for (int i = 0; i < positions.length; i++) if (positions[i] == p) return nanos[i];
			return 0L;
		}, 0, 0, 100);
		assertEquals("camp", s.kind());
		assertEquals(3, s.count());
		assertEquals((10.0 + Math.hypot(30, 30) + 10.0) / 3, s.meanNearest().getAsDouble(), 1e-9);
		assertEquals(2, s.samples());
		assertEquals(OptionalLong.of(2_000_000L), s.p50());
		assertEquals(OptionalLong.of(4_000_000L), s.p95());
	}

	@Test
	void emptySummary() {
		WorldgenReportRules.Summary s = WorldgenReportRules.summarize("tower", new long[0], p -> 1L, 0, 0, 16);
		assertEquals(0, s.count());
		assertEquals(0, s.samples());
		assertFalse(s.meanNearest().isPresent());
		assertFalse(s.p50().isPresent());
		assertFalse(s.p95().isPresent());
	}
}
