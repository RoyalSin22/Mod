package dev.aptitudes.mob.ai;

import org.jetbrains.annotations.Nullable;

/**
 * IA-2: comportamiento táctico de los mobs del marco de ataques avisados. Lógica pura (ángulos en grados, distancias en
 * bloques, sin Minecraft) para poder probarla; {@link TelegraphedAttackGoal} la aplica. Diseño en
 * {@code docs/IA2_TACTICA.md}.
 *
 * <ul>
 *   <li><b>Rodear:</b> sin turno de ataque, el mob da vueltas alrededor del objetivo en vez de quedarse plantado.</li>
 *   <li><b>Flanquear:</b> si otro mob ya ataca al mismo objetivo, este se acerca por un costado.</li>
 *   <li><b>Distancia preferida:</b> un mob con un ataque a distancia listo se queda en su franja en vez de pegarse.</li>
 * </ul>
 */
public final class TacticsRules {
	private TacticsRules() {
	}

	/** Separación angular mínima entre dos atacantes del mismo objetivo. */
	public static final double FLANK_ANGLE = 70;
	/** Paso angular de cada tramo al rodear (cada {@link #ORBIT_REPATH} ticks). */
	public static final double ORBIT_STEP = 35;
	/** Ticks entre dos destinos al rodear. */
	public static final int ORBIT_REPATH = 10;
	/** Cada cuánto cambia de sentido al rodear (con un desfase propio por mob). */
	public static final int ORBIT_SWITCH = 80;
	/** Bloques más allá de la distancia de ataque a los que se rodea. */
	public static final double ORBIT_MARGIN = 1.8;

	/**
	 * Perfil táctico de un mob.
	 *
	 * @param circles   rodea al esperar turno
	 * @param flanks    flanquea si otro ya ataca al mismo objetivo
	 * @param rangedMove id del ataque a distancia que justifica mantener la franja (o null si no tiene)
	 * @param keepMin   distancia mínima de la franja (bloques)
	 * @param keepMax   distancia máxima de la franja (bloques)
	 */
	public record Profile(boolean circles, boolean flanks, @Nullable String rangedMove, double keepMin, double keepMax) {
		public Profile {
			if (keepMin < 0 || keepMax < keepMin) throw new IllegalArgumentException("franja inválida");
		}

		/** Perfil sin tácticas: el comportamiento de IA-1. */
		public static final Profile NONE = new Profile(false, false, null, 0, 0);

		public boolean keepsDistance() {
			return rangedMove != null && keepMax > 0;
		}
	}

	/** Qué hacer respecto a la franja de distancia preferida. */
	public enum Spacing { APPROACH, HOLD, BACK_OFF }

	/** Ángulo (grados, 0 = +Z, sentido de Minecraft) del punto {@code (x, z)} visto desde el objetivo. */
	public static double bearing(double targetX, double targetZ, double x, double z) {
		return Math.toDegrees(Math.atan2(-(x - targetX), z - targetZ));
	}

	/** Diferencia angular en (−180, 180]. */
	public static double wrap(double degrees) {
		double d = degrees % 360;
		if (d <= -180) d += 360;
		if (d > 180) d -= 360;
		return d;
	}

	/** Desplazamiento {@code (dx, dz)} desde el objetivo para un ángulo y un radio. */
	public static double[] offset(double bearing, double radius) {
		double rad = Math.toRadians(bearing);
		return new double[] {-Math.sin(rad) * radius, Math.cos(rad) * radius};
	}

	/**
	 * Sentido de giro al rodear: +1 o −1. Cambia cada {@link #ORBIT_SWITCH} ticks y cada mob arranca con un desfase y un
	 * sentido propios (de su UUID), para que dos mobs que esperan no giren siempre juntos.
	 */
	public static int orbitSide(long seed, long now) {
		long phase = Math.floorMod(seed, ORBIT_SWITCH);
		long turn = Math.floorDiv(now + phase, ORBIT_SWITCH);
		return ((turn + (seed & 1)) & 1) == 0 ? 1 : -1;
	}

	/** Siguiente ángulo al rodear: un paso en el sentido dado desde el ángulo actual. */
	public static double orbitBearing(double current, int side) {
		return wrap(current + Math.signum(side) * ORBIT_STEP);
	}

	/** Radio al que se rodea: la distancia de ataque más el margen. */
	public static double orbitRadius(double standDistance) {
		return Math.max(0, standDistance) + ORBIT_MARGIN;
	}

	/**
	 * Ángulo de flanqueo. Si el mob ya está separado al menos {@link #FLANK_ANGLE} del otro atacante, sigue su camino
	 * (devuelve su propio ángulo). Si no, va al costado más cercano del otro: {@code other ± FLANK_ANGLE}.
	 */
	public static double flankBearing(double self, double other) {
		double delta = wrap(self - other);
		if (Math.abs(delta) >= FLANK_ANGLE) return wrap(self);
		double side = delta >= 0 ? 1 : -1;
		return wrap(other + side * FLANK_ANGLE);
	}

	/** Si hace falta reposicionarse para flanquear (está demasiado alineado con el otro atacante). */
	public static boolean needsFlank(double self, double other) {
		return Math.abs(wrap(self - other)) < FLANK_ANGLE;
	}

	/**
	 * Decisión de franja. Si el perfil no mantiene distancia o su ataque a distancia no está listo, se acerca como siempre.
	 * Con el ataque listo: más cerca que {@code keepMin} retrocede, dentro de la franja se queda y más lejos se acerca.
	 */
	public static Spacing spacing(Profile profile, double distance, boolean rangedReady) {
		if (!profile.keepsDistance() || !rangedReady) return Spacing.APPROACH;
		if (distance < profile.keepMin()) return Spacing.BACK_OFF;
		if (distance <= profile.keepMax()) return Spacing.HOLD;
		return Spacing.APPROACH;
	}

	/** Distancia a la que retrocede: el centro de la franja. */
	public static double keepTarget(Profile profile) {
		return (profile.keepMin() + profile.keepMax()) / 2;
	}
}
