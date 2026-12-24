package dev.aptitudes.ability;

import dev.aptitudes.logic.HealRules;
import dev.aptitudes.role.Element;
import dev.aptitudes.role.Fusion;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;
import java.util.function.IntConsumer;

import static dev.aptitudes.ability.FusionRules.*;

/**
 * V103: efectos de las fusiones de la mezcla al vuelo ({@link Fusion}). Sustituyen al efecto del elemento en Proyectil,
 * Estallido, Ráfaga y Lanza. Cada objetivo recibe un solo golpe por lanzamiento: un segundo golpe en el mismo tick lo
 * anularía la invulnerabilidad breve de Minecraft.
 */
public final class ElementFusions {
	private ElementFusions() {
	}

	/** Elemento cuyo estilo visual y sonoro usa la fusión. */
	static Element style(Fusion fusion) {
		return switch (fusion) {
			case MAGMA -> Element.MAGMA;
			case CALDERA -> Element.WATER;
			case WILDFIRE -> Element.FIRE;
			case PLASMA, DISCHARGE, TEMPEST -> Element.LIGHTNING;
			case ICE -> Element.ICE;
			case WOOD -> Element.PLANT;
			case AVALANCHE, MAGNET -> Element.EARTH;
			case HOLY_FLAME, HOLY_WATER -> Element.LIGHT;
			case PIT -> Element.SHADOW;
			case WHISPER -> Element.VOID;
		};
	}

	/**
	 * Golpea a {@code targets} (el primero es el principal) con la fusión.
	 *
	 * @param at     centro de los efectos de zona
	 * @param damage daño de la activa antes de los multiplicadores de la fusión
	 * @param full   {@code false} en los proyectiles 2.º y 3.º de la Ráfaga: sin zonas, curación ni aviso repetidos
	 */
	static void strike(ServerPlayerEntity p, Fusion fusion, List<LivingEntity> targets, Vec3d at, float damage, int r,
					   boolean full) {
		LivingEntity main = targets.isEmpty() ? null : targets.getFirst();
		switch (fusion) {
			case MAGMA -> {
				for (LivingEntity e : targets) {
					hit(p, fusion, e, damage);
					e.setOnFireFor(3);
				}
				if (full) pulses(p, POOL_PULSES, i -> {
					ParticleFx.ring(p.getServerWorld(), at.add(0, 0.15, 0), POOL_RADIUS, ParticleTypes.LAVA, 10);
					for (LivingEntity e : around(p, at, POOL_RADIUS)) {
						hit(p, fusion, e, poolDamage(r));
						e.setOnFireFor(2);
					}
				});
			}
			case CALDERA -> {
				for (LivingEntity e : targets) hit(p, fusion, e, damage * CALDERA_DAMAGE);
				p.getServerWorld().spawnParticles(ParticleTypes.CLOUD, at.x, at.y + 0.8, at.z, 40, 1.4, 0.7, 1.4, 0.01);
				for (LivingEntity e : around(p, at, CLOUD_RADIUS)) {
					KitSupport.effect(e, StatusEffects.BLINDNESS, 80, 0);
					KitSupport.effect(e, StatusEffects.SLOWNESS, 60, 1);
				}
			}
			case WILDFIRE -> {
				for (LivingEntity e : targets) {
					hit(p, fusion, e, damage);
					e.setOnFireFor(5);
				}
				if (main == null) break;
				for (LivingEntity e : nearest(p, main, targets, SPREAD_RADIUS, SPREAD_TARGETS)) {
					ElementFx.arc(p, Element.FIRE, center(main), center(e));
					hit(p, fusion, e, damage * SPREAD_DAMAGE);
					e.setOnFireFor(5);
				}
			}
			case PLASMA -> {
				for (LivingEntity e : targets) hit(p, fusion, e, damage * plasma(e == main));
			}
			case ICE -> {
				for (LivingEntity e : targets) {
					hit(p, fusion, e, damage);
					KitSupport.effect(e, StatusEffects.SLOWNESS, 60, 3);
					e.setFrozenTicks(e.getMinFreezeDamageTicks() + 60);
				}
			}
			case WOOD -> {
				for (LivingEntity e : targets) {
					hit(p, fusion, e, damage * WOOD_DAMAGE);
					e.setVelocity(Vec3d.ZERO);
					e.velocityModified = true;
					KitSupport.effect(e, StatusEffects.SLOWNESS, ROOT_TICKS, 6);
				}
				if (full && main != null && !Targeting.isDummy(main)) CombatEvents.heal(p, p, woodHeal(r), HealRules.Kind.SELF);
			}
			case DISCHARGE -> {
				for (LivingEntity e : targets) hit(p, fusion, e, damage * wet(e));
				if (main == null) break;
				LivingEntity from = main;
				for (LivingEntity e : nearest(p, main, targets, CHAIN_RADIUS, CHAIN_TARGETS)) {
					ElementFx.arc(p, Element.LIGHTNING, center(from), center(e));
					hit(p, fusion, e, damage * CHAIN_DAMAGE * wet(e));
					from = e;
				}
			}
			case AVALANCHE -> {
				Vec3d push = Targeting.horizontalFacing(p).multiply(0.9 + 0.1 * r);
				for (LivingEntity e : targets) {
					hit(p, fusion, e, damage);
					e.addVelocity(push.x, 0.35, push.z);
					e.velocityModified = true;
					KitSupport.effect(e, StatusEffects.SLOWNESS, 40, 2);
				}
			}
			case TEMPEST -> {
				for (LivingEntity e : targets) hit(p, fusion, e, damage * TEMPEST_DAMAGE);
				if (full) pulses(p, STORM_PULSES, i -> {
					List<LivingEntity> inside = around(p, at, STORM_RADIUS);
					bolt(p.getServerWorld(), inside.isEmpty() ? at : inside.getFirst().getPos());
					for (LivingEntity e : inside) hit(p, fusion, e, stormDamage(r));
				});
			}
			case MAGNET -> {
				for (LivingEntity e : targets) hit(p, fusion, e, damage * MAGNET_DAMAGE);
				for (LivingEntity e : around(p, at, MAGNET_RADIUS)) {
					Vec3d pull = at.subtract(e.getPos()).multiply(1, 0, 1);
					if (pull.lengthSquared() < 0.25) continue;
					// Más fuerza cuanto más lejos, sin pasarse del punto.
					pull = pull.normalize().multiply(Math.min(1.1, 0.25 * pull.length()));
					e.addVelocity(pull.x, 0.15, pull.z);
					e.velocityModified = true;
				}
			}
			case HOLY_FLAME -> {
				for (LivingEntity e : targets) {
					hit(p, fusion, e, damage * holyFlame(e.getType().isIn(EntityTypeTags.UNDEAD)));
					e.setOnFireFor(5);
				}
			}
			case HOLY_WATER -> {
				// El Proyectil también se puede apuntar a un aliado: no le hace daño.
				for (LivingEntity e : targets) {
					if (Targeting.isHostileImpactTarget(p, e)) hit(p, fusion, e, damage * HOLY_WATER_DAMAGE);
				}
				if (full) for (PlayerEntity ally : Targeting.playersAround(p, HOLY_WATER_RADIUS)) {
					CombatEvents.heal(p, ally, holyHeal(r), HealRules.Kind.SUPPORT);
					KitSupport.cleanse(ally);
					ally.extinguish();
					Targeting.burst(p.getServerWorld(), ParticleTypes.HEART, ally, 4, 0.4);
				}
			}
			case PIT -> {
				for (LivingEntity e : targets) {
					hit(p, fusion, e, damage);
					sink(e);
				}
				if (full) pulses(p, PIT_PULSES, i -> {
					ParticleFx.ring(p.getServerWorld(), at.add(0, 0.15, 0), PIT_RADIUS, ParticleTypes.SQUID_INK, 12);
					around(p, at, PIT_RADIUS).forEach(ElementFusions::sink);
				});
			}
			case WHISPER -> {
				for (LivingEntity e : targets) {
					hit(p, fusion, e, damage * WHISPER_DAMAGE);
					frighten(p, e);
				}
				if (full) KitSupport.effect(p, StatusEffects.INVISIBILITY, WHISPER_INVISIBILITY_TICKS, 0);
			}
		}
		if (full) announce(p, fusion);
	}

	private static void hit(ServerPlayerEntity p, Fusion fusion, LivingEntity e, float damage) {
		// MEC-2: el golpe se ajusta a la afinidad de la víctima con la fusión.
		dev.aptitudes.mob.ElementAffinity.during(fusion, () -> e.damage(KitSupport.magic(p), damage * ElementAdvantage.of(p, fusion, e)));
	}

	/** Fosa: frena en seco, arrastra al suelo y ralentiza. */
	private static void sink(LivingEntity e) {
		e.setVelocity(0, PIT_PULL, 0);
		e.velocityModified = true;
		KitSupport.effect(e, StatusEffects.SLOWNESS, PULSE_TICKS + 10, 3);
	}

	/** Susurro: la criatura huye y no ataca a jugadores durante {@code FEAR_TICKS}. Los jefes no se asustan. */
	private static void frighten(ServerPlayerEntity p, LivingEntity e) {
		if (!(e instanceof MobEntity mob) || !mob.isAlive() || Taunts.isBoss(mob)
				|| !Targeting.isHostileImpactTarget(p, mob)) return;
		AbilityState.pacify(mob, AbilityManager.now(p) + FEAR_TICKS);
		Vec3d away = mob.getPos().subtract(p.getPos()).multiply(1, 0, 1);
		if (away.lengthSquared() < 0.01) away = Targeting.horizontalFacing(p);
		Vec3d to = mob.getPos().add(away.normalize().multiply(FEAR_DISTANCE));
		mob.getNavigation().startMovingTo(to.x, to.y, to.z, FEAR_SPEED);
	}

	private static float wet(LivingEntity e) {
		return e.isTouchingWaterOrRain() ? WET_DAMAGE : 1f;
	}

	private static Vec3d center(LivingEntity e) {
		return e.getPos().add(0, e.getHeight() / 2, 0);
	}

	private static List<LivingEntity> around(ServerPlayerEntity p, Vec3d at, double radius) {
		return p.getWorld().getEntitiesByClass(LivingEntity.class, new Box(at, at).expand(radius),
				e -> Targeting.isHostileTo(p, e) && e.squaredDistanceTo(at) <= radius * radius);
	}

	/** Enemigos más cercanos a {@code main} que no estén ya entre los golpeados. */
	private static List<LivingEntity> nearest(ServerPlayerEntity p, LivingEntity main, List<LivingEntity> hit, double radius,
											  int limit) {
		return around(p, main.getPos(), radius).stream().filter(e -> !hit.contains(e))
				.sorted(Comparator.comparingDouble(main::squaredDistanceTo)).limit(limit).toList();
	}

	/** Un pulso por segundo desde 1 s después; se corta si el jugador muere o cambia de dimensión. */
	private static void pulses(ServerPlayerEntity p, int count, IntConsumer body) {
		ServerWorld world = p.getServerWorld();
		for (int i = 1; i <= count; i++) {
			int index = i;
			AbilityState.schedule(p.getServer(), i * PULSE_TICKS, () -> {
				if (p.isAlive() && p.getServerWorld() == world) body.accept(index);
			});
		}
	}

	/** Rayo solo visual: no prende fuego ni daña. */
	static void bolt(ServerWorld world, Vec3d at) {
		LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
		if (bolt == null) return;
		bolt.refreshPositionAfterTeleport(at);
		bolt.setCosmetic(true);
		world.spawnEntity(bolt);
	}

	/** Aviso de la fusión: un anillo de cada elemento y su nombre sobre la barra. */
	private static void announce(ServerPlayerEntity p, Fusion fusion) {
		ServerWorld world = p.getServerWorld();
		Element a = Element.byKey(fusion.first()).orElseThrow();
		Element b = Element.byKey(fusion.second()).orElseThrow();
		ParticleFx.ring(world, p.getPos().add(0, 0.2, 0), 1.6, ParticleFx.dust(a.color(), 1.3f), 20);
		ParticleFx.ring(world, p.getPos().add(0, 0.6, 0), 1.3, ParticleFx.dust(b.color(), 1.3f), 16);
		world.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BLOCK_BEACON_POWER_SELECT,
				SoundCategory.PLAYERS, 0.8f, 1.6f);
		p.sendMessage(Text.translatable("aptitudes.fusion.triggered", Text.translatable(fusion.translationKey(ElementEvolution.level(p, fusion))))
				.withColor(fusion.color()), true);
	}
}
