package dev.aptitudes.ability;

import dev.aptitudes.logic.HealRules;
import dev.aptitudes.Aptitudes;
import dev.aptitudes.logic.AttributeApplier;
import dev.aptitudes.role.Element;
import dev.aptitudes.role.Fusion;
import dev.aptitudes.role.RoleData;
import dev.aptitudes.role.RoleManager;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/**
 * Comportamiento de cada elemento en los cuatro nodos del Chamán (las fusiones, en {@link ElementFusions}):
 * <ul>
 *   <li><b>Proyectil</b> (activa A): impacto a distancia con el efecto del elemento.</li>
 *   <li><b>Estallido</b> (activa B): efecto en área alrededor del jugador.</li>
 *   <li><b>Pasiva</b>: la del elemento activo usa el rango de <i>Afinidad</i>; las de los
 *       demás elementos dominados usan el rango de <i>Dominio</i>.</li>
 * </ul>
 */
public final class ElementEffects {
	private ElementEffects() {
	}

	// ------------------------------------------------------------- Proyectil

	public static boolean bolt(ServerPlayerEntity p, Element element, int r) {
		// MEC-2: cada golpe se ajusta a la afinidad de la víctima con este elemento.
		return dev.aptitudes.mob.ElementAffinity.during(element, () -> bolt(p, element, null, r, true));
	}

	/** @param full ver {@link ElementFusions#strike}; solo importa con {@code fusion} */
	static boolean bolt(ServerPlayerEntity p, Element element, @Nullable Fusion fusion, int r, boolean full) {
		LivingEntity target = Targeting.raycastLiving(p, 24);
		if (target == null) return false;
		Vec3d end = target.getPos().add(0, target.getHeight() / 2, 0);
		float damage = 5 + r;
		if (fusion != null) {
			ElementFx.bolt(p, ElementFusions.style(fusion), ElementEvolution.level(p, fusion), end);
			ElementFusions.strike(p, fusion, List.of(target), target.getPos(), damage, r, full);
			return true;
		}
		ElementFx.bolt(p, element, ElementEvolution.level(p, element), end); // V93
		float base = damage;
		damage *= ElementAdvantage.of(p, element, target);
		DamageSource source = p.getDamageSources().indirectMagic(p, p);

		switch (element) {
			case FIRE -> {
				target.damage(source, damage);
				target.setOnFireFor(3 + r);
			}
			case LIGHTNING -> {
				target.damage(source, damage * 1.2f);
				// Encadena a r enemigos cercanos al objetivo con el 60 % del daño.
				List<LivingEntity> chain = p.getWorld().getEntitiesByClass(LivingEntity.class,
								target.getBoundingBox().expand(5), e -> e != target && Targeting.isHostileTo(p, e))
						.stream().sorted(Comparator.comparingDouble(target::squaredDistanceTo)).limit(r).toList();
				Vec3d from = end;
				for (LivingEntity next : chain) {
					Vec3d to = next.getPos().add(0, next.getHeight() / 2, 0);
					ElementFx.arc(p, element, from, to); // V93
					next.damage(source, base * 0.6f * ElementAdvantage.of(p, element, next));
					from = to;
				}
			}
			case EARTH -> {
				target.damage(source, damage);
				launch(target, 0.5 + 0.15 * r);
			}
			case WIND -> {
				target.damage(source, damage * 0.8f);
				Vec3d dir = Targeting.horizontalFacing(p);
				target.takeKnockback(1.5 + 0.3 * r, -dir.x, -dir.z);
			}
			case WATER -> {
				target.damage(source, damage);
				target.extinguish();
				if (!Targeting.isDummy(target)) CombatEvents.heal(p, p, 1 + r, HealRules.Kind.SELF);
			}
			case SHADOW -> {
				target.damage(source, damage);
				effect(target, StatusEffects.WITHER, (2 + r) * 20, 0);
				effect(target, StatusEffects.BLINDNESS, 40, 0);
			}
			case LIGHT -> {
				// Doble contra no-muertos; marca al objetivo.
				target.damage(source, target.getType().isIn(EntityTypeTags.UNDEAD) ? damage * 2 : damage);
				effect(target, StatusEffects.GLOWING, 100, 0);
			}
		}
		return true;
	}

	// ------------------------------------------------------------- Estallido

	public static boolean burst(ServerPlayerEntity p, Element element, int r) {
		return dev.aptitudes.mob.ElementAffinity.during(element, () -> burst(p, element, null, r));
	}

	static boolean burst(ServerPlayerEntity p, Element element, @Nullable Fusion fusion, int r) {
		ServerWorld world = p.getServerWorld();
		double radius = 4 + r;
		float damage = 3 + r;
		DamageSource source = p.getDamageSources().indirectMagic(p, p);
		List<LivingEntity> hostiles = Targeting.hostilesAround(p, radius);
		if (fusion != null) {
			ElementFx.burst(p, ElementFusions.style(fusion), ElementEvolution.level(p, fusion), radius);
			// El Imán reúne a los enemigos delante de ti; el resto de zonas quedan donde estás.
			Vec3d at = fusion == Fusion.MAGNET ? p.getPos().add(Targeting.horizontalFacing(p).multiply(3)) : p.getPos();
			ElementFusions.strike(p, fusion, hostiles.stream()
					.sorted(Comparator.comparingDouble(p::squaredDistanceTo)).toList(), at, damage, r, true);
			return true;
		}
		ElementFx.burst(p, element, ElementEvolution.level(p, element), radius); // V93

		switch (element) {
			case FIRE -> hostiles.forEach(e -> { e.damage(source, damage * ElementAdvantage.of(p, element, e)); e.setOnFireFor(4); });
			case LIGHTNING -> {
				// Rayos solo visuales (no prenden fuego); el daño lo aplicamos nosotros.
				hostiles.stream().sorted(Comparator.comparingDouble(p::squaredDistanceTo)).limit(1 + r).forEach(e -> {
					LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world);
					if (bolt != null) {
						bolt.refreshPositionAfterTeleport(e.getPos());
						bolt.setCosmetic(true);
						world.spawnEntity(bolt);
					}
					e.damage(source, damage * 1.5f * ElementAdvantage.of(p, element, e));
				});
			}
			case EARTH -> hostiles.forEach(e -> {
				e.damage(source, damage * ElementAdvantage.of(p, element, e));
				launch(e, 0.7 + 0.1 * r);
				effect(e, StatusEffects.SLOWNESS, 60, 1);
			});
			case WIND -> {
				hostiles.forEach(e -> {
					e.takeKnockback(2.0, p.getX() - e.getX(), p.getZ() - e.getZ());
					effect(e, StatusEffects.LEVITATION, 20, 0);
				});
				effect(p, StatusEffects.SPEED, 100, 1);
			}
			case WATER -> {
				for (PlayerEntity ally : Targeting.playersAround(p, radius)) {
					CombatEvents.heal(p, ally, 2 + r, HealRules.Kind.SUPPORT);
					ally.extinguish();
				}
				hostiles.forEach(e -> {
					e.takeKnockback(1.0, p.getX() - e.getX(), p.getZ() - e.getZ());
					effect(e, StatusEffects.SLOWNESS, 60, 0);
				});
			}
			case SHADOW -> {
				hostiles.forEach(e -> {
					effect(e, StatusEffects.BLINDNESS, 80, 0);
					effect(e, StatusEffects.WEAKNESS, 100, 0);
					effect(e, StatusEffects.WITHER, 60, 0);
				});
				effect(p, StatusEffects.INVISIBILITY, 60, 0);
			}
			case LIGHT -> {
				for (PlayerEntity ally : Targeting.playersAround(p, radius)) CombatEvents.heal(p, ally, 2 + r, HealRules.Kind.SUPPORT);
				hostiles.forEach(e -> {
					e.damage(source, e.getType().isIn(EntityTypeTags.UNDEAD) ? damage * 2 : damage);
					effect(e, StatusEffects.GLOWING, 100, 0);
				});
			}
		}
		return true;
	}

	// ---------------------------------------------------------------- Pasivas

	/** Rango con el que se aplica la pasiva de un elemento (0 = inactiva). */
	public static int passiveRank(ServerPlayerEntity player, Element element) {
		RoleData data = RoleManager.get(player);
		if (!data.masters(element)) return 0;
		return element == data.activeElement()
				? RoleManager.activeRank(player, "elemental_affinity")
				: RoleManager.activeRank(player, "elemental_dominion");
	}

	private record ElementAttribute(Element element, RegistryEntry<EntityAttribute> attribute, Operation op,
									double perRank) {
	}

	/** Magma, Vacío y Cristal ya no se dominan (V103): su rango es siempre 0 y solo sirven para quitar el modificador guardado. */
	private static final List<ElementAttribute> ATTRIBUTES = List.of(
			new ElementAttribute(Element.LIGHTNING, EntityAttributes.GENERIC_MOVEMENT_SPEED, Operation.ADD_MULTIPLIED_BASE, 0.03),
			new ElementAttribute(Element.EARTH, EntityAttributes.GENERIC_ARMOR, Operation.ADD_VALUE, 1.0),
			new ElementAttribute(Element.WIND, EntityAttributes.GENERIC_SAFE_FALL_DISTANCE, Operation.ADD_VALUE, 3.0),
			new ElementAttribute(Element.MAGMA, EntityAttributes.GENERIC_ARMOR_TOUGHNESS, Operation.ADD_VALUE, 1.0),
			new ElementAttribute(Element.VOID, EntityAttributes.GENERIC_GRAVITY, Operation.ADD_MULTIPLIED_BASE, -0.08),
			new ElementAttribute(Element.CRYSTAL, EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, Operation.ADD_VALUE, 0.1));

	public static void applyAttributes(ServerPlayerEntity player) {
		for (ElementAttribute a : ATTRIBUTES) {
			int rank = passiveRank(player, a.element());
			AttributeApplier.set(player, a.attribute(), Aptitudes.id("element/" + a.element().key()),
					rank * a.perRank(), a.op());
		}
	}

	/** Pasivas basadas en efectos; llamado cada segundo. */
	public static void tick(ServerPlayerEntity p) {
		if (passiveRank(p, Element.FIRE) > 0) quietEffect(p, StatusEffects.FIRE_RESISTANCE, 60);
		int water = passiveRank(p, Element.WATER);
		if (water > 0 && p.isSubmergedInWater()) {
			quietEffect(p, StatusEffects.WATER_BREATHING, 60);
			if (water >= 2) quietEffect(p, StatusEffects.DOLPHINS_GRACE, 60);
		}
		if (passiveRank(p, Element.LIGHT) > 0) {
			p.removeStatusEffect(StatusEffects.BLINDNESS);
			p.removeStatusEffect(StatusEffects.DARKNESS);
		}
		if (passiveRank(p, Element.SHADOW) > 0 && p.getWorld().getLightLevel(p.getBlockPos()) <= 7) {
			quietEffect(p, StatusEffects.NIGHT_VISION, 260); // >200 ticks evita el parpadeo de pantalla
		}
	}

	// ------------------------------------------------------------ Utilidades

	private static void effect(LivingEntity e, RegistryEntry<StatusEffect> effect, int ticks, int amplifier) {
		e.addStatusEffect(new StatusEffectInstance(effect, ticks, Math.max(0, amplifier)));
	}

	private static void quietEffect(LivingEntity e, RegistryEntry<StatusEffect> effect, int ticks) {
		e.addStatusEffect(new StatusEffectInstance(effect, ticks, 0, true, false));
	}

	private static void launch(LivingEntity e, double upward) {
		e.addVelocity(0, upward, 0);
		e.velocityModified = true;
	}

	@Nullable
	static Element activeElement(ServerPlayerEntity player) {
		return RoleManager.get(player).activeElement();
	}
}
