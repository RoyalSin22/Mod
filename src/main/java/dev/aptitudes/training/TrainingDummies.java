package dev.aptitudes.training;

import dev.aptitudes.Aptitudes;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/** Registro del muñeco de entrenamiento (ENT-1). */
public final class TrainingDummies {
	public static final EntityType<TrainingDummyEntity> TYPE = Registry.register(Registries.ENTITY_TYPE,
			Aptitudes.id("training_dummy"),
			EntityType.Builder.<TrainingDummyEntity>create(TrainingDummyEntity::new, SpawnGroup.MISC)
					.dimensions(0.6f, 1.95f).maxTrackingRange(8)
					.build("training_dummy"));

	private TrainingDummies() {
	}

	public static void register() {
		FabricDefaultAttributeRegistry.register(TYPE, TrainingDummyEntity.createAttributes());
		AttackEntityCallback.EVENT.register(TrainingDummyEntity::pickUp);
	}
}
