package dev.aptitudes.role;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * V103: elementos del Chamán y ciclo de ventaja de los cinco base. Puro (sin Minecraft), con pruebas; usa los ids en minúsculas de
 * {@link Element}. Las parejas de mezcla están en {@link Fusion}.
 */
public final class ElementTable {
	/** Ciclo de ventaja: cada elemento vence al siguiente y el último al primero. */
	public static final List<String> BASES = List.of("fire", "wind", "lightning", "earth", "water");
	/** Elementos avanzados, con casillas propias. Neutros en el ciclo de ventaja. */
	public static final List<String> ADVANCED = List.of("light", "shadow");

	/** Colores de los niveles 2 y 3; el del nivel 1 es el de {@link Element}. */
	private static final Map<String, int[]> LEVEL_COLORS = Map.of(
			"fire", new int[]{0xFF3D00, 0xFFD180},
			"light", new int[]{0xFFE082, 0xFFB300},
			"shadow", new int[]{0x7B1FA2, 0x5C6BC0},
			"water", new int[]{0x00BCD4, 0x3D5AFE},
			"wind", new int[]{0xA7FFEB, 0x80CBC4},
			"lightning", new int[]{0xFFD600, 0xB388FF},
			"earth", new int[]{0xB0702F, 0x7CB342});

	public static final double STRONG = 1.20;
	public static final double WEAK = 0.85;

	private ElementTable() {
	}

	/** ¿Puede elegirse este elemento? */
	public static boolean selectable(@Nullable String element) {
		return element != null && (BASES.contains(element) || ADVANCED.contains(element));
	}

	public static boolean isAdvanced(@Nullable String element) {
		return element != null && ADVANCED.contains(element);
	}

	/** Color de {@code element} a ese nivel de afinidad; {@code base} si no evoluciona. */
	public static int color(String element, int level, int base) {
		int[] colors = LEVEL_COLORS.get(element);
		return colors == null || level <= 1 ? base : colors[Math.min(level, AffinityRules.MAX_LEVEL) - 2];
	}

	private static boolean beats(String attacker, String defender) {
		int i = BASES.indexOf(attacker);
		return i >= 0 && BASES.get((i + 1) % BASES.size()).equals(defender);
	}

	/** Multiplicador del daño de {@code attacker} contra una criatura del elemento {@code defender} ({@code null} = neutra). */
	public static double multiplier(@Nullable String attacker, @Nullable String defender) {
		if (attacker == null || defender == null) return 1;
		return beats(attacker, defender) ? STRONG : beats(defender, attacker) ? WEAK : 1;
	}

	/** Una fusión pega con la media de sus dos bases. */
	public static double multiplier(Fusion fusion, @Nullable String defender) {
		return (multiplier(fusion.first(), defender) + multiplier(fusion.second(), defender)) / 2;
	}
}
