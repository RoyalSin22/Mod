package dev.aptitudes.client.render;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.boss.GreatOssuaryEntity;
import dev.aptitudes.boss.GreatOssuaryVisualRules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * MOB-5 (F8): el Gran Osario dibuja solo lo que corresponde a su fase. Los cristales vivos y los brazos de la fase III
 * se ocultan hasta su fase ({@link GreatOssuaryVisualRules}), los cristales brillan con la máscara emisiva y la fase III
 * añade las fisuras verdes como capa aditiva a brillo completo. El cadáver no gira: el clip {@code death} ya derriba
 * el modelo.
 */
final class GreatOssuaryRenderer extends GeoEntityRenderer<GreatOssuaryEntity> {
	private static final Identifier FISSURES = Aptitudes.id("textures/entity/gran_osario_quebrado_fisuras_fase3.png");

	GreatOssuaryRenderer(EntityRendererFactory.Context context) {
		super(context, new DefaultedEntityGeoModel<>(Aptitudes.id("gran_osario_quebrado"), true));
		addRenderLayer(new AutoGlowingGeoLayer<>(this));
		addRenderLayer(new FissureLayer(this));
	}

	@Override
	protected float getDeathMaxRotation(GreatOssuaryEntity entity) {
		return 0;
	}

	@Override
	public void preRender(MatrixStack matrices, GreatOssuaryEntity entity, BakedGeoModel model,
						  VertexConsumerProvider buffers, VertexConsumer vertices, boolean isReRender,
						  float tickDelta, int light, int overlay, int colour) {
		// El modelo horneado es compartido: se fija el estado de cada hueso antes de dibujar cada jefe.
		if (!isReRender) {
			int phase = entity.visualPhase();
			for (String name : GreatOssuaryVisualRules.PHASED_BONES) {
				model.getBone(name).ifPresent(bone -> bone.setHidden(GreatOssuaryVisualRules.hidden(name, phase)));
			}
		}
		super.preRender(matrices, entity, model, buffers, vertices, isReRender, tickDelta, light, overlay, colour);
	}

	/** Fisuras de la fase III: textura aparte (512×512, alfa binario) sumada a brillo completo. */
	private static final class FissureLayer extends GeoRenderLayer<GreatOssuaryEntity> {
		private FissureLayer(GeoEntityRenderer<GreatOssuaryEntity> renderer) {
			super(renderer);
		}

		@Override
		public void render(MatrixStack matrices, GreatOssuaryEntity entity, BakedGeoModel model, RenderLayer layer,
						   VertexConsumerProvider buffers, VertexConsumer vertices, float tickDelta, int light, int overlay) {
			if (!GreatOssuaryVisualRules.showsFissures(entity.visualPhase()) || entity.isInvisible()
					|| MinecraftClient.getInstance().hasOutline(entity)) return;
			RenderLayer eyes = RenderLayer.getEyes(FISSURES);
			getRenderer().reRender(model, matrices, buffers, entity, eyes, buffers.getBuffer(eyes), tickDelta,
					LightmapTextureManager.MAX_LIGHT_COORDINATE, overlay,
					getRenderer().getRenderColor(entity, tickDelta, light).argbInt());
		}
	}
}
