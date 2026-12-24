package dev.aptitudes.logic;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.function.Consumer;

/** Revisa cada segundo, solo en chunks cargados, qué retoños plantados ya son árboles (sin mixins). */
public final class SaplingGrowth {
	private static final int INTERVAL_TICKS = 20;

	private SaplingGrowth() {
	}

	public static void track(ServerPlayerEntity player, BlockPos pos) {
		SaplingState state = SaplingState.get(player.getServerWorld());
		state.saplings.plant(pos.asLong(), player.getUuid());
		state.markDirty();
	}

	/** {@code onTree} recibe al dueño una vez por árbol; si está desconectado, el árbol espera a que vuelva. */
	public static void register(Consumer<ServerPlayerEntity> onTree) {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTicks() % INTERVAL_TICKS != 0) return;
			for (ServerWorld world : server.getWorlds()) check(server, world, onTree);
		});
	}

	private static void check(MinecraftServer server, ServerWorld world, Consumer<ServerPlayerEntity> onTree) {
		SaplingState state = SaplingState.get(world);
		for (long packed : state.saplings.positions()) {
			if (state.saplings.owner(packed) == null) continue; // ya contado como parte de un árbol de 2×2
			BlockPos pos = BlockPos.fromLong(packed);
			if (!world.isChunkLoaded(pos)) continue;
			PlantedSaplings.Spot spot = spot(world, pos);
			if (spot == PlantedSaplings.Spot.SAPLING) continue;
			if (spot == PlantedSaplings.Spot.TREE) {
				ServerPlayerEntity owner = server.getPlayerManager().getPlayer(state.saplings.owner(packed));
				if (owner == null) continue;
				// Roble oscuro, abeto y jungla gigantes: los retoños vecinos son el mismo árbol.
				for (BlockPos near : BlockPos.iterate(pos.add(-1, 0, -1), pos.add(1, 0, 1))) {
					if (world.isChunkLoaded(near) && spot(world, near) == PlantedSaplings.Spot.TREE) {
						state.saplings.remove(near.asLong());
					}
				}
				onTree.accept(owner);
			} else {
				state.saplings.remove(packed);
			}
			state.markDirty();
		}
	}

	private static PlantedSaplings.Spot spot(ServerWorld world, BlockPos pos) {
		BlockState block = world.getBlockState(pos);
		return PlantedSaplings.spot(block.isIn(BlockTags.SAPLINGS),
				block.isIn(BlockTags.LOGS) || block.isOf(Blocks.MANGROVE_ROOTS),
				PlacementTracker.LOG.contains(world.getRegistryKey().getValue().toString(), pos.asLong()));
	}
}
