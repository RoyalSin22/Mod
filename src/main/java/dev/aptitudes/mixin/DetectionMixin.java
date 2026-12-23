package dev.aptitudes.mixin;

import dev.aptitudes.ability.ElementEvolution;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * V103 (fase 3): la utilidad de Sombra reduce la distancia a la que las criaturas te detectan. Es el mismo factor que ya
 * reducen agacharse o la invisibilidad: solo cuenta al buscar objetivo, no al perseguir, vengarse ni golpear, y por eso no va
 * en {@code AbilityState.shouldBlockTarget}. {@code DetectionTargetTest} comprueba que el método existe.
 */
@Mixin(LivingEntity.class)
public abstract class DetectionMixin {

	@Inject(method = "getAttackDistanceScalingFactor", at = @At("RETURN"), cancellable = true, require = 0)
	private void aptitudes$shadowDetection(Entity observer, CallbackInfoReturnable<Double> cir) {
		double factor = ElementEvolution.detection((LivingEntity) (Object) this);
		if (factor != 1) cir.setReturnValue(cir.getReturnValueD() * factor);
	}
}
