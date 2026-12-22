package dev.aptitudes.mob;

import org.jetbrains.annotations.Nullable;

/**
 * MEC-1: postura y puntos débiles de los cuatro mobs del mod (Osario, Errante, Custodio y Escorificador). Lógica pura,
 * sin Minecraft; {@code mob/MobPosture} la aplica. Diseño en {@code docs/MEC1_POSTURA.md}.
 *
 * <p>Cada golpe de un jugador quita postura igual al daño hecho, el doble si da en el punto débil. Al vaciarse, el mob
 * queda aturdido {@link #STUN_TICKS} ticks, se abre un golpe de gracia como el de la parada y después tiene
 * {@link #IMMUNITY_TICKS} ticks sin poder romperse otra vez. Cifras provisionales, pendientes de probar en partida.</p>
 *
 * <p>Las zonas débiles se miden en la caja de colisión: {@code yMin}–{@code yMax} es la fracción de su altura y el
 * ángulo es la separación entre el punto golpeado y el frente del mob (0° = de frente, 180° = por la espalda). Las
 * alturas salen de los modelos.</p>
 */
public final class MobPostureRules {
	private MobPostureRules() {
	}

	/** Aturdimiento al romper la postura (2 s, como pide la ficha de MEC-1). */
	public static final int STUN_TICKS = 40;
	/** Tras el aturdimiento, tiempo sin poder romperse otra vez (8 s). */
	public static final int IMMUNITY_TICKS = 160;
	/** Recuperación de postura por tick (3 por segundo). */
	public static final double RECOVERY_PER_TICK = 0.15;
	/** Postura extra que quita un golpe en el punto débil. */
	public static final double WEAK_POSTURE_MULTIPLIER = 2.0;
	/** Daño extra de un golpe en el punto débil (dentro del tope {@code maxDamageMultiplier}). */
	public static final float WEAK_DAMAGE_MULTIPLIER = 1.25f;

	/** Desde qué lado se acierta el punto débil. */
	public enum Side {
		/** De frente: separación de como mucho {@link Zone#maxAngle()}. */
		FRONT,
		/** Por la espalda: separación de al menos {@code 180 − maxAngle}. */
		BACK,
		/** Desde cualquier lado. */
		ANY
	}

	/** Zona débil en la caja de colisión. */
	public record Zone(double yMin, double yMax, Side side, double maxAngle) {
		public Zone {
			if (yMin < 0 || yMax > 1 || yMax <= yMin || maxAngle < 0 || maxAngle > 180) {
				throw new IllegalArgumentException("zona inválida");
			}
		}
	}

	/** Postura máxima y zona débil de un mob. */
	public record Profile(double maxPosture, Zone weakPoint) {
		public Profile {
			if (maxPosture <= 0) throw new IllegalArgumentException("postura inválida");
		}
	}

	/** Los mobs del mod con postura. Se añaden al final. */
	public enum Kind {
		/**
		 * Custodio (80 de vida): el núcleo del pecho, de frente. En el modelo está entre 16 y 20 px de los 37,6 px de la
		 * caja (0,43–0,53); la zona deja margen.
		 */
		CUSTODIO(new Profile(48, new Zone(0.38, 0.62, Side.FRONT, 60))),
		/**
		 * Escorificador (40): la chimenea y la parte alta de la espalda, por detrás. La rejilla del horno está en el pecho, de
		 * frente; el punto débil va atrás para obligar a rodearlo. La chimenea empieza a 33,5 px de los 43,2 de la caja.
		 */
		ESCORIFICADOR(new Profile(30, new Zone(0.55, 1.0, Side.BACK, 60))),
		/** Osario Quebrado (24): el núcleo del tórax, de frente (0,64–0,75 de la caja). */
		OSARIO(new Profile(16, new Zone(0.58, 0.80, Side.FRONT, 70))),
		/** Errante Velado (26): la cabeza, desde cualquier lado (0,76–1 de la caja). */
		ERRANTE(new Profile(16, new Zone(0.74, 1.0, Side.ANY, 180)));

		private final Profile profile;

		Kind(Profile profile) {
			this.profile = profile;
		}

		public Profile profile() {
			return profile;
		}
	}

	/** Postura del mob del mod con ese id de entidad, para la carta del bestiario; null si no tiene postura. */
	public static @Nullable Kind byEntityId(@Nullable String entityId) {
		if (entityId == null) return null;
		return switch (entityId) {
			case "aptitudes:custodio_cuatro_llaves" -> Kind.CUSTODIO;
			case "aptitudes:escorificador_hierro" -> Kind.ESCORIFICADOR;
			case "aptitudes:osario_quebrado" -> Kind.OSARIO;
			case "aptitudes:errante_velado" -> Kind.ERRANTE;
			default -> null;
		};
	}

	/** Clave de idioma de la línea «Punto débil: zona, lado» de la carta del bestiario. */
	public static String weakPointKey(Kind kind) {
		return "bestiary.aptitudes.weak_point." + kind.name().toLowerCase(java.util.Locale.ROOT);
	}

	/** Diferencia angular en (−180, 180]. */
	public static double wrap(double degrees) {
		double d = degrees % 360;
		if (d <= -180) d += 360;
		if (d > 180) d -= 360;
		return d;
	}

	/**
	 * Separación (0–180°) entre el frente del mob y la dirección desde su centro al punto golpeado. Convención de
	 * Minecraft: el frente de un yaw es {@code (−sin, cos)}.
	 */
	public static double separation(double bodyYaw, double dx, double dz) {
		if (Math.abs(dx) < 1e-9 && Math.abs(dz) < 1e-9) return 0;
		double bearing = Math.toDegrees(Math.atan2(-dx, dz));
		return Math.abs(wrap(bearing - bodyYaw));
	}

	/** Si el punto golpeado ({@code yFraction} de la altura, {@code separation} en grados) está en la zona débil. */
	public static boolean inZone(Zone zone, double yFraction, double separation) {
		if (Double.isNaN(yFraction) || yFraction < zone.yMin() || yFraction > zone.yMax()) return false;
		double sep = Math.abs(separation);
		return switch (zone.side()) {
			case FRONT -> sep <= zone.maxAngle();
			case BACK -> sep >= 180 - zone.maxAngle();
			case ANY -> true;
		};
	}

	public static boolean weakHit(@Nullable Kind kind, double yFraction, double separation) {
		return kind != null && inZone(kind.profile().weakPoint(), yFraction, separation);
	}

	/** Postura que quita un golpe: el daño hecho, el doble en el punto débil. */
	public static double postureDamage(double damageTaken, boolean weak) {
		if (!(damageTaken > 0)) return 0;
		return damageTaken * (weak ? WEAK_POSTURE_MULTIPLIER : 1.0);
	}

	/** Multiplicador de daño del golpe. */
	public static float damageMultiplier(boolean weak) {
		return weak ? WEAK_DAMAGE_MULTIPLIER : 1.0f;
	}
}
