package dev.aptitudes.world;

import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;

/**
 * E2: consulta el bioma de un chunk con la fuente de biomas del mundo (sin generar ni cargar el chunk), para
 * {@link AridPlacementRules}. Un candidato solo vale si el centro y las cuatro esquinas de la huella del templo (112×112) son áridos.
 */
final class AridBiomeProbe {
	/** Etiquetas de Fabric (convención {@code c:}) y de vanilla: así los biomas de otros mods también cuentan. */
	private static final TagKey<Biome> DESERT = tag("c", "is_desert");
	private static final TagKey<Biome> BADLANDS_C = tag("c", "is_badlands");
	private static final TagKey<Biome> BADLANDS_MC = tag("minecraft", "is_badlands");

	private AridBiomeProbe() {
	}

	private static TagKey<Biome> tag(String namespace, String path) {
		return TagKey.of(RegistryKeys.BIOME, Identifier.of(namespace, path));
	}

	/** Familia de un bioma por id y etiquetas. */
	static AridPlacementRules.Tier tierOf(RegistryEntry<Biome> biome) {
		String id = biome.getKey().map(key -> key.getValue().toString()).orElse(null);
		return AridPlacementRules.tierOf(id, isArid(biome));
	}

	/** Desierto o badlands (incluidos los de otros mods): por id de vanilla o por las etiquetas de convención y de vanilla. */
	static boolean isArid(RegistryEntry<Biome> biome) {
		return biome.isIn(DESERT) || isBadlands(biome)
				|| biome.getKey().map(key -> AridPlacementRules.tierOf(key.getValue().toString())).orElse(AridPlacementRules.Tier.OTHER) == AridPlacementRules.Tier.ARID;
	}

	/** Badlands (mesa) de vanilla o de otro mod: el templo usa arena roja. */
	static boolean isBadlands(RegistryEntry<Biome> biome) {
		return biome.isIn(BADLANDS_C) || biome.isIn(BADLANDS_MC);
	}

	/**
	 * ¿Esta estructura solo se genera en biomas áridos? Hoy el Templo del Custodio, salvo que la opción
	 * {@code custodianTempleAridOnly} esté desactivada. Vive aquí (y no en las reglas puras) porque lee la configuración.
	 */
	static boolean aridOnly(String kind) {
		return "custodian_temple".equals(kind) && dev.aptitudes.Aptitudes.config().custodianTempleAridOnly;
	}

	/** Mundos con un único bioma (superplano, bioma fijo): la regla árida no tiene sentido y se usa la antigua. */
	static boolean fixedBiome(BiomeSource source) {
		return source instanceof net.minecraft.world.biome.source.FixedBiomeSource;
	}

	/** ¿Se aplica la regla árida en este mundo? */
	static boolean applies(String kind, BiomeSource source) {
		return aridOnly(kind) && templeRuleArid && !fixedBiome(source);
	}

	/**
	 * ¿El JSON del templo pide la regla árida ({@code "biome_rule": "arid"})? Lo fija {@link RegionGridPlacement} al leer el JSON, para
	 * que la colocación y {@link DesertTempleFeature} usen la misma regla aunque un datapack la cambie. Por defecto, la del JSON del mod.
	 */
	private static volatile boolean templeRuleArid = true;

	static void setTempleRule(boolean arid) {
		if (templeRuleArid != arid) WINNERS.clear();
		templeRuleArid = arid;
	}

	/** Ganador de cada región ya calculado (la colocación corre en varios hilos de generación). {@code NO_WINNER} = región sin chunk apto. */
	private static final int[] NO_WINNER = new int[0];
	private record RegionKey(long seed, int rx, int rz) {}
	private static final java.util.Map<RegionKey, int[]> WINNERS = new java.util.concurrent.ConcurrentHashMap<>();

	/** Vacía la caché de ganadores (al parar el servidor: otro mundo con la misma semilla puede tener otros biomas). */
	static void clearCache() {
		WINNERS.clear();
	}

	/** Origen en bloques del templo que cubre este chunk, o {@code null}. */
	static int[] templeOrigin(long seed, int chunkX, int chunkZ, BiomeSource source, MultiNoiseUtil.MultiNoiseSampler sampler) {
		if (!applies("custodian_temple", source)) return StructureLocateRules.templeOrigin(seed, chunkX, chunkZ);
		int size = StructureLocateRules.regionSize("custodian_temple");
		RegionKey key = new RegionKey(seed, StructureLocateRules.regionOf(chunkX, size), StructureLocateRules.regionOf(chunkZ, size));
		int[] winner = WINNERS.get(key);
		if (winner == null) {
			if (WINNERS.size() > 512) WINNERS.clear();
			int[] found = AridPlacementRules.winner(seed, "custodian_temple", key.rx(), key.rz(), size, of(source, sampler));
			winner = found == null ? NO_WINNER : found;
			WINNERS.put(key, winner);
		}
		return winner == NO_WINNER ? null : AridPlacementRules.originOf(winner, chunkX, chunkZ);
	}

	static AridPlacementRules.BiomeProbe of(BiomeSource source, MultiNoiseUtil.MultiNoiseSampler sampler) {
		return (chunkX, chunkZ) -> {
			int x = chunkX * 16, z = chunkZ * 16;
			// Centro y esquinas de la huella (de -48 a +63 respecto al origen); cualquier bioma no árido descarta el candidato.
			int[][] points = {{0, 0}, {-48, -48}, {63, -48}, {-48, 63}, {63, 63}};
			for (int[] d : points) {
				if (!isArid(source.getBiome((x + d[0]) >> 2, 63 >> 2, (z + d[1]) >> 2, sampler))) return AridPlacementRules.Tier.OTHER;
			}
			return AridPlacementRules.Tier.ARID;
		};
	}
}
