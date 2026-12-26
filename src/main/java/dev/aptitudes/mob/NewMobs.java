package dev.aptitudes.mob;

import dev.aptitudes.Aptitudes;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.Item.Settings;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registry;

/** Registro de los enemigos nuevos de v65: Errante Velado (Niebla) y Custodio de las Cuatro Llaves (templo). */
public final class NewMobs {
	public static final EntityType<ErranteEntity> ERRANTE = Registry.register(Registries.ENTITY_TYPE,
			Aptitudes.id("errante_velado"),
			// GEN-2: en el suelo y en la oscuridad, como los monstruos vanilla (ahora aparece también de forma natural).
			net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(ErranteEntity::new, SpawnGroup.MONSTER,
							mob -> mob.spawnRestriction(net.minecraft.entity.SpawnLocationTypes.ON_GROUND,
									net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
									net.minecraft.entity.mob.HostileEntity::canSpawnInDark))
					.dimensions(0.75f, 1.85f).maxTrackingRange(8)
					.build("errante_velado"));

	public static final EntityType<CustodioEntity> CUSTODIO = Registry.register(Registries.ENTITY_TYPE,
			Aptitudes.id("custodio_cuatro_llaves"),
			EntityType.Builder.create(CustodioEntity::new, SpawnGroup.MONSTER)
					.dimensions(1.15f, 2.35f).maxTrackingRange(12).makeFireImmune()
					.build("custodio_cuatro_llaves"));

	/** Escorificador de Hierro (v65): Nether natural y Lluvia de brasas. Inmune al fuego. MOB-3: caja de 1,4 × 2,7. */
	public static final EntityType<EscorificadorEntity> ESCORIFICADOR = Registry.register(Registries.ENTITY_TYPE,
			Aptitudes.id("escorificador_hierro"),
			// GEN-2: en el suelo; sin regla podía aparecer en cualquier sitio (aire, lava). Ignora la luz, como los del Nether.
			net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder.createMob(EscorificadorEntity::new, SpawnGroup.MONSTER,
							mob -> mob.spawnRestriction(net.minecraft.entity.SpawnLocationTypes.ON_GROUND,
									net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
									net.minecraft.entity.mob.HostileEntity::canSpawnIgnoreLightLevel))
					.dimensions(EscorificadorRules.WIDTH, EscorificadorRules.HEIGHT).maxTrackingRange(10).makeFireImmune()
					.build("escorificador_hierro"));

	public static final Item ESCORIFICADOR_EGG = Registry.register(Registries.ITEM, Aptitudes.id("escorificador_hierro_spawn_egg"),
			new SpawnEggItem(ESCORIFICADOR, 0x3A3D48, 0xFF8A3D, new Settings()));

	public static final Item ERRANTE_EGG = Registry.register(Registries.ITEM, Aptitudes.id("errante_velado_spawn_egg"),
			new SpawnEggItem(ERRANTE, 0x34383D, 0x65D6D0, new Settings()));

	/** ENT-1: muñeco de entrenamiento. Sin generación natural: solo se coloca con su huevo, fabricable en la Mesa del gremio. */
	public static final EntityType<TrainingDummyEntity> TRAINING_DUMMY = Registry.register(Registries.ENTITY_TYPE,
			Aptitudes.id("training_dummy"),
			EntityType.Builder.create(TrainingDummyEntity::new, SpawnGroup.MISC)
					.dimensions(0.6f, 1.9f).maxTrackingRange(10).makeFireImmune()
					.build("training_dummy"));

	public static final Item TRAINING_DUMMY_EGG = Registry.register(Registries.ITEM, Aptitudes.id("training_dummy_spawn_egg"),
			new SpawnEggItem(TRAINING_DUMMY, 0xC9A227, 0x6B4A2E, new Settings()));

	private NewMobs() {}

	public static void register() {
		FabricDefaultAttributeRegistry.register(ERRANTE, ErranteEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CUSTODIO, CustodioEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(ESCORIFICADOR, EscorificadorEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(TRAINING_DUMMY, TrainingDummyEntity.createAttributes());
		// GEN-2: las apariciones naturales (Escorificador en el Nether, Osario y Errante en la Superficie) salen de la tabla única.
		ModSpawns.register();
		ItemGroupEvents.modifyEntriesEvent(RegistryKey.of(RegistryKeys.ITEM_GROUP, Aptitudes.id("items")))
				.register(entries -> {
					entries.add(ERRANTE_EGG); // huevos en la pestaña creativa
					entries.add(ESCORIFICADOR_EGG);
					entries.add(TRAINING_DUMMY_EGG);
				});
	}
}
