package dev.aptitudes.mob;

import dev.aptitudes.role.Fusion;

import java.util.List;
import java.util.Map;

/**
 * MEC-2: debilidades y resistencias de las criaturas del mod a los elementos. Lógica pura: los elementos van por su id
 * ({@code role/ElementTable}), las fusiones por el suyo ({@link Fusion#key()}) y las criaturas por su id de entidad.
 * {@code mob/ElementAffinity} la aplica al daño. Diseño en {@code docs/MEC2_AFINIDADES.md}.
 *
 * <p>Una debilidad da +25 % de daño y una resistencia, −25 %; el resto es neutro. Dos de cada por criatura: V103 retiró Cristal, Sonido y
 * Vacío (sustituidos por Imán y Tierra), y Hielo, Magma y Planta pasaron a ser las fusiones Hielo, Magma y Madera.</p>
 */
public final class ElementAffinityRules {
	private ElementAffinityRules() {
	}

	/** Daño extra contra una debilidad (dentro del tope {@code maxDamageMultiplier}). */
	public static final double WEAK_MULTIPLIER = 1.25;
	/** Daño contra una resistencia. */
	public static final double RESIST_MULTIPLIER = 0.75;

	/** Debilidades y resistencias de una criatura (ids de elemento, en el orden en que se muestran). */
	public record Affinity(List<String> weak, List<String> resist) {
		public Affinity {
			weak = List.copyOf(weak);
			resist = List.copyOf(resist);
			for (String id : weak) {
				if (resist.contains(id)) throw new IllegalArgumentException("débil y resistente a la vez: " + id);
			}
		}
	}

	/** Ids de entidad del mod con afinidades. */
	public static final Map<String, Affinity> TABLE = Map.of(
			// Arenisca y cobre: el cobre conduce el rayo y el agua erosiona la arenisca.
			"aptitudes:custodio_cuatro_llaves", new Affinity(List.of("lightning", "water"), List.of("earth", "fire")),
			// Escoria y hierro de la Lluvia de brasas: el frío y el agua lo templan de golpe.
			"aptitudes:escorificador_hierro", new Affinity(List.of("ice", "water"), List.of("fire", "magma")),
			// Huesos unidos por almas: la luz los deshace y el temblor los quiebra; no tienen carne que congelar.
			"aptitudes:osario_quebrado", new Affinity(List.of("light", "earth"), List.of("shadow", "ice")),
			// Espíritu de la Niebla: la luz lo deshace y el viento lo disipa; la roca lo atraviesa sin tocarlo.
			"aptitudes:errante_velado", new Affinity(List.of("light", "wind"), List.of("shadow", "earth")),
			"aptitudes:gran_osario_quebrado", new Affinity(List.of("light", "earth"), List.of("shadow", "ice")),
			// Armadura animada por un eco: el rayo la atraviesa y el imán la descoloca.
			"aptitudes:faceless_colossus", new Affinity(List.of("lightning", "magnet"), List.of("earth", "wood")),
			// Piezas sueltas: el temblor y el rayo las separan; el viento no las mueve.
			"aptitudes:dismantled_guardian", new Affinity(List.of("earth", "lightning"), List.of("wood", "wind")),
			// Mecanismo: el agua lo oxida y el rayo lo cortocircuita.
			"aptitudes:ancient_automaton", new Affinity(List.of("water", "lightning"), List.of("fire", "wind")));

	/** Clave de traducción de un id de la tabla (elemento o fusión). */
	public static String nameKey(String id) {
		Fusion fusion = Fusion.byKey(id);
		return fusion != null ? fusion.translationKey() : "element.aptitudes." + id;
	}

	/** Multiplicador de daño de un elemento contra una criatura (1 si no tiene afinidad o el elemento es nulo). */
	public static double multiplier(String entityId, String elementId) {
		if (entityId == null || elementId == null) return 1.0;
		Affinity a = TABLE.get(entityId);
		if (a == null) return 1.0;
		if (a.weak().contains(elementId)) return WEAK_MULTIPLIER;
		if (a.resist().contains(elementId)) return RESIST_MULTIPLIER;
		return 1.0;
	}

	/** Multiplicador de una fusión: su propia afinidad o, si no la tiene, la media de sus dos elementos. Nunca sale de ±25 %. */
	public static double fusionMultiplier(String entityId, Fusion fusion) {
		double own = multiplier(entityId, fusion.key());
		return own != 1.0 ? own : (multiplier(entityId, fusion.first()) + multiplier(entityId, fusion.second())) / 2;
	}
}
