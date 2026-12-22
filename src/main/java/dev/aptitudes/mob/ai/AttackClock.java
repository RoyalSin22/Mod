package dev.aptitudes.mob.ai;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * IA-1: una ejecución de un {@link TelegraphedMove} con el reloj del servidor. Puro: decide en qué fase está el ataque
 * y garantiza un único intento de golpe por objetivo dentro de la ventana activa.
 */
public final class AttackClock {
	public enum Phase { WINDUP, WARNING, ACTIVE, RECOVERY, DONE }

	private final TelegraphedMove move;
	private final long started;
	private final Set<UUID> attempted = new HashSet<>();

	public AttackClock(TelegraphedMove move, long started) {
		this.move = move;
		this.started = started;
	}

	public TelegraphedMove move() {
		return move;
	}

	public long started() {
		return started;
	}

	public int age(long now) {
		return (int) Math.max(0, Math.min(Integer.MAX_VALUE, now - started));
	}

	public Phase phase(long now) {
		var t = move.timing();
		int age = age(now);
		if (age >= t.duration()) return Phase.DONE;
		if (age > t.lastActive()) return Phase.RECOVERY;
		if (age >= t.impact()) return Phase.ACTIVE;
		return age >= t.warning() ? Phase.WARNING : Phase.WINDUP;
	}

	/** Se puede cancelar sin castigo completo mientras no se haya comprometido el golpe. */
	public boolean cancellable(long now) {
		return age(now) < move.timing().cancelBefore();
	}

	/** True solo la primera vez para cada objetivo y solo dentro de la ventana activa. */
	public boolean firstAttempt(UUID target, long now) {
		return phase(now) == Phase.ACTIVE && attempted.add(target);
	}
}
