package dev.aptitudes.logic;

import dev.aptitudes.boss.GuardRules;

import java.util.HashMap;
import java.util.Map;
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

	/** Daño de postura de una parada a un élite o campeón: el mismo que el parry contra los jefes. */
	public static final double POSTURE_DAMAGE = GuardRules.PARRY_POSTURE_DAMAGE;

	/** ¿Puede esta criatura ser parada? Un golpe a distancia, un jugador (sin PvP) o un jefe no abren parada. */
	public static boolean canParry(boolean attackerIsPlayer, boolean directMelee, boolean boss) {
		return !attackerIsPlayer && directMelee && !boss;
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
		private record Mark(UUID player, long expiresAt) {}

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
			marks.put(target, new Mark(player, expiresAt));
		}

		/** ¿Está abierto para este jugador y esta criatura? */
		public boolean isOpen(UUID target, UUID player, long now) {
			Mark m = marks.get(target);
			return m != null && m.player().equals(player) && now < m.expiresAt();
		}

		/** Gasta el golpe de gracia: devuelve {@code true} una sola vez por parada. */
		public boolean consume(UUID target, UUID player, long now) {
			if (!isOpen(target, player, now)) return false;
			marks.remove(target);
			return true;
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
