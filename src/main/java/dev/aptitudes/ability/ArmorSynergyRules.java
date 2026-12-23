package dev.aptitudes.ability;

/**
 * Sinergia Y4 (armadura y senda): cuándo hay que tocar el modificador de atributo y cuándo avisar. Pura.
 *
 * <p>FIX-07: el bono se revisa cada segundo para seguir a la armadura puesta. Solo se reescribe el modificador si cambia
 * y solo se avisa al activarse, para no enviar partículas y paquetes sin parar mientras se lleva el set.</p>
 */
public final class ArmorSynergyRules {
	private ArmorSynergyRules() {
	}

	/** Valor del modificador para un multiplicador de sinergia (1,10 → +0,10); 0 = sin modificador. */
	public static double modifierValue(float bonus) {
		return bonus > 1.0f ? bonus - 1.0 : 0.0;
	}

	/** ¿Hay que reescribir el modificador? {@code current} es el valor puesto ahora (0 si no hay). */
	public static boolean needsUpdate(double current, double wanted) {
		return Double.compare(current, wanted) != 0;
	}

	/**
	 * ¿Hay que registrar la sinergia? Al pasar de inactiva a activa, o si está activa pero aún no consta en esta sesión: el
	 * modificador se guarda con el jugador y al reconectar ya está puesto.
	 */
	public static boolean shouldMark(double current, double wanted, boolean markedThisSession) {
		return wanted > 0.0 && (current <= 0.0 || !markedThisSession);
	}
}
