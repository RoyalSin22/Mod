package dev.aptitudes.mob;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * ENT-1: lectura de daño del muñeco de entrenamiento. Puro (sin Minecraft): acumula los golpes de un jugador y calcula
 * el daño por segundo (DPS) de los últimos {@link #WINDOW_TICKS}. Un hueco sin golpear más de {@link #IDLE_TICKS}
 * empieza una sesión nueva (misma idea que el descanso de la telemetría de combate, V94,
 * {@code CombatTelemetryRules.IDLE_TICKS}). No mide nada por sí sola: la entidad llama a {@link Counter#addHit} con cada
 * golpe de verdad (V94 ya cuenta ese mismo golpe en {@code CombatTelemetry}, así que esto es solo la lectura visible).
 */
public final class TrainingDummyRules {
	/** Ventana del DPS mostrado (5 s). */
	public static final int WINDOW_TICKS = 100;
	/** Sin golpear más de esto, la sesión se da por terminada y el contador se reinicia solo. */
	public static final int IDLE_TICKS = 100;

	private TrainingDummyRules() {
	}

	/** Contador de una sesión de golpes de un jugador contra un muñeco. Mutable: vive en memoria, por entidad. */
	public static final class Counter {
		private final Deque<long[]> hits = new ArrayDeque<>(); // [tick, bits del daño]
		private double total;
		private int count;
		private long lastHitTick = Long.MIN_VALUE;

		/** Registra un golpe en el tick {@code tick}; ignora cantidades no positivas o no finitas. */
		public void addHit(long tick, double amount) {
			if (!(amount > 0) || !Double.isFinite(amount)) return;
			if (lastHitTick != Long.MIN_VALUE && tick - lastHitTick > IDLE_TICKS) reset();
			total += amount;
			count++;
			lastHitTick = tick;
			hits.addLast(new long[] {tick, Double.doubleToLongBits(amount)});
			trim(tick);
		}

		private void trim(long now) {
			while (!hits.isEmpty() && now - hits.peekFirst()[0] > WINDOW_TICKS) hits.pollFirst();
		}

		/** Daño sumado en los últimos {@link #WINDOW_TICKS}. */
		public double windowDamage(long now) {
			trim(now);
			double sum = 0;
			for (long[] h : hits) sum += Double.longBitsToDouble(h[1]);
			return sum;
		}

		/** Daño por segundo de los últimos {@link #WINDOW_TICKS} (0 si no hay golpes en la ventana). */
		public double dps(long now) {
			return windowDamage(now) / (WINDOW_TICKS / 20.0);
		}

		/** Total acumulado desde el último reinicio (automático por inactividad, o manual). */
		public double total() {
			return total;
		}

		public int hits() {
			return count;
		}

		public void reset() {
			hits.clear();
			total = 0;
			count = 0;
			lastHitTick = Long.MIN_VALUE;
		}
	}
}
