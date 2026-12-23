package dev.aptitudes.logic;

import dev.aptitudes.Aptitudes;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Detecta colocaciones REALES de bloques por jugadores, sin mixins.
 *
 * <p>{@code UseBlockCallback} se dispara antes de colocar, sin saber si la colocación tendrá éxito.
 * Se anota la posición prevista y, al final del tick, se comprueba que allí está el bloque del objeto
 * usado y que antes no estaba. Solo entonces se registra en {@link #LOG} (para no dar XP por romperlo)
 * y se avisa a los oyentes (XP de Ingeniero/Druida por colocar).</p>
 */
public final class PlacementTracker {
	/** Bloques colocados por jugadores: romperlos no da XP de habilidad. 100 000 posiciones por mundo. */
	public static final PlacedBlockLog LOG = new PlacedBlockLog(100_000);

	/**
	 * Posiciones donde se plantó un brote y aún no se ha talado un árbol (FIX-08): replantar ahí no cuenta para la prueba
	 * del Druida. Va aparte de {@link #LOG} porque el brote acaba siendo un tronco natural. Solo en memoria.
	 */
	private static final PlacedBlockLog PLANTED = new PlacedBlockLog(20_000);

	/** Oyente de colocaciones confirmadas. */
	public interface Listener {
		/** @param repeated brote plantado donde ya se había plantado otro sin que se talara un árbol */
		void onPlaced(ServerPlayerEntity player, Item item, BlockPos pos, boolean repeated);
	}

	private record Pending(ServerPlayerEntity player, ServerWorld world, BlockPos pos, Item item, Block block,
						   BlockState before) {}

	private static final List<Pending> PENDING = new ArrayList<>();
	private static final List<Listener> LISTENERS = new CopyOnWriteArrayList<>();

	private PlacementTracker() {
	}

	public static void addListener(Listener listener) {
		LISTENERS.add(listener);
	}

	public static void register() {
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			if (world.isClient() || !(player instanceof ServerPlayerEntity sp) || !(world instanceof ServerWorld sw)) {
				return ActionResult.PASS;
			}
			Item item = player.getStackInHand(hand).getItem();
			if (!(item instanceof BlockItem blockItem)) return ActionResult.PASS;
			BlockPos clicked = hit.getBlockPos();
			BlockPos target = sw.getBlockState(clicked).isReplaceable() ? clicked : clicked.offset(hit.getSide());
			if (PENDING.size() < 4096) { // tope defensivo por tick
				PENDING.add(new Pending(sp, sw, target.toImmutable(), item, blockItem.getBlock(), sw.getBlockState(target)));
			}
			return ActionResult.PASS; // nunca interfiere con la colocación
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> confirm());
		// v36: el registro se guarda con cada mundo. Al cargar se lee; al descargar (después de guardar) se
		// olvida, para no mezclar partidas distintas abiertas en el mismo cliente.
		ServerWorldEvents.LOAD.register((server, world) -> PlacedBlocksState.get(world).attach(key(world), LOG));
		ServerWorldEvents.UNLOAD.register((server, world) -> {
			LOG.clear(key(world));
			PLANTED.clear(key(world));
		});
	}

	private static void confirm() {
		if (PENDING.isEmpty()) return;
		List<Pending> batch = new ArrayList<>(PENDING);
		PENDING.clear();
		for (Pending p : batch) {
			BlockState now = p.world().getBlockState(p.pos());
			if (!now.isOf(p.block()) || p.before().isOf(p.block())) continue; // no se colocó (o ya estaba)
			if (p.player().isRemoved()) continue;
			// Plantas (brotes, cultivos, hongos) no se registran: crecen y se transforman (un brote acaba
			// siendo el tronco de un árbol natural), y plantar/cosechar es el juego normal de Agricultura.
			// Las flores sí (FIX-08): no se transforman, y colocarlas y romperlas daba prueba de Herbolista.
			boolean sapling = now.isIn(BlockTags.SAPLINGS); // el propágulo de mangle también está en FLOWERS
			if (!(p.block() instanceof net.minecraft.block.PlantBlock) || now.isIn(BlockTags.FLOWERS) && !sapling) {
				LOG.mark(key(p.world()), p.pos().asLong());
				PlacedBlocksState.get(p.world()).markDirty();
			} else {
				consumePlaced(p.world(), p.pos()); // marca vieja de un bloque que no rompió un jugador
			}
			boolean repeated = sapling && !PLANTED.markNew(key(p.world()), p.pos().asLong());
			for (Listener l : LISTENERS) {
				try {
					l.onPlaced(p.player(), p.item(), p.pos(), repeated);
				} catch (RuntimeException e) {
					Aptitudes.LOGGER.error("[Aptitudes] Error en un oyente de colocación", e);
				}
			}
		}
	}

	/**
	 * Un jugador ha roto {@code state}: ¿lo había colocado un jugador? Consume la marca, así que se llama UNA sola vez por
	 * rotura ({@code XpEvents.onBlockBroken}) y el resultado se pasa a quien lo necesite.
	 */
	static boolean onBroken(World world, BlockPos pos, BlockState state) {
		// Las flores altas se marcan por la mitad inferior, pero se pueden romper por la superior.
		boolean upper = state.getBlock() instanceof TallPlantBlock
				&& state.get(TallPlantBlock.HALF) == DoubleBlockHalf.UPPER;
		boolean placed = consumePlaced(world, upper ? pos.down() : pos);
		if (state.isIn(BlockTags.SAPLINGS)) return placed || PLANTED.contains(key(world), pos.asLong());
		if (!placed && state.isIn(BlockTags.LOGS)) {
			// Árbol crecido y talado: se puede replantar. Con los vecinos, por los troncos de 2×2 que Tala derriba sin
			// evento, y hacia abajo, porque el mangle crece sobre raíces y se puede empezar a talar por arriba.
			for (BlockPos near : BlockPos.iterate(pos.add(-1, -8, -1), pos.add(1, 0, 1))) {
				PLANTED.consume(key(world), near.asLong());
			}
		}
		return placed;
	}

	/** ¿El bloque en {@code pos} lo colocó un jugador? Lo olvida (se está rompiendo). */
	private static boolean consumePlaced(World world, BlockPos pos) {
		boolean placed = LOG.consume(key(world), pos.asLong());
		if (placed && world instanceof ServerWorld sw) PlacedBlocksState.get(sw).markDirty();
		return placed;
	}

	private static String key(World world) {
		return world.getRegistryKey().getValue().toString();
	}
}
