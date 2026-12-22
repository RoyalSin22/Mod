package dev.aptitudes.world;

import dev.aptitudes.dungeon.CampLayout.Kind;
import dev.aptitudes.dungeon.CampMaterials;
import net.minecraft.block.BlockState;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.enums.SlabType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;

/** Resuelve los materiales del plano una vez por campamento. */
record CampPalette(BlockState planks, BlockState slab, BlockState stairs, BlockState timber,
		BlockState trail, BlockState gravel, BlockState stone, BlockState shoulder, BlockState footing,
		BlockState canvas, BlockState patch, BlockState accent, BlockState stashCover) {
	static CampPalette of(RegistryEntry<Biome> biome, Kind kind) {
		CampMaterials materials = profile(biome);
		return new CampPalette(block(materials.planks()), block(materials.slab()).with(SlabBlock.TYPE, SlabType.TOP),
				block(materials.stairs()), block(materials.timber()), block(materials.compact), block(materials.gravel),
				block(materials.stone), block(materials.shoulder), block(materials.footing),
				block(materials.canvas), block(materials.patch), block(CampMaterials.accent(kind)),
				stashCover(materials.stashCover(kind)));
	}

	private static BlockState stashCover(CampMaterials.StashCover cover) {
		BlockState state = block(cover.block());
		return switch (cover.grain()) {
			case NONE -> state;
			case X -> state.with(PillarBlock.AXIS, Direction.Axis.X);
			case Z -> state.with(PillarBlock.AXIS, Direction.Axis.Z);
		};
	}

	private static CampMaterials profile(RegistryEntry<Biome> biome) {
		if (biome.matchesKey(BiomeKeys.DESERT)) return CampMaterials.DESERT;
		if (biome.isIn(BiomeTags.IS_BADLANDS)) return CampMaterials.BADLANDS;
		if (biome.matchesKey(BiomeKeys.SNOWY_TAIGA) || biome.matchesKey(BiomeKeys.SNOWY_PLAINS)
				|| biome.matchesKey(BiomeKeys.ICE_SPIKES) || biome.matchesKey(BiomeKeys.GROVE)) return CampMaterials.SNOW;
		if (biome.isIn(BiomeTags.IS_TAIGA)) return CampMaterials.TAIGA;
		if (biome.isIn(BiomeTags.IS_JUNGLE)) return CampMaterials.JUNGLE;
		if (biome.isIn(BiomeTags.IS_SAVANNA)) return CampMaterials.SAVANNA;
		if (biome.matchesKey(BiomeKeys.BIRCH_FOREST) || biome.matchesKey(BiomeKeys.OLD_GROWTH_BIRCH_FOREST))
			return CampMaterials.BIRCH;
		if (biome.matchesKey(BiomeKeys.SWAMP) || biome.matchesKey(BiomeKeys.MANGROVE_SWAMP)) return CampMaterials.SWAMP;
		return CampMaterials.PLAINS;
	}

	private static BlockState block(String path) {
		return Registries.BLOCK.get(Identifier.ofVanilla(path)).getDefaultState();
	}
}
