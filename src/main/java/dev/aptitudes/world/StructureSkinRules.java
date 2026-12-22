package dev.aptitudes.world;

import java.util.Locale;
import java.util.Set;

/**
 * E1: qué «piel» (variante visual por bioma) usan el campamento y el santuario de Hoguera. Regla pura, sin Minecraft: el bioma llega como id
 * ({@code minecraft:desert}) y, para los biomas de otros mods, como indicadores de etiqueta. El mapa sale de {@code docs/PLAN_ESTRUCTURAS.md} §3.
 *
 * <p>Esta clase solo decide la piel; las paletas y la decoración de cada una llegan con la entrega de diseño de E1.</p>
 */
public final class StructureSkinRules {
	private StructureSkinRules() {
	}

	/** Pieles de E1. {@link #TEMPLADA} es la de siempre y la de cualquier bioma no listado. */
	public enum Skin {
		TEMPLADA, DESIERTO, NIEVE, PANTANO, MESA
	}

	private static final Set<String> DESERT = Set.of("desert");
	private static final Set<String> MESA = Set.of("badlands", "eroded_badlands", "wooded_badlands");
	private static final Set<String> SNOW = Set.of("snowy_plains", "snowy_taiga", "snowy_slopes", "snowy_beach", "grove", "frozen_peaks",
			"jagged_peaks", "ice_spikes", "frozen_river");
	private static final Set<String> SWAMP = Set.of("swamp", "mangrove_swamp");

	/** Etiquetas de bioma (convención {@code c:} o vanilla) que un bioma de otro mod puede llevar. */
	public record Tags(boolean desert, boolean badlands, boolean snowy, boolean swamp) {
		public static final Tags NONE = new Tags(false, false, false, false);
	}

	/** Piel por id de bioma de vanilla ({@code minecraft:swamp} o solo {@code swamp}). Otro espacio de nombres o un id desconocido: {@link Skin#TEMPLADA}. */
	public static Skin skin(String biomeId) {
		return skin(biomeId, Tags.NONE);
	}

	/**
	 * Piel por id y etiquetas. El id de vanilla manda; si no lo reconoce, deciden las etiquetas con este orden de prioridad:
	 * mesa, desierto, nieve, pantano. Sin nada de eso, {@link Skin#TEMPLADA}.
	 */
	public static Skin skin(String biomeId, Tags tags) {
		Skin byId = byId(biomeId);
		if (byId != Skin.TEMPLADA) return byId;
		if (tags == null) return Skin.TEMPLADA;
		if (tags.badlands()) return Skin.MESA;
		if (tags.desert()) return Skin.DESIERTO;
		if (tags.snowy()) return Skin.NIEVE;
		if (tags.swamp()) return Skin.PANTANO;
		return Skin.TEMPLADA;
	}

	private static Skin byId(String biomeId) {
		if (biomeId == null) return Skin.TEMPLADA;
		String id = biomeId.toLowerCase(Locale.ROOT);
		int colon = id.indexOf(':');
		if (colon >= 0) {
			if (!"minecraft".equals(id.substring(0, colon))) return Skin.TEMPLADA;
			id = id.substring(colon + 1);
		}
		if (MESA.contains(id)) return Skin.MESA;
		if (DESERT.contains(id)) return Skin.DESIERTO;
		if (SNOW.contains(id)) return Skin.NIEVE;
		if (SWAMP.contains(id)) return Skin.PANTANO;
		return Skin.TEMPLADA;
	}
}
