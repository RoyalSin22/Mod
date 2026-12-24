package dev.aptitudes.logic;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.List;
import java.util.UUID;

/** Guarda con cada mundo los {@link PlantedSaplings}: un árbol puede tardar más que una sesión en crecer. */
public final class SaplingState extends PersistentState {
	private static final String NAME = "aptitudes_saplings";
	private static final Type<SaplingState> TYPE = new Type<>(SaplingState::new, SaplingState::fromNbt, null);

	final PlantedSaplings saplings = new PlantedSaplings(20_000);

	public static SaplingState get(ServerWorld world) {
		return world.getPersistentStateManager().getOrCreate(TYPE, NAME);
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
		List<Long> positions = saplings.positions();
		long[] pos = new long[positions.size()];
		long[] owner = new long[positions.size() * 2];
		for (int i = 0; i < pos.length; i++) {
			pos[i] = positions.get(i);
			UUID id = saplings.owner(pos[i]);
			owner[2 * i] = id.getMostSignificantBits();
			owner[2 * i + 1] = id.getLeastSignificantBits();
		}
		nbt.putLongArray("positions", pos);
		nbt.putLongArray("owners", owner);
		return nbt;
	}

	private static SaplingState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
		SaplingState state = new SaplingState();
		long[] pos = nbt.getLongArray("positions");
		long[] owner = nbt.getLongArray("owners");
		for (int i = 0; i < pos.length && 2 * i + 1 < owner.length; i++) {
			state.saplings.plant(pos[i], new UUID(owner[2 * i], owner[2 * i + 1]));
		}
		return state;
	}
}
