package dev.aptitudes.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.gen.feature.FeaturePlacementContext;
import net.minecraft.world.gen.placementmodifier.AbstractConditionalPlacementModifier;
import net.minecraft.world.gen.placementmodifier.PlacementModifierType;

/**
 * V77: modificador de colocación por cuadrícula de regiones (ver {@link StructureLocateRules#designatedChunk}). Deja pasar solo el
 * chunk designado de cada región, de modo que {@code /aptitudes locate} pueda saber dónde buscar sin generar todo el terreno.
 * En los JSON: {@code {"type": "aptitudes:region_grid", "kind": "custodian_temple", "region_size": 32, "biome_rule": "arid"}}.
 */
public final class RegionGridPlacement extends AbstractConditionalPlacementModifier {
	public static final String RULE_NONE = "none";
	public static final String RULE_ARID = "arid";
	public static final MapCodec<RegionGridPlacement> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Codec.STRING.fieldOf("kind").forGetter(p -> p.kind),
			Codec.intRange(2, 512).fieldOf("region_size").forGetter(p -> p.size),
			// E2: "arid" = solo biomas áridos (ver AridPlacementRules); "none" = cualquier bioma (valor por defecto).
			Codec.STRING.optionalFieldOf("biome_rule", RULE_NONE).forGetter(p -> p.biomeRule)
	).apply(i, RegionGridPlacement::new));
	public static final PlacementModifierType<RegionGridPlacement> TYPE = () -> CODEC;

	private final String kind;
	private final int size;
	private final String biomeRule;

	public RegionGridPlacement(String kind, int size, String biomeRule) {
		this.kind = kind;
		this.size = size;
		this.biomeRule = biomeRule;
		// La regla del JSON se comparte con DesertTempleFeature para que el templo y su colocación elijan el mismo chunk.
		if ("custodian_temple".equals(kind)) AridBiomeProbe.setTempleRule(RULE_ARID.equals(biomeRule));
	}

	public RegionGridPlacement(String kind, int size) {
		this(kind, size, RULE_NONE);
	}

	@Override
	protected boolean shouldPlace(FeaturePlacementContext context, Random random, BlockPos pos) {
		if ("three_towers".equals(kind)) return StructureLocateRules.fortressOrigin(context.getWorld().getSeed(), pos.getX() >> 4, pos.getZ() >> 4) != null;
		if ("custodian_temple".equals(kind)) {
			// E2: con "biome_rule": "arid" (y la opción activada) el origen lo decide el bioma; si no, el chunk designado de siempre
			// (AridBiomeProbe.templeOrigin lo decide con la regla registrada en el constructor).
			var source = context.getChunkGenerator().getBiomeSource();
			var sampler = context.getWorld().toServerWorld().getChunkManager().getNoiseConfig().getMultiNoiseSampler();
			return AridBiomeProbe.templeOrigin(context.getWorld().getSeed(), pos.getX() >> 4, pos.getZ() >> 4, source, sampler) != null;
		}
		return StructureLocateRules.isDesignated(context.getWorld().getSeed(), kind, pos.getX() >> 4, pos.getZ() >> 4, size);
	}

	@Override
	public PlacementModifierType<?> getType() {
		return TYPE;
	}
}
