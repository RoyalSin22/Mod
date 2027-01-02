package dev.aptitudes.event;

/**
 * EVT-1: las cinco etapas perceptibles de la Niebla de almas. Puro (sin Minecraft), con pruebas.
 *
 * <p>Las etapas solo cambian lo que el jugador percibe (aviso, sonido, nombre en el HUD y densidad de la niebla); las
 * oleadas y las criaturas no dependen de ellas (decisión del autor, 2027-01-02). La cuarta etapa, la Llamada, empieza
 * cuando aparece el Gran Osario ({@code osarioBossFogPercent}), de modo que el jefe y la etapa coinciden.</p>
 *
 * <p>El orden del enum se usa en red y en el estado guardado: solo se añade al final.</p>
 */
public final class SoulFogStageRules {
	/** Etapas en orden de aparición. {@link #id()} forma las claves de texto. */
	public enum Stage {
		MIST("mist", 0.35f),
		VEIL("veil", 0.6f),
		TIDE("tide", 0.8f),
		CALL("call", 1.0f),
		EBB("ebb", 0.55f);

		private final String id;
		private final float intensity;

		Stage(String id, float intensity) {
			this.id = id;
			this.intensity = intensity;
		}

		public String id() {
			return id;
		}

		/** Multiplicador (0–1) de la intensidad visual de la Niebla en esta etapa. */
		public float intensity() {
			return intensity;
		}
	}

	/** Porcentaje de la Niebla en que empieza el Velo. */
	public static final int VEIL_PERCENT = 15;
	/** Porcentaje en que empieza la Marea. */
	public static final int TIDE_PERCENT = 40;
	/** Porcentaje en que empieza el Reflujo. */
	public static final int EBB_PERCENT = 90;

	private SoulFogStageRules() {
	}

	/**
	 * Porcentaje en que empieza la Llamada: el del Gran Osario, acotado para que la Marea y la Llamada duren al menos un
	 * punto (entre {@link #TIDE_PERCENT} + 1 y {@link #EBB_PERCENT} − 1).
	 */
	public static int callPercent(int osarioPercent) {
		return Math.max(TIDE_PERCENT + 1, Math.min(EBB_PERCENT - 1, osarioPercent));
	}

	/**
	 * Etapa en el tick {@code eventTime} de una Niebla de {@code duration} ticks. Fuera de rango se acota: antes del
	 * comienzo es la Bruma y desde el final, el Reflujo. Una duración no positiva también da la Bruma.
	 */
	public static Stage stage(long eventTime, long duration, int osarioPercent) {
		if (duration <= 0 || eventTime <= 0) return Stage.MIST;
		// En long y sin desbordar: eventTime se acota a la duración y, con duraciones enormes, se divide antes.
		long time = Math.min(eventTime, duration);
		long percent = duration <= Long.MAX_VALUE / 100 ? time * 100L / duration : time / (duration / 100);
		if (percent >= EBB_PERCENT) return Stage.EBB;
		if (percent >= callPercent(osarioPercent)) return Stage.CALL;
		if (percent >= TIDE_PERCENT) return Stage.TIDE;
		if (percent >= VEIL_PERCENT) return Stage.VEIL;
		return Stage.MIST;
	}

	/**
	 * ¿Hay que avisar al pasar de la etapa guardada {@code announced} (ordinal; −1 = ninguna) a {@code now}? Solo hacia
	 * delante y nunca de la Bruma, que ya anuncia el inicio de la Niebla.
	 */
	public static boolean announces(int announced, Stage now) {
		return now != Stage.MIST && now.ordinal() > announced;
	}

	/** Etapa por ordinal (red); fuera de rango, la Bruma. */
	public static Stage byOrdinal(int ordinal) {
		Stage[] all = Stage.values();
		return ordinal >= 0 && ordinal < all.length ? all[ordinal] : Stage.MIST;
	}
}
