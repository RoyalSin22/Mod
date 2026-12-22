package dev.aptitudes.role;

import dev.aptitudes.Aptitudes;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Elementos del Chamán. Desde V103 los elementos base son Fuego, Agua, Viento, Rayo y Tierra ({@link ElementTable}); las
 * casillas y la conversión de mundos anteriores están en {@link ElementSlotsRules} y el comportamiento en
 * {@code ElementEffects}. Los valores retirados no se pueden dominar: se conservan porque el orden se envía por red y las
 * fusiones usan el estilo visual de Hielo, Planta y Magma.
 */
public enum Element {
	FIRE(0xFF6A00, ParticleTypes.FLAME),
	ICE(0x9BE7FF, ParticleTypes.SNOWFLAKE),
	LIGHTNING(0xFFF176, ParticleTypes.ELECTRIC_SPARK),
	EARTH(0x8D6E63, ParticleTypes.MYCELIUM),
	WIND(0xE0F7FA, ParticleTypes.CLOUD),
	WATER(0x2196F3, ParticleTypes.SPLASH),
	PLANT(0x66BB6A, ParticleTypes.HAPPY_VILLAGER),
	MAGMA(0xBF360C, ParticleTypes.LAVA),
	SHADOW(0x4A148C, ParticleTypes.SQUID_INK),
	// v14: elementos nuevos
	LIGHT(0xFFF59D, ParticleTypes.END_ROD),
	VOID(0x5E35B1, ParticleTypes.REVERSE_PORTAL),
	POISON(0x76FF03, ParticleTypes.ITEM_SLIME),
	CRYSTAL(0xE1BEE7, ParticleTypes.GLOW),
	SOUND(0x80DEEA, ParticleTypes.NOTE);

	private final int color;
	private final ParticleEffect particle;
	private final String key;

	Element(int color, ParticleEffect particle) {
		this.color = color;
		this.particle = particle;
		this.key = name().toLowerCase(Locale.ROOT);
	}

	public String key() {
		return key;
	}

	public int color() {
		return color;
	}

	/** Color según el nivel de afinidad (V103). */
	public int color(int level) {
		return ElementTable.color(key, level, color);
	}

	public ParticleEffect particle() {
		return particle;
	}

	public String translationKey() {
		return "element." + Aptitudes.MOD_ID + "." + key;
	}

	/** Nombre de su evolución (Ascuas, Llamarada, Supernova…); solo existe para los que se pueden elegir. */
	public String levelKey(int level) {
		return translationKey() + "." + level;
	}

	public String descriptionKey() {
		return translationKey() + ".desc";
	}

	/** ¿Puede elegirse en la pantalla de elementos? */
	public boolean selectable() {
		return ElementTable.selectable(key);
	}

	/** Luz y Sombra: ocupan casillas propias. */
	public boolean advanced() {
		return ElementTable.isAdvanced(key);
	}

	public static Optional<Element> byKey(String key) {
		return Arrays.stream(values()).filter(e -> e.key.equalsIgnoreCase(key)).findFirst();
	}

	public static Element byIndex(int index) {
		Element[] values = values();
		return index >= 0 && index < values.length ? values[index] : null;
	}
}
