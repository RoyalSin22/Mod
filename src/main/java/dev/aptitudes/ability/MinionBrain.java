package dev.aptitudes.ability;

import dev.aptitudes.logic.SummonTargetRules;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * "Cerebro" de los esbirros del Nigromante, ejecutado cada 10 ticks.
 *
 * <p>No sustituye la IA vanilla del zombi/esqueleto: solo le elige el objetivo
 * (lo que ataca a su dueño, o el hostil más cercano) y lo mantiene cerca del
 * dueño. El muñeco de entrenamiento (ENT-1) es el último recurso, también para el resto de
 * invocaciones ({@link #tickSummon}). Que nunca ataquen a jugadores lo garantiza el mixin de
 * {@code MobEntity#setTarget} mediante {@link AbilityState#shouldBlockTarget}.</p>
 */
final class MinionBrain {
	private static final double GUARD_RADIUS = 16.0;
	private static final double FOLLOW_DISTANCE = 6.0;
	private static final double TELEPORT_DISTANCE = 28.0;

	private MinionBrain() {
	}

	static void tick(MobEntity minion, ServerPlayerEntity owner) {
		if (minion.getWorld() != owner.getWorld()) {
			minion.discard();
			return;
		}
		// Salvaguarda final: si el dueño también está bajo el agua, teletransportarlo no lo saca. Cuando el
		// zombi EMPIEZA a convertirse (todavía faltan 15 s para que sea un ahogado), se disuelve: así nunca
		// aparece un ahogado hostil sin etiqueta de esbirro. Sin mixin, con el estado público de vanilla.
		if (minion instanceof net.minecraft.entity.mob.ZombieEntity zombie && zombie.isConvertingInWater()) {
			if (minion.getWorld() instanceof net.minecraft.server.world.ServerWorld sw) {
				sw.spawnParticles(net.minecraft.particle.ParticleTypes.BUBBLE_POP, minion.getX(), minion.getBodyY(0.5),
						minion.getZ(), 20, 0.3, 0.5, 0.3, 0.05);
			}
			minion.discard();
			return;
		}
		double distance = minion.distanceTo(owner);
		// Un zombi sumergido acabaría convirtiéndose en ahogado (entidad nueva, sin etiqueta de esbirro).
		if (distance > TELEPORT_DISTANCE || minion.isSubmergedInWater()) {
			minion.requestTeleport(owner.getX(), owner.getY(), owner.getZ());
			minion.setTarget(null);
			return;
		}

		LivingEntity target = minion.getTarget();
		boolean invalid = target == null || !target.isAlive() || target instanceof PlayerEntity
				|| AbilityState.isSummon(target) || target.distanceTo(owner) > GUARD_RADIUS;
		if (invalid || Targeting.isDummy(target)) { // ENT-1: con el muñeco se vuelve a elegir siempre
			LivingEntity next = pickTarget(minion, owner);
			minion.setTarget(next);
			target = next;
		}

		if (target == null && distance > FOLLOW_DISTANCE) {
			minion.getNavigation().startMovingTo(owner, 1.2);
		}
	}

	/**
	 * ENT-1: invocaciones sin cerebro propio (gólems y lobos). Los enemigos reales los sigue eligiendo su IA vanilla; aquí
	 * solo se les da el muñeco cuando no hay otra cosa y se les quita cuando la hay.
	 */
	static void tickSummon(MobEntity summon, ServerPlayerEntity owner) {
		if (summon.getWorld() != owner.getWorld()) return;
		LivingEntity target = summon.getTarget();
		if (target == null || !target.isAlive()) {
			LivingEntity next = pickTarget(summon, owner);
			if (Targeting.isDummy(next)) summon.setTarget(next);
			return;
		}
		leaveDummy(summon, owner);
	}

	/** ENT-1: suelta el muñeco si hay un enemigo real o si el dueño se ha alejado de él. */
	static void leaveDummy(MobEntity pet, ServerPlayerEntity owner) {
		LivingEntity target = pet.getTarget();
		if (!Targeting.isDummy(target)) return;
		LivingEntity next = pickTarget(pet, owner);
		if (next != null && !Targeting.isDummy(next)) pet.setTarget(next);
		else if (target.distanceTo(owner) > GUARD_RADIUS) pet.setTarget(null);
	}

	private static LivingEntity pickTarget(MobEntity minion, ServerPlayerEntity owner) {
		// Prioridad 1: quien está atacando al dueño.
		LivingEntity attacker = owner.getAttacker();
		if (attacker != null && attacker.isAlive() && !(attacker instanceof PlayerEntity)
				&& !AbilityState.isSummon(attacker) && attacker.distanceTo(owner) <= GUARD_RADIUS) {
			return attacker;
		}
		// Prioridad 2: el hostil más cercano al esbirro dentro del radio de guardia del dueño (el muñeco, el último).
		return Targeting.hostilesAround(owner, GUARD_RADIUS).stream()
				.filter(e -> !(minion instanceof IronGolemEntity && e instanceof CreeperEntity)) // los gólems no van a por creepers
				.min(SummonTargetRules.order(Targeting::isDummy, minion::squaredDistanceTo))
				.orElse(null);
	}
}
