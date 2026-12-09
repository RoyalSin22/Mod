package dev.aptitudes.world;

import dev.aptitudes.Aptitudes;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;

/**
 * Registro de las estructuras del mod. Son {@code Feature}s colocadas por los JSON
 * de {@code data/aptitudes/worldgen} (rareza en {@code placed_feature/*.json}) y
 * añadidas a todos los biomas del Overworld.
 */
public final class ModWorldGen {
	public static final Feature<DefaultFeatureConfig> TOWER = Registry.register(Registries.FEATURE,
			Aptitudes.id("tower"), new TowerFeature(DefaultFeatureConfig.CODEC));
	public static final Feature<DefaultFeatureConfig> BONFIRE_SHRINE = Registry.register(Registries.FEATURE,
			Aptitudes.id("bonfire_shrine"), new BonfireShrineFeature(DefaultFeatureConfig.CODEC));
	public static final Feature<DefaultFeatureConfig> CAMP = Registry.register(Registries.FEATURE,
			Aptitudes.id("camp"), new CampFeature(DefaultFeatureConfig.CODEC));
	/** V89: Templo del Custodio desértico de 112×112, generado por columnas en 49 chunks. */
	public static final Feature<DefaultFeatureConfig> CUSTODIAN_TEMPLE = Registry.register(Registries.FEATURE,
			Aptitudes.id("custodian_temple"), new DesertTempleFeature(DefaultFeatureConfig.CODEC));

	/** V86: Las Tres Torres Señoriales (superficie, tres torres; ver {@code dungeon/TowersLayout}). */
	public static final Feature<DefaultFeatureConfig> THREE_TOWERS = Registry.register(Registries.FEATURE,
			Aptitudes.id("three_towers"), new ThreeTowersFeature(DefaultFeatureConfig.CODEC));

	private ModWorldGen() {
	}

	public static void init() {
		CampEncounters.init();
		ThreeTowersFeature.init();
		DesertTempleFeature.init();
		Registry.register(Registries.PLACEMENT_MODIFIER_TYPE, Aptitudes.id("region_grid"), RegionGridPlacement.TYPE);
		dev.aptitudes.dungeon.TowersBlocks.register(); // V86 fase 3: bloque controlador y muerte de los jefes
		StructureSearch.init(); // V77: búsqueda activa de /aptitudes locate, repartida entre ticks
		// V77: vuelca el índice de estructuras (/aptitudes locate) desde el hilo del servidor.
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTicks() % 20 == 0) StructureIndex.drain(server);
		});
		// OPT-1 (M3): último volcado con los mundos aún abiertos (se guarda con ellos) y cola vacía al terminar.
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(StructureIndex::drain);
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> StructureIndex.discardPending());
		// T3d: en chunks nuevos el Templo del Custodio sustituye al templo sellado antiguo (v64), cuyo feature y datos siguen
		// registrados para que los templos ya generados en mundos existentes sigan funcionando.
		for (String id : new String[]{"tower", "bonfire_shrine", "camp", "custodian_temple", "three_towers"}) {
			BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.SURFACE_STRUCTURES,
					RegistryKey.of(RegistryKeys.PLACED_FEATURE, Aptitudes.id(id)));
		}
	}
}
