package dev.aptitudes.logic;

/**
 * INT-2 (fase B): golpe cargado sin tecla nueva. Reglas puras (sin Minecraft, con JUnit en {@code ChargeRulesTest}).
 *
 * <p>Con un arma cuerpo a cuerpo, una lanza o un arma de evolución en la mano, quedarse quieto (o agachado) {@code chargeTicks}
 * ticks carga el golpe. El siguiente golpe directo con el ataque totalmente recargado es un <b>golpe cargado</b>: más daño (dentro
 * del tope combinado del mod), más postura contra élites y campeones, y rompe el escudo de un jugador que esté bloqueando. Moverse,
 * soltar el arma o recibir daño descarga el golpe. El servidor lo calcula todo con datos que ya tiene: no hay paquete del cliente.</p>
 *
 * <p>Los tiempos van en ticks del servidor; los valores de la configuración se acotan aquí.</p>
 */
public final class ChargeRules {
	/** Desplazamiento horizontal por tick (al cuadrado) por debajo del cual se considera que el jugador está quieto: 0,05 bloques. */
	public static final double STILL_SPEED_SQ = 0.05 * 0.05;
	/** Progreso de recarga del ataque vanilla a partir del cual el golpe cuenta como «totalmente cargado». */
	public static final float FULL_SWING = 0.95f;
	public static final int MIN_CHARGE_TICKS = 10;
	public static final int MAX_CHARGE_TICKS = 100;
	public static final double MAX_BONUS = 1.0;
	/** Postura extra que quita un golpe cargado a un élite o campeón (además del daño del golpe). */
	public static final double POSTURE_DAMAGE = 15;

	private ChargeRules() {}

	/** ¿Está quieto? Poco desplazamiento horizontal desde el tick anterior, o agachado (andar agachado no descarga). */
	public static boolean still(double dx, double dz, boolean sneaking) {
		return sneaking || dx * dx + dz * dz <= STILL_SPEED_SQ;
	}

	/** Ticks de carga configurados, acotados a [{@link #MIN_CHARGE_TICKS}, {@link #MAX_CHARGE_TICKS}]. */
	public static int chargeTicks(int configured) {
		return Math.max(MIN_CHARGE_TICKS, Math.min(MAX_CHARGE_TICKS, configured));
	}

	/**
	 * Carga del tick siguiente. Se pierde al soltar el arma, al recibir daño o al moverse; crece quieto y se queda en el máximo.
	 *
	 * @param charge carga actual (ticks quieto con el arma)
	 */
	public static int next(int charge, boolean holdsWeapon, boolean still, boolean hurt, int chargeTicks) {
		if (!holdsWeapon || hurt || !still) return 0;
		return Math.min(chargeTicks(chargeTicks), Math.max(0, charge) + 1);
	}

	/** ¿Está cargado? */
	public static boolean ready(int charge, int chargeTicks) {
		return charge >= chargeTicks(chargeTicks);
	}

	/** ¿Se acaba de cargar en este tick? (para avisar una sola vez). */
	public static boolean justReady(int before, int after, int chargeTicks) {
		return !ready(before, chargeTicks) && ready(after, chargeTicks);
	}

	/** ¿El golpe sale cargado? Hace falta la carga y el ataque vanilla recargado del todo en el tick anterior al golpe. */
	public static boolean charged(int charge, int chargeTicks, float swingProgressBefore) {
		return ready(charge, chargeTicks) && swingProgressBefore >= FULL_SWING;
	}

	/** Multiplicador del golpe cargado: 1 + bonificación acotada a [0, {@link #MAX_BONUS}] (NaN → sin bonificación). */
	public static float multiplier(double bonus) {
		if (Double.isNaN(bonus)) return 1f;
		return (float) (1.0 + Math.max(0.0, Math.min(MAX_BONUS, bonus)));
	}
}
