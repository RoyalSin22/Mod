package dev.aptitudes.mob;

import java.util.List;

/**
 * GEN-2: tabla única de apariciones de los mobs del mod, para revisar el balance en un solo sitio. Lógica pura, sin
 * Minecraft. Las fuentes la leen: apariciones naturales ({@code NewMobs}, {@code OsarioEntities}), Niebla de almas
 * ({@link FogMobRules}), Lluvia de brasas ({@code event/EmberMobRules}) y Cripta ({@code temple/CryptRules}). Diseño en
 * {@code docs/GEN2_APARICIONES.md}.
 *
 * <p>La opción {@code modSpawnScale} (0–200 %, 100 = estas cifras) escala la parte de los mobs del mod en todas esas
 * fuentes. No toca a los guardianes de estructura (Custodio del templo, Osario campeón de la Cripta) ni a las
 * invocaciones de los jefes (Errantes del Gran Osario), porque forman parte de su encuentro.</p>
 */
public final class SpawnTableRules {
	private SpawnTableRules() {
	}

	/** Escala por defecto y límites de {@code modSpawnScale}. */
	public static final int SCALE_DEFAULT = 100, SCALE_MIN = 0, SCALE_MAX = 200;

	/** Dónde puede aparecer de forma natural. */
	public enum Where { OVERWORLD, NETHER }

	/**
	 * Aparición natural (grupo {@code MONSTER} de Minecraft).
	 *
	 * @param entity id de la entidad
	 * @param where  dimensión
	 * @param biomes biomas permitidos (ids); vacío = todos los de la dimensión
	 * @param weight peso frente a los demás monstruos (zombi 95, esqueleto 100, bruja 5)
	 * @param min    grupo mínimo
	 * @param max    grupo máximo
	 */
	public record Natural(String entity, Where where, List<String> biomes, int weight, int min, int max) {
		public Natural {
			biomes = List.copyOf(biomes);
			if (weight <= 0 || min < 1 || max < min) throw new IllegalArgumentException("aparición inválida: " + entity);
		}
	}

	public static final String OSARIO = "aptitudes:osario_quebrado";
	public static final String ERRANTE = "aptitudes:errante_velado";
	public static final String ESCORIFICADOR = "aptitudes:escorificador_hierro";

	/**
	 * Apariciones naturales. El Escorificador (v65) en todo el Nether. GEN-2: el Osario y el Errante, raros, en la
	 * Superficie y en la oscuridad (sin el botín de la Niebla, que exige nacer en el evento). El Custodio no aparece de
	 * forma natural: es el guardián del templo.
	 */
	public static final List<Natural> NATURAL = List.of(
			new Natural(ESCORIFICADOR, Where.NETHER, List.of(), 6, 1, 2),
			new Natural(OSARIO, Where.OVERWORLD, List.of(), 3, 1, 2),
			new Natural(ERRANTE, Where.OVERWORLD,
					List.of("minecraft:dark_forest", "minecraft:swamp", "minecraft:mangrove_swamp"), 4, 1, 1));

	/** Niebla de almas: porcentaje de cada aparición (el resto, no muertos vanilla). */
	public static final int FOG_OSARIO_PERCENT = 10, FOG_ERRANTE_PERCENT = 10;
	/** Cripta de la Niebla: porcentaje de cada criatura de las oleadas (el resto, vanilla). */
	public static final int CRYPT_ERRANTE_PERCENT = 30, CRYPT_OSARIO_PERCENT = 25;
	/** Lluvia de brasas: peso del Escorificador frente a los 90 de las criaturas del Nether vanilla. */
	public static final int EMBER_ESCORIFICADOR_WEIGHT = 10;

	/** Escala acotada a 0–200. */
	public static int clampScale(int scale) {
		return Math.max(SCALE_MIN, Math.min(SCALE_MAX, scale));
	}

	/** Peso o porcentaje escalado (redondeado; 0 lo quita). */
	public static int scaled(int base, int scale) {
		return (int) Math.round(Math.max(0, base) * (long) clampScale(scale) / 100.0);
	}

	/**
	 * FIX-03: ¿pueden salir en la Niebla el Osario y el Errante? Solo ellos, nacidos en el evento, dan el Núcleo del Osario
	 * y el Jirón del velo que pide el Ancla del Velo. Con escalas de 0 a 4 sus porcentajes redondean a 0.
	 */
	public static boolean fogMaterialsAvailable(int scale) {
		int[] p = sharedPercents(FOG_OSARIO_PERCENT, FOG_ERRANTE_PERCENT, scale);
		return p[0] > 0 && p[1] > 0;
	}

	/**
	 * Porcentajes escalados de dos apariciones que comparten una tirada de 0 a 99. Si juntas pasan de 100, se reparten
	 * en proporción para que el resto (vanilla) nunca sea negativo.
	 */
	public static int[] sharedPercents(int first, int second, int scale) {
		int a = scaled(first, scale), b = scaled(second, scale);
		if (a + b <= 100) return new int[] {a, b};
		int na = (int) Math.round(100.0 * a / (a + b));
		return new int[] {na, 100 - na};
	}
}
