package dev.aptitudes.logic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Retoños plantados por jugadores a la espera de convertirse en árbol: la prueba de Maestro del Druida cuenta el árbol
 * crecido, no la plantación. Puro (sin Minecraft); uno por mundo, guardado por {@link SaplingState}.
 */
public final class PlantedSaplings {
	/** Lo que hay ahora donde se plantó el retoño. */
	public enum Spot {
		/** Sigue siendo un retoño: esperar. */
		SAPLING,
		/** Tronco o raíz de mangle que no colocó un jugador: creció. */
		TREE,
		/** Cualquier otra cosa: se rompió o se tapó; se olvida. */
		GONE
	}

	private final int capacity;
	private final Map<Long, UUID> owners = new LinkedHashMap<>();

	public PlantedSaplings(int capacity) {
		this.capacity = capacity;
	}

	public static Spot spot(boolean sapling, boolean trunk, boolean placedByPlayer) {
		if (sapling) return Spot.SAPLING;
		return trunk && !placedByPlayer ? Spot.TREE : Spot.GONE;
	}

	/** Anota un retoño; replantar en el mismo sitio sustituye al anterior. Si no cabe, se olvida el más antiguo. */
	public void plant(long pos, UUID owner) {
		owners.remove(pos);
		owners.put(pos, owner);
		if (owners.size() > capacity) owners.remove(owners.keySet().iterator().next());
	}

	public UUID owner(long pos) {
		return owners.get(pos);
	}

	public void remove(long pos) {
		owners.remove(pos);
	}

	/** Posiciones en orden de plantación (copia). */
	public List<Long> positions() {
		return new ArrayList<>(owners.keySet());
	}
}
