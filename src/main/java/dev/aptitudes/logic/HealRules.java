package dev.aptitudes.logic;

/**
 * FIX-04: qué hace {@code CombatEvents.heal} con cada curación. Son tres decisiones separadas: el bono de la postura de Apoyo, la señal
 * (partículas y sonido) y la telemetría, que mide todas. Sin clases de Minecraft.
 */
public final class HealRules {
	public enum Kind {
		/** Apoyo por una acción del jugador: con bono y señal. */
		SUPPORT(true, true, true),
		/** Apoyo que se repite solo (auras, melodías): señal, sin bono. */
		SUPPORT_PERIODIC(false, true, true),
		/** Apoyo aplicado sin {@code heal} (fija la vida): solo se mide. */
		SUPPORT_MEASURED(false, false, true),
		SELF(false, false, false),
		LIFESTEAL(false, false, false),
		REGEN(false, false, false),
		ITEM(false, false, false),
		PET(false, false, false);

		private final boolean stanceBonus;
		private final boolean signal;
		private final boolean support;

		Kind(boolean stanceBonus, boolean signal, boolean support) {
			this.stanceBonus = stanceBonus;
			this.signal = signal;
			this.support = support;
		}

		public boolean stanceBonus() {
			return stanceBonus;
		}

		public boolean signal() {
			return signal;
		}

		public boolean support() {
			return support;
		}
	}

	private HealRules() {
	}

	/** Cantidad a aplicar: solo las curaciones con bono se multiplican por la postura. */
	public static float amount(Kind kind, float amount, double stanceMultiplier) {
		return kind.stanceBonus() ? (float) (amount * stanceMultiplier) : amount;
	}

	/** Como la curación de vanilla: un muerto no se cura, y una cantidad nula o no válida no cuenta. */
	public static boolean applies(float health, float amount) {
		return health > 0 && amount > 0;
	}
}
