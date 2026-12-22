package dev.aptitudes.logic;

/** V103: geometría de la rueda de elementos (pura, con pruebas). El sector 0 está arriba y se avanza en sentido horario. */
public final class ElementWheelRules {
	/** Dentro de este radio no se elige nada. */
	public static final double DEAD_ZONE = 12;

	private ElementWheelRules() {
	}

	/** Ángulo del centro del sector {@code index}, en radianes (0 = derecha, crece hacia abajo como la pantalla). */
	public static double angle(int index, int count) {
		return -Math.PI / 2 + 2 * Math.PI * index / count;
	}

	/** Sector bajo un punto relativo al centro, o -1 en la zona muerta. */
	public static int sector(double dx, double dy, int count) {
		if (count <= 0 || dx * dx + dy * dy < DEAD_ZONE * DEAD_ZONE) return -1;
		double step = 2 * Math.PI / count;
		return Math.floorMod((int) Math.round((Math.atan2(dy, dx) + Math.PI / 2) / step), count);
	}
}
