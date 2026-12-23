package dev.aptitudes.ability;

/**
 * V103: cifras de las catorce fusiones del Chamán. Lógica pura (sin Minecraft), con pruebas; la usa {@link ElementFusions}.
 * Los multiplicadores se aplican al daño de la activa que lanza la fusión; {@code r} es su rango efectivo.
 */
public final class FusionRules {
	// Magma: charco de lava
	public static final double POOL_RADIUS = 2.5;
	public static final int POOL_PULSES = 3;
	// Caldera: nube de vapor
	public static final float CALDERA_DAMAGE = 0.8f;
	public static final double CLOUD_RADIUS = 3;
	// Incendio: propagación
	public static final double SPREAD_RADIUS = 4;
	public static final int SPREAD_TARGETS = 3;
	public static final float SPREAD_DAMAGE = 0.5f;
	// Plasma
	public static final float PLASMA_MAIN = 1.6f;
	public static final float PLASMA_OTHERS = 0.75f;
	// Madera
	public static final float WOOD_DAMAGE = 0.8f;
	public static final int ROOT_TICKS = 40;
	// Descarga: saltos
	public static final double CHAIN_RADIUS = 5;
	public static final int CHAIN_TARGETS = 3;
	public static final float CHAIN_DAMAGE = 0.6f;
	public static final float WET_DAMAGE = 1.3f;
	// Tempestad: zona de rayos
	public static final float TEMPEST_DAMAGE = 0.8f;
	public static final double STORM_RADIUS = 3;
	public static final int STORM_PULSES = 3;
	// Imán
	public static final float MAGNET_DAMAGE = 0.9f;
	public static final double MAGNET_RADIUS = 5;
	// Llama sagrada: igual que Luz sola contra no-muertos, más el fuego
	public static final float HOLY_UNDEAD_DAMAGE = 2f;
	// Agua bendita
	public static final float HOLY_WATER_DAMAGE = 0.8f;
	public static final double HOLY_WATER_RADIUS = 6;
	// Fosa: zona que hunde
	public static final double PIT_RADIUS = 3;
	public static final int PIT_PULSES = 4;
	/** Velocidad vertical con la que arrastra al suelo, también a los que vuelan. */
	public static final double PIT_PULL = -0.6;
	// Susurro: miedo
	public static final float WHISPER_DAMAGE = 0.9f;
	public static final int FEAR_TICKS = 40;
	public static final double FEAR_DISTANCE = 8;
	public static final double FEAR_SPEED = 1.3;
	public static final int WHISPER_INVISIBILITY_TICKS = 60;
	/** Pulsos del charco y de las zonas: uno por segundo, después del golpe inicial. */
	public static final int PULSE_TICKS = 20;
	/** «Fusión estable» no se repite antes de este tiempo (15 s). */
	public static final int STEADY_COOLDOWN_TICKS = 300;

	private FusionRules() {
	}

	public static float poolDamage(int r) {
		return 1 + 0.5f * r;
	}

	public static float stormDamage(int r) {
		return 2 + 0.5f * r;
	}

	/** Curación de Madera, una vez por lanzamiento. */
	public static float woodHeal(int r) {
		return 2 + r;
	}

	/** Curación de Agua bendita a cada aliado, una vez por lanzamiento. */
	public static float holyHeal(int r) {
		return 2 + r;
	}

	public static float holyFlame(boolean undead) {
		return undead ? HOLY_UNDEAD_DAMAGE : 1;
	}

	public static float plasma(boolean main) {
		return main ? PLASMA_MAIN : PLASMA_OTHERS;
	}
}
