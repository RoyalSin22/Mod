package dev.aptitudes.world;

import com.mojang.serialization.Codec;
import dev.aptitudes.dungeon.CampLayout;
import dev.aptitudes.dungeon.CampLayout.Cell;
import dev.aptitudes.dungeon.CampLayout.Kind;
import dev.aptitudes.elite.Elites;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

import java.util.BitSet;

/** Campamentos V90: cuatro formas, siete tipos, encuentros por anillo y alarma. */
public class CampFeature extends Feature<DefaultFeatureConfig> {
	public CampFeature(Codec<DefaultFeatureConfig> codec) { super(codec); }

	@Override public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
		long start = System.nanoTime();
		BlockPos origin = context.getOrigin();
		var world = context.getWorld();
		if (!StructureBuilder.suitable(world, origin, CampLayout.R, 2)
				|| origin.getY() + CampLayout.TOP >= world.getTopY() - 1
				|| origin.getY() + CampLayout.BOTTOM <= world.getBottomY() + 2) return false;
		CampLayout layout = new CampLayout(
				CampLayout.Shape.values()[context.getRandom().nextInt(CampLayout.Shape.values().length)],
				Kind.values()[context.getRandom().nextInt(Kind.values().length)],
				context.getRandom().nextLong());
		var trees = new BitSet();
		var probe = new BlockPos.Mutable();
		for (int x = -CampLayout.R; x <= CampLayout.R; x++) {
			for (int z = -CampLayout.R; z <= CampLayout.R; z++) {
				if (layout.cell(x, -1, z) == null) continue;
				int surface = world.getTopY(Heightmap.Type.WORLD_SURFACE_WG, origin.getX() + x, origin.getZ() + z);
				if (Math.abs(surface - origin.getY()) > 2
						|| !world.getFluidState(probe.set(origin, x, 0, z)).isEmpty()
						|| !world.getFluidState(probe.set(origin, x, -1, z)).isEmpty()) return false;
				// WORLD_SURFACE_WG puede no incluir los árboles de un chunk vecino ya decorado.
				// Preservar la columna completa o descartar el sitio antes de escribir el primer bloque.
				for (int y = CampLayout.BOTTOM; y <= CampLayout.TOP; y++) {
					if (!world.getBlockState(probe.set(origin, x, y, z)).isIn(BlockTags.OVERWORLD_NATURAL_LOGS)
							|| layout.cell(x, y, z) == null) continue;
					if (!layout.canKeepTree(x, z)) return false;
					trees.set(column(x, z));
					break;
				}
			}
		}
		StructureBuilder b = new StructureBuilder(world, origin, context.getRandom());
		int ring = Math.min(5, CustodianTempleFeature.ring(context, origin));
		MinorStructurePalette p = MinorStructurePalette.of(world, origin, ring);
		CampPalette materials = CampPalette.of(world.getBiome(origin), layout.kind());
		BlockState stoneStairs = terraceStairs(p);
		String loot = loot(layout.kind());
		for (int x = -CampLayout.R; x <= CampLayout.R; x++) {
			for (int z = -CampLayout.R; z <= CampLayout.R; z++) {
				if (trees.get(column(x, z))) continue;
				if (layout.cell(x, -1, z) != null) b.foundation(x, z, materials.footing());
				for (int y = CampLayout.BOTTOM; y <= CampLayout.TOP; y++) {
					Cell c = layout.cell(x, y, z);
					if (c == null) continue;
					switch (c) {
						case AIR -> b.air(x, y, z);
						case FLOOR, PATH_EDGE -> b.set(x, y, z, materials.shoulder());
						case NATURAL_GROUND -> keepGroundOrFill(world, b, x, y, z, materials.shoulder());
						case FOUNDATION -> {
							if (y < -1) keepGroundOrFill(world, b, x, y, z, materials.footing());
							else b.set(x, y, z, p.stone());
						}
						case WALL, WOOD, TENT_FLOOR -> b.set(x, y, z, materials.planks());
						case STAIR -> b.set(x, y, z, stoneStairs);
						case STAIR_EAST -> b.set(x, y, z, stoneStairs.with(StairsBlock.FACING, Direction.EAST));
						case STAIR_WEST -> b.set(x, y, z, stoneStairs.with(StairsBlock.FACING, Direction.WEST));
						case STONEWORK -> b.set(x, y, z, p.stone());
						case LADDER -> b.set(x, y, z, Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, Direction.SOUTH));
						case WOOL, TENT -> b.set(x, y, z, materials.accent());
						case TENT_CANVAS -> b.set(x, y, z, materials.canvas());
						case TENT_PATCH -> b.set(x, y, z, materials.patch());
						case TENT_FOOTING -> b.set(x, y, z, materials.footing());
						case RAMPART -> b.set(x, y, z, p.accent());
						case CAMPFIRE -> b.set(x, y, z, Blocks.CAMPFIRE.getDefaultState());
						case COLD_CAMPFIRE -> b.set(x, y, z, Blocks.CAMPFIRE.getDefaultState().with(CampfireBlock.LIT, false));
						case ALTAR -> b.set(x, y, z, Blocks.CRYING_OBSIDIAN.getDefaultState());
						case CAULDRON -> b.set(x, y, z, Blocks.CAULDRON.getDefaultState());
						case WORKBENCH -> b.set(x, y, z, Blocks.CRAFTING_TABLE.getDefaultState());
						case CARGO -> b.set(x, y, z, Blocks.BARREL.getDefaultState());
						case CHEST, HIDDEN_CHEST -> b.chest(x, y, z, loot);
						case STASH_COVER -> b.set(x, y, z, materials.stashCover());
						case LANTERN -> b.set(x, y, z, Blocks.LANTERN.getDefaultState());
						case HANGING_LANTERN -> b.set(x, y, z, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
						case RUBBLE -> b.air(x, y, z);
						case TARGET -> b.set(x, y, z, Blocks.TARGET.getDefaultState());
						case SMOKER -> b.set(x, y, z, Blocks.SMOKER.getDefaultState().with(AbstractFurnaceBlock.FACING, Direction.SOUTH));
						case BREWING -> b.set(x, y, z, Blocks.BREWING_STAND.getDefaultState());
						case CAGE -> b.set(x, y, z, Blocks.IRON_BARS.getDefaultState()
								.with(PaneBlock.NORTH, layout.cageAt(x, y, z - 1))
								.with(PaneBlock.EAST, layout.cageAt(x + 1, y, z))
								.with(PaneBlock.SOUTH, layout.cageAt(x, y, z + 1))
								.with(PaneBlock.WEST, layout.cageAt(x - 1, y, z)));
						case BARRICADE -> b.set(x, y, z, p.cracked());
						case CANDLE -> b.set(x, y, z, Blocks.CANDLE.getDefaultState()
								.with(CandleBlock.CANDLES, 2).with(CandleBlock.LIT, true));
						case ARMORY -> b.set(x, y, z, Blocks.SMITHING_TABLE.getDefaultState());
						case PATH -> b.set(x, y, z, materials.trail());
						case PATH_GRAVEL -> b.set(x, y, z, materials.gravel());
						case PATH_STONE -> b.set(x, y, z, materials.stone());
						case POST -> b.set(x, y, z, materials.timber());
						case BENCH_NORTH -> b.set(x, y, z, materials.stairs().with(StairsBlock.FACING, Direction.NORTH));
						case BENCH_SOUTH -> b.set(x, y, z, materials.stairs().with(StairsBlock.FACING, Direction.SOUTH));
						case SUPPLY_TRAY -> b.set(x, y, z, Blocks.COMPOSTER.getDefaultState());
						case INGREDIENT_SHELF -> b.set(x, y, z, Blocks.CHISELED_BOOKSHELF.getDefaultState()
								.with(HorizontalFacingBlock.FACING, Direction.SOUTH));
						case POTTED_MUSHROOM -> b.set(x, y, z, Blocks.POTTED_RED_MUSHROOM.getDefaultState());
						case OFFERING_POT -> b.set(x, y, z, Blocks.FLOWER_POT.getDefaultState());
						case HAY -> b.set(x, y, z, Blocks.HAY_BLOCK.getDefaultState());
						case BANNER -> b.set(x, y, z, Blocks.BLACK_BANNER.getDefaultState());
						case CARTOGRAPHY -> b.set(x, y, z, Blocks.CARTOGRAPHY_TABLE.getDefaultState());
						case BEDROLL -> b.set(x, y, z, Blocks.GRAY_CARPET.getDefaultState());
						case WAGON_DECK, TENT_SILL -> b.set(x, y, z, materials.slab());
						case WAGON_WHEEL -> b.set(x, y, z, Blocks.BLACKSTONE_WALL.getDefaultState());
						case BEAM_X -> b.set(x, y, z, materials.timber().with(PillarBlock.AXIS, Direction.Axis.X));
						case DRYING_HIDE -> b.set(x, y, z, Blocks.BROWN_WOOL.getDefaultState());
						case FLETCHING -> b.set(x, y, z, Blocks.FLETCHING_TABLE.getDefaultState());
						case BLAST_FURNACE -> b.set(x, y, z, Blocks.BLAST_FURNACE.getDefaultState()
								.with(AbstractFurnaceBlock.FACING, Direction.SOUTH));
						case FLUE -> b.set(x, y, z, Blocks.COBBLESTONE_WALL.getDefaultState());
						case DAMAGED_ANVIL -> b.set(x, y, z, Blocks.DAMAGED_ANVIL.getDefaultState());
						case RITUAL_TILE -> b.set(x, y, z, Blocks.POLISHED_DEEPSLATE.getDefaultState());
						case SOUL_LANTERN -> b.set(x, y, z, Blocks.SOUL_LANTERN.getDefaultState());
						case EXPOSED_BONE -> b.set(x, y, z, Blocks.BONE_BLOCK.getDefaultState().with(PillarBlock.AXIS, Direction.Axis.X));
					}
				}
			}
		}
		int count = ring >= 4 ? 8 : ring >= 2 ? 6 : 4;
		int elites = ring >= 4 ? 2 : ring >= 2 ? 1 : 0;
		for (int i = 0; i < count; i++) {
			int[] encounter = layout.encounter(i);
			int x = encounter[0], y = encounter[1], z = encounter[2];
			CampEncounters.Role role = i < 2 ? CampEncounters.Role.SENTRY : i == 2 || i == 6
					? CampEncounters.Role.SLEEPER : i == 3 ? CampEncounters.Role.PATROL : CampEncounters.Role.GUARD;
			boolean elite = i < elites;
			b.mob(mobType(layout.kind(), i), x, y, z, mob -> {
				if (elite) {
					Elites.makeElite(mob, false, b.random);
					TowerFeature.armor(mob, ring);
				}
				CampEncounters.mark(mob, layout.kind(), role, origin);
			});
		}
		int[] captain = layout.captain();
		b.boss(mobType(layout.kind(), 0), captain[0], captain[1], captain[2],
				dev.aptitudes.boss.BossKind.CAMP_CHAMPION,
				mob -> CampEncounters.mark(mob, layout.kind(), CampEncounters.Role.CAPTAIN, origin));
		StructureIndex.record(world, "camp", origin);
		StructureIndex.recordTime(world, "camp", origin, System.nanoTime() - start); // GEN-1
		return true;
	}

	private static int column(int x, int z) {
		return (x + CampLayout.R) * (2 * CampLayout.R + 1) + z + CampLayout.R;
	}

	private static void keepGroundOrFill(StructureWorldAccess world, StructureBuilder b, int x, int y, int z,
			BlockState fill) {
		BlockPos pos = b.at(x, y, z);
		BlockState terrain = world.getBlockState(pos);
		if (!terrain.getFluidState().isEmpty() || !terrain.isSideSolidFullSquare(world, pos, Direction.UP))
			b.set(x, y, z, fill);
	}

	private static BlockState terraceStairs(MinorStructurePalette palette) {
		var stone = palette.stone();
		var stairs = stone.isOf(Blocks.POLISHED_BLACKSTONE_BRICKS) ? Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS
				: stone.isOf(Blocks.DEEPSLATE_BRICKS) ? Blocks.DEEPSLATE_BRICK_STAIRS
				: stone.isOf(Blocks.RED_SANDSTONE) ? Blocks.RED_SANDSTONE_STAIRS
				: stone.isOf(Blocks.SANDSTONE) ? Blocks.SANDSTONE_STAIRS : Blocks.STONE_BRICK_STAIRS;
		return stairs.getDefaultState().with(StairsBlock.FACING, Direction.NORTH);
	}

	private static String loot(Kind kind) {
		return switch (kind) {
			case HUNTER -> "camp_hunter";
			case WARLOCK -> "camp_warlock";
			case BANDIT -> "camp_bandit";
			case RAIDED_MERCHANT -> "camp_raided_merchant";
			case DESERTER -> "camp_deserter";
			case VEIL_CULTIST -> "camp_veil_cultist";
			case RELIC_SEEKER -> "camp_relic_seeker";
		};
	}

	private static EntityType<? extends MobEntity> mobType(Kind kind, int index) {
		return switch (kind) {
			case HUNTER -> EntityType.PILLAGER;
			case WARLOCK -> EntityType.WITCH;
			case BANDIT, RAIDED_MERCHANT -> index % 2 == 0 ? EntityType.VINDICATOR : EntityType.PILLAGER;
			case DESERTER -> EntityType.ZOMBIE;
			case VEIL_CULTIST -> index % 2 == 0 ? EntityType.WITHER_SKELETON : EntityType.SKELETON;
			case RELIC_SEEKER -> index % 3 == 0 ? EntityType.SPIDER : EntityType.ZOMBIE;
		};
	}
}
