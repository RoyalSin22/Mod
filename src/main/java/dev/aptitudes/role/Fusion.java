package dev.aptitudes.role;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * V103: fusiones de la mezcla al vuelo del Chamán. Puro (sin Minecraft); los efectos están en
 * {@code ability/ElementFusions}. Cada pareja de elementos base tiene exactamente una; Luz y
 * Sombra, dos cada una. Añadir solo al final.
 */
public enum Fusion {
	MAGMA("fire", "earth", 0xE64A19),
	CALDERA("fire", "water", 0xB0BEC5),
	WILDFIRE("fire", "wind", 0xFF8F00),       // Incendio
	PLASMA("fire", "lightning", 0xE040FB),
	ICE("water", "wind", 0x9BE7FF),           // Hielo
	WOOD("water", "earth", 0x66BB6A),         // Madera
	DISCHARGE("water", "lightning", 0x29B6F6), // Descarga
	AVALANCHE("wind", "earth", 0xBCAAA4),     // Avalancha
	TEMPEST("wind", "lightning", 0x7986CB),   // Tempestad
	MAGNET("earth", "lightning", 0x90A4AE),   // Imán
	HOLY_FLAME("light", "fire", 0xFFCC80),    // Llama sagrada
	HOLY_WATER("light", "water", 0xB2EBF2),   // Agua bendita
	PIT("shadow", "earth", 0x795548),         // Fosa
	WHISPER("shadow", "wind", 0x9575CD);      // Susurro

	private final String first;
	private final String second;
	private final int color;

	Fusion(String first, String second, int color) {
		this.first = first;
		this.second = second;
		this.color = color;
	}

	public String first() {
		return first;
	}

	public String second() {
		return second;
	}

	public int color() {
		return color;
	}

	public boolean involves(String element) {
		return first.equals(element) || second.equals(element);
	}

	/** El otro elemento de la pareja. */
	public String partner(String element) {
		return first.equals(element) ? second : first;
	}

	/** Fusión de dos elementos, sin importar el orden, o {@code null} si no tienen. */
	@Nullable
	public static Fusion of(@Nullable String a, @Nullable String b) {
		if (a == null || b == null || a.equals(b)) return null;
		for (Fusion f : values()) {
			if (f.involves(a) && f.involves(b)) return f;
		}
		return null;
	}

	/** Nombre a ese nivel: el Magma a nivel 3 es un Volcán. */
	public String translationKey(int level) {
		return this == MAGMA && level >= AffinityRules.MAX_LEVEL ? translationKey() + ".3" : translationKey();
	}

	public String translationKey() {
		return "fusion.aptitudes." + key();
	}

	/** Id en minúsculas ({@code "magma"}, {@code "ice"}…). */
	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

	@Nullable
	public static Fusion byKey(String key) {
		for (Fusion f : values()) {
			if (f.key().equals(key)) return f;
		}
		return null;
	}

	public String descriptionKey() {
		return translationKey() + ".desc";
	}
}
