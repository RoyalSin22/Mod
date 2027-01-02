package dev.aptitudes.logic;

import java.util.Comparator;
import java.util.List;

/**
 * ROL-1: qué recursos de nodo caben en el HUD y en qué fila. Puro, sin Minecraft.
 * Diseño en {@code docs/superpowers/specs/2026-12-28-rol1-recursos-visibles-design.md}.
 */
public final class HudResourceRules {
	/** Recursos de nodo por rol: con dos roles y sus recursos base no se pasa de las 8 entradas del paquete. */
	public static final int PER_ROLE = 3;

	/** Tipo de recurso; el orden es la prioridad cuando no caben todos. */
	public enum Kind { READY, COUNTER, TIMER, SAVE }

	/**
	 * Un recurso de nodo.
	 *
	 * @param value acumulado, segundos o 1/0 (disponible / recargando)
	 * @param max   rombos a dibujar; 0 en los tiempos
	 */
	public record Resource(Kind kind, String node, int value, int max) {
		/** Efecto preparado para el próximo uso. */
		public static Resource ready(String node) {
			return new Resource(Kind.READY, node, 1, 1);
		}

		public static Resource counter(String node, int value, int max) {
			return new Resource(Kind.COUNTER, node, value, max);
		}

		/** Segundos que quedan de una forma o ventana. */
		public static Resource timer(String node, int seconds) {
			return new Resource(Kind.TIMER, node, seconds, 0);
		}

		/** Pasiva con recarga: rombo lleno si está disponible, vacío si no. */
		public static Resource save(String node, boolean available) {
			return new Resource(Kind.SAVE, node, available ? 1 : 0, 1);
		}
	}

	private HudResourceRules() {
	}

	/** Segundos que quedan hasta {@code until}, redondeando hacia arriba; 0 si ya pasó. */
	public static int seconds(long now, long until) {
		return until <= now ? 0 : (int) ((until - now + 19) / 20);
	}

	/** Los {@link #PER_ROLE} recursos más prioritarios; sin contadores ni tiempos a cero. */
	public static List<Resource> top(List<Resource> all) {
		return all.stream()
				.filter(r -> r.value() > 0 || r.kind() == Kind.SAVE)
				.sorted(Comparator.comparing(Resource::kind))
				.limit(PER_ROLE)
				.toList();
	}

	/** Fila (0, 1…) de cada entrada de ancho {@code widths[i]} en una barra de ancho {@code available}. */
	public static int[] rows(int[] widths, int gap, int available) {
		int[] rows = new int[widths.length];
		int row = 0;
		int x = 0;
		for (int i = 0; i < widths.length; i++) {
			if (x > 0 && x + widths[i] > available) {
				row++;
				x = 0;
			}
			rows[i] = row;
			x += widths[i] + gap;
		}
		return rows;
	}
}
