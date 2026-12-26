package dev.aptitudes.ability;

import dev.aptitudes.logic.HealRules;
import dev.aptitudes.Aptitudes;
import dev.aptitudes.role.Element;
import dev.aptitudes.role.Role;
import dev.aptitudes.role.RoleManager;
import dev.aptitudes.util.SessionCleanup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static dev.aptitudes.ability.ElementArtsRules.*;

/**
 * V103 (fase 4): defensas del Chamán que dependen del elemento. La <b>Forma elemental</b> (N8) se queda con el elemento que había al
 * lanzarla, aunque se cambie después; la <b>Guarda</b> sigue al elemento activo. Guarda también la armadura del Tótem de Tierra. Cifras en
 * {@link ElementArtsRules}; estado en memoria.
 */
final class ElementForm {
	private static final Identifier SPEED = Aptitudes.id("element_form/speed");
	private static final Identifier TOTEM_ARMOR_ID = Aptitudes.id("element_totem/armor");

	private static final class Form {
		private final Element element;
		private final long until;
		private long nextHeal;

		private Form(Element element, long until) {
			this.element = element;
			this.until = until;
		}
	}

	private static final Map<UUID, Form> FORMS = SessionCleanup.global().playerMap("elementalist.form", new HashMap<>());
	private static final Map<UUID, Long> ARMORED = SessionCleanup.global().playerMap("elementalist.totem_armor", new HashMap<>());

	/** El salto de Rayo también cuenta como golpe del jugador: evita que se encadene consigo mismo. */
	private static boolean jumping;

	private ElementForm() {
	}

	static void start(ServerPlayerEntity p, Element element, int ticks) {
		FORMS.put(p.getUuid(), new Form(element, KitSupport.now(p) + ticks));
		switch (element) {
			case FIRE -> KitSupport.effect(p, StatusEffects.FIRE_RESISTANCE, ticks, 0);
			case WIND -> {
				KitSupport.effect(p, StatusEffects.SPEED, ticks, 0); // +20 %
				KitSupport.effect(p, StatusEffects.JUMP_BOOST, ticks, 1);
			}
			case EARTH -> KitSupport.effect(p, StatusEffects.RESISTANCE, ticks, 1);
			default -> { }
		}
	}

	/** Elemento de la Forma en curso, o {@code null}. Sin el rol de Chamán activo no hay Forma. */
	@Nullable
	static Element active(ServerPlayerEntity p) {
		Form form = FORMS.get(p.getUuid());
		return form != null && KitSupport.now(p) < form.until && elementalist(p) ? form.element : null;
	}

	private static boolean elementalist(ServerPlayerEntity p) {
		return RoleManager.get(p).isActive(Role.ELEMENTALIST);
	}

	/** Al dejar de ser Chamán con la Forma en curso, quita los efectos que dio (no las pociones). */
	private static void revoke(ServerPlayerEntity p, Form form, long now) {
		long remaining = form.until - now;
		switch (form.element) {
			case FIRE -> revoke(p, StatusEffects.FIRE_RESISTANCE, 0, remaining);
			case WIND -> {
				revoke(p, StatusEffects.SPEED, 0, remaining);
				revoke(p, StatusEffects.JUMP_BOOST, 1, remaining);
			}
			case EARTH -> revoke(p, StatusEffects.RESISTANCE, 1, remaining);
			default -> { }
		}
	}

	private static void revoke(ServerPlayerEntity p, RegistryEntry<StatusEffect> type, int amplifier, long remaining) {
		StatusEffectInstance effect = p.getStatusEffect(type);
		if (effect != null && grantedByForm(effect.isAmbient(), effect.getAmplifier(), amplifier, effect.getDuration(), remaining)) {
			p.removeStatusEffect(type);
		}
	}

	/** Golpe directo con la Forma: efecto del elemento, salto de Rayo y curación de Luz. */
	static void onHit(ServerPlayerEntity p, LivingEntity target) {
		Element element = active(p);
		if (element == null || jumping) return;
		if (element == Element.WATER) {
			// No pasa por applyElement: allí el Agua cura en cada golpe y a cada enemigo.
			target.extinguish();
			Targeting.burst(p.getServerWorld(), element.particle(), target, 6, 0.3);
			if (Targeting.isDummy(target)) return; // ENT-1
			Form form = FORMS.get(p.getUuid());
			long now = KitSupport.now(p);
			if (now < form.nextHeal) return;
			form.nextHeal = now + SECOND;
			CombatEvents.heal(p, p, 1f, HealRules.Kind.SELF);
			return;
		}
		ElementalistKit.applyElement(p, element, target, 0f);
		if (element == Element.LIGHTNING && p.getRandom().nextFloat() < FORM_JUMP_CHANCE) {
			jumping = true;
			try {
				for (LivingEntity next : ElementArts.nearest(p, target.getPos(), FORM_JUMP_RADIUS, 1, target)) {
					ElementFx.arc(p, element, ElementArts.middle(target), ElementArts.middle(next));
					ElementArts.hit(p, element, next, (float) (FORM_JUMP_DAMAGE * KitSupport.scale()));
				}
			} finally {
				jumping = false;
			}
		} else if (element == Element.LIGHT && !Targeting.isDummy(target)) {
			Form form = FORMS.get(p.getUuid());
			long now = KitSupport.now(p);
			if (now < form.nextHeal) return;
			form.nextHeal = now + SECOND;
			ElementArts.heal(p, Targeting.playersAround(p, FORM_LIGHT_RADIUS), 1f, HealRules.Kind.SUPPORT);
		}
	}

	/** Forma de Fuego: quien te golpea cuerpo a cuerpo arde. */
	static void onHurt(ServerPlayerEntity p, DamageSource source, float amount) {
		if (amount > 0 && source.getAttacker() instanceof LivingEntity attacker && source.getSource() == attacker
				&& active(p) == Element.FIRE && Targeting.isHostileImpactTarget(p, attacker)) {
			attacker.setOnFireFor(FORM_BURN_SECONDS);
		}
	}

	/** Forma de Sombra: esquiva golpes de criaturas. */
	static boolean dodges(ServerPlayerEntity p, LivingEntity attacker) {
		if (attacker instanceof PlayerEntity || active(p) != Element.SHADOW || p.getRandom().nextFloat() >= FORM_DODGE_CHANCE) return false;
		Targeting.burst(p.getServerWorld(), ParticleTypes.SQUID_INK, p, 8, 0.4);
		return true;
	}

	/** Guarda elemental: parte del daño que pasa según el elemento activo. */
	static float guard(ServerPlayerEntity p, DamageSource source, int rank) {
		Element element = RoleManager.get(p).activeElement();
		Threat threat = element == null || rank <= 0 ? null : guarded(element.key());
		return threat != null && matches(p, source, threat) ? ElementArtsRules.guard(threat, rank) : 1f;
	}

	private static boolean matches(ServerPlayerEntity p, DamageSource source, Threat threat) {
		boolean magic = source.isOf(DamageTypes.MAGIC) || source.isOf(DamageTypes.INDIRECT_MAGIC);
		// Minecraft aplica el veneno como daño mágico sin atacante.
		boolean poison = source.isOf(DamageTypes.MAGIC) && source.getAttacker() == null && p.hasStatusEffect(StatusEffects.POISON);
		return switch (threat) {
			case FIRE -> source.isIn(DamageTypeTags.IS_FIRE);
			case COLD_OR_MAGIC -> source.isIn(DamageTypeTags.IS_FREEZING) || (magic && !poison);
			case PROJECTILE -> source.isIn(DamageTypeTags.IS_PROJECTILE);
			case LIGHTNING_OR_BLAST -> source.isIn(DamageTypeTags.IS_LIGHTNING) || source.isIn(DamageTypeTags.IS_EXPLOSION);
			case MELEE -> source.getAttacker() instanceof LivingEntity attacker && source.getSource() == attacker;
			case WITHER_OR_POISON -> source.isOf(DamageTypes.WITHER) || source.isOf(DamageTypes.WITHER_SKULL) || poison;
			case BACKSTAB -> source.getAttacker() instanceof LivingEntity attacker && Targeting.isBehind(attacker, p);
		};
	}

	/** Tótem de Tierra: armadura breve que se renueva en cada pulso. */
	static void armor(PlayerEntity ally, long now) {
		ARMORED.put(ally.getUuid(), now + TOTEM_ARMOR_TICKS);
	}

	/** Cada 4 ticks. Los modificadores se quitan aquí aunque la Forma acabe con el jugador muerto o en otra dimensión. */
	static void tick(MinecraftServer server) {
		long now = server.getTicks();
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
			Form form = FORMS.get(p.getUuid());
			if (form != null && (now >= form.until || !p.isAlive() || !elementalist(p))) {
				if (now < form.until && p.isAlive()) revoke(p, form, now);
				FORMS.remove(p.getUuid());
				form = null;
			}
			Long armored = ARMORED.get(p.getUuid());
			if (armored != null && now >= armored) {
				ARMORED.remove(p.getUuid());
				armored = null;
			}
			ElementEvolution.modifier(p, EntityAttributes.GENERIC_MOVEMENT_SPEED, SPEED,
					form != null && form.element == Element.EARTH ? FORM_EARTH_SPEED : 0, Operation.ADD_MULTIPLIED_TOTAL);
			ElementEvolution.modifier(p, EntityAttributes.GENERIC_ARMOR, TOTEM_ARMOR_ID, armored != null ? TOTEM_ARMOR : 0,
					Operation.ADD_VALUE);
			if (form == null) continue;
			if (form.element == Element.WATER && now >= form.nextHeal) {
				form.nextHeal = now + FORM_HEAL_TICKS;
				CombatEvents.heal(p, p, 1f, HealRules.Kind.SELF);
			}
			Vec3d at = p.getPos();
			p.getServerWorld().spawnParticles(form.element.particle(), at.x, at.y + 1, at.z, 2, 0.35, 0.6, 0.35, 0.01);
		}
	}
}
