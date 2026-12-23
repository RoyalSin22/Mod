package dev.aptitudes.world;

import java.util.Arrays;
import java.util.Comparator;
import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.function.LongUnaryOperator;

/** GEN-1: reglas puras de {@code /aptitudes worldgen report}: recuento, separación y tiempos de colocación. */
public final class WorldgenReportRules {
	private WorldgenReportRules() {
	}

	/** Resumen de un tipo de estructura; los percentiles van en nanosegundos. */
	public record Summary(String kind, int count, OptionalDouble meanNearest, int samples, OptionalLong p50, OptionalLong p95) {
	}

	/** Resume las posiciones que caen dentro del radio; {@code nanosOf} da el tiempo de una posición (0 = sin medida). */
	public static Summary summarize(String kind, long[] positions, LongUnaryOperator nanosOf, int x, int z, int radius) {
		long[] inside = withinRadius(positions, x, z, radius);
		long[] times = Arrays.stream(inside).map(nanosOf).filter(n -> n > 0).toArray();
		return new Summary(kind, inside.length, meanNearestDistance(inside), times.length,
				percentile(times, 50), percentile(times, 95));
	}

	/** Posiciones a {@code radius} bloques o menos de {@code (x, z)} en horizontal (borde incluido). */
	public static long[] withinRadius(long[] positions, int x, int z, int radius) {
		long radiusSq = (long) radius * radius;
		return Arrays.stream(positions).filter(p -> {
			StructureLocateRules.Hit hit = decode(p);
			long dx = (long) hit.x() - x, dz = (long) hit.z() - z;
			return dx * dx + dz * dz <= radiusSq;
		}).toArray();
	}

	/**
	 * Media de la distancia horizontal de cada posición a su vecina más cercana; vacía con menos de dos. Ordena por X y barre
	 * a ambos lados hasta que la separación en X ya supera a la mejor distancia, para no comparar todos con todos.
	 */
	public static OptionalDouble meanNearestDistance(long[] positions) {
		int n = positions.length;
		if (n < 2) return OptionalDouble.empty();
		StructureLocateRules.Hit[] points = new StructureLocateRules.Hit[n];
		for (int i = 0; i < n; i++) points[i] = decode(positions[i]);
		Arrays.sort(points, Comparator.<StructureLocateRules.Hit>comparingInt(StructureLocateRules.Hit::x)
				.thenComparingInt(StructureLocateRules.Hit::z));
		double sum = 0;
		for (int i = 0; i < n; i++) {
			long best = Long.MAX_VALUE;
			for (int step = -1; step <= 1; step += 2) {
				for (int j = i + step; j >= 0 && j < n; j += step) {
					long dx = (long) points[j].x() - points[i].x();
					if (dx * dx >= best) break;
					long dz = (long) points[j].z() - points[i].z();
					best = Math.min(best, dx * dx + dz * dz);
				}
			}
			sum += Math.sqrt((double) best);
		}
		return OptionalDouble.of(sum / n);
	}

	/** Percentil por rango más próximo (nearest-rank) de las muestras mayores que 0; vacío si no hay ninguna. */
	public static OptionalLong percentile(long[] samples, int percent) {
		long[] sorted = Arrays.stream(samples).filter(s -> s > 0).sorted().toArray();
		if (sorted.length == 0) return OptionalLong.empty();
		long rank = ((long) percent * sorted.length + 99) / 100;
		return OptionalLong.of(sorted[(int) Math.max(1, Math.min(sorted.length, rank)) - 1]);
	}

	/** La disposición de {@code BlockPos.asLong()} solo se decodifica en {@link StructureLocateRules}. */
	private static StructureLocateRules.Hit decode(long pos) {
		return StructureLocateRules.nearest(new long[] {pos}, 0, 0).orElseThrow();
	}
}
