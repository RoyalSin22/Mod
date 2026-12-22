package dev.aptitudes.world;

import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;

/**
 * E2: reglas puras para que el Templo del Custodio solo salga en biomas áridos (desierto y badlands) conservando la rareza por regiones.
 *
 * <p>En cada región (cuadrícula de {@code size}×{@code size} chunks, como en {@link StructureLocateRules}) se sortean {@link #CANDIDATES}
 * chunks candidatos, siempre los mismos para una semilla. El <b>ganador</b> es el primer candidato en bioma árido
 * ({@link Tier#ARID}); si la región no tiene ninguno, el primero en bioma seco ({@link Tier#DRY}, el respaldo: sabana) y, si
 * tampoco, la región queda sin templo. Así sigue habiendo como máximo un templo por región, y un mundo con poco desierto no se
 * queda sin ninguno mientras haya sabana cerca. Sin Minecraft: el bioma lo consulta quien llama mediante {@link BiomeProbe}.</p>
 */
public final class AridPlacementRules {
	private AridPlacementRules() {
	}

	/** Candidatos por región. Más candidatos = más probabilidad de que una región con algo de desierto lo encuentre (y más consultas de bioma). */
	public static final int CANDIDATES = 16;

	/** Familia de bioma, de más a menos preferida. */
	public enum Tier {
		ARID, DRY, OTHER
	}

	/** Desierto y badlands con sus variantes. */
	private static final Set<String> ARID = Set.of("desert", "badlands", "eroded_badlands", "wooded_badlands");
	/** Respaldo: la sabana y sus variantes (los biomas secos más cercanos al desierto). */
	private static final Set<String> DRY = Set.of("savanna", "savanna_plateau", "windswept_savanna");

	/** Familia de un bioma por su id ({@code minecraft:desert} o solo {@code desert}). Los biomas de otros espacios de nombres son {@link Tier#OTHER}. */
	public static Tier tierOf(String biomeId) {
		if (biomeId == null) return Tier.OTHER;
		String id = biomeId.toLowerCase(Locale.ROOT);
		int colon = id.indexOf(':');
		if (colon >= 0) {
			if (!"minecraft".equals(id.substring(0, colon))) return Tier.OTHER;
			id = id.substring(colon + 1);
		}
		if (ARID.contains(id)) return Tier.ARID;
		if (DRY.contains(id)) return Tier.DRY;
		return Tier.OTHER;
	}

	/**
	 * Familia de un bioma por su id y por sus etiquetas: un bioma de otro mod (Terralith, etc.) cuenta como árido si está en las etiquetas de
	 * desierto o badlands, y como seco si está en la de sabana, aunque su id no sea el de vanilla. El árido manda sobre el seco.
	 */
	public static Tier tierOf(String biomeId, boolean aridTag, boolean dryTag) {
		Tier byId = tierOf(biomeId);
		if (byId == Tier.ARID || aridTag) return Tier.ARID;
		if (byId == Tier.DRY || dryTag) return Tier.DRY;
		return Tier.OTHER;
	}

	/** Consulta el bioma de un chunk (en su centro, a nivel del mar). La implementa quien conoce el mundo. */
	@FunctionalInterface
	public interface BiomeProbe {
		Tier tierAt(int chunkX, int chunkZ);
	}

	/** Candidato {@code k} de la región ({@code rx}, {@code rz}): siempre dentro de ella y determinista con la semilla. */
	public static int[] candidate(long seed, String kind, int rx, int rz, int size, int k) {
		int s = Math.max(1, size);
		SplittableRandom random = new SplittableRandom(seed * 341873128712L + rx * 132897987541L + rz * 42317861L
				+ kind.hashCode() * 31L + (k + 1) * 1_000_003L + 0x0A71DL);
		return new int[] {rx * s + random.nextInt(s), rz * s + random.nextInt(s)};
	}

	/** Chunk ganador de la región, o {@code null} si no tiene ninguno apto. */
	public static int[] winner(long seed, String kind, int rx, int rz, int size, BiomeProbe probe) {
		int[] fallback = null;
		for (int k = 0; k < CANDIDATES; k++) {
			int[] c = candidate(seed, kind, rx, rz, size, k);
			Tier tier = probe.tierAt(c[0], c[1]);
			if (tier == Tier.ARID) return c;
			if (tier == Tier.DRY && fallback == null) fallback = c;
		}
		return fallback;
	}

	/** ¿Es este chunk el ganador de su región? Descarta rápido los chunks que no son candidatos (la inmensa mayoría) sin consultar biomas. */
	public static boolean isWinner(long seed, String kind, int chunkX, int chunkZ, int size, BiomeProbe probe) {
		int rx = StructureLocateRules.regionOf(chunkX, size);
		int rz = StructureLocateRules.regionOf(chunkZ, size);
		boolean candidate = false;
		for (int k = 0; k < CANDIDATES && !candidate; k++) {
			int[] c = candidate(seed, kind, rx, rz, size, k);
			candidate = c[0] == chunkX && c[1] == chunkZ;
		}
		if (!candidate) return false;
		int[] w = winner(seed, kind, rx, rz, size, probe);
		return w != null && w[0] == chunkX && w[1] == chunkZ;
	}
}
