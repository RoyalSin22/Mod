package dev.aptitudes.world;

import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;

/**
 * E2: reglas puras para que el Templo del Custodio solo salga en biomas áridos (desierto y badlands) conservando la rareza por regiones.
 *
 * <p>En cada región (cuadrícula de {@code size}×{@code size} chunks, como en {@link StructureLocateRules}) se sortean {@link #CANDIDATES}
 * chunks candidatos, siempre los mismos para una semilla. El candidato 0 es el chunk designado de siempre
 * ({@link StructureLocateRules#designatedChunk}), de modo que un mundo ya empezado no cambia donde ese chunk ya es desierto. El
 * <b>ganador</b> es el primer candidato en bioma árido; si no hay ninguno, la región queda sin templo. Todos los candidatos respetan
 * el margen de la región (el templo de 7×7 chunks no sale de ella), así que hay como máximo un templo por región. Sin Minecraft: el
 * bioma lo consulta quien llama mediante {@link BiomeProbe}.</p>
 */
public final class AridPlacementRules {
	private AridPlacementRules() {
	}

	/** Candidatos por región. Más candidatos = más probabilidad de que una región con algo de desierto lo encuentre (y más consultas de bioma). */
	public static final int CANDIDATES = 16;

	/** Chunks que el templo se extiende a cada lado de su chunk de origen (huella de 7×7 chunks). */
	public static final int REACH = 3;

	/** Familia de bioma. */
	public enum Tier {
		ARID, OTHER
	}

	/** Desierto y badlands con sus variantes. */
	private static final Set<String> ARID = Set.of("desert", "badlands", "eroded_badlands", "wooded_badlands");

	/** Familia de un bioma por su id ({@code minecraft:desert} o solo {@code desert}). Los biomas de otros espacios de nombres son {@link Tier#OTHER}. */
	public static Tier tierOf(String biomeId) {
		if (biomeId == null) return Tier.OTHER;
		String id = biomeId.toLowerCase(Locale.ROOT);
		int colon = id.indexOf(':');
		if (colon >= 0) {
			if (!"minecraft".equals(id.substring(0, colon))) return Tier.OTHER;
			id = id.substring(colon + 1);
		}
		return ARID.contains(id) ? Tier.ARID : Tier.OTHER;
	}

	/**
	 * Familia de un bioma por su id y por sus etiquetas: un bioma de otro mod (Terralith, etc.) cuenta como árido si está en las etiquetas de
	 * desierto o badlands, aunque su id no sea el de vanilla.
	 */
	public static Tier tierOf(String biomeId, boolean aridTag) {
		return aridTag || tierOf(biomeId) == Tier.ARID ? Tier.ARID : Tier.OTHER;
	}

	/** Consulta el bioma de la huella de un templo con origen en este chunk. La implementa quien conoce el mundo. */
	@FunctionalInterface
	public interface BiomeProbe {
		Tier tierAt(int chunkX, int chunkZ);
	}

	/** Margen que respeta cada candidato respecto al borde de la región (el templo es de 7×7 chunks). */
	private static int margin(String kind, int size) {
		return "custodian_temple".equals(kind) && size >= 10 ? REACH : 0;
	}

	/** Candidato {@code k} de la región ({@code rx}, {@code rz}): siempre dentro de ella y determinista con la semilla. El 0 es el designado clásico. */
	public static int[] candidate(long seed, String kind, int rx, int rz, int size, int k) {
		if (k == 0) return StructureLocateRules.designatedChunk(seed, kind, rx, rz, size);
		int s = Math.max(1, size);
		int m = margin(kind, s);
		SplittableRandom random = new SplittableRandom(seed * 341873128712L + rx * 132897987541L + rz * 42317861L
				+ kind.hashCode() * 31L + (k + 1) * 1_000_003L + 0x0A71DL);
		return new int[] {rx * s + m + random.nextInt(s - 2 * m), rz * s + m + random.nextInt(s - 2 * m)};
	}

	/** Chunk ganador de la región, o {@code null} si no tiene ninguno apto. */
	public static int[] winner(long seed, String kind, int rx, int rz, int size, BiomeProbe probe) {
		for (int k = 0; k < CANDIDATES; k++) {
			int[] c = candidate(seed, kind, rx, rz, size, k);
			if (probe.tierAt(c[0], c[1]) == Tier.ARID) return c;
		}
		return null;
	}

	/** Origen (en bloques) del templo de este ganador si su huella cubre el chunk, o {@code null} (también sin ganador). */
	public static int[] originOf(int[] winner, int chunkX, int chunkZ) {
		if (winner == null || Math.abs(chunkX - winner[0]) > REACH || Math.abs(chunkZ - winner[1]) > REACH) return null;
		return new int[] {winner[0] << 4, winner[1] << 4};
	}

	/**
	 * Origen (en bloques) del templo cuya huella cubre este chunk, o {@code null}. Descarta sin consultar biomas los chunks que no están
	 * a {@link #REACH} chunks de ningún candidato (la inmensa mayoría).
	 */
	public static int[] templeOrigin(long seed, String kind, int chunkX, int chunkZ, int size, BiomeProbe probe) {
		int rx = StructureLocateRules.regionOf(chunkX, size);
		int rz = StructureLocateRules.regionOf(chunkZ, size);
		boolean near = false;
		for (int k = 0; k < CANDIDATES && !near; k++) {
			int[] c = candidate(seed, kind, rx, rz, size, k);
			near = Math.abs(chunkX - c[0]) <= REACH && Math.abs(chunkZ - c[1]) <= REACH;
		}
		if (!near) return null;
		return originOf(winner(seed, kind, rx, rz, size, probe), chunkX, chunkZ);
	}
}
