package dev.aptitudes.ability;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.boss.AnimatedBossEntity;
import dev.aptitudes.boss.AttackTags;
import dev.aptitudes.boss.BossKind;
import dev.aptitudes.boss.GuardTracker;
import dev.aptitudes.config.AptitudesConfig;
import dev.aptitudes.elite.ElitePosture;
import dev.aptitudes.elite.Elites;
import dev.aptitudes.logic.FxIds;
import dev.aptitudes.logic.ParryRules;
import dev.aptitudes.sound.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

/**
 * C7 · S3 Parada y contraataque. Las reglas puras y su descripción están en {@link ParryRules}.
 *
 * <p>Una criatura golpea cuerpo a cuerpo al jugador, el escudo lo bloquea y llevaba como mucho
 * {@code PERFECT_WINDOW_TICKS} alzado: parada. Una criatura normal queda aturdida (un élite o campeón pierde postura) y el jugador tiene un plazo para asestarle un
 * golpe de gracia con daño extra ({@link #finisher}). No afecta a jefes; contra jugadores solo con {@code parryPvp} y si el daño entre ellos está permitido. Toda la
 * lógica es del servidor; no hay cliente nuevo. Sin mixins: usa {@code AFTER_DAMAGE} de Fabric.</p>
 */
public final class Parry {
	private static final ParryRules.Book BOOK = new ParryRules.Book();
	/** Oro de la parada: el mismo para los 20 roles (es una mecánica común, no de rol). */
	private static final int PARRY_COLOR = 0xFFC94A;

	private Parry() {}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (blocked && entity instanceof ServerPlayerEntity player) onBlocked(player, source);
		});
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> BOOK.forget(entity.getUuid()));
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTicks() % 100 == 0) BOOK.prune(server.getTicks());
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> BOOK.clear());
	}

	private static void onBlocked(ServerPlayerEntity player, DamageSource source) {
		AptitudesConfig cfg = Aptitudes.config();
		if (!cfg.parryEnabled || !(player.getWorld() instanceof ServerWorld world) || world.getServer() == null) return;
		if (!(source.getAttacker() instanceof LivingEntity attacker) || attacker == player) return;
		boolean directMelee = source.getSource() == attacker && !source.isIn(net.minecraft.registry.tag.DamageTypeTags.IS_PROJECTILE);
		boolean againstPlayer = attacker instanceof PlayerEntity;
		// PvP: si el golpe llegó al escudo, el grupo (fuego amigo) y el servidor ya permitían el daño entre los dos.
		if (!ParryRules.canParry(againstPlayer, cfg.parryPvp, directMelee, isBoss(attacker))) return;
		// INT-2 (fase D): los ataques avisados de IA-1 deciden con sus etiquetas (solo PARRYABLE se para); el resto, regla general.
		if (!ParryRules.parryableStrike(dev.aptitudes.mob.ai.TelegraphedAttackGoal.strikeTags(attacker))) return;
		int now = world.getServer().getTicks();
		ParryRules.Timing timing = ParryRules.timing(GuardTracker.ticksSinceRaised(player.getUuid(), now), cfg.parryLateTicks);
		if (timing == ParryRules.Timing.NONE) return;

		Vec3d toAttacker = new Vec3d(attacker.getX() - player.getX(), 0, attacker.getZ() - player.getZ());
		toAttacker = toAttacker.lengthSquared() < 1e-6 ? player.getRotationVec(1.0f) : toAttacker.normalize();
		boolean late = timing == ParryRules.Timing.LATE;
		// INT-2 (fase C): el Monje mantiene abierto el golpe de gracia más tiempo.
		int finisherTicks = ChainStyles.enabled() ? dev.aptitudes.logic.ChainRules.finisherTicks(cfg.parryFinisherTicks, ChainStyles.of(player))
				: cfg.parryFinisherTicks;
		BOOK.open(attacker.getUuid(), player.getUuid(), ParryRules.expiresAt(now, finisherTicks), late);
		if (late) {
			// INT-2: parada tardía. Ni aturde ni quita postura: solo deja un golpe de gracia reducido.
			FxEvents.on(player, FxIds.PARRY, PARRY_COLOR, ParryRules.FX_LATE, toAttacker, player.getRandom().nextInt());
			world.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.PARRY_PERFECT, SoundCategory.PLAYERS, 0.7f,
					0.75f + player.getRandom().nextFloat() * 0.08f);
			player.sendMessage(Text.translatable("parry.aptitudes.late").formatted(Formatting.GRAY), true);
			return;
		}

		boolean eliteOrChampion = Elites.isElite(attacker) || Elites.isChampion(attacker);
		ParryRules.Response response = attacker instanceof MobEntity ? ParryRules.response(eliteOrChampion) : ParryRules.Response.STUN;
		if (response == ParryRules.Response.POSTURE && attacker instanceof MobEntity eliteMob) {
			// INT-2: élites y campeones pierden postura (como los jefes); si se rompe, ElitePosture pausa su IA.
			ElitePosture.drain(eliteMob, world, ParryRules.POSTURE_DAMAGE, AttackTags.of());
		} else if (cfg.parryStunTicks > 0 && BOOK.canStun(attacker.getUuid(), now)) {
			// INT-2: sin aturdimientos encadenados; durante la inmunidad la parada solo abre el golpe de gracia. Contra un jugador,
			// como mucho 1 s y sin Debilidad (su golpe cuerpo a cuerpo lo anula allowIncoming mientras dure).
			int ticks = ParryRules.stunTicks(cfg.parryStunTicks, againstPlayer);
			if (ticks > 0) {
				BOOK.markStunned(attacker.getUuid(), now, ticks);
				attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, ticks, againstPlayer ? 3 : 6));
				if (!againstPlayer) attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, ticks, 4)); // no hace daño
				if (attacker instanceof MobEntity mob) mob.getNavigation().stop();
				// INT-2 (fase D): un mob de IA-1 corta el ataque, se queda quieto y se tambalea.
				dev.aptitudes.mob.ai.TelegraphedAttackGoal.stagger(attacker, ticks);
			}
		}
		// INT-2 (fase C): una parada perfecta carga el recurso del rol principal (el doble para el Bersérker).
		if (ChainStyles.enabled()) {
			dev.aptitudes.role.Role primary = dev.aptitudes.role.RoleManager.get(player).primary();
			if (primary != null) dev.aptitudes.role.RoleResources.gain(player, primary, dev.aptitudes.logic.ChainRules.parryResource(ChainStyles.of(player)));
		}
		// INT-2 (fase A): gesto del escudo, destello y sonido propios; el cliente los dibuja con su calidad (FxIds.PARRY).
		FxEvents.on(player, FxIds.PARRY, PARRY_COLOR, ParryRules.fxPower(response), toAttacker, player.getRandom().nextInt());
		world.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.PARRY_PERFECT, SoundCategory.PLAYERS, 1.0f,
				0.95f + player.getRandom().nextFloat() * 0.1f);
		player.sendMessage(Text.translatable("parry.aptitudes.success").formatted(Formatting.GOLD, Formatting.BOLD), true);
	}

	/**
	 * MEC-1: al romper la postura de un mob del mod ({@code mob/MobPosture}), el jugador que la rompió tiene el mismo golpe
	 * de gracia que tras una parada perfecta, y el mob queda anotado como aturdido (sus golpes cuerpo a cuerpo no llegan y
	 * una parada no lo vuelve a aturdir encima). Sin efecto si la parada está desactivada.
	 */
	public static void openPostureBreak(ServerPlayerEntity player, LivingEntity target, int stunTicks) {
		AptitudesConfig cfg = Aptitudes.config();
		if (!cfg.parryEnabled || !(player.getWorld() instanceof ServerWorld world) || world.getServer() == null) return;
		int now = world.getServer().getTicks();
		BOOK.markStunned(target.getUuid(), now, stunTicks);
		BOOK.open(target.getUuid(), player.getUuid(), ParryRules.expiresAt(now, Math.max(stunTicks, cfg.parryFinisherTicks)), false);
	}

	/**
	 * Golpe de gracia: si {@code attacker} acaba de parar a {@code target} y lo golpea directamente a tiempo, devuelve el
	 * multiplicador configurado (la mitad del extra tras una parada tardía) y gasta la ventana; si no, 1.
	 * {@code RolePassives.modifyOutgoingDamage} lo multiplica dentro del multiplicador combinado, así que el tope
	 * {@code maxDamageMultiplier} también lo limita (INT-2).
	 */
	public static float finisherMultiplier(ServerPlayerEntity attacker, LivingEntity target, DamageSource source) {
		if (source.getSource() != attacker || !Aptitudes.config().parryEnabled || !(attacker.getWorld() instanceof ServerWorld world)
				|| world.getServer() == null) return 1.0f;
		ParryRules.Timing timing = BOOK.consumeTiming(target.getUuid(), attacker.getUuid(), world.getServer().getTicks());
		if (timing == ParryRules.Timing.NONE) return 1.0f;
		Vec3d at = new Vec3d(target.getX(), target.getBodyY(0.6), target.getZ());
		FxEvents.onAt(attacker, at, FxIds.RIPOSTE, PARRY_COLOR, 0f, attacker.getRotationVec(1.0f), attacker.getRandom().nextInt());
		world.playSound(null, at.x, at.y, at.z, ModSounds.PARRY_RIPOSTE, SoundCategory.PLAYERS, 1.0f, 0.95f + attacker.getRandom().nextFloat() * 0.1f);
		attacker.sendMessage(Text.translatable("parry.aptitudes.finisher").formatted(Formatting.RED, Formatting.BOLD), true);
		// INT-2 (fase C): el golpe de gracia cuenta doble en el combo.
		if (ChainStyles.enabled()) Combos.addHits(attacker, target, dev.aptitudes.logic.ChainRules.RIPOSTE_EXTRA_HITS);
		double configured = Aptitudes.config().parryFinisherMultiplier;
		return timing == ParryRules.Timing.LATE ? ParryRules.lateFinisherMultiplier(configured) : ParryRules.finisherMultiplier(configured);
	}

	/**
	 * INT-2 (fase A): una criatura aturdida por una parada no puede golpear cuerpo a cuerpo mientras dure el aturdimiento (la
	 * Debilidad solo rebaja el daño; esto anula el golpe y sus efectos). Sus proyectiles ya lanzados y explosiones sí llegan.
	 * Llamado desde {@code RolePassives.allowIncomingDamage}.
	 *
	 * @return {@code false} si el golpe no debe llegar
	 */
	public static boolean allowIncoming(ServerPlayerEntity victim, DamageSource source) {
		if (!Aptitudes.config().parryEnabled || victim.getServer() == null) return true;
		// Criaturas y, en PvP, jugadores parados: su golpe cuerpo a cuerpo no llega mientras dure el aturdimiento.
		if (!(source.getAttacker() instanceof LivingEntity attacker) || source.getSource() != attacker) return true;
		return !BOOK.isStunned(attacker.getUuid(), victim.getServer().getTicks());
	}

	/** Jefes con su propio sistema: los animados del mod, los de Aptitudes con etiqueta y los tres de vanilla. */
	private static boolean isBoss(LivingEntity e) {
		return e instanceof AnimatedBossEntity || e instanceof WitherEntity || e instanceof EnderDragonEntity
				|| e instanceof WardenEntity || e.getCommandTags().stream().anyMatch(tag -> BossKind.fromTag(tag) != null);
	}
}
