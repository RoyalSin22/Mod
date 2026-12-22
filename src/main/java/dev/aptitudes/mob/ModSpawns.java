package dev.aptitudes.mob;

import dev.aptitudes.Aptitudes;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;

import java.util.function.Predicate;

/**
 * GEN-2: registra las apariciones naturales de {@link SpawnTableRules#NATURAL} con la escala {@code modSpawnScale}. La
 * escala se lee al arrancar: cambiarla pide reiniciar el servidor. Un peso escalado a 0 no registra la aparición.
 */
public final class ModSpawns {
	private ModSpawns() {}

	public static void register() {
		int scale = Aptitudes.config().modSpawnScale;
		for (SpawnTableRules.Natural n : SpawnTableRules.NATURAL) {
			int weight = SpawnTableRules.scaled(n.weight(), scale);
			if (weight <= 0) continue;
			EntityType<?> type = Registries.ENTITY_TYPE.get(Identifier.of(n.entity()));
			BiomeModifications.addSpawn(selector(n), SpawnGroup.MONSTER, type, weight, n.min(), n.max());
		}
	}

	private static Predicate<BiomeSelectionContext> selector(SpawnTableRules.Natural n) {
		Predicate<BiomeSelectionContext> dimension = n.where() == SpawnTableRules.Where.NETHER
				? BiomeSelectors.foundInTheNether() : BiomeSelectors.foundInOverworld();
		if (n.biomes().isEmpty()) return dimension;
		@SuppressWarnings("unchecked")
		RegistryKey<Biome>[] keys = n.biomes().stream()
				.map(id -> RegistryKey.of(RegistryKeys.BIOME, Identifier.of(id))).toArray(RegistryKey[]::new);
		return dimension.and(BiomeSelectors.includeByKey(keys));
	}
}
