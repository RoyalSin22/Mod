package dev.aptitudes.role;

import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * V103: elementos base del Chamán y su ciclo de ventaja. Puro (sin Minecraft), con pruebas; usa los ids en minúsculas de
 * {@link Element}. Las parejas de mezcla están en {@link Fusion}.
 */
public final class ElementTable {
	/** Ciclo de ventaja: cada elemento vence al siguiente y el último al primero. */
	public static final List<String> BASES = List.of("fire", "wind", "lightning", "earth", "water");
	/** Elementos avanzados, con casillas propias. Se podrán elegir en la fase 3; por ahora solo los conserva quien ya los tenía. */
	public static final List<String> ADVANCED = List.of("light", "shadow");

	public static final double STRONG = 1.20;
	public static final double WEAK = 0.85;

	private ElementTable() {
	}

	/** ¿Puede elegirse este elemento? */
	public static boolean selectable(@Nullable String element) {
		return element != null && BASES.contains(element);
	}

	public static boolean isAdvanced(@Nullable String element) {
		return element != null && ADVANCED.contains(element);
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
