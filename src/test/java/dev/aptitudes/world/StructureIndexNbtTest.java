package dev.aptitudes.world;

import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class StructureIndexNbtTest {
	@Test
	void oldIndexWithoutTimesStillLoads() {
		NbtCompound nbt = new NbtCompound();
		nbt.putLongArray("camp", new long[] {1L, 2L});
		StructureIndex index = StructureIndex.fromNbt(nbt, null);
		assertArrayEquals(new long[] {1L, 2L}, index.positions("camp"));
		assertEquals(0L, index.nanos("camp", 1L));
		assertFalse(index.writeNbt(new NbtCompound(), null).contains("placement_times"));
	}

	@Test
	void roundTripKeepsPositionsAndSumsTimes() {
		StructureIndex index = new StructureIndex();
		index.addTime("custodian_temple", 10L, 300L); // un trozo puede llegar antes que el origen
		index.add("custodian_temple", 10L);
		index.addTime("custodian_temple", 10L, 200L);
		index.add("camp", 20L);

		NbtCompound nbt = index.writeNbt(new NbtCompound(), null);
		assertArrayEquals(new long[] {10L}, nbt.getLongArray("custodian_temple"));
		assertArrayEquals(new long[] {20L}, nbt.getLongArray("camp"));

		StructureIndex loaded = StructureIndex.fromNbt(nbt, null);
		assertArrayEquals(new long[] {10L}, loaded.positions("custodian_temple"));
		assertArrayEquals(new long[] {20L}, loaded.positions("camp"));
		assertEquals(500L, loaded.nanos("custodian_temple", 10L));
		assertEquals(0L, loaded.nanos("camp", 20L));
		assertEquals(0, loaded.count("placement_times"));
	}

	@Test
	void mismatchedArraysDropOnlyThatKind() {
		NbtCompound camp = new NbtCompound();
		camp.putLongArray("positions", new long[] {1L, 2L});
		camp.putLongArray("nanos", new long[] {5L});
		NbtCompound tower = new NbtCompound();
		tower.putLongArray("positions", new long[] {3L});
		tower.putLongArray("nanos", new long[] {7L});
		NbtCompound times = new NbtCompound();
		times.put("camp", camp);
		times.put("tower", tower);
		NbtCompound nbt = new NbtCompound();
		nbt.putLongArray("camp", new long[] {1L, 2L});
		nbt.put("placement_times", times);

		StructureIndex index = StructureIndex.fromNbt(nbt, null);
		assertArrayEquals(new long[] {1L, 2L}, index.positions("camp"));
		assertEquals(0L, index.nanos("camp", 1L));
		assertEquals(7L, index.nanos("tower", 3L));
	}
}
