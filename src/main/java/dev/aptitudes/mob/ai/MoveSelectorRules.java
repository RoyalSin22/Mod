package dev.aptitudes.mob.ai;

import java.util.List;
import java.util.Map;

/**
 * IA-1: elección del próximo ataque avisado. Puro y determinista: la misma tirada da siempre el mismo ataque, y los
 * empates de peso se resuelven por el orden del repertorio.
 */
public final class MoveSelectorRules {
	/** Espera común tras cualquier ataque (ticks). */
	public static final int GLOBAL_COOLDOWN = 20;
	/** Multiplicador de peso del último ataque usado. */
	public static final double REPEAT_FACTOR = .35;
	/** Repeticiones seguidas a partir de las que el último ataque queda excluido. */
	public static final int MAX_REPEATS = 2;
	/** Suelo del factor de distancia. */
	public static final double MIN_DISTANCE_FACTOR = .25;

	private MoveSelectorRules() {}

	/**
	 * Situación al elegir.
	 *
	 * @param distance      distancia horizontal al objetivo dividida por la escala; NaN o negativa = sin objetivo
	 * @param angle         ángulo absoluto (grados) entre el frente del mob y el objetivo
	 * @param seen          el mob ve al objetivo
	 * @param readyAt       tick a partir del que cada ataque (por id) está listo
	 * @param globalReadyAt tick a partir del que puede empezar cualquier ataque
	 * @param last          id del último ataque completado, o null
	 * @param repeats       veces seguidas que se ha usado {@code last}
	 */
	public record Context(double distance, double angle, boolean seen, Map<String, Long> readyAt, long globalReadyAt,
			long now, String last, int repeats) {}

	/** Peso entero (×100) de un ataque en este contexto; 0 si no se puede usar. */
	public static int weight(TelegraphedMove move, Context c) {
		var r = move.reach();
		if (!(c.distance() >= 0) || !c.seen()) return 0;
		if (c.distance() < r.minRange() || c.distance() > r.maxRange() || c.angle() > r.maxAngle()) return 0;
		if (c.readyAt().getOrDefault(move.id(), Long.MIN_VALUE) > c.now()) return 0;
		boolean isLast = move.id().equals(c.last());
		if (isLast && c.repeats() >= MAX_REPEATS) return 0;
		double span = r.maxRange() - r.minRange();
		double factor = span <= 1e-9 ? 1 : Math.max(MIN_DISTANCE_FACTOR, 1 - Math.abs(c.distance() - r.preferred()) / span);
		double w = r.weight() * factor * (isLast ? REPEAT_FACTOR : 1);
		return (int) Math.max(1, Math.round(w * 100));
	}

	/** Ataque elegido o null (sin objetivo, en espera, fuera de alcance de todos). */
	public static TelegraphedMove choose(List<TelegraphedMove> moves, Context c, long sample) {
		if (moves == null || moves.isEmpty() || c.now() < c.globalReadyAt()) return null;
		int[] weights = new int[moves.size()];
		long sum = 0;
		for (int i = 0; i < moves.size(); i++) {
			weights[i] = weight(moves.get(i), c);
			sum += weights[i];
		}
		if (sum == 0) return null;
		long pick = Math.floorMod(mix(sample), sum);
		for (int i = 0; i < moves.size(); i++) {
			pick -= weights[i];
			if (pick < 0) return moves.get(i);
		}
		throw new IllegalStateException("Selección de ataque fuera de rango");
	}

	/** Mezcla de bits (la misma que usa el Osario) para repartir semillas cercanas. */
	static long mix(long sample) {
		long mixed = sample ^ (sample >>> 33);
		mixed *= 0xff51afd7ed558ccdL;
		return mixed ^ (mixed >>> 33);
	}
}
