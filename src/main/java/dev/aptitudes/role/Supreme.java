package dev.aptitudes.role;

import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * V103 (fase 4): supremas del Chamán, que sustituyen a su definitiva. Sale la que contiene el elemento activo si todas sus bases están
 * colocadas y a nivel {@link #MIN_LEVEL} o más. Puro (sin Minecraft), con pruebas; la lanza {@code ability/ElementArts}.
 */
public enum Supreme {
	DISINTEGRATION("disintegration", 0xFF8A65, "earth", "fire", "wind"),
	CELESTIAL_FLOOD("celestial_flood", 0x4FC3F7, "water", "lightning", "wind"),
	DUALITY("duality", 0xB39DDB, "light", "shadow");

	public static final int MIN_LEVEL = 2;

	private final String key;
	private final int color;
	private final List<String> bases;

	Supreme(String key, int color, String... bases) {
		this.key = key;
		this.color = color;
		this.bases = List.of(bases);
	}

	public String translationKey() {
		return "supreme.aptitudes." + key;
	}

	public int color() {
		return color;
	}

	public List<String> bases() {
		return bases;
	}

	/** Suprema disponible con {@code active}, o {@code null} si toca la definitiva normal. */
	@Nullable
	public static Supreme of(@Nullable String active, Collection<String> placed, ToIntFunction<String> level) {
		if (active == null) return null;
		for (Supreme s : values()) {
			if (s.bases.contains(active) && placed.containsAll(s.bases)
					&& s.bases.stream().allMatch(b -> level.applyAsInt(b) >= MIN_LEVEL)) return s;
		}
		return null;
	}
}
