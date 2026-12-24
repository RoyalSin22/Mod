package dev.aptitudes.client.render;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.training.TrainingDummyEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.util.Identifier;

/** Muñeco de entrenamiento: modelo bípedo de vanilla con textura propia (tools/textures/gen_training_dummy.py). */
final class TrainingDummyRenderer extends BipedEntityRenderer<TrainingDummyEntity, BipedEntityModel<TrainingDummyEntity>> {
	private static final Identifier TEXTURE = Aptitudes.id("textures/entity/training_dummy.png");

	TrainingDummyRenderer(EntityRendererFactory.Context context) {
		super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.ZOMBIE)), 0.5f);
	}

	@Override
	public Identifier getTexture(TrainingDummyEntity entity) {
		return TEXTURE;
	}
}
