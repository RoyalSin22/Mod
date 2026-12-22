package dev.aptitudes.logic;

import java.util.List;

/**
 * V98: reglas puras de las posturas de combate (piloto con Bersérker, Lancero, Monje y Mago; EST-1: los demás roles,
 * con seis plantillas y mecánica propia, diseño en {@code docs/EST1_POSTURAS.md}). La postura se muestra mientras el jugador
 * sostiene el arma del rol y está «en combate» (acaba de golpear, de recibir daño o hay un enemigo cerca), y se mantiene {@link #HOLD_TICKS}
 * ticks tras el último motivo para que no parpadee. Nunca se muestra corriendo, nadando, planeando, montado, durmiendo, trepando,
 * usando un objeto ni muerto: ahí manda la locomoción vanilla. La precedencia completa (muerte &gt; reacción &gt; habilidad &gt; postura &gt;
 * locomoción) la da la prioridad de las capas de animación ({@code PlayerAnims}); estas reglas solo deciden «postura sí o no».
 */
public final class StanceRules {
	/** Ticks que se mantiene la postura tras el último motivo de combate (3 s). */
	public static final int HOLD_TICKS = 60;

	/**
	 * EST-1: plantillas de postura. Cada una tiene su pose (generador) y su mecánica ({@link #effects}). Solo se añaden valores al
	 * final.
	 */
	public enum Template { LIGHT_BLADE, BLADE_GUARD, HEAVY, ARCANE_FOCUS, MARKSMAN, SUPPORT }

	/**
	 * Una postura por rol (V98: los cuatro pilotos; EST-1: los demás; el Chamán, tras su rediseño V103). El nombre es la
	 * clave del rol en mayúsculas ({@link #forRole}). Es un enum solo de juego, no se guarda: se pueden añadir valores al final.
	 */
	public enum Stance {
		BERSERKER(PlayerAnimIds.STANCE_BERSERKER, Template.HEAVY),
		LANCER(PlayerAnimIds.STANCE_LANCER, Template.BLADE_GUARD),
		MONK(PlayerAnimIds.STANCE_MONK, Template.LIGHT_BLADE),
		MAGE(PlayerAnimIds.STANCE_MAGE, Template.ARCANE_FOCUS),
		ASSASSIN(PlayerAnimIds.STANCE_ASSASSIN, Template.LIGHT_BLADE),
		HUNTER(PlayerAnimIds.STANCE_HUNTER, Template.LIGHT_BLADE),
		SHAPESHIFTER(PlayerAnimIds.STANCE_SHAPESHIFTER, Template.LIGHT_BLADE),
		SWORDSMAN(PlayerAnimIds.STANCE_SWORDSMAN, Template.BLADE_GUARD),
		PALADIN(PlayerAnimIds.STANCE_PALADIN, Template.HEAVY),
		ENGINEER(PlayerAnimIds.STANCE_ENGINEER, Template.HEAVY),
		NECROMANCER(PlayerAnimIds.STANCE_NECROMANCER, Template.ARCANE_FOCUS),
		DRUID(PlayerAnimIds.STANCE_DRUID, Template.ARCANE_FOCUS),
		WARLOCK(PlayerAnimIds.STANCE_WARLOCK, Template.ARCANE_FOCUS),
		WEAPON_SUMMONER(PlayerAnimIds.STANCE_WEAPON_SUMMONER, Template.ARCANE_FOCUS),
		GUNSLINGER(PlayerAnimIds.STANCE_GUNSLINGER, Template.MARKSMAN),
		HERBALIST(PlayerAnimIds.STANCE_HERBALIST, Template.SUPPORT),
		MERCHANT(PlayerAnimIds.STANCE_MERCHANT, Template.SUPPORT),
		BARD(PlayerAnimIds.STANCE_BARD, Template.SUPPORT),
		TAMER(PlayerAnimIds.STANCE_TAMER, Template.SUPPORT),
		/** EST-1, tras el rediseño V103: el Chamán (clave {@code elementalist}) con su orbe. */
		ELEMENTALIST(PlayerAnimIds.STANCE_ELEMENTALIST, Template.ARCANE_FOCUS);

		private final String animation;
		private final Template template;

		Stance(String animation, Template template) {
			this.animation = animation;
			this.template = template;
		}

		public String animation() {
			return animation;
		}

		public Template template() {
			return template;
		}
	}

	/** Postura de un rol por su clave ({@code Role.key()}), o {@code null} si no la tiene. */
	public static Stance forRole(String roleKey) {
		if (roleKey == null) return null;
		for (Stance s : Stance.values()) if (s.name().equalsIgnoreCase(roleKey)) return s;
		return null;
	}

	/** EST-1: en qué fase está la mecánica de la postura. */
	public enum Phase { NONE, COMBAT, IDLE }

	/**
	 * Fase de la mecánica. Sin el arma del rol principal en la mano, nada; con ella, en combate mientras dure la cuenta atrás y fuera
	 * de combate el resto del tiempo. A diferencia de la postura visual, los estados bloqueados (correr, nadar…) no la quitan: así
	 * no se puede esprintar para librarse de la contrapartida.
	 */
	public static Phase phase(boolean holdsOwnWeapon, boolean dead, int timer) {
		if (!holdsOwnWeapon || dead) return Phase.NONE;
		return timer > 0 ? Phase.COMBAT : Phase.IDLE;
	}

	/** Lo que modifica una postura. Solo se añaden valores al final. */
	public enum Stat {
		/** Velocidad de ataque (multiplicador del total). */ ATTACK_SPEED,
		/** Armadura (puntos). */ ARMOR,
		/** Velocidad agachado (multiplicador de la base). */ SNEAK_SPEED,
		/** Alcance contra entidades (bloques). */ ENTITY_REACH,
		/** Velocidad de movimiento (multiplicador del total). */ MOVE_SPEED,
		/** Altura de caída sin daño (bloques). */ SAFE_FALL,
		/** Resistencia al empuje (0–1). */ KNOCKBACK_RESIST,
		/** Velocidad de minado (multiplicador de la base). */ BREAK_SPEED,
		/** Suerte (puntos). */ LUCK,
		/** Regeneración de energía (fracción extra). */ ENERGY_REGEN,
		/** Curación que hace el jugador (fracción extra). */ HEALING,
		/** Daño cuerpo a cuerpo (fracción extra; negativa es penalización). */ MELEE_DAMAGE
	}

	/** Un efecto: qué cambia y cuánto (fracción o puntos según {@link Stat}). */
	public record Effect(Stat stat, double amount) {}

	private static final java.util.Map<Template, List<Effect>> COMBAT = new java.util.EnumMap<>(Template.class);
	private static final java.util.Map<Template, List<Effect>> IDLE = new java.util.EnumMap<>(Template.class);

	static {
		// Cifras aprobadas por el autor (EST-1, 2026-12-22): ventaja y contrapartida en postura; un efecto fuera de combate.
		COMBAT.put(Template.LIGHT_BLADE, List.of(new Effect(Stat.ATTACK_SPEED, 0.08), new Effect(Stat.ARMOR, -2)));
		IDLE.put(Template.LIGHT_BLADE, List.of(new Effect(Stat.SNEAK_SPEED, 0.20)));
		COMBAT.put(Template.BLADE_GUARD, List.of(new Effect(Stat.ENTITY_REACH, 0.5), new Effect(Stat.MOVE_SPEED, -0.05)));
		IDLE.put(Template.BLADE_GUARD, List.of(new Effect(Stat.SAFE_FALL, 2)));
		COMBAT.put(Template.HEAVY, List.of(new Effect(Stat.KNOCKBACK_RESIST, 0.20), new Effect(Stat.ARMOR, 1),
				new Effect(Stat.MOVE_SPEED, -0.06)));
		IDLE.put(Template.HEAVY, List.of(new Effect(Stat.BREAK_SPEED, 0.10)));
		COMBAT.put(Template.ARCANE_FOCUS, List.of(new Effect(Stat.ENERGY_REGEN, 0.10), new Effect(Stat.ARMOR, -2)));
		IDLE.put(Template.ARCANE_FOCUS, List.of(new Effect(Stat.ENERGY_REGEN, 0.25)));
		COMBAT.put(Template.MARKSMAN, List.of(new Effect(Stat.MOVE_SPEED, 0.05), new Effect(Stat.ARMOR, -2)));
		IDLE.put(Template.MARKSMAN, List.of(new Effect(Stat.ENERGY_REGEN, 0.10)));
		COMBAT.put(Template.SUPPORT, List.of(new Effect(Stat.HEALING, 0.10), new Effect(Stat.MELEE_DAMAGE, -0.05)));
		IDLE.put(Template.SUPPORT, List.of(new Effect(Stat.LUCK, 1)));
	}

	/** Efectos de una plantilla en una fase (vacío en {@link Phase#NONE}). Cada {@link Stat} aparece como mucho una vez. */
	public static List<Effect> effects(Template template, Phase phase) {
		if (template == null || phase == null) return List.of();
		return switch (phase) {
			case COMBAT -> COMBAT.getOrDefault(template, List.of());
			case IDLE -> IDLE.getOrDefault(template, List.of());
			case NONE -> List.of();
		};
	}

	/** Cantidad de {@code stat} en esa plantilla y fase (0 si no la toca). */
	public static double amount(Template template, Phase phase, Stat stat) {
		for (Effect e : effects(template, phase)) if (e.stat() == stat) return e.amount();
		return 0;
	}

	/** Multiplicador {@code 1 + cantidad} para las estadísticas en fracción (energía, curación, daño), nunca menor que 0. */
	public static double multiplier(Template template, Phase phase, Stat stat) {
		return Math.max(0, 1 + amount(template, phase, stat));
	}

	private StanceRules() {
	}

	/** Cuenta atrás tras un tick: vuelve a {@link #HOLD_TICKS} si hay motivo de combate y, si no, baja de uno en uno hasta 0. */
	public static int nextTimer(int timer, boolean engaged) {
		return engaged ? HOLD_TICKS : Math.max(0, timer - 1);
	}

	/**
	 * ¿Se muestra la postura?
	 *
	 * @param timer cuenta atrás actual (ver {@link #nextTimer})
	 * @param holdsWeapon sostiene el arma del rol en la mano principal
	 * @param blocked cualquiera de los estados que impiden la postura (ver {@link #blocked})
	 */
	public static boolean active(int timer, boolean holdsWeapon, boolean blocked) {
		return holdsWeapon && !blocked && timer > 0;
	}

	/** Estados en los que manda la locomoción o la acción vanilla. */
	public static boolean blocked(boolean sprinting, boolean swimming, boolean gliding, boolean riding, boolean sleeping,
								  boolean climbing, boolean usingItem, boolean dead) {
		return sprinting || swimming || gliding || riding || sleeping || climbing || usingItem || dead;
	}
}
