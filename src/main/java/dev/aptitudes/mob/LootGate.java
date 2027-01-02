package dev.aptitudes.mob;

/**
 * Criaturas cuya tabla de botín solo cae en ciertas condiciones (ECO-1). La muerte normal ({@code dropLoot}) y las
 * tiradas extra (Amenaza y Fortuna), que generan la tabla directamente, preguntan lo mismo. Puro: sin Minecraft.
 */
public interface LootGate {
	/**
	 * ¿Puede soltar su tabla de botín?
	 *
	 * @param causedByPlayer la muerte cuenta como obra de un jugador
	 * @param adminKill      muerte por {@code /kill} o por caer fuera del mundo
	 */
	boolean dropsTable(boolean causedByPlayer, boolean adminKill);

	/** Errante Velado: baja de un jugador, no administrativa y con la Niebla de la que nació todavía activa. */
	static boolean erranteDrops(boolean causedByPlayer, boolean adminKill, boolean veilAllowed) {
		return causedByPlayer && !adminKill && veilAllowed;
	}

	/** Osario Quebrado: solo los nacidos durante un evento. */
	static boolean osarioDrops(boolean eventBorn) {
		return eventBorn;
	}

	/** Una tirada extra (siempre de una baja de jugador) nunca da lo que la muerte normal no podría dar. */
	static boolean extraRollAllowed(Object mob, boolean adminKill) {
		return !(mob instanceof LootGate gate) || gate.dropsTable(true, adminKill);
	}
}
