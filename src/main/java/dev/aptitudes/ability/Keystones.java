package dev.aptitudes.ability;

import dev.aptitudes.logic.HealRules;
import dev.aptitudes.Aptitudes;
import dev.aptitudes.config.AptitudesConfig;
import dev.aptitudes.network.KeystonePayload;
import dev.aptitudes.role.ComboKeystoneRules;
import dev.aptitudes.role.KeystoneRules;
import dev.aptitudes.role.KeystoneRules.Template;
import dev.aptitudes.role.PathRules;
import dev.aptitudes.role.Role;
import dev.aptitudes.role.RoleData;
import dev.aptitudes.role.RoleManager;
import dev.aptitudes.sound.ModSounds;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Efectos de las piedras angulares (v46.1): el escalón S7 de la senda elegida en cada rol activo (principal y
 * secundario). Reglas y números en {@link KeystoneRules} y en la configuración ({@code keystone*}).
 *
 * <p>Los estados (esperas, contador de Sobrecarga, ventana de Espectro) viven en memoria, como las esperas de las
 * runas: tras reiniciar el servidor empiezan listos.</p>
 */
public final class Keystones {
	private static final Map<UUID, Integer> OVERLOAD = new HashMap<>();
	private static final Map<UUID, Long> BULWARK_READY = new HashMap<>();
	private static final Map<UUID, Long> SPECTER_UNTIL = new HashMap<>();
	private static final Map<UUID, Long> TEMPEST_READY = new HashMap<>();
	private static final Map<UUID, Long> SANCTUARY_NEXT = new HashMap<>();
	/** Fortuna en el remate de combo: jugador → criatura marcada y último tick en que vale. */
	private static final Map<UUID, FortuneMark> FORTUNE_MARK = new HashMap<>();
	private static final Map<UUID, List<KeystonePayload.Entry>> LAST_SENT = new HashMap<>();
	/** Efectos que pasa el Contagio (además del fuego). */
	private static final List<RegistryEntry<StatusEffect>> CONTAGIOUS =
			List.of(StatusEffects.POISON, StatusEffects.SLOWNESS, StatusEffects.WITHER);
	private static final double DETONATION_RADIUS = 3.0;
	private static final double CONTAGION_RADIUS = 4.0;
	private static final double TEMPEST_RADIUS = 5.0;
	private static final double SANCTUARY_RADIUS = 8.0;
	/** Evita cadenas: una Detonación o una chispa no dispara otra en el mismo golpe. */
	private static boolean inEffect;

	private record FortuneMark(UUID target, long until) {
	}

	private Keystones() {
	}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity.getWorld().isClient() || !(source.getAttacker() instanceof ServerPlayerEntity player)) return;
			onKill(player, entity, source);
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (entity.getWorld().isClient() || damageTaken <= 0) return;
			if (entity instanceof ServerPlayerEntity player) onHurt(player);
			// Legión: los esbirros curan a su dueño con parte del daño que hacen.
			Entity attacker = source.getAttacker();
			if (attacker != null && AbilityState.isMinion(attacker) && !Targeting.isDummy(entity)) {
				ServerPlayerEntity owner = AbilityState.ownerOf(attacker);
				if (owner != null && owner.isAlive() && has(owner, Template.LEGION)) {
					CombatEvents.heal(owner, owner, KeystoneRules.legionHeal(damageTaken, Aptitudes.config().keystoneLegionLifesteal), HealRules.Kind.LIFESTEAL);
				}
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(Keystones::tick);
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> forget(handler.getPlayer().getUuid()));
	}

	private static void forget(UUID id) {
		ACTIVE.forget(id);
		PathEffects.forget(id);
		OVERLOAD.remove(id);
		BULWARK_READY.remove(id);
		SPECTER_UNTIL.remove(id);
		TEMPEST_READY.remove(id);
		SANCTUARY_NEXT.remove(id);
		FORTUNE_MARK.remove(id);
		LAST_SENT.remove(id);
	}

	private static long now(ServerPlayerEntity p) {
		return p.getServerWorld().getTime();
	}

	// ------------------------------------------------------------ Qué piedras angulares tiene

	/**
	 * Plantillas activas: la piedra angular aprendida de la senda elegida en el rol principal y en el secundario. El
	 * conjunto está en caché y se comparte: <b>no lo modifiques</b>.
	 */
	public static Set<Template> active(ServerPlayerEntity player) {
		// C2 (R2): se consulta en cada golpe, esquiva, muerte y daño; depende solo de RoleData (ver su versión).
		RoleData data = RoleManager.get(player);
		return ACTIVE.get(player.getUuid(), data, data.version(), () -> compute(data));
	}

	private static final dev.aptitudes.role.VersionedCache<Set<Template>> ACTIVE = new dev.aptitudes.role.VersionedCache<>();

	private static Set<Template> compute(RoleData data) {
		Set<Template> out = EnumSet.noneOf(Template.class);
		for (Role role : new Role[] {data.primary(), data.secondary()}) {
			Template t = keystoneOf(data, role);
			if (t != null) out.add(t);
		}
		return out;
	}

	/** Piedra angular aprendida de la senda elegida en {@code role}, o null si no hay rol, senda o S7. */
	private static Template keystoneOf(RoleData data, Role role) {
		if (role == null) return null;
		int path = PathRules.chosenPath(data::rank, role.key());
		if (path <= 0 || data.rank(PathRules.nodeId(role.key(), path, PathRules.Step.S7)) <= 0) return null;
		return KeystoneRules.template(role.key(), path);
	}

	public static boolean has(ServerPlayerEntity player, Template template) {
		return active(player).contains(template);
	}

	private static void sound(ServerPlayerEntity p, Template t, float volume) {
		p.getServerWorld().playSound(null, p.getX(), p.getY(), p.getZ(), ModSounds.KEYSTONE[t.ordinal()],
				SoundCategory.PLAYERS, volume, 1.0f);
	}

	/** V97: guion visual de la plantilla en {@code pos}; {@code dir} lleva la dirección al segundo objetivo o el radio en {@code x}. */
	private static void fx(ServerPlayerEntity p, Template t, Vec3d pos, Vec3d dir) {
		dev.aptitudes.role.Role role = RoleManager.get(p).primary();
		FxEvents.onAt(p, pos, dev.aptitudes.logic.FxIds.KEYSTONE, CastFx.colorOf(p, role), t.ordinal(), dir, p.getRandom().nextInt());
	}

	private static void fx(ServerPlayerEntity p, Template t) {
		fx(p, t, p.getPos(), Vec3d.ZERO);
	}

	// ------------------------------------------------------------ Sobrecarga (AbilityManager.execute)

	/** ¿La próxima habilidad es la gratuita? (se consulta antes de cobrar el maná). */
	public static boolean overloadReady(ServerPlayerEntity player) {
		return has(player, Template.OVERLOAD)
				&& KeystoneRules.overloadReady(OVERLOAD.getOrDefault(player.getUuid(), 0), Aptitudes.config().keystoneOverloadEvery);
	}

	/** Tras lanzar una habilidad con éxito: avanza el contador. {@code free}: era la gratuita. */
	public static void afterCast(ServerPlayerEntity player, boolean free) {
		if (!has(player, Template.OVERLOAD)) return;
		int every = Aptitudes.config().keystoneOverloadEvery;
		OVERLOAD.put(player.getUuid(), KeystoneRules.overloadAfterCast(OVERLOAD.getOrDefault(player.getUuid(), 0), every));
		if (free) {
			sound(player, Template.OVERLOAD, 0.8f);
			fx(player, Template.OVERLOAD);
			player.getServerWorld().spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getBodyY(0.6),
					player.getZ(), 16, 0.4, 0.5, 0.4, 0.05);
		}
	}

	// ------------------------------------------------------------ Espectro y Tempestad (PathEffects)

	/** El jugador acaba de esquivar: abre la ventana de crítico seguro. */
	public static void onDodge(ServerPlayerEntity player) {
		if (!has(player, Template.SPECTER)) return;
		SPECTER_UNTIL.put(player.getUuid(), KeystoneRules.readyAt(now(player), Aptitudes.config().keystoneSpecterSeconds));
		sound(player, Template.SPECTER, 0.6f);
		fx(player, Template.SPECTER);
	}

	/** ¿Este golpe es crítico seguro por Espectro? Consume la ventana. */
	public static boolean consumeSpecter(ServerPlayerEntity player) {
		Long until = SPECTER_UNTIL.get(player.getUuid());
		if (until == null) return false;
		SPECTER_UNTIL.remove(player.getUuid());
		return now(player) <= until && has(player, Template.SPECTER);
	}

	/** Esquiva propia del Espectro (para que funcione en sendas sin esquiva). */
	public static double specterDodge(ServerPlayerEntity player) {
		return has(player, Template.SPECTER) ? Math.max(0.0, Aptitudes.config().keystoneSpecterDodge) : 0.0;
	}

	/**
	 * Tras un golpe directo: chispa a otro enemigo cercano (Tempestad) si fue crítico o, si no, con
	 * {@code keystoneTempestChance} (así funciona también en sendas sin crítico).
	 */
	public static void onStrike(ServerPlayerEntity player, LivingEntity target, boolean crit) {
		if (inEffect || !has(player, Template.TEMPEST)) return;
		AptitudesConfig cfg = Aptitudes.config();
		if (!crit && player.getRandom().nextDouble() >= cfg.keystoneTempestChance) return;
		long now = now(player);
		if (now < TEMPEST_READY.getOrDefault(player.getUuid(), 0L)) return;
		LivingEntity next = nearestHostile(player, target, TEMPEST_RADIUS);
		if (next == null) return;
		TEMPEST_READY.put(player.getUuid(), KeystoneRules.readyAt(now, cfg.keystoneTempestCooldownSeconds));
		ServerWorld world = player.getServerWorld();
		Targeting.particleLine(world, ParticleTypes.ELECTRIC_SPARK, target.getPos().add(0, target.getHeight() * 0.6, 0),
				next.getPos().add(0, next.getHeight() * 0.6, 0));
		damage(player, next, (float) cfg.keystoneTempestDamage);
		sound(player, Template.TEMPEST, 0.7f);
		fx(player, Template.TEMPEST, target.getPos(), next.getPos().subtract(target.getPos()));
	}

	// ------------------------------------------------------------ Esbirros (Minions.spawn)

	public static int maxMinions(ServerPlayerEntity owner, int base) {
		return KeystoneRules.maxMinions(base, has(owner, Template.LEGION));
	}

	// ------------------------------------------------------------ Muertes

	private static void onKill(ServerPlayerEntity player, LivingEntity victim, DamageSource source) {
		Set<Template> active = active(player);
		if (active.isEmpty() || victim == player || AbilityState.isSummon(victim)) return;
		AptitudesConfig cfg = Aptitudes.config();
		ServerWorld world = player.getServerWorld();
		if (active.contains(Template.CARNAGE)) {
			carnage(player, cfg);
		}
		if (active.contains(Template.DETONATION) && !inEffect) {
			inEffect = true;
			try {
				world.spawnParticles(ParticleTypes.EXPLOSION, victim.getX(), victim.getBodyY(0.5), victim.getZ(), 1, 0, 0, 0, 0);
				for (LivingEntity e : hostilesNear(player, victim.getPos(), DETONATION_RADIUS, victim)) {
					damage(player, e, (float) cfg.keystoneDetonationDamage);
				}
			} finally {
				inEffect = false;
			}
			sound(player, Template.DETONATION, 0.9f);
			fx(player, Template.DETONATION, victim.getPos(), new Vec3d(DETONATION_RADIUS, 0, 0));
		}
		if (active.contains(Template.CONTAGION)) contagion(player, victim, cfg.keystoneContagionTargets);
		if (active.contains(Template.FORTUNE) && victim instanceof MobEntity mob) fortune(player, mob, source, cfg);
	}

	/** Cura y Prisa de la Carnicería (al matar y en el remate); devuelve si curó o mejoró la Prisa. */
	private static boolean carnage(ServerPlayerEntity player, AptitudesConfig cfg) {
		float heal = KeystoneRules.carnageHeal(player.getMaxHealth(), cfg.keystoneCarnageHeal);
		boolean applied = heal > 0 && player.getHealth() < player.getMaxHealth();
		CombatEvents.heal(player, player, heal, HealRules.Kind.SELF);
		int ticks = (int) Math.round(cfg.keystoneCarnageHasteSeconds * 20);
		if (ticks > 0 && player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, ticks, 1, false, true, true))) applied = true;
		if (!applied) return false;
		player.getServerWorld().spawnParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getBodyY(0.6), player.getZ(),
				6, 0.3, 0.3, 0.3, 0.1);
		sound(player, Template.CARNAGE, 0.7f);
		fx(player, Template.CARNAGE);
		return true;
	}

	/** Los efectos al golpear del objetivo (veneno, lentitud, marchitar y fuego) pasan a enemigos cercanos. */
	private static void contagion(ServerPlayerEntity player, LivingEntity victim, int targets) {
		List<StatusEffectInstance> carried = new ArrayList<>();
		for (var effect : CONTAGIOUS) {
			StatusEffectInstance inst = victim.getStatusEffect(effect);
			if (inst != null && inst.getDuration() > 0) carried.add(inst);
		}
		boolean fire = victim.isOnFire();
		if ((carried.isEmpty() && !fire) || targets <= 0) return;
		List<LivingEntity> near = hostilesNear(player, victim.getPos(), CONTAGION_RADIUS, victim);
		near.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(victim)));
		ServerWorld world = player.getServerWorld();
		for (LivingEntity e : near.subList(0, Math.min(targets, near.size()))) {
			for (StatusEffectInstance inst : carried) {
				e.addStatusEffect(new StatusEffectInstance(inst.getEffectType(), inst.getDuration(), inst.getAmplifier()), player);
			}
			if (fire) e.setOnFireFor(3);
			Targeting.particleLine(world, ParticleTypes.SQUID_INK, victim.getPos().add(0, 0.8, 0), e.getPos().add(0, 0.8, 0));
			fx(player, Template.CONTAGION, victim.getPos(), e.getPos().subtract(victim.getPos()));
		}
		sound(player, Template.CONTAGION, 0.6f);
	}

	/** Una tirada extra de la tabla de botín de la criatura y, en élites, una esmeralda. */
	private static void fortune(ServerPlayerEntity player, MobEntity mob, DamageSource source, AptitudesConfig cfg) {
		ServerWorld world = player.getServerWorld();
		boolean rolled = false;
		boolean marked = consumeFortuneMark(player, mob);
		if (player.getRandom().nextDouble() < ComboKeystoneRules.fortuneChance(cfg.keystoneFortuneChance, marked)) {
			var key = mob.getLootTable();
			// ECO-1: la tirada extra respeta el mismo filtro de botín que la muerte normal.
			if (key != null && dev.aptitudes.mob.LootGate.extraRollAllowed(mob,
					source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)
							|| source.isOf(net.minecraft.entity.damage.DamageTypes.OUT_OF_WORLD))) {
				var table = world.getServer().getReloadableRegistries().getLootTable(key);
				var params = new net.minecraft.loot.context.LootContextParameterSet.Builder(world)
						.add(net.minecraft.loot.context.LootContextParameters.THIS_ENTITY, mob)
						.add(net.minecraft.loot.context.LootContextParameters.ORIGIN, mob.getPos())
						.add(net.minecraft.loot.context.LootContextParameters.DAMAGE_SOURCE, source)
						.addOptional(net.minecraft.loot.context.LootContextParameters.ATTACKING_ENTITY, player)
						.addOptional(net.minecraft.loot.context.LootContextParameters.DIRECT_ATTACKING_ENTITY, source.getSource())
						.add(net.minecraft.loot.context.LootContextParameters.LAST_DAMAGE_PLAYER, player)
						.luck(player.getLuck())
						.build(net.minecraft.loot.context.LootContextTypes.ENTITY);
				table.generateLoot(params, mob::dropStack);
				rolled = true;
			}
		}
		if (dev.aptitudes.elite.Elites.isElite(mob) && player.getRandom().nextDouble() < cfg.keystoneFortuneEliteEmerald) {
			mob.dropStack(new ItemStack(Items.EMERALD));
			rolled = true;
		}
		if (rolled) {
			world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, mob.getX(), mob.getBodyY(0.5), mob.getZ(), 10, 0.4, 0.4, 0.4, 0.02);
			sound(player, Template.FORTUNE, 0.6f);
			fx(player, Template.FORTUNE, mob.getPos(), Vec3d.ZERO);
		}
	}

	/** ¿La víctima llevaba la marca vigente del remate de combo? La gasta. */
	private static boolean consumeFortuneMark(ServerPlayerEntity player, MobEntity victim) {
		FortuneMark mark = FORTUNE_MARK.get(player.getUuid());
		if (mark == null || !mark.target().equals(victim.getUuid())) return false;
		FORTUNE_MARK.remove(player.getUuid());
		return ComboKeystoneRules.fortuneMarkActive(now(player), mark.until());
	}

	// ------------------------------------------------------------ Baluarte

	private static void onHurt(ServerPlayerEntity player) {
		if (!player.isAlive() || !has(player, Template.BULWARK)) return;
		AptitudesConfig cfg = Aptitudes.config();
		long now = now(player);
		if (!KeystoneRules.bulwarkTriggers(player.getHealth(), player.getMaxHealth(), cfg.keystoneBulwarkThreshold, now,
				BULWARK_READY.getOrDefault(player.getUuid(), 0L))) return;
		BULWARK_READY.put(player.getUuid(), KeystoneRules.readyAt(now, cfg.keystoneBulwarkCooldownSeconds));
		bulwarkEffects(player, cfg);
		player.getServerWorld().spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getBodyY(0.5),
				player.getZ(), 24, 0.4, 0.6, 0.4, 0.15);
		sound(player, Template.BULWARK, 1.0f);
		fx(player, Template.BULWARK);
	}

	/** Absorción y resistencia del Baluarte; devuelve si alguna se aplicó o mejoró la que había. */
	private static boolean bulwarkEffects(ServerPlayerEntity player, AptitudesConfig cfg) {
		int ticks = (int) Math.round(cfg.keystoneBulwarkSeconds * 20);
		if (ticks <= 0) return false;
		int amp = KeystoneRules.absorptionAmplifier(cfg.keystoneBulwarkAbsorption);
		boolean applied = amp >= 0
				&& player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, ticks, amp, false, true, true));
		return player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, ticks, 0, false, true, true)) || applied;
	}

	// ------------------------------------------------------------ Santuario y HUD (cada 10 ticks)

	private static void tick(MinecraftServer server) {
		if (server.getTicks() % 10 != 0) return;
		AptitudesConfig cfg = Aptitudes.config();
		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
			Set<Template> active = active(player);
			if (active.contains(Template.SANCTUARY) && player.isAlive()) sanctuary(player, cfg);
			sync(player, active, cfg);
		}
	}

	private static void sanctuary(ServerPlayerEntity player, AptitudesConfig cfg) {
		long now = now(player);
		Long next = SANCTUARY_NEXT.get(player.getUuid());
		if (next == null) {
			SANCTUARY_NEXT.put(player.getUuid(), KeystoneRules.readyAt(now, cfg.keystoneSanctuaryIntervalSeconds));
			return;
		}
		if (now < next) return;
		SANCTUARY_NEXT.put(player.getUuid(), KeystoneRules.readyAt(now, cfg.keystoneSanctuaryIntervalSeconds));
		sanctuaryPulse(player, cfg);
	}

	/** Pulso del Santuario: cura al jugador y a los aliados cercanos heridos; devuelve si curó a alguien. */
	private static boolean sanctuaryPulse(ServerPlayerEntity player, AptitudesConfig cfg) {
		float heal = (float) cfg.keystoneSanctuaryHeal;
		if (heal <= 0) return false;
		boolean healed = false;
		List<PlayerEntity> targets = new ArrayList<>(Targeting.playersAround(player, SANCTUARY_RADIUS));
		if (!targets.contains(player)) targets.add(player);
		for (PlayerEntity p : targets) {
			if (p.getHealth() >= p.getMaxHealth()) continue;
			CombatEvents.heal(player, p, heal, HealRules.Kind.SUPPORT_PERIODIC);
			healed = true;
			player.getServerWorld().spawnParticles(ParticleTypes.HEART, p.getX(), p.getBodyY(1.0), p.getZ(), 2, 0.3, 0.2, 0.3, 0.0);
		}
		if (healed) {
			sound(player, Template.SANCTUARY, 0.5f);
			fx(player, Template.SANCTUARY, player.getPos(), new Vec3d(SANCTUARY_RADIUS, 0, 0));
		}
		return healed;
	}

	private static void sync(ServerPlayerEntity player, Set<Template> active, AptitudesConfig cfg) {
		if (!ServerPlayNetworking.canSend(player, KeystonePayload.ID)) return;
		long now = now(player);
		UUID id = player.getUuid();
		List<KeystonePayload.Entry> entries = new ArrayList<>();
		for (Template t : active) {
			float progress = 1f;
			boolean armed = false;
			switch (t) {
				case BULWARK -> progress = KeystoneRules.progress(now, BULWARK_READY.getOrDefault(id, 0L), cfg.keystoneBulwarkCooldownSeconds);
				case TEMPEST -> progress = KeystoneRules.progress(now, TEMPEST_READY.getOrDefault(id, 0L), cfg.keystoneTempestCooldownSeconds);
				case SANCTUARY -> progress = KeystoneRules.progress(now, SANCTUARY_NEXT.getOrDefault(id, 0L), cfg.keystoneSanctuaryIntervalSeconds);
				case OVERLOAD -> {
					int every = KeystoneRules.overloadEvery(cfg.keystoneOverloadEvery);
					int counter = OVERLOAD.getOrDefault(id, 0);
					progress = Math.min(1f, counter / (float) Math.max(1, every - 1));
					armed = KeystoneRules.overloadReady(counter, every);
				}
				case SPECTER -> armed = now <= SPECTER_UNTIL.getOrDefault(id, -1L);
				default -> { }
			}
			// Redondeo para no reenviar por cambios mínimos.
			entries.add(new KeystonePayload.Entry(t.ordinal(), Math.round(progress * 20f) / 20f, armed));
		}
		if (entries.equals(LAST_SENT.get(id))) return;
		LAST_SENT.put(id, entries);
		ServerPlayNetworking.send(player, new KeystonePayload(entries));
	}

	// ------------------------------------------------------------ v65 C5 Y5: Combo ↔ Keystones

	/**
	 * v65 C5 Y5: dispara una piedra angular en el remate de combo (sin coste de energía). Elige
	 * {@link ComboKeystoneRules}: primero la del rol principal y, si no hace efecto, la del secundario.
	 *
	 * @param finished criatura que recibió el remate (puede haber muerto con él)
	 * @return si alguna produjo efecto; si no, el llamador no debe marcar la sinergia ni gastar la espera
	 */
	public static boolean triggerFromCombo(ServerPlayerEntity player, LivingEntity finished) {
		RoleData data = RoleManager.get(player);
		return ComboKeystoneRules.trigger(keystoneOf(data, data.primary()), keystoneOf(data, data.secondary()),
				template -> comboEffect(player, finished, template)) != null;
	}

	/** Efecto de la plantilla en el remate; devuelve si hizo algo. */
	private static boolean comboEffect(ServerPlayerEntity player, LivingEntity finished, Template template) {
		AptitudesConfig cfg = Aptitudes.config();
		// ENT-1: sobre el muñeco solo saltan las plantillas de daño; las demás dan algo que perdura.
		if (Targeting.isDummy(finished) && template != Template.TEMPEST && template != Template.DETONATION
				&& template != Template.CONTAGION) return false;
		return switch (template) {
			case TEMPEST -> comboTempest(player, cfg);
			case BULWARK -> comboBulwark(player, cfg);
			case SPECTER -> comboSpecter(player, cfg);
			case SANCTUARY -> sanctuaryPulse(player, cfg);
			case CARNAGE -> carnage(player, cfg);
			case OVERLOAD -> comboOverload(player, cfg);
			case DETONATION -> comboDetonation(player, finished, cfg);
			case CONTAGION -> comboContagion(player, finished, cfg);
			case LEGION -> comboLegion(player);
			case FORTUNE -> comboFortune(player, finished, cfg);
		};
	}

	/** Tempestad: daño y chispa al enemigo más cercano. */
	private static boolean comboTempest(ServerPlayerEntity player, AptitudesConfig cfg) {
		LivingEntity target = nearestHostile(player, player, TEMPEST_RADIUS);
		if (target == null || cfg.keystoneTempestDamage <= 0) return false;
		// El remate acaba de golpear: sin esto, la invulnerabilidad breve anularía la chispa, que hace menos daño.
		target.timeUntilRegen = 0;
		if (!damage(player, target, (float) cfg.keystoneTempestDamage)) return false;
		Targeting.particleLine(player.getServerWorld(), ParticleTypes.ELECTRIC_SPARK,
				player.getPos().add(0, player.getHeight() * 0.6, 0),
				target.getPos().add(0, target.getHeight() * 0.6, 0));
		sound(player, Template.TEMPEST, 0.7f);
		fx(player, Template.TEMPEST, player.getPos(), target.getPos().subtract(player.getPos()));
		return true;
	}

	/** Baluarte: escudo defensivo temporal. Sin efecto si ya tenía absorción y resistencia iguales o mejores. */
	private static boolean comboBulwark(ServerPlayerEntity player, AptitudesConfig cfg) {
		if (!bulwarkEffects(player, cfg)) return false;
		player.getServerWorld().spawnParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getBodyY(0.5),
				player.getZ(), 24, 0.4, 0.6, 0.4, 0.15);
		sound(player, Template.BULWARK, 1.0f);
		fx(player, Template.BULWARK);
		return true;
	}

	/** Espectro: crítico seguro en el siguiente golpe. */
	private static boolean comboSpecter(ServerPlayerEntity player, AptitudesConfig cfg) {
		SPECTER_UNTIL.put(player.getUuid(), KeystoneRules.readyAt(now(player), cfg.keystoneSpecterSeconds));
		player.getServerWorld().spawnParticles(ParticleTypes.ENCHANT, player.getX(), player.getBodyY(0.6), player.getZ(),
				12, 0.4, 0.5, 0.4, 0.05);
		sound(player, Template.SPECTER, 0.6f);
		fx(player, Template.SPECTER);
		return true;
	}

	/** Sobrecarga: adelanta en 1 el contador de la habilidad gratuita, salvo que la próxima ya lo sea. */
	private static boolean comboOverload(ServerPlayerEntity player, AptitudesConfig cfg) {
		int every = cfg.keystoneOverloadEvery;
		int counter = OVERLOAD.getOrDefault(player.getUuid(), 0);
		if (KeystoneRules.overloadReady(counter, every)) return false;
		OVERLOAD.put(player.getUuid(), KeystoneRules.overloadAfterCast(counter, every));
		sound(player, Template.OVERLOAD, 0.5f);
		fx(player, Template.OVERLOAD);
		return true;
	}

	/** Detonación: explosión en el rematado, que también la recibe si sigue vivo. {@code damage} evita las cadenas. */
	private static boolean comboDetonation(ServerPlayerEntity player, LivingEntity finished, AptitudesConfig cfg) {
		if (cfg.keystoneDetonationDamage <= 0) return false;
		Vec3d center = finished.getPos();
		List<LivingEntity> targets = hostilesNear(player, center, DETONATION_RADIUS, finished);
		if (finished.isAlive()) targets.add(finished);
		boolean hit = false;
		for (LivingEntity e : targets) {
			e.timeUntilRegen = 0; // el remate puede haberlos golpeado en este mismo tick (ver comboTempest)
			hit |= damage(player, e, (float) cfg.keystoneDetonationDamage);
		}
		if (!hit) return false;
		player.getServerWorld().spawnParticles(ParticleTypes.EXPLOSION, center.x, finished.getBodyY(0.5), center.z, 1, 0, 0, 0, 0);
		sound(player, Template.DETONATION, 0.9f);
		fx(player, Template.DETONATION, center, new Vec3d(DETONATION_RADIUS, 0, 0));
		return true;
	}

	/** Contagio: los efectos del rematado pasan a enemigos cercanos, como mucho 5 s. Si murió, ya se encargó {@code onKill}. */
	private static boolean comboContagion(ServerPlayerEntity player, LivingEntity finished, AptitudesConfig cfg) {
		if (!finished.isAlive()) return false;
		List<LivingEntity> near = hostilesNear(player, finished.getPos(), CONTAGION_RADIUS, finished);
		near.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(finished)));
		boolean spread = false;
		for (LivingEntity e : near.subList(0, Math.min(Math.max(0, cfg.keystoneContagionTargets), near.size()))) {
			boolean applied = false;
			for (var effect : CONTAGIOUS) {
				StatusEffectInstance inst = finished.getStatusEffect(effect);
				int ticks = inst == null ? 0 : ComboKeystoneRules.contagionTicks(inst.getDuration());
				if (ticks > 0) applied |= e.addStatusEffect(new StatusEffectInstance(effect, ticks, inst.getAmplifier()), player);
			}
			int fire = ComboKeystoneRules.contagionTicks(finished.getFireTicks());
			if (fire > e.getFireTicks() && !e.isFireImmune()) {
				e.setOnFireForTicks(fire);
				applied = true;
			}
			if (!applied) continue;
			spread = true;
			Targeting.particleLine(player.getServerWorld(), ParticleTypes.SQUID_INK, finished.getPos().add(0, 0.8, 0), e.getPos().add(0, 0.8, 0));
			fx(player, Template.CONTAGION, finished.getPos(), e.getPos().subtract(finished.getPos()));
		}
		if (spread) sound(player, Template.CONTAGION, 0.6f);
		return spread;
	}

	/** Legión: los esbirros cercanos recuperan parte de su vida y curan a su dueño. */
	private static boolean comboLegion(ServerPlayerEntity player) {
		double r2 = ComboKeystoneRules.LEGION_RADIUS * ComboKeystoneRules.LEGION_RADIUS;
		boolean healed = false;
		int near = 0;
		for (MobEntity minion : AbilityState.minionsOf(player)) {
			if (minion.getWorld() != player.getWorld() || minion.squaredDistanceTo(player) > r2) continue;
			near++;
			if (minion.getHealth() >= minion.getMaxHealth()) continue;
			CombatEvents.heal(player, minion, ComboKeystoneRules.legionMinionHeal(minion.getMaxHealth()), HealRules.Kind.PET);
			healed = true;
			player.getServerWorld().spawnParticles(ParticleTypes.HEART, minion.getX(), minion.getBodyY(1.0), minion.getZ(), 2, 0.3, 0.2, 0.3, 0.0);
		}
		if (near > 0 && player.getHealth() < player.getMaxHealth()) {
			CombatEvents.heal(player, player, ComboKeystoneRules.legionOwnerHeal(near), HealRules.Kind.SELF);
			healed = true;
		}
		if (healed) {
			sound(player, Template.LEGION, 0.6f);
			fx(player, Template.LEGION);
		}
		return healed;
	}

	/** Fortuna: marca al rematado; si el jugador lo mata a tiempo, sube la probabilidad de botín extra. */
	private static boolean comboFortune(ServerPlayerEntity player, LivingEntity finished, AptitudesConfig cfg) {
		if (cfg.keystoneFortuneChance <= 0 || !finished.isAlive() || !(finished instanceof MobEntity mob)
				|| mob.getLootTable() == null || Parry.isBoss(mob)) return false;
		FORTUNE_MARK.put(player.getUuid(), new FortuneMark(mob.getUuid(), ComboKeystoneRules.fortuneMarkUntil(now(player))));
		player.getServerWorld().spawnParticles(ParticleTypes.HAPPY_VILLAGER, mob.getX(), mob.getBodyY(0.8), mob.getZ(), 8, 0.4, 0.4, 0.4, 0.02);
		sound(player, Template.FORTUNE, 0.6f);
		fx(player, Template.FORTUNE, mob.getPos(), Vec3d.ZERO);
		return true;
	}

	// ------------------------------------------------------------ Utilidades

	/** Devuelve si el objetivo aceptó el daño. */
	private static boolean damage(ServerPlayerEntity player, LivingEntity target, float amount) {
		if (amount <= 0) return false;
		boolean previous = inEffect;
		inEffect = true;
		try {
			return target.damage(player.getDamageSources().indirectMagic(player, player), amount);
		} finally {
			inEffect = previous;
		}
	}

	private static List<LivingEntity> hostilesNear(ServerPlayerEntity player, Vec3d center, double radius, Entity except) {
		double r2 = radius * radius;
		return new ArrayList<>(player.getServerWorld().getEntitiesByClass(LivingEntity.class,
				new net.minecraft.util.math.Box(center, center).expand(radius),
				e -> e != except && Targeting.isHostileTo(player, e) && e.squaredDistanceTo(center) <= r2));
	}

	private static LivingEntity nearestHostile(ServerPlayerEntity player, LivingEntity from, double radius) {
		return hostilesNear(player, from.getPos(), radius, from).stream()
				.min(Comparator.comparingDouble(e -> e.squaredDistanceTo(from))).orElse(null);
	}
}
