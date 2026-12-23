package dev.aptitudes.world;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.StructureWorldAccess;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * V77: índice por mundo de las estructuras del mod ya generadas, para {@code /aptitudes locate}. Las estructuras son
 * {@code Feature}s, así que el {@code /locate} de vanilla no las conoce.
 *
 * <p>La generación corre en hilos de trabajo: ahí solo se encola ({@link #record}) y el hilo del servidor vuelca la cola en el
 * estado persistente cada segundo ({@link #drain}). Solo se indexan las estructuras generadas con esta versión o posterior.</p>
 */
public final class StructureIndex extends PersistentState {
	private static final String NAME = "aptitudes_structures";
	private static final Type<StructureIndex> TYPE = new Type<>(StructureIndex::new, StructureIndex::fromNbt, null);
	private static final ConcurrentLinkedQueue<Pending> QUEUE = new ConcurrentLinkedQueue<>();

	/** Clave opcional del NBT con los tiempos (GEN-1); no es un tipo de estructura. */
	private static final String TIMES = "placement_times";

	/** {@code nanos} = 0: alta de una estructura; mayor que 0: tiempo de colocación que se suma a su origen. */
	private record Pending(String world, String kind, long pos, long nanos) {
	}

	private final Map<String, List<Long>> byKind = new LinkedHashMap<>();
	private final Map<String, Map<Long, Long>> timesByKind = new LinkedHashMap<>();

	public static StructureIndex get(ServerWorld world) {
		return world.getPersistentStateManager().getOrCreate(TYPE, NAME);
	}

	/** Se llama desde la generación (cualquier hilo) al terminar de construir una estructura. */
	public static void record(StructureWorldAccess world, String kind, BlockPos origin) {
		if (!StructureLocateRules.isKind(kind)) return;
		QUEUE.add(new Pending(world.toServerWorld().getRegistryKey().getValue().toString(), kind, origin.asLong(), 0));
	}

	/**
	 * GEN-1: tiempo gastado en colocar (un trozo de) la estructura de {@code origin}. Cualquier hilo. Las estructuras grandes
	 * llaman una vez por chunk, antes o después de {@link #record}, y los tiempos se suman.
	 */
	public static void recordTime(StructureWorldAccess world, String kind, BlockPos origin, long nanos) {
		if (!StructureLocateRules.isKind(kind) || nanos <= 0) return;
		QUEUE.add(new Pending(world.toServerWorld().getRegistryKey().getValue().toString(), kind, origin.asLong(), nanos));
	}

	/** Vuelca la cola en el estado persistente de cada mundo. Solo desde el hilo del servidor. */
	public static void drain(MinecraftServer server) {
		if (QUEUE.isEmpty()) return;
		Pending p;
		while ((p = QUEUE.poll()) != null) {
			for (ServerWorld world : server.getWorlds()) {
				if (world.getRegistryKey().getValue().toString().equals(p.world())) {
					if (p.nanos() > 0) get(world).addTime(p.kind(), p.pos(), p.nanos());
					else get(world).add(p.kind(), p.pos());
					break;
				}
			}
		}
	}

	/**
	 * Olvida lo que quede en la cola sin volcar (OPT-1, M3). Se llama en {@code SERVER_STOPPED}, después del último
	 * {@link #drain} en {@code SERVER_STOPPING}: así nada del mundo cerrado acaba en el índice del siguiente.
	 */
	public static void discardPending() {
		QUEUE.clear();
	}

	void add(String kind, long pos) {
		List<Long> list = byKind.computeIfAbsent(kind, k -> new ArrayList<>());
		if (!list.contains(pos)) {
			list.add(pos);
			markDirty();
		}
	}

	void addTime(String kind, long pos, long nanos) {
		timesByKind.computeIfAbsent(kind, k -> new LinkedHashMap<>()).merge(pos, nanos, Long::sum);
		markDirty();
	}

	/** Nanosegundos acumulados al colocar la estructura de esa posición (0 = sin medida). */
	public long nanos(String kind, long pos) {
		return timesByKind.getOrDefault(kind, Map.of()).getOrDefault(pos, 0L);
	}

	public long[] positions(String kind) {
		List<Long> list = byKind.getOrDefault(kind, List.of());
		long[] out = new long[list.size()];
		for (int i = 0; i < out.length; i++) out[i] = list.get(i);
		return out;
	}

	public int count(String kind) {
		return byKind.getOrDefault(kind, List.of()).size();
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
		for (Map.Entry<String, List<Long>> e : byKind.entrySet()) nbt.putLongArray(e.getKey(), positions(e.getKey()));
		if (!timesByKind.isEmpty()) {
			NbtCompound times = new NbtCompound();
			for (Map.Entry<String, Map<Long, Long>> e : timesByKind.entrySet()) {
				NbtCompound kind = new NbtCompound();
				kind.putLongArray("positions", e.getValue().keySet().stream().mapToLong(Long::longValue).toArray());
				kind.putLongArray("nanos", e.getValue().values().stream().mapToLong(Long::longValue).toArray());
				times.put(e.getKey(), kind);
			}
			nbt.put(TIMES, times);
		}
		return nbt;
	}

	static StructureIndex fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
		StructureIndex index = new StructureIndex();
		for (String kind : StructureLocateRules.KINDS) {
			if (!nbt.contains(kind)) continue;
			List<Long> list = new ArrayList<>();
			for (long p : nbt.getLongArray(kind)) list.add(p);
			index.byKind.put(kind, list);
		}
		NbtCompound times = nbt.getCompound(TIMES); // vacío en los índices anteriores a GEN-1
		for (String kind : StructureLocateRules.KINDS) {
			long[] positions = times.getCompound(kind).getLongArray("positions");
			long[] nanos = times.getCompound(kind).getLongArray("nanos");
			if (positions.length == 0 || positions.length != nanos.length) continue;
			Map<Long, Long> map = new LinkedHashMap<>();
			for (int i = 0; i < positions.length; i++) map.put(positions[i], nanos[i]);
			index.timesByKind.put(kind, map);
		}
		return index;
	}
}
