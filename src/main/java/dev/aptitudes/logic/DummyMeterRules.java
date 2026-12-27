package dev.aptitudes.logic;

/** Lectura de daño del muñeco de entrenamiento: último golpe, total y DPS de la racha. */
public final class DummyMeterRules {
	/** Ticks sin recibir golpes tras los que la cuenta empieza de cero. */
	public static final int IDLE_RESET_TICKS = 100;

	private DummyMeterRules() {
	}

	/** Lectura tras un golpe. */
	public record Reading(float last, float total, double dps) {
	}

	/** Cuenta de una racha de golpes. */
	public static final class Meter {
		private boolean active;
		private long firstTick;
		private long lastTick;
		private float total;

		/** Anota un golpe; el DPS suma un segundo a la duración para que un golpe suelto valga lo que hace. */
		public Reading hit(long tick, float amount) {
			if (!active || tick - lastTick >= IDLE_RESET_TICKS) {
				active = true;
				firstTick = tick;
				total = 0f;
			}
			lastTick = tick;
			total += amount;
			return new Reading(amount, total, total / ((tick - firstTick + 20) / 20.0));
		}
	}
}
