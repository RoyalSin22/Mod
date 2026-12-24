package dev.aptitudes.logic;

/**
 * Qué cosechas y plantaciones dan XP completa y cuentan para la prueba de Maestro de Herbolista y Druida. Pura (FIX-08).
 *
 * <p>La XP de flores y brotes pasa por {@link XpDiminishing}, como la del Ingeniero. La prueba no cuenta las repeticiones:
 * romper una flor que colocó un jugador. La del Druida cuenta árboles crecidos ({@link PlantedSaplings}).</p>
 */
public final class GatherRules {
	public enum Harvest {
		/** No da nada al Herbolista. */
		NONE,
		/** Cultivo maduro, antorcha brillante o bayas: hubo que esperar a que creciera. Nunca se penaliza. */
		GROWN,
		/** Flor: se puede colocar y romper en bucle. */
		FLOWER
	}

	private GatherRules() {
	}

	/** Lo crecido manda sobre la etiqueta de flor (la antorcha brillante madura es las dos cosas). */
	public static Harvest classify(boolean grown, boolean flower) {
		return grown ? Harvest.GROWN : flower ? Harvest.FLOWER : Harvest.NONE;
	}

	/** ¿La XP de esta cosecha pasa por el rendimiento decreciente? */
	public static boolean diminishes(Harvest harvest) {
		return harvest == Harvest.FLOWER;
	}

	/** ¿Cuenta para la prueba de Herbolista? {@code placed}: el bloque lo colocó un jugador. */
	public static boolean harvestCounts(Harvest harvest, boolean placed) {
		return harvest == Harvest.GROWN || harvest == Harvest.FLOWER && !placed;
	}
}
