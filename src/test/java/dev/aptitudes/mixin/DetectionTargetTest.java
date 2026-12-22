package dev.aptitudes.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** {@link DetectionMixin} no falla al arrancar si su método cambia de nombre ({@code require = 0}): esta prueba sí. */
class DetectionTargetTest {
	@Test
	void theVanillaMethodExists() throws NoSuchMethodException {
		assertEquals(double.class,
				LivingEntity.class.getDeclaredMethod("getAttackDistanceScalingFactor", Entity.class).getReturnType());
	}
}
