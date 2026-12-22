package dev.aptitudes.world;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;

/**
 * E2: consulta el bioma de un chunk con la fuente de biomas del mundo (sin generar ni cargar el chunk), para
 * {@link AridPlacementRules}. Se mira el centro del chunk a nivel del mar.
 */
final class AridBiomeProbe {
	private AridBiomeProbe() {
	}

	/**
	 * ¿Esta estructura solo se genera en biomas áridos? Hoy el Templo del Custodio, salvo que la opción
	 * {@code custodianTempleAridOnly} esté desactivada. Vive aquí (y no en las reglas puras) porque lee la configuración.
	 */
	static boolean aridOnly(String kind) {
		return "custodian_temple".equals(kind) && dev.aptitudes.Aptitudes.config().custodianTempleAridOnly;
	}

	static AridPlacementRules.BiomeProbe of(ServerWorld world) {
		return of(world.getChunkManager().getChunkGenerator().getBiomeSource(),
				world.getChunkManager().getNoiseConfig().getMultiNoiseSampler());
	}

	static AridPlacementRules.BiomeProbe of(BiomeSource source, MultiNoiseUtil.MultiNoiseSampler sampler) {
		return (chunkX, chunkZ) -> source.getBiome((chunkX * 16 + 8) >> 2, 63 >> 2, (chunkZ * 16 + 8) >> 2, sampler).getKey()
				.map(key -> AridPlacementRules.tierOf(key.getValue().toString()))
				.orElse(AridPlacementRules.Tier.OTHER);
	}
}
