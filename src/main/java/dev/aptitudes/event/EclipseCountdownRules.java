package dev.aptitudes.event;

/**
 * DET-2 (F6): cuenta atrás del Eclipse convocado con el Astrolabio del Ocaso o el sacrificio del Damnorath. Puro (sin Minecraft).
 * La convocatoria deja un instante de inicio ({@link #startAt}); el gestor del Eclipse lo comprueba una vez por segundo, avisa en
 * {@link #announceAt} y empieza cuando {@link #due}. Con 0 s el Eclipse empieza al instante, como antes.
 */
public final class EclipseCountdownRules {
	/** Sin convocatoria pendiente. */
	public static final long NONE = -1L;
	/** Valor por defecto y límites de la opción {@code eclipseSummonWarningSeconds}. */
	public static final int DEFAULT_SECONDS = 60;
	public static final int MAX_SECONDS = 300;
	private static final int[] MARKS = {60, 30, 10, 5, 4, 3, 2, 1};

	private EclipseCountdownRules() {
	}

	public static int validated(int seconds) {
		return Math.clamp(seconds, 0, MAX_SECONDS);
	}

	/** Tick (del Overworld) en que empieza un Eclipse convocado ahora con {@code seconds} de aviso. */
	public static long startAt(long now, int seconds) {
		return now + 20L * validated(seconds);
	}

	/** Segundos que faltan (redondeados hacia arriba); 0 si ya toca. */
	public static long remainingSeconds(long now, long startAt) {
		if (startAt == NONE || now >= startAt) return 0;
		return (startAt - now + 19) / 20;
	}

	/** ¿Toca empezar ya? */
	public static boolean due(long now, long startAt) {
		return startAt != NONE && now >= startAt;
	}

	/** ¿Se avisa en este segundo? En 60, 30, 10 y de 5 a 1 s. */
	public static boolean announceAt(long remainingSeconds) {
		for (int mark : MARKS) if (mark == remainingSeconds) return true;
		return false;
	}
}
