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
 * {@link AridPlacementRules}. Se mira el centro del chunk a nivel del mar.
 */
final class AridBiomeProbe {
	/** Etiquetas de Fabric (convención {@code c:}) y de vanilla: así los biomas de otros mods también cuentan. */
	private static final TagKey<Biome> DESERT = tag("c", "is_desert");
	private static final TagKey<Biome> BADLANDS_C = tag("c", "is_badlands");
	private static final TagKey<Biome> BADLANDS_MC = tag("minecraft", "is_badlands");
	private static final TagKey<Biome> SAVANNA_C = tag("c", "is_savanna");
	private static final TagKey<Biome> SAVANNA_MC = tag("minecraft", "is_savanna");

	private AridBiomeProbe() {
	}

	private static TagKey<Biome> tag(String namespace, String path) {
		return TagKey.of(RegistryKeys.BIOME, Identifier.of(namespace, path));
	}

	/** Familia de un bioma por id y etiquetas. */
	static AridPlacementRules.Tier tierOf(RegistryEntry<Biome> biome) {
		String id = biome.getKey().map(key -> key.getValue().toString()).orElse(null);
		boolean arid = biome.isIn(DESERT) || biome.isIn(BADLANDS_C) || biome.isIn(BADLANDS_MC);
		boolean dry = biome.isIn(SAVANNA_C) || biome.isIn(SAVANNA_MC);
		return AridPlacementRules.tierOf(id, arid, dry);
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

	static AridPlacementRules.BiomeProbe of(ServerWorld world) {
		return of(world.getChunkManager().getChunkGenerator().getBiomeSource(),
				world.getChunkManager().getNoiseConfig().getMultiNoiseSampler());
	}

	static AridPlacementRules.BiomeProbe of(BiomeSource source, MultiNoiseUtil.MultiNoiseSampler sampler) {
		return (chunkX, chunkZ) -> tierOf(source.getBiome((chunkX * 16 + 8) >> 2, 63 >> 2, (chunkZ * 16 + 8) >> 2, sampler));
	}
}
