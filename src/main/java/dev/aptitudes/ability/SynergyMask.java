package dev.aptitudes.ability;

/**
 * v65 C5: máscara de las sinergias activadas en una sesión. Pura. La posición 2 (Y3, elementos y runas) se retiró con las
 * runas: su hueco se conserva para que Y4 e Y5 no cambien de número ni de posición.
 */
public final class SynergyMask {
	/** Posiciones de la máscara, incluida la retirada. */
	public static final int SLOTS = 5;
	/** Posición retirada (Y3). */
	public static final int RETIRED = 2;
	/** Sinergias que existen y cuentan para «Sinergista». */
	public static final int COUNT = SLOTS - 1;
	public static final int FULL = ((1 << SLOTS) - 1) & ~(1 << RETIRED);

	private SynergyMask() {
	}

	public static boolean valid(int index) {
		return index >= 0 && index < SLOTS && index != RETIRED;
	}

	public static int add(int mask, int index) {
		return valid(index) ? mask | (1 << index) : mask;
	}

	public static boolean complete(int mask) {
		return (mask & FULL) == FULL;
	}

	public static int count(int mask) {
		return Integer.bitCount(mask & FULL);
	}

	public static boolean has(int mask, int index) {
		return valid(index) && (mask & (1 << index)) != 0;
	}
}
