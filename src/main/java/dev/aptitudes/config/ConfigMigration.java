package dev.aptitudes.config;

/**
 * Migraciones de {@code config/aptitudes.json} entre versiones (v46). Puro, con pruebas.
 *
 * <p>Gson rellena con el valor por defecto los campos que faltan, pero no cambia los que ya están guardados: un
 * servidor que se creó con {@code maxRoleLevel = 30} lo conservaría aunque el nuevo valor por defecto sea 50. Por
 * eso el archivo guarda {@code configRevision}; los archivos sin ella son anteriores a la v46 (revisión 0).</p>
 */
public final class ConfigMigration {
	/** Revisión actual de la configuración. */
	public static final int CURRENT = 85;
	/** Valor por defecto anterior y nuevo del nivel máximo de rol. */
	public static final int OLD_MAX_ROLE_LEVEL = 30;
	public static final int NEW_MAX_ROLE_LEVEL = 50;

	private ConfigMigration() {}

	/**
	 * v46: el nivel máximo de rol pasa de 30 a 50. Solo se cambia si era el valor por defecto anterior; un valor
	 * elegido a mano por el administrador (p. ej. 40) se respeta.
	 */
	public static int maxRoleLevel(int fromRevision, int value) {
		return fromRevision < 46 && value == OLD_MAX_ROLE_LEVEL ? NEW_MAX_ROLE_LEVEL : value;
	}

	/** Valores por defecto anterior y nuevo de los puntos de evolución (v67, decisión del autor). */
	public static final int OLD_MASTER_BONUS = 10, NEW_MASTER_BONUS = 15;
	public static final int OLD_ULTIMATE_BONUS = 5, NEW_ULTIMATE_BONUS = 10;

	/** v67: los puntos al evolucionar a Maestro pasan de 10 a 15; un valor elegido a mano se respeta. */
	public static int masterBonusPoints(int fromRevision, int value) {
		return fromRevision < 67 && value == OLD_MASTER_BONUS ? NEW_MASTER_BONUS : value;
	}

	/** v83 (decisión del autor: mobs más difíciles): valores por defecto anterior y nuevo; un valor elegido a mano se respeta. */
	public static double eliteChance(int fromRevision, double value) {
		return fromRevision < 83 && value == 0.05 ? 0.08 : value;
	}

	public static int threatRingSize(int fromRevision, int value) {
		return fromRevision < 83 && value == 1000 ? 700 : value;
	}

	public static double threatHealthPerRing(int fromRevision, double value) {
		return fromRevision < 83 && value == 0.15 ? 0.25 : value;
	}

	public static double threatDamagePerRing(int fromRevision, double value) {
		return fromRevision < 83 && value == 0.10 ? 0.15 : value;
	}

	/**
	 * v84 (T5): {@code worldEventWeightSoulFog} y {@code worldEventWeightEmberRain} actúan como interruptor de la Niebla
	 * por aldeano y de la Lluvia por portal. El commit {@code 240484f} los dejó por defecto a 0, lo que las desactivaba
	 * (y cortaba el evento al tick siguiente) en los archivos de configuración creados desde entonces. Un 0 en un
	 * archivo anterior a la revisión 84 se vuelve a 1. Límite conocido: no se distingue un 0 puesto a mano antes de esa
	 * fecha; quien quiera desactivar el evento debe volver a poner 0 (la revisión 84 ya no se toca).
	 */
	public static int eventSwitch(int fromRevision, int value) {
		return fromRevision < 84 && value == 0 ? 1 : value;
	}

	/**
	 * Revisión 85 (decisión del autor, 2026-12-08): {@code attributeScaling} vuelve a {@code LINEAR} por defecto. El commit
	 * {@code 8f12150} (C5 Y5) cambió el valor por defecto a {@code SOFTCAP} sin decisión del autor, así que los archivos
	 * creados desde entonces lo guardaron. Un {@code SOFTCAP} anterior a la revisión 85 se vuelve {@code LINEAR}.
	 * Límite conocido, como en la revisión 84: no se distingue un SOFTCAP elegido a mano antes de esa fecha; quien lo
	 * quiera debe volver a ponerlo (la revisión 85 ya no se toca).
	 */
	public static String attributeScaling(int fromRevision, String value) {
		return fromRevision < 85 && "SOFTCAP".equalsIgnoreCase(value == null ? null : value.trim()) ? "LINEAR" : value;
	}

	/** v67: los puntos al evolucionar a Definitivo pasan de 5 a 10; un valor elegido a mano se respeta. */
	public static int ultimateBonusPoints(int fromRevision, int value) {
		return fromRevision < 67 && value == OLD_ULTIMATE_BONUS ? NEW_ULTIMATE_BONUS : value;
	}
}
