package dev.aptitudes.mob;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * MEC-2: debilidades y resistencias de las criaturas del mod a los elementos. Lógica pura: los elementos van por su id en
 * minúsculas, como en {@code role/ElementRules} ({@code "fire"}, {@code "magma"}…), y las criaturas por su id de entidad.
 * {@code mob/ElementAffinity} la aplica al daño. Diseño en {@code docs/MEC2_AFINIDADES.md}.
 *
 * <p>Cada criatura tiene dos debilidades (+25 % de daño) y dos resistencias (−25 %); el resto de elementos son neutros. El
 * Veneno está retirado ({@code ElementRules.RETIRED}), así que no aparece en la tabla.</p>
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
			// Huesos unidos por almas: la luz y la vibración los quiebran; no tienen carne que congelar.
			"aptitudes:osario_quebrado", new Affinity(List.of("light", "sound"), List.of("shadow", "ice")),
			// Espíritu de la Niebla: la luz lo deshace y el viento lo disipa.
			"aptitudes:errante_velado", new Affinity(List.of("light", "wind"), List.of("shadow", "void")),
			"aptitudes:gran_osario_quebrado", new Affinity(List.of("light", "sound"), List.of("shadow", "ice")),
			// Armadura animada por un eco: el rayo y el cristal la atraviesan.
			"aptitudes:faceless_colossus", new Affinity(List.of("lightning", "crystal"), List.of("earth", "plant")),
			// Piezas sueltas: la vibración y el rayo las separan; el viento no las mueve.
			"aptitudes:dismantled_guardian", new Affinity(List.of("sound", "lightning"), List.of("plant", "wind")),
			// Mecanismo: el agua lo oxida y el rayo lo cortocircuita.
			"aptitudes:ancient_automaton", new Affinity(List.of("water", "lightning"), List.of("fire", "wind")));

	/** Los 14 ids de elemento (incluido el Veneno retirado), para validar la tabla. */
	public static final Set<String> ELEMENTS = Set.of("fire", "ice", "lightning", "earth", "wind", "water", "plant", "magma",
			"shadow", "light", "void", "poison", "crystal", "sound");

	/** Multiplicador de daño de un elemento contra una criatura (1 si no tiene afinidad o el elemento es nulo). */
	public static double multiplier(String entityId, String elementId) {
		if (entityId == null || elementId == null) return 1.0;
		Affinity a = TABLE.get(entityId);
		if (a == null) return 1.0;
		if (a.weak().contains(elementId)) return WEAK_MULTIPLIER;
		if (a.resist().contains(elementId)) return RESIST_MULTIPLIER;
		return 1.0;
	}

	/** Multiplicador de un golpe de dos elementos (fusiones): la media de los dos, así nunca sale de ±25 %. */
	public static double multiplier(String entityId, String first, String second) {
		return (multiplier(entityId, first) + multiplier(entityId, second)) / 2;
	}
}
