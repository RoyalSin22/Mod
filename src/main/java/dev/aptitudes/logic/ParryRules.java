package dev.aptitudes.logic;

import dev.aptitudes.boss.AttackTags;
import dev.aptitudes.boss.GuardRules;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * C7 · S3 Parada y contraataque: reglas puras (sin Minecraft, con JUnit en {@code ParryRulesTest}).
 *
 * <p>Una <b>parada</b> es un golpe cuerpo a cuerpo de una criatura que el jugador bloquea con el escudo dentro de la
 * ventana de {@link GuardRules#PERFECT_WINDOW_TICKS} ticks desde que lo levantó (la misma «guardia perfecta» que usan los
 * jefes: una sola definición). Aturde al atacante y abre un <b>golpe de gracia</b>: el siguiente golpe directo del mismo
 * jugador a esa criatura, dentro de un plazo, hace daño extra. Solo afecta a criaturas: nunca a jugadores (sin PvP) ni a
 * jefes y campeones, que ya tienen su propio sistema de postura.</p>
 *
 * <p>Tiempos en ticks del servidor; los cálculos con valores de la configuración van en {@code long}.</p>
 */
public final class ParryRules {
	public static final int MAX_STUN_TICKS = 200;
	public static final int MIN_FINISHER_TICKS = 10;
	public static final int MAX_FINISHER_TICKS = 200;
	public static final double MIN_MULTIPLIER = 1.0;
	public static final double MAX_MULTIPLIER = 4.0;
	/**
	 * INT-2: tras un aturdimiento, ticks en los que la misma criatura no puede volver a aturdirse (3 s), contados desde que
	 * acaba el aturdimiento. Evita que uno o varios jugadores la encadenen sin fin. La parada sigue abriendo el golpe de
	 * gracia durante la inmunidad; solo se omite el aturdimiento. Provisional: validar en partida.
	 */
	public static final int STUN_IMMUNITY_TICKS = 60;
	/** INT-2 (fase A): ticks máximos de la parada tardía tras la ventana perfecta (límite de {@code parryLateTicks}). */
	public static final int MAX_LATE_TICKS = 10;
	/**
	 * INT-2: un jugador parado en PvP (solo si su grupo o el servidor permiten el daño entre ellos) queda frenado como mucho 1 s, aunque
	 * {@code parryStunTicks} sea mayor: contra un jugador, 2 s inmóvil es una ejecución segura.
	 */
	public static final int PVP_MAX_STUN_TICKS = 20;

	/** Momento del bloqueo respecto a la ventana de guardia perfecta. */
	public enum Timing {
		/** Dentro de {@link GuardRules#PERFECT_WINDOW_TICKS}: parada completa. */
		PERFECT,
		/** Justo después (hasta {@code parryLateTicks} más): solo abre un golpe de gracia reducido, sin aturdir ni quitar postura. */
		LATE,
		/** Fuera de tiempo: bloqueo normal del escudo. */
		NONE
	}

	private ParryRules() {}

	/** ¿Cuenta como parada el bloqueo hecho {@code ticksSinceRaised} ticks después de levantar el escudo? */
	public static boolean inWindow(int ticksSinceRaised) {
		return ticksSinceRaised >= 0 && ticksSinceRaised <= GuardRules.PERFECT_WINDOW_TICKS;
	}

	/** Qué le hace la parada a la criatura. */
	public enum Response {
		/** Criatura normal: aturdimiento (con inmunidad posterior) y golpe de gracia. */
		STUN,
		/** Élite o campeón: daño de postura ({@link #POSTURE_DAMAGE}) y golpe de gracia; sin aturdimiento directo. */
		POSTURE
	}

	/** Valor {@code power} del efecto {@code FxIds.PARRY}: 0 = aturdimiento, 1 = postura (el cliente cambia el color del destello). */
	public static float fxPower(Response response) {
		return response == Response.POSTURE ? 1f : 0f;
	}

	/** Valor {@code power} del efecto {@code FxIds.PARRY} para una parada tardía (el cliente la dibuja más pequeña y plateada). */
	public static final float FX_LATE = 2f;

	/** Daño de postura de una parada a un élite o campeón: el mismo que el parry contra los jefes. */
	public static final double POSTURE_DAMAGE = GuardRules.PARRY_POSTURE_DAMAGE;

	/**
	 * INT-2 (fase D): ¿se puede parar este golpe según sus etiquetas? Sin etiquetas (o solo {@code NORMAL}) vale la regla
	 * general; con etiquetas, solo un ataque {@code PARRYABLE} y no {@code UNBLOCKABLE} (misma regla que los jefes en
	 * {@link GuardRules}).
	 *
	 * @param tags etiquetas del ataque avisado que golpeó, o {@code null} si no viene de uno
	 */
	public static boolean parryableStrike(Set<AttackTags.Tag> tags) {
		if (tags == null || tags.isEmpty() || tags.equals(Set.of(AttackTags.Tag.NORMAL))) return true;
		return AttackTags.parryable(tags);
	}

	/** INT-2 (fase D): un ataque {@code UNBLOCKABLE} atraviesa el escudo. */
	public static boolean bypassesShield(Set<AttackTags.Tag> tags) {
		return tags != null && !AttackTags.blockable(tags);
	}

	/** Aviso de un ataque avisado (INT-2, fase D, decisión D2): dorado se para, rojo se esquiva. */
	public enum Cue { NONE, PARRY, DODGE }

	/** Color del aviso: rojo si atraviesa el escudo, dorado si está marcado como parable, ninguno si no lleva etiquetas. */
	public static Cue cue(Set<AttackTags.Tag> tags) {
		if (bypassesShield(tags)) return Cue.DODGE;
		return tags != null && AttackTags.parryable(tags) ? Cue.PARRY : Cue.NONE;
	}

	/**
	 * ¿Se puede parar este golpe? Un golpe a distancia o de un jefe no abre parada; el de un jugador, solo si la parada en PvP está
	 * activada ({@code parryPvp}). Que el daño entre esos dos jugadores esté permitido (grupo con fuego amigo, PvP del servidor) ya lo ha
	 * decidido el juego antes: si no lo estuviera, el golpe no llegaría al escudo.
	 */
	public static boolean canParry(boolean attackerIsPlayer, boolean pvpParry, boolean directMelee, boolean boss) {
		return directMelee && !boss && (!attackerIsPlayer || pvpParry);
	}

	/** Momento del bloqueo: perfecto, tardío ({@code lateTicks} acotado a [0, {@link #MAX_LATE_TICKS}]) o ninguno. */
	public static Timing timing(int ticksSinceRaised, int lateTicks) {
		if (inWindow(ticksSinceRaised)) return Timing.PERFECT;
		int late = Math.max(0, Math.min(MAX_LATE_TICKS, lateTicks));
		return ticksSinceRaised > GuardRules.PERFECT_WINDOW_TICKS && ticksSinceRaised <= GuardRules.PERFECT_WINDOW_TICKS + late
				? Timing.LATE : Timing.NONE;
	}

	/** Ticks de aturdimiento: los configurados (acotados), y como mucho {@link #PVP_MAX_STUN_TICKS} contra un jugador. */
	public static int stunTicks(int configured, boolean againstPlayer) {
		int ticks = Math.max(0, Math.min(MAX_STUN_TICKS, configured));
		return againstPlayer ? Math.min(PVP_MAX_STUN_TICKS, ticks) : ticks;
	}

	/** Multiplicador del golpe de gracia tras una parada tardía: la mitad del extra (×1,5 → ×1,25). */
	public static float lateFinisherMultiplier(double configured) {
		return 1f + (finisherMultiplier(configured) - 1f) / 2f;
	}

	/** INT-2: élites y campeones (los campeones también llevan la etiqueta de élite) pierden postura; el resto se aturde. */
	public static Response response(boolean eliteOrChampion) {
		return eliteOrChampion ? Response.POSTURE : Response.STUN;
	}

	/**
	 * Multiplicador del golpe de gracia, acotado a [1, 4] por seguridad ante una configuración absurda (NaN → 1). Desde
	 * INT-2 se aplica dentro del multiplicador combinado de {@code RolePassives.modifyOutgoingDamage}, así que también lo
	 * limita el tope {@code maxDamageMultiplier}.
	 */
	public static float finisherMultiplier(double configured) {
		if (Double.isNaN(configured)) return 1.0f; // Math.min/max propagan NaN y el daño sería NaN
		return (float) Math.max(MIN_MULTIPLIER, Math.min(MAX_MULTIPLIER, configured));
	}

	/** Daño del golpe de gracia por sí solo (sin el resto de multiplicadores ni el tope). */
	public static float finisherDamage(float amount, double multiplier) {
		return amount * finisherMultiplier(multiplier);
	}

	/** Tick en el que caduca el golpe de gracia (long: la duración viene de la configuración). */
	public static long expiresAt(long now, int finisherTicks) {
		return now + Math.max(MIN_FINISHER_TICKS, Math.min(MAX_FINISHER_TICKS, (long) finisherTicks));
	}

	/** Fin de la inmunidad de un aturdimiento que empieza en {@code now} y dura {@code stunTicks} (acotado a [0, MAX]). */
	public static long immuneUntil(long now, int stunTicks) {
		return now + Math.max(0, Math.min(MAX_STUN_TICKS, (long) stunTicks)) + STUN_IMMUNITY_TICKS;
	}

	/**
	 * Golpes de gracia abiertos (criatura → jugador que puede asestarlo y tick de caducidad) e inmunidad al aturdimiento
	 * (criatura → primer tick en que se puede volver a aturdir).
	 */
	public static final class Book {
		private record Mark(UUID player, long expiresAt, boolean late) {}

		private final Map<UUID, Mark> marks = new HashMap<>();
		/** Aturdimiento anotado: primer tick sin aturdir y primer tick en que se puede volver a aturdir. */
		private record Stun(long stunnedUntil, long immuneUntil) {}

		private final Map<UUID, Stun> stuns = new HashMap<>();

		/** ¿Se puede aturdir ahora a {@code target}? No mientras siga aturdida o dentro de su inmunidad posterior. */
		public boolean canStun(UUID target, long now) {
			Stun s = stuns.get(target);
			return s == null || now >= s.immuneUntil();
		}

		/**
		 * INT-2 (fase A): ¿sigue aturdida {@code target}? Mientras lo esté, sus golpes cuerpo a cuerpo no llegan (la Debilidad
		 * reduce el daño, pero no cancela el golpe ni sus efectos).
		 */
		public boolean isStunned(UUID target, long now) {
			Stun s = stuns.get(target);
			return s != null && now < s.stunnedUntil();
		}

		/** Anota un aturdimiento de {@code target} que empieza en {@code now} y dura {@code stunTicks} (acotado a [0, MAX]). */
		public void markStunned(UUID target, long now, int stunTicks) {
			long ticks = Math.max(0, Math.min(MAX_STUN_TICKS, (long) stunTicks));
			stuns.put(target, new Stun(now + ticks, immuneUntil(now, stunTicks)));
		}

		/** Abre (o renueva) el golpe de gracia sobre {@code target} para {@code player}. */
		public void open(UUID target, UUID player, long expiresAt) {
			open(target, player, expiresAt, false);
		}

		/** Abre el golpe de gracia; {@code late} = tras una parada tardía (multiplicador reducido). */
		public void open(UUID target, UUID player, long expiresAt, boolean late) {
			marks.put(target, new Mark(player, expiresAt, late));
		}

		/** ¿Está abierto para este jugador y esta criatura? */
		public boolean isOpen(UUID target, UUID player, long now) {
			Mark m = marks.get(target);
			return m != null && m.player().equals(player) && now < m.expiresAt();
		}

		/** Gasta el golpe de gracia: devuelve {@code true} una sola vez por parada. */
		public boolean consume(UUID target, UUID player, long now) {
			return consumeTiming(target, player, now) != Timing.NONE;
		}

		/** Gasta el golpe de gracia y dice de qué parada venía ({@link Timing#NONE} si no había ninguno abierto). */
		public Timing consumeTiming(UUID target, UUID player, long now) {
			if (!isOpen(target, player, now)) return Timing.NONE;
			Mark m = marks.remove(target);
			return m.late() ? Timing.LATE : Timing.PERFECT;
		}

		public void forget(UUID target) {
			marks.remove(target);
			stuns.remove(target);
		}

		/** Borra los caducados; se llama de vez en cuando para que el mapa no crezca. */
		public void prune(long now) {
			marks.values().removeIf(m -> now >= m.expiresAt());
			stuns.values().removeIf(st -> now >= st.immuneUntil());
		}

		public void clear() {
			marks.clear();
			stuns.clear();
		}

		/** Golpes de gracia abiertos. */
		public int size() {
			return marks.size();
		}

		/** Criaturas con inmunidad al aturdimiento anotada. */
		public int immuneCount() {
			return stuns.size();
		}
	}
}
