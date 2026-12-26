package dev.aptitudes.boss;

import dev.aptitudes.ability.CombatEvents;
import dev.aptitudes.logic.ContributionRules.Source;
import dev.aptitudes.logic.HealRules;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * COOP-1: anota en los jefes animados lo que no es daño: los golpes del jefe (o de sus invocaciones) que un jugador recibe o
 * bloquea, y la curación efectiva a otro jugador que ya participa en el combate. El daño lo anota {@link AnimatedBossEntity}.
 */
public final class BossContribution {
	private BossContribution() {
	}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (!(entity instanceof ServerPlayerEntity player) || baseDamage <= 0) return;
			AnimatedBossEntity boss = bossBehind(player, source.getAttacker());
			if (boss != null) boss.addCredit(player.getUuid(), Source.TAKEN, baseDamage);
		});
		CombatEvents.addListener(new CombatEvents.Listener() {
			@Override
			public void onHeal(ServerPlayerEntity healer, LivingEntity target, HealRules.Kind kind, double effective, double over, int tick) {
				if (!kind.support() || healer == target || effective <= 0) return;
				if (!(target instanceof ServerPlayerEntity ally) || ally.getWorld() != healer.getWorld()) return;
				for (AnimatedBossEntity boss : bossesNear(ally)) {
					if (boss.participates(ally.getUuid())) boss.addCredit(healer.getUuid(), Source.SUPPORT, (float) effective);
				}
			}
		});
	}

	/** El jefe responsable del golpe: el propio atacante, o el jefe cercano que invocó al atacante. */
	private static AnimatedBossEntity bossBehind(ServerPlayerEntity player, Entity attacker) {
		if (attacker instanceof AnimatedBossEntity boss) return boss;
		if (attacker == null || !attacker.getCommandTags().contains(GreatOssuaryEntity.ADD_TAG)) return null;
		for (AnimatedBossEntity boss : bossesNear(player)) {
			if (boss.ownsAdd(attacker.getUuid())) return boss;
		}
		return null;
	}

	private static java.util.List<AnimatedBossEntity> bossesNear(ServerPlayerEntity player) {
		return player.getServerWorld().getEntitiesByClass(AnimatedBossEntity.class,
				player.getBoundingBox().expand(AnimatedBossEntity.CREDIT_RANGE), LivingEntity::isAlive);
	}
}
