package dev.aptitudes.role;

import dev.aptitudes.logic.XpDiminishing;

/**
 * V103 (fase 2): afinidad de los elementos del Chamán. Cada elemento sube de nivel 1 a 3 con el uso. Puro (sin
 * Minecraft), con pruebas; lo aplica {@code ability/ElementEvolution}.
 */
public final class AffinityRules {
	public static final int MAX_LEVEL = 3;
	public static final int LEVEL_2 = 150;
	/** Umbral del último nivel y tope de puntos. */
	public static final int LEVEL_3 = 600;

	/** Lanzamientos sobre el mismo objetivo que dan la afinidad completa; después baja como en {@link XpDiminishing}. */
	public static final int FULL_CASTS_PER_TARGET = 10;
	public static final double REPEAT_FLOOR = 0.1;

	/** Entorno propicio (Agua bajo la lluvia, Fuego en el Nether, Tierra bajo tierra, Sombra de noche). */
	public static final double ENVIRONMENT = 1.10;

	// Pasivas de combate (nivel 2, solo el elemento activo).
	public static final float FIRE_BURNING_DAMAGE = 1.10f;
	public static final float WATER_HEAL = 1f;
	public static final int WATER_COOLDOWN_TICKS = 80;
	public static final double WIND_SPEED = 0.10;
	public static final int WIND_TICKS = 60;
	public static final float LIGHTNING_CHANCE = 0.15f;
	public static final double LIGHTNING_RADIUS = 4;
	public static final float LIGHTNING_DAMAGE = 0.5f;
	public static final double EARTH_ARMOR = 2;
	public static final float LIGHT_HEAL = 1f;
	public static final double LIGHT_RADIUS = 6;
	public static final float SHADOW_BACK_DAMAGE = 1.10f;

	// Utilidad fuera de combate (nivel 3, cualquier elemento colocado).
	public static final float SMELT_CHANCE = 0.20f;
	/** Montón máximo que se funde: más que lo que suelta un bloque con Fortuna sería mineral ya recogido. */
	public static final int SMELT_MAX_STACK = 20;
	public static final int RAIN_HEAL_TICKS = 100;
	/** Modificador de gravedad al caer agachado. */
	public static final double GLIDE_GRAVITY = -0.6;
	public static final float GLIDE_FALL_DAMAGE = 0.5f;
	public static final double EARTH_BREAK_SPEED = 0.15;
	public static final int CROP_TICKS = 200;
	public static final int RAIN_DURATION_TICKS = 6000;
	/** Parte de la distancia normal a la que te detectan las criaturas. */
	public static final double SHADOW_DETECTION = 0.6;
	/** Con esta luz o menos, Sombra ve en la oscuridad. */
	public static final int SHADOW_LIGHT_LEVEL = 7;

	private AffinityRules() {
	}

	public static double clamp(double points) {
		return points > 0 ? Math.min(LEVEL_3, points) : 0; // NaN también acaba en 0
	}

	public static int level(double points) {
		return points >= LEVEL_3 ? 3 : points >= LEVEL_2 ? 2 : 1;
	}

	/** Puntos del siguiente nivel, o 0 si ya está al máximo. */
	public static int nextThreshold(double points) {
		return switch (level(points)) {
			case 1 -> LEVEL_2;
			case 2 -> LEVEL_3;
			default -> 0;
		};
	}

	/**
	 * Afinidad que gana cada elemento con un lanzamiento.
	 *
	 * @param fusion        una fusión reparte el punto entre sus dos bases
	 * @param castsOnTarget lanzamientos ya contados sobre ese objetivo, incluido este
	 */
	public static double gain(boolean fusion, int castsOnTarget) {
		return (fusion ? 0.5 : 1.0) * XpDiminishing.multiplier(castsOnTarget, FULL_CASTS_PER_TARGET, REPEAT_FLOOR);
	}

	/** Una fusión tiene el nivel menor de sus dos bases. */
	public static int fusionLevel(int first, int second) {
		return Math.min(first, second);
	}

	/** La lluvia se puede llamar una vez por día de juego. */
	public static boolean canCallRain(long today, long lastRainDay) {
		return today != lastRainDay;
	}
}
