package dev.aptitudes.ability;

/**
 * V103 (fase 4): cifras de la Técnica, el Tótem, la Forma, la Guarda, la Reacción y las supremas del Chamán. Lógica pura (sin Minecraft), con
 * pruebas; la usan {@link ElementArts} y {@link ElementForm}. El daño de la Técnica se multiplica por {@code extraSkillDamageScale}.
 */
public final class ElementArtsRules {
	public static final int SECOND = 20;
	/** Nivel de afinidad que pide la Técnica elemental. */
	public static final int TECHNIQUE_LEVEL = 3;

	// Técnica: Supernova (Fuego)
	public static final int NOVA_DELAY_TICKS = 20;
	public static final double NOVA_RADIUS = 7;
	public static final float NOVA_DAMAGE = 18;
	public static final int NOVA_BURN_SECONDS = 6;
	// Océano (Agua)
	public static final double WAVE_LENGTH = 10;
	public static final double WAVE_HALF_WIDTH = 3;
	public static final float WAVE_DAMAGE = 10;
	public static final float WAVE_HEAL = 6;
	// Huracán (Viento)
	public static final int HURRICANE_PULSES = 4;
	public static final double HURRICANE_RADIUS = 7;
	public static final float HURRICANE_DAMAGE = 3;
	// Tormenta (Rayo)
	public static final int STORM_BOLTS = 8;
	public static final int STORM_INTERVAL_TICKS = 10;
	public static final double STORM_RADIUS = 10;
	public static final float STORM_DAMAGE = 5;
	// Gea (Tierra)
	public static final double GAIA_RADIUS = 8;
	public static final float GAIA_DAMAGE = 10;
	public static final int GAIA_ROOT_TICKS = 40;
	public static final int GAIA_ABSORPTION_TICKS = 160;
	// Sol (Luz)
	public static final int SUN_PULSES = 6;
	public static final double SUN_RADIUS = 8;
	public static final float SUN_DAMAGE = 3;
	public static final float SUN_HEAL = 1;
	// Vacío (Sombra)
	public static final double VOID_RANGE = 16;
	public static final int VOID_PULSES = 5;
	public static final double VOID_RADIUS = 4;
	public static final float VOID_DAMAGE = 3;

	// Tótem
	public static final double TOTEM_SUPPORT_RADIUS = 6;
	public static final float TOTEM_HEAL = 1;
	public static final double TOTEM_PUSH_RADIUS = 4;
	public static final float TOTEM_PUSH_DAMAGE = 1;
	public static final int TOTEM_CHAIN_TARGETS = 2;
	public static final float TOTEM_CHAIN_DAMAGE = 0.6f;
	public static final double TOTEM_ARMOR = 2;
	/** Dura algo más que el pulso para no parpadear entre uno y otro. */
	public static final int TOTEM_ARMOR_TICKS = 30;

	// Forma
	public static final int FORM_BURN_SECONDS = 3;
	public static final int FORM_HEAL_TICKS = 40;
	public static final float FORM_JUMP_CHANCE = 0.25f;
	public static final double FORM_JUMP_RADIUS = 4;
	public static final float FORM_JUMP_DAMAGE = 3;
	public static final double FORM_EARTH_SPEED = -0.15;
	public static final double FORM_LIGHT_RADIUS = 6;
	public static final float FORM_DODGE_CHANCE = 0.15f;

	// Reacción elemental
	public static final int REACTION_TICKS = 100;
	public static final int REACTION_COOLDOWN_TICKS = 240;

	// Supremas
	public static final double RAY_RANGE = 24;
	public static final double RAY_WIDTH = 1.5;
	public static final float RAY_DAMAGE = 24;
	public static final double SUPREME_RADIUS = 10;
	public static final int FLOOD_PULSES = 8;
	public static final float FLOOD_DAMAGE = 3;
	public static final float FLOOD_BOLT_DAMAGE = 4;
	public static final float FLOOD_HEAL = 1;
	public static final int DUALITY_PULSES = 6;
	public static final float DUALITY_DAMAGE = 3;
	public static final float DUALITY_BURST = 10;
	public static final float DUALITY_HEAL_SHARE = 0.5f;
	/** Tope de curación de Dualidad por aliado y pulso: sin él, en solitario contra muchos enemigos cura demasiado. */
	public static final float DUALITY_HEAL_CAP = 4f;

	/** Huracán: velocidad horizontal hacia el lanzador según la distancia horizontal; muy cerca, 0 (ni empuja ni se pasa). */
	public static double hurricanePull(double distance) {
		return distance < 1.5 ? 0 : Math.min(0.9, 0.2 * distance);
	}

	/** De qué viene un golpe, para la Guarda. */
	public enum Threat { FIRE, COLD_OR_MAGIC, PROJECTILE, LIGHTNING_OR_BLAST, MELEE, WITHER_OR_POISON, BACKSTAB }

	private ElementArtsRules() {
	}

	/** Contra qué protege la Guarda con ese elemento activo ({@code null} si no protege de nada). */
	public static Threat guarded(String element) {
		return switch (element) {
			case "fire" -> Threat.FIRE;
			case "water" -> Threat.COLD_OR_MAGIC;
			case "wind" -> Threat.PROJECTILE;
			case "lightning" -> Threat.LIGHTNING_OR_BLAST;
			case "earth" -> Threat.MELEE;
			case "light" -> Threat.WITHER_OR_POISON;
			case "shadow" -> Threat.BACKSTAB;
			default -> null;
		};
	}

	/** Parte del daño que pasa con la Guarda. Los golpes corrientes se reducen la mitad que los poco comunes. */
	public static float guard(Threat threat, int rank) {
		boolean common = threat == Threat.PROJECTILE || threat == Threat.MELEE || threat == Threat.BACKSTAB;
		return Math.max(0.1f, 1f - (common ? 0.1f : 0.2f) * Math.max(0, rank));
	}

	public static boolean reactionReady(long now, long readyAt) {
		return now >= readyAt;
	}

	/** Curación de Dualidad para cada aliado con el daño hecho en ese pulso, hasta {@link #DUALITY_HEAL_CAP}. */
	public static float dualityHeal(float dealt, int allies) {
		return allies <= 0 || dealt <= 0 ? 0 : Math.min(DUALITY_HEAL_CAP, dealt * DUALITY_HEAL_SHARE / allies);
	}

	/**
	 * Si un efecto activo se puede atribuir a la Forma y quitarse al cortarla: es ambiental (una poción no lo es), de la misma potencia y no
	 * dura más que lo que le quedaba a la Forma (con un margen de 2 ticks). Una duración negativa es infinita.
	 */
	public static boolean grantedByForm(boolean ambient, int amplifier, int expected, int duration, long remaining) {
		return ambient && amplifier == expected && duration >= 0 && duration <= remaining + 2;
	}
}
