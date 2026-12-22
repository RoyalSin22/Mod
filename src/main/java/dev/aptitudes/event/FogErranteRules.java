package dev.aptitudes.event;

import java.util.UUID;

/** Reglas de origen y retirada de los Errantes de Niebla. */
public final class FogErranteRules {
	public static final int MAX_DELAY = 120;
	static final int MAX_REMOVALS_PER_TICK = 8;

	private FogErranteRules() {}

	static boolean belongsToSession(UUID origin, UUID active, boolean overworld) {
		return overworld && origin != null && origin.equals(active);
	}

	static boolean eventOwned(UUID origin, boolean legacyTag) {
		return origin != null || legacyTag;
	}

	static long removalAt(UUID entity, long closedAt) {
		return closedAt + 20 + Math.floorMod(entity.hashCode(), MAX_DELAY - 20 + 1);
	}

	/** GEN-2: margen mínimo (ticks) entre ver el sol y disolverse; el resto del retraso sale de {@link #dawnRemovalAt}. */
	public static final int DAWN_MIN_DELAY = 20;

	/**
	 * GEN-2: ¿se disuelve al alba este Errante? Solo los naturales: los de la Niebla tienen su retirada, los del Gran Osario
	 * los retira su jefe. Se disuelve cuando es de día y está bajo el cielo abierto (como arde un zombi); bajo los árboles,
	 * en cuevas o en la Cripta sigue.
	 */
	public static boolean dissolvesAtDawn(boolean eventOwned, boolean bossAdd, boolean retiring, boolean day, boolean skyVisible) {
		return !eventOwned && !bossAdd && !retiring && day && skyVisible;
	}

	/** GEN-2: ¿lo retira el propio Errante (natural) o la Niebla ({@code WorldEventManager})? */
	public static boolean selfRetires(boolean eventOwned) {
		return !eventOwned;
	}

	/** GEN-2: tick en que se disuelve, con un desfase propio por Errante para que no se vayan todos a la vez. */
	public static long dawnRemovalAt(UUID entity, long now) {
		return now + DAWN_MIN_DELAY + Math.floorMod(entity.hashCode(), MAX_DELAY - DAWN_MIN_DELAY + 1);
	}

	public static boolean eligibleLoot(UUID origin, UUID active, boolean overworld, boolean retiring) {
		return !retiring && belongsToSession(origin, active, overworld);
	}
}
