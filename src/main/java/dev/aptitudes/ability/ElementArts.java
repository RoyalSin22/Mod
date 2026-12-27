package dev.aptitudes.ability;

import dev.aptitudes.logic.HealRules;
import dev.aptitudes.mob.ElementAffinity;
import dev.aptitudes.role.Element;
import dev.aptitudes.role.RoleData;
import dev.aptitudes.role.RoleManager;
import dev.aptitudes.role.Supreme;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntConsumer;

import static dev.aptitudes.ability.ElementArtsRules.*;

/**
 * V103 (fase 4): la <b>Técnica elemental</b> (N11), los pulsos del <b>Tótem</b> (N6) y las <b>supremas</b> del Chamán, que sustituyen a su
 * definitiva. Cifras en {@link ElementArtsRules}. Los enemigos y aliados se eligen con las reglas comunes de {@link Targeting}: solo se
 * daña a criaturas y solo se cura al grupo.
 */
final class ElementArts {
	private ElementArts() {
	}

	/** Nodo N11, que lanza {@link #technique}. */
	static final String TECHNIQUE_ID = "elementalist_n11";

	// ------------------------------------------------------------------ Técnica elemental

	/** N11: cambia con el elemento activo, que debe estar a nivel 3. Sin ese nivel avisa y no gasta nada. */
	static boolean technique(ServerPlayerEntity p, int rank) {
		Element element = ElementalistKit.active(p);
		if (element == null) return false;
		if (ElementEvolution.level(p, element) < TECHNIQUE_LEVEL) {
			// Un tick después, para que no lo tape el aviso genérico de «sin efecto».
			AbilityState.schedule(p.getServer(), 1, () -> p.sendMessage(Text.translatable("aptitudes.element.technique_locked",
					Text.translatable(element.translationKey())).withColor(element.color()), true));
			return false;
		}
		switch (element) {
			case FIRE -> supernova(p);
			case WATER -> ocean(p);
			case WIND -> hurricane(p);
			case LIGHTNING -> storm(p);
			case EARTH -> gaia(p);
			case LIGHT -> sun(p);
			case SHADOW -> voidZone(p);
			default -> {
				return false;
			}
		}
		p.sendMessage(Text.translatable(element.levelKey(TECHNIQUE_LEVEL)).withColor(element.color(TECHNIQUE_LEVEL)), true);
		return true;
	}

	private static float scaled(float damage) {
		return (float) (damage * KitSupport.scale());
	}

	private static void supernova(ServerPlayerEntity p) {
		ParticleFx.ring(p.getServerWorld(), p.getPos().add(0, 0.2, 0), NOVA_RADIUS, ParticleTypes.FLAME, 48);
		KitSupport.sound(p, SoundEvents.ENTITY_BLAZE_AMBIENT, 0.6f);
		later(p, NOVA_DELAY_TICKS, () -> {
			ServerWorld world = p.getServerWorld();
			ElementFx.burst(p, Element.FIRE, TECHNIQUE_LEVEL, NOVA_RADIUS);
			world.spawnParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 1, p.getZ(), 4, 1.5, 0.5, 1.5, 0);
			KitSupport.sound(p, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.8f);
			for (LivingEntity e : Targeting.hostilesAround(p, NOVA_RADIUS)) {
				hit(p, Element.FIRE, e, scaled(NOVA_DAMAGE));
				e.setOnFireFor(NOVA_BURN_SECONDS);
			}
		});
	}

	private static void ocean(ServerPlayerEntity p) {
		ServerWorld world = p.getServerWorld();
		Vec3d facing = Targeting.horizontalFacing(p);
		Vec3d right = new Vec3d(-facing.z, 0, facing.x);
		Box area = p.getBoundingBox().expand(WAVE_LENGTH + 1, 3, WAVE_LENGTH + 1);
		for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, area,
				e -> Targeting.isHostileTo(p, e) && inWave(p, e, facing, right))) {
			hit(p, Element.WATER, e, scaled(WAVE_DAMAGE));
			e.extinguish();
			e.takeKnockback(1.6, -facing.x, -facing.z);
		}
		// Quien lanza está en el origen de la ola: también se cura.
		List<PlayerEntity> allies = Targeting.playersInSupportArea(p, area).stream().filter(a -> inWave(p, a, facing, right)).toList();
		heal(p, allies, WAVE_HEAL, HealRules.Kind.SUPPORT);
		allies.forEach(PlayerEntity::extinguish);
		for (int step = 1; step <= WAVE_LENGTH; step++) {
			Vec3d front = p.getPos().add(facing.multiply(step));
			later(p, step, () -> {
				for (double w = -WAVE_HALF_WIDTH; w <= WAVE_HALF_WIDTH; w += 1) {
					Vec3d at = front.add(right.multiply(w));
					world.spawnParticles(ParticleTypes.SPLASH, at.x, at.y + 0.8, at.z, 6, 0.3, 0.6, 0.3, 0.1);
				}
			});
		}
		KitSupport.sound(p, SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 0.7f);
	}

	private static boolean inWave(ServerPlayerEntity p, LivingEntity e, Vec3d facing, Vec3d right) {
		Vec3d rel = e.getPos().subtract(p.getPos());
		double forward = rel.dotProduct(facing);
		return forward >= 0 && forward <= WAVE_LENGTH && Math.abs(rel.dotProduct(right)) <= WAVE_HALF_WIDTH;
	}

	private static void hurricane(ServerPlayerEntity p) {
		pulses(p, HURRICANE_PULSES, SECOND, i -> {
			ElementFx.burst(p, Element.WIND, TECHNIQUE_LEVEL, HURRICANE_RADIUS);
			for (LivingEntity e : Targeting.hostilesAround(p, HURRICANE_RADIUS)) {
				hit(p, Element.WIND, e, scaled(HURRICANE_DAMAGE));
				// Se fija (no se suma): así anula el retroceso del golpe, que si no expulsaría.
				Vec3d pull = p.getPos().subtract(e.getPos()).multiply(1, 0, 1);
				pull = pull.normalize().multiply(hurricanePull(pull.length()));
				e.setVelocity(pull.x, 0.2, pull.z);
				e.velocityModified = true;
			}
		});
	}

	private static void storm(ServerPlayerEntity p) {
		Map<UUID, Integer> struck = new HashMap<>();
		pulses(p, STORM_BOLTS, STORM_INTERVAL_TICKS, i -> {
			// Primero el menos castigado y, a igualdad, el más cercano.
			LivingEntity target = Targeting.hostilesAround(p, STORM_RADIUS).stream()
					.min(Comparator.<LivingEntity>comparingInt(e -> struck.getOrDefault(e.getUuid(), 0))
							.thenComparingDouble(p::squaredDistanceTo)).orElse(null);
			if (target == null) return;
			struck.merge(target.getUuid(), 1, Integer::sum);
			ElementFusions.bolt(p.getServerWorld(), target.getPos());
			hit(p, Element.LIGHTNING, target, scaled(STORM_DAMAGE));
		});
	}

	private static void gaia(ServerPlayerEntity p) {
		ElementFx.burst(p, Element.EARTH, TECHNIQUE_LEVEL, GAIA_RADIUS);
		for (LivingEntity e : Targeting.hostilesAround(p, GAIA_RADIUS)) {
			hit(p, Element.EARTH, e, scaled(GAIA_DAMAGE));
			e.setVelocity(Vec3d.ZERO);
			e.velocityModified = true;
			KitSupport.effect(e, StatusEffects.SLOWNESS, GAIA_ROOT_TICKS, 6);
		}
		for (PlayerEntity ally : Targeting.playersAround(p, GAIA_RADIUS)) {
			KitSupport.effect(ally, StatusEffects.ABSORPTION, GAIA_ABSORPTION_TICKS, 1);
		}
	}

	private static void sun(ServerPlayerEntity p) {
		pulses(p, SUN_PULSES, SECOND, i -> {
			ServerWorld world = p.getServerWorld();
			ParticleFx.ring(world, p.getPos().add(0, 0.2, 0), SUN_RADIUS, ParticleTypes.END_ROD, 40);
			world.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 4, p.getZ(), 20, 0.4, 0.4, 0.4, 0.05);
			for (LivingEntity e : Targeting.hostilesAround(p, SUN_RADIUS)) {
				hit(p, Element.LIGHT, e, scaled(SUN_DAMAGE) * (e.getType().isIn(EntityTypeTags.UNDEAD) ? 2 : 1));
			}
			heal(p, Targeting.playersAround(p, SUN_RADIUS), SUN_HEAL, HealRules.Kind.SUPPORT);
		});
		KitSupport.sound(p, SoundEvents.BLOCK_BEACON_ACTIVATE, 1.6f);
	}

	private static void voidZone(ServerPlayerEntity p) {
		Vec3d at = voidCenter(p);
		pulses(p, VOID_PULSES, SECOND, i -> {
			ServerWorld world = p.getServerWorld();
			ParticleFx.ring(world, at.add(0, 0.2, 0), VOID_RADIUS, ParticleTypes.SQUID_INK, 28);
			world.spawnParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y + 1, at.z, 40, 1.8, 0.8, 1.8, 0.02);
			for (LivingEntity e : nearest(p, at, VOID_RADIUS, Integer.MAX_VALUE, null)) {
				hit(p, Element.SHADOW, e, scaled(VOID_DAMAGE));
				KitSupport.effect(e, StatusEffects.BLINDNESS, 40, 0);
				KitSupport.effect(e, StatusEffects.SLOWNESS, 40, 1);
			}
		});
		KitSupport.sound(p, SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, 0.5f);
	}

	/** A los pies de la criatura hostil a la que apuntas; si no hay (o es un aliado o invocación), donde termina la mirada. */
	private static Vec3d voidCenter(ServerPlayerEntity p) {
		LivingEntity target = Targeting.raycastLiving(p, VOID_RANGE);
		return target != null && Targeting.isHostileTo(p, target) ? target.getPos() : Targeting.lookEnd(p, VOID_RANGE);
	}

	// ------------------------------------------------------------------ Tótem elemental

	/** Un pulso del tótem de {@code element} colocado en {@code at}. */
	static void totemPulse(ServerPlayerEntity p, Element element, Vec3d at, float damage) {
		ServerWorld world = p.getServerWorld();
		Vec3d top = at.add(0, 1.2, 0);
		world.spawnParticles(element.particle(), top.x, top.y, top.z, 6, 0.2, 0.6, 0.2, 0.02);
		switch (element) {
			case WATER -> heal(p, allies(p, at, TOTEM_SUPPORT_RADIUS), TOTEM_HEAL, HealRules.Kind.SUPPORT);
			case WIND -> {
				ParticleFx.ring(world, at.add(0, 0.3, 0), TOTEM_PUSH_RADIUS, element.particle(), 16);
				for (LivingEntity e : nearest(p, at, TOTEM_PUSH_RADIUS, Integer.MAX_VALUE, null)) {
					hit(p, element, e, scaled(TOTEM_PUSH_DAMAGE));
					e.takeKnockback(1.2, at.x - e.getX(), at.z - e.getZ());
				}
			}
			case LIGHTNING -> {
				for (LivingEntity e : nearest(p, at, ElementalistRules.TOTEM_RADIUS, TOTEM_CHAIN_TARGETS, null)) {
					Targeting.particleLine(world, element.particle(), top, middle(e));
					ElementalistKit.applyElement(p, element, e, damage * TOTEM_CHAIN_DAMAGE);
				}
			}
			case EARTH -> {
				for (LivingEntity e : nearest(p, at, TOTEM_SUPPORT_RADIUS, Integer.MAX_VALUE, null)) {
					KitSupport.effect(e, StatusEffects.SLOWNESS, TOTEM_ARMOR_TICKS, 0);
				}
				shoot(p, element, top, at, damage);
				for (PlayerEntity ally : allies(p, at, TOTEM_SUPPORT_RADIUS)) ElementForm.armor(ally, KitSupport.now(p));
			}
			case SHADOW -> {
				LivingEntity e = shoot(p, element, top, at, damage);
				if (e == null) return;
				KitSupport.effect(e, StatusEffects.WEAKNESS, 60, 0);
				KitSupport.effect(e, StatusEffects.BLINDNESS, 30, 0);
			}
			default -> { // Fuego y Luz: el efecto normal de su elemento
				for (LivingEntity e : nearest(p, at, ElementalistRules.TOTEM_RADIUS, 1, null)) {
					Targeting.particleLine(world, element.particle(), top, middle(e));
					ElementalistKit.applyElement(p, element, e, damage);
				}
			}
		}
	}

	/** Disparo del tótem al más cercano, solo con daño. */
	@Nullable
	private static LivingEntity shoot(ServerPlayerEntity p, Element element, Vec3d from, Vec3d at, float damage) {
		List<LivingEntity> target = nearest(p, at, ElementalistRules.TOTEM_RADIUS, 1, null);
		if (target.isEmpty()) return null;
		LivingEntity e = target.getFirst();
		Targeting.particleLine(p.getServerWorld(), element.particle(), from, middle(e));
		hit(p, element, e, damage);
		return e;
	}

	// ------------------------------------------------------------------ Supremas

	/** Suprema que saldría ahora en lugar de la Convergencia, o {@code null}. */
	@Nullable
	static Supreme availableSupreme(ServerPlayerEntity p) {
		RoleData data = RoleManager.get(p);
		Element active = data.activeElement();
		if (active == null) return null;
		return Supreme.of(active.key(), data.elements().stream().map(Element::key).toList(),
				RoleManager.elementProgress(p)::level);
	}

	/** Lanza la suprema del elemento activo. {@code false} si no hay ninguna disponible. */
	static boolean supreme(ServerPlayerEntity p) {
		Supreme supreme = availableSupreme(p);
		if (supreme == null) return false;
		Element active = RoleManager.get(p).activeElement();
		switch (supreme) {
			case DISINTEGRATION -> disintegration(p, active);
			case CELESTIAL_FLOOD -> flood(p);
			case DUALITY -> duality(p);
		}
		p.sendMessage(Text.translatable(supreme.translationKey()).withColor(supreme.color()), true);
		return true;
	}

	private static void disintegration(ServerPlayerEntity p, Element active) {
		ServerWorld world = p.getServerWorld();
		Vec3d start = p.getEyePos();
		Vec3d end = Targeting.lookEnd(p, RAY_RANGE);
		for (String base : Supreme.DISINTEGRATION.bases()) {
			Targeting.particleLine(world, Element.byKey(base).orElseThrow().particle(), start.add(0, -0.3, 0), end);
		}
		world.spawnParticles(ParticleTypes.EXPLOSION, end.x, end.y, end.z, 2, 0.5, 0.5, 0.5, 0);
		for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, new Box(start, end).expand(RAY_WIDTH + 1),
				e -> Targeting.isHostileTo(p, e))) {
			if (KitSupport.distanceToSegment(middle(e), start, end) <= RAY_WIDTH) hit(p, active, e, RAY_DAMAGE);
		}
		KitSupport.sound(p, SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 0.8f);
	}

	private static void flood(ServerPlayerEntity p) {
		pulses(p, FLOOD_PULSES, SECOND, i -> {
			p.getServerWorld().spawnParticles(ParticleTypes.FALLING_WATER, p.getX(), p.getY() + 5, p.getZ(), 160,
					SUPREME_RADIUS / 2, 0.5, SUPREME_RADIUS / 2, 0);
			for (LivingEntity e : Targeting.hostilesAround(p, SUPREME_RADIUS)) {
				hit(p, Element.WATER, e, FLOOD_DAMAGE);
				KitSupport.effect(e, StatusEffects.SLOWNESS, 30, 0);
			}
			heal(p, Targeting.playersAround(p, SUPREME_RADIUS), FLOOD_HEAL, HealRules.Kind.SUPPORT);
			// A mitad del segundo: justo tras la lluvia, la invulnerabilidad breve de Minecraft se comería el rayo.
			later(p, SECOND / 2, () -> {
				List<LivingEntity> targets = Targeting.hostilesAround(p, SUPREME_RADIUS);
				if (targets.isEmpty()) return;
				LivingEntity target = targets.get(p.getRandom().nextInt(targets.size()));
				ElementFusions.bolt(p.getServerWorld(), target.getPos());
				hit(p, Element.LIGHTNING, target, FLOOD_BOLT_DAMAGE);
			});
		});
		KitSupport.sound(p, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.8f);
	}

	private static void duality(ServerPlayerEntity p) {
		pulses(p, DUALITY_PULSES, SECOND, i -> {
			Element element = i % 2 == 0 ? Element.LIGHT : Element.SHADOW;
			ParticleFx.ring(p.getServerWorld(), p.getPos().add(0, 0.2, 0), SUPREME_RADIUS, ParticleTypes.END_ROD, 36);
			ParticleFx.ring(p.getServerWorld(), p.getPos().add(0, 0.5, 0), SUPREME_RADIUS * 0.6, ParticleTypes.SQUID_INK, 24);
			float dealt = 0;
			for (LivingEntity e : Targeting.hostilesAround(p, SUPREME_RADIUS)) dealt += hit(p, element, e, DUALITY_DAMAGE);
			List<PlayerEntity> allies = Targeting.playersAround(p, SUPREME_RADIUS);
			heal(p, allies, dualityHeal(dealt, allies.size()), HealRules.Kind.SUPPORT);
		});
		later(p, DUALITY_PULSES * SECOND, () -> {
			ElementFx.burst(p, Element.LIGHT, TECHNIQUE_LEVEL, SUPREME_RADIUS);
			ElementFx.burst(p, Element.SHADOW, TECHNIQUE_LEVEL, SUPREME_RADIUS);
			for (LivingEntity e : Targeting.hostilesAround(p, SUPREME_RADIUS)) hit(p, Element.SHADOW, e, DUALITY_BURST);
		});
	}

	// ------------------------------------------------------------------ Ayudas

	/** Daño mágico del elemento, con su ventaja, el entorno y la afinidad de la víctima. Devuelve la vida que quita. */
	static float hit(ServerPlayerEntity p, Element element, LivingEntity e, float damage) {
		float before = e.getHealth();
		float amount = damage * ElementAdvantage.of(p, element, e);
		ElementAffinity.during(element, () -> e.damage(KitSupport.magic(p), amount));
		return Math.max(0, before - e.getHealth());
	}

	static void heal(ServerPlayerEntity p, Collection<PlayerEntity> allies, float amount, HealRules.Kind kind) {
		if (amount <= 0) return;
		for (PlayerEntity ally : allies) {
			if (ally.getHealth() < ally.getMaxHealth()) CombatEvents.heal(p, ally, amount, kind);
		}
	}

	static Vec3d middle(LivingEntity e) {
		return e.getPos().add(0, e.getHeight() / 2, 0);
	}

	/** Enemigos a {@code radius} de {@code at}, del más cercano al más lejano, sin contar {@code except}. */
	static List<LivingEntity> nearest(ServerPlayerEntity p, Vec3d at, double radius, int limit, @Nullable LivingEntity except) {
		return p.getWorld().getEntitiesByClass(LivingEntity.class, new Box(at, at).expand(radius),
						e -> e != except && Targeting.isHostileTo(p, e) && e.squaredDistanceTo(at) <= radius * radius).stream()
				.sorted(Comparator.comparingDouble(e -> e.squaredDistanceTo(at))).limit(limit).toList();
	}

	private static List<PlayerEntity> allies(ServerPlayerEntity p, Vec3d at, double radius) {
		return Targeting.playersInSupportArea(p, new Box(at, at).expand(radius)).stream()
				.filter(a -> a.squaredDistanceTo(at) <= radius * radius).toList();
	}

	/** Más tarde, si el jugador sigue vivo y en la misma dimensión. */
	private static void later(ServerPlayerEntity p, int ticks, Runnable body) {
		ServerWorld world = p.getServerWorld();
		AbilityState.schedule(p.getServer(), ticks, () -> {
			if (p.isAlive() && !p.isDisconnected() && p.getServerWorld() == world) body.run();
		});
	}

	/** {@code count} pulsos cada {@code interval} ticks; el primero, ya. */
	static void pulses(ServerPlayerEntity p, int count, int interval, IntConsumer body) {
		body.accept(0);
		for (int i = 1; i < count; i++) {
			int index = i;
			later(p, i * interval, () -> body.accept(index));
		}
	}
}
