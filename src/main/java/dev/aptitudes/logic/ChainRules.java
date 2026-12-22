package dev.aptitudes.logic;

/**
 * INT-2 (fase C): encadenamiento de parada, golpe de gracia, combo y golpe cargado. Reglas puras (sin Minecraft, con JUnit en
 * {@code ChainRulesTest}); todas las cifras de la fase están aquí para poder ajustarlas sin tocar el resto.
 *
 * <ul>
 *   <li><b>Parada → réplica:</b> el golpe de gracia cuenta como {@code 1 + RIPOSTE_EXTRA_HITS} golpes de combo.</li>
 *   <li><b>Combo → golpe cargado:</b> con {@link #FAST_CHARGE_COMBO} o más de combo, el golpe se carga en la mitad de tiempo.</li>
 *   <li><b>Parada → recurso:</b> una parada perfecta carga el recurso del rol principal.</li>
 *   <li><b>Estilo de los cuatro roles con postura (V98):</b> un matiz pequeño por rol; los demás usan {@link Style#NONE}.</li>
 * </ul>
 */
public final class ChainRules {
	/** Golpes de combo extra del golpe de gracia (además del golpe normal que ya cuenta). */
	public static final int RIPOSTE_EXTRA_HITS = 1;
	/** Combo a partir del cual el golpe cargado tarda la mitad. */
	public static final int FAST_CHARGE_COMBO = 3;
	/** Recurso de rol que da una parada perfecta (sobre 100). */
	public static final float PARRY_RESOURCE = 10f;
	/** Empuje del golpe cargado del Lancero (fuerza de {@code takeKnockback}). */
	public static final double LANCER_KNOCKBACK = 1.0;
	/** El Monje mantiene abierto el golpe de gracia un 50 % más. */
	public static final double MONK_FINISHER_FACTOR = 1.5;
	/** Al Mago el golpe se le carga un 25 % antes. */
	public static final double MAGE_CHARGE_FACTOR = 0.75;

	/** Matiz de cadena por rol. Solo los cuatro roles con postura de combate tienen uno propio. */
	public enum Style { NONE, BERSERKER, LANCER, MONK, MAGE }

	private ChainRules() {}

	/** Ticks de carga del golpe: mitad con combo alto; el Mago, además, ×0,75. Nunca por debajo del mínimo de {@link ChargeRules}. */
	public static int chargeTicks(int baseTicks, int combo, Style style) {
		double t = ChargeRules.chargeTicks(baseTicks);
		if (combo >= FAST_CHARGE_COMBO) t /= 2.0;
		if (style == Style.MAGE) t *= MAGE_CHARGE_FACTOR;
		return Math.max(ChargeRules.MIN_CHARGE_TICKS, (int) Math.round(t));
	}

	/** Ticks del golpe de gracia: los configurados; el Monje, ×1,5 (sin pasar de {@link ParryRules#MAX_FINISHER_TICKS}). */
	public static int finisherTicks(int configured, Style style) {
		long ticks = Math.max(ParryRules.MIN_FINISHER_TICKS, Math.min(ParryRules.MAX_FINISHER_TICKS, (long) configured));
		if (style == Style.MONK) ticks = Math.round(ticks * MONK_FINISHER_FACTOR);
		return (int) Math.min(ParryRules.MAX_FINISHER_TICKS, ticks);
	}

	/** Recurso que da una parada perfecta: el doble para el Bersérker (su Furia vive de los golpes). */
	public static float parryResource(Style style) {
		return style == Style.BERSERKER ? PARRY_RESOURCE * 2 : PARRY_RESOURCE;
	}

	/** Empuje extra del golpe cargado: solo el Lancero. */
	public static double chargedKnockback(Style style) {
		return style == Style.LANCER ? LANCER_KNOCKBACK : 0.0;
	}
}
