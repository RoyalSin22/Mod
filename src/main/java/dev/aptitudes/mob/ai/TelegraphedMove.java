package dev.aptitudes.mob.ai;

import dev.aptitudes.boss.AttackTags;

import java.util.Set;

/**
 * IA-1: un ataque avisado de un mob normal, como datos puros (sin Minecraft). El nombre del clip es la clave exacta del
 * {@code .animation.json}; los ticks se miden desde el inicio del ataque con el reloj del servidor.
 * Diseño en {@code docs/IA_MOBS_DISENO.md}.
 *
 * @param id     clave estable del ataque (esperas por id)
 * @param clip   clave exacta de la animación de GeckoLib que se dispara al empezar
 * @param timing tiempos del ataque
 * @param area   volumen que golpea
 * @param reach  cuándo se puede elegir y cuánto pesa en el sorteo
 * @param hit    efecto del golpe
 * @param tags   etiquetas tácticas (INT-2, fase D): {@code PARRYABLE} se puede parar, {@code UNBLOCKABLE} atraviesa el escudo;
 *               sin etiquetas ({@code NORMAL}) vale la regla general de la parada
 */
public record TelegraphedMove(String id, String clip, Timing timing, Area area, Reach reach, Hit hit, Set<AttackTags.Tag> tags) {
	public TelegraphedMove {
		if (id == null || id.isBlank()) throw new IllegalArgumentException("id");
		if (clip == null || clip.isBlank()) throw new IllegalArgumentException("clip");
		if (timing == null || area == null || reach == null || hit == null) throw new IllegalArgumentException("datos");
		tags = tags == null ? AttackTags.of() : AttackTags.of(tags.toArray(AttackTags.Tag[]::new));
	}

	/** Ataque sin etiquetas ({@code NORMAL}). */
	public TelegraphedMove(String id, String clip, Timing timing, Area area, Reach reach, Hit hit) {
		this(id, clip, timing, area, reach, hit, AttackTags.of());
	}

	/** Copia con estas etiquetas (INT-2, fase D). */
	public TelegraphedMove withTags(AttackTags.Tag... newTags) {
		return new TelegraphedMove(id, clip, timing, area, reach, hit, AttackTags.of(newTags));
	}

	/**
	 * Tiempos en ticks desde el inicio: aviso visible en {@code warning}, daño en {@code [impact, lastActive]},
	 * cancelable si el objetivo deja de ser válido antes de {@code cancelBefore}; el mob queda quieto hasta {@code duration}.
	 */
	public record Timing(int warning, int impact, int lastActive, int cancelBefore, int duration, int cooldown) {
		public Timing {
			if (warning < 0 || warning > impact || impact > lastActive || lastActive >= duration)
				throw new IllegalArgumentException("Se exige 0 ≤ warning ≤ impact ≤ lastActive < duration");
			if (cancelBefore < 0 || cancelBefore > impact) throw new IllegalArgumentException("cancelBefore ≤ impact");
			if (cooldown < 0) throw new IllegalArgumentException("cooldown ≥ 0");
		}

		public boolean active(int age) {
			return age >= impact && age <= lastActive;
		}
	}

	/**
	 * CONE, RING y LINE parten de los pies del mob; CIRCLE va {@code offset} bloques delante; MARK (MOB-1) es un círculo
	 * en el suelo bajo el objetivo, fijado al empezar el ataque.
	 */
	public enum Shape { CONE, RING, CIRCLE, LINE, MARK }

	/**
	 * Volumen relativo a los pies del mob, en unidades de escala 1.
	 *
	 * @param radius    alcance (cono, línea), radio exterior (anillo) o radio del círculo
	 * @param inner     radio interior del anillo
	 * @param halfAngle media apertura del cono en grados, (0, 90]
	 * @param offset    distancia hacia delante del centro del círculo
	 * @param width     anchura de la línea
	 */
	public record Area(Shape shape, double radius, double inner, double halfAngle, double offset, double width,
			double minY, double maxY) {
		public Area {
			if (shape == null) throw new IllegalArgumentException("shape");
			if (!(radius > 0) || inner < 0 || inner >= radius && shape == Shape.RING || minY > maxY)
				throw new IllegalArgumentException("Medidas del área");
			if (shape == Shape.CONE && !(halfAngle > 0 && halfAngle <= 90)) throw new IllegalArgumentException("halfAngle");
			if (shape == Shape.LINE && !(width > 0)) throw new IllegalArgumentException("width");
			if (offset < 0) throw new IllegalArgumentException("offset");
		}

		public static Area cone(double radius, double halfAngle, double minY, double maxY) {
			return new Area(Shape.CONE, radius, 0, halfAngle, 0, 0, minY, maxY);
		}

		public static Area ring(double inner, double outer, double minY, double maxY) {
			return new Area(Shape.RING, outer, inner, 0, 0, 0, minY, maxY);
		}

		public static Area circle(double offset, double radius, double minY, double maxY) {
			return new Area(Shape.CIRCLE, radius, 0, 0, offset, 0, minY, maxY);
		}

		public static Area line(double length, double width, double minY, double maxY) {
			return new Area(Shape.LINE, length, 0, 0, 0, width, minY, maxY);
		}

		/** Círculo en el suelo bajo el objetivo (alturas relativas a sus pies al empezar). */
		public static Area mark(double radius, double minY, double maxY) {
			return new Area(Shape.MARK, radius, 0, 0, 0, 0, minY, maxY);
		}

		/** El área se mide desde el punto fijado bajo el objetivo, no desde el mob. */
		public boolean anchoredAtTarget() {
			return shape == Shape.MARK;
		}

		/** Distancia horizontal máxima desde su origen (pies del mob o marca) que puede tocar el área. */
		public double extent() {
			return switch (shape) {
				case CIRCLE -> offset + radius;
				case LINE -> Math.hypot(radius, width / 2);
				default -> radius;
			};
		}
	}

	/**
	 * Selección: distancia válida {@code [minRange, maxRange]}, distancia ideal, ángulo máximo respecto al frente,
	 * peso base (≥ 1) y fichas de turno que consume (≥ 1).
	 */
	public record Reach(double minRange, double maxRange, double preferred, double maxAngle, int weight, int cost) {
		public Reach {
			if (minRange < 0 || maxRange < minRange) throw new IllegalArgumentException("Rango");
			if (preferred < minRange || preferred > maxRange) throw new IllegalArgumentException("preferred");
			if (maxAngle < 0 || maxAngle > 180) throw new IllegalArgumentException("maxAngle");
			if (weight < 1 || cost < 1) throw new IllegalArgumentException("weight/cost");
		}
	}

	/** Multiplicador de {@code GENERIC_ATTACK_DAMAGE}, empuje horizontal y elevación. */
	public record Hit(double damage, double knockback, double lift) {
		public Hit {
			if (damage < 0 || knockback < 0 || lift < 0) throw new IllegalArgumentException("Golpe");
		}
	}
}
