package dev.aptitudes.mob;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.ability.Parry;
import dev.aptitudes.boss.AttackTags;
import dev.aptitudes.boss.PostureRules;
import dev.aptitudes.elite.Elites;
import dev.aptitudes.mob.ai.TelegraphedAttackGoal;
import dev.aptitudes.mob.ai.TelegraphedMob;
import dev.aptitudes.util.SessionCleanup;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * MEC-1: postura y puntos débiles de los cuatro mobs del mod. Reglas y cifras en {@link MobPostureRules}; diseño en
 * {@code docs/MEC1_POSTURA.md}. Opción {@code mobPosture}.
 *
 * <ul>
 *   <li>Solo los golpes de jugadores quitan postura. Los élites y campeones siguen con la suya ({@code elite/ElitePosture}),
 *   así que aquí no se cuentan dos veces.</li>
 *   <li>Al romperse: el Custodio y el Escorificador se tambalean con su marco ({@link TelegraphedAttackGoal#stagger}). El
 *   Osario y el Errante pausan la IA, como los élites, y solo se reanuda si la pausó este código y el Errante no se está
 *   retirando. Además se abre el golpe de gracia de la parada para quien la rompió ({@link Parry#openPostureBreak}).</li>
 *   <li>Punto débil: el doble de postura aquí y +25 % de daño en {@code RolePassives.modifyOutgoingDamage}
 *   ({@link #weakPointMultiplier}), dentro del tope combinado.</li>
 * </ul>
 *
 * <p>El estado vive en memoria: un mob a medias de postura la recupera entera al recargar el mundo.</p>
 */
public final class MobPosture {
	/** Un mob con postura gastada o aturdido; {@code paused} = esta clase le desactivó la IA. */
	private record Tracked(MobEntity mob, PostureRules.Posture posture, boolean paused) {}

	private static final Map<UUID, Tracked> TRACKED = new HashMap<>();

	private MobPosture() {}

	public static void register() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damageTaken, blocked) -> {
			if (blocked || damageTaken <= 0 || !(entity instanceof MobEntity mob) || !Aptitudes.config().mobPosture) return;
			if (!(source.getAttacker() instanceof ServerPlayerEntity player) || !(mob.getWorld() instanceof ServerWorld world)) return;
			MobPostureRules.Kind kind = kindOf(mob);
			if (kind == null) return;
			boolean weak = weakHit(kind, mob, source, player);
			if (weak) {
				Vec3d at = hitPoint(mob, source, player);
				if (at != null) world.spawnParticles(ParticleTypes.ENCHANTED_HIT, at.x, at.y, at.z, 8, 0.15, 0.15, 0.15, 0.2);
				world.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 0.9f, 1.3f);
			}
			if (Elites.isElite(mob) || Elites.isChampion(mob) || !mob.isAlive()) return;
			Set<AttackTags.Tag> tags = AttackTags.playerHit(player.getAttackCooldownProgress(0.5f), source.getSource() == player);
			drain(kind, mob, world, player, MobPostureRules.postureDamage(damageTaken, weak), tags);
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> tick());
		SessionCleanup cleanup = SessionCleanup.global();
		cleanup.onEntityGone("mob_posture.tracked", TRACKED::remove);
		cleanup.onServerStopped("mob_posture", TRACKED::clear);
	}

	/** Qué mob del mod es (o null si no tiene postura propia). */
	@Nullable
	public static MobPostureRules.Kind kindOf(Entity entity) {
		if (entity instanceof CustodioEntity) return MobPostureRules.Kind.CUSTODIO;
		if (entity instanceof EscorificadorEntity) return MobPostureRules.Kind.ESCORIFICADOR;
		if (entity instanceof OsarioEntity) return MobPostureRules.Kind.OSARIO;
		if (entity instanceof ErranteEntity) return MobPostureRules.Kind.ERRANTE;
		return null;
	}

	/**
	 * Multiplicador de daño del punto débil para {@code RolePassives.modifyOutgoingDamage}: +25 % si el golpe del jugador
	 * (cuerpo a cuerpo o proyectil) da en la zona débil de uno de los cuatro mobs; si no, 1.
	 */
	public static float weakPointMultiplier(ServerPlayerEntity player, LivingEntity target, DamageSource source) {
		if (!Aptitudes.config().mobPosture) return 1.0f;
		MobPostureRules.Kind kind = kindOf(target);
		return kind == null ? 1.0f : MobPostureRules.damageMultiplier(weakHit(kind, target, source, player));
	}

	private static boolean weakHit(MobPostureRules.Kind kind, LivingEntity mob, DamageSource source, ServerPlayerEntity player) {
		Vec3d at = hitPoint(mob, source, player);
		if (at == null) return false;
		Box box = mob.getBoundingBox();
		double height = box.getLengthY();
		double y = height > 1e-6 ? (at.y - box.minY) / height : Double.NaN;
		double separation = MobPostureRules.separation(mob.getBodyYaw(), at.x - mob.getX(), at.z - mob.getZ());
		return MobPostureRules.weakHit(kind, y, separation);
	}

	/**
	 * Punto golpeado. Proyectil: su posición, llevada a la caja del mob. Cuerpo a cuerpo: donde la mirada del jugador
	 * corta la caja (null si no la corta, p. ej. un golpe de barrido).
	 */
	@Nullable
	private static Vec3d hitPoint(LivingEntity mob, DamageSource source, ServerPlayerEntity player) {
		Box box = mob.getBoundingBox();
		Entity direct = source.getSource();
		if (direct != null && direct != player) {
			Vec3d p = direct.getPos();
			return new Vec3d(Math.clamp(p.x, box.minX, box.maxX), Math.clamp(p.y, box.minY, box.maxY), Math.clamp(p.z, box.minZ, box.maxZ));
		}
		Vec3d eye = player.getEyePos();
		Vec3d end = eye.add(player.getRotationVec(1.0f).multiply(8));
		return box.expand(0.05).raycast(eye, end).orElse(null);
	}

	private static void drain(MobPostureRules.Kind kind, MobEntity mob, ServerWorld world, ServerPlayerEntity player, double amount,
							  Set<AttackTags.Tag> tags) {
		Tracked previous = TRACKED.get(mob.getUuid());
		PostureRules.Posture posture = previous == null ? PostureRules.Posture.fresh(kind.profile().maxPosture()) : previous.posture();
		boolean paused = previous != null && previous.paused();
		PostureRules.Result r = PostureRules.drain(posture, amount, tags, world.getTime(),
				MobPostureRules.STUN_TICKS, MobPostureRules.IMMUNITY_TICKS);
		if (r.broke()) {
			int ticks = MobPostureRules.STUN_TICKS;
			if (!(mob instanceof TelegraphedMob && TelegraphedAttackGoal.stagger(mob, ticks)) && !mob.isAiDisabled()) {
				mob.setAiDisabled(true);
				paused = true;
			}
			mob.getNavigation().stop();
			Parry.openPostureBreak(player, mob, ticks);
			world.spawnParticles(ParticleTypes.CRIT, mob.getX(), mob.getBodyY(0.6), mob.getZ(), 14, 0.4, 0.4, 0.4, 0.15);
			world.playSound(null, mob.getBlockPos(), SoundEvents.ENTITY_IRON_GOLEM_HURT, SoundCategory.HOSTILE, 1f, 0.8f);
		}
		TRACKED.put(mob.getUuid(), new Tracked(mob, r.state(), paused));
	}

	/** Recupera postura, reanuda la IA pausada al acabar el aturdimiento y olvida los mobs que ya no hacen falta. */
	private static void tick() {
		if (TRACKED.isEmpty()) return;
		List<UUID> finished = new ArrayList<>();
		Map<UUID, Tracked> updated = new HashMap<>();
		for (Map.Entry<UUID, Tracked> entry : TRACKED.entrySet()) {
			Tracked t = entry.getValue();
			MobEntity mob = t.mob();
			if (!mob.isAlive() || mob.isRemoved()) {
				finished.add(entry.getKey());
				continue;
			}
			long now = mob.getWorld().getTime();
			PostureRules.Posture p = PostureRules.recover(t.posture(), MobPostureRules.RECOVERY_PER_TICK, now);
			boolean paused = t.paused();
			if (paused && !p.stunned(now)) {
				// El Errante también pausa su IA al retirarse con la Niebla: entonces no se reanuda.
				if (!(mob instanceof ErranteEntity errante && errante.isRetiring())) mob.setAiDisabled(false);
				paused = false;
			}
			if (!paused && p.current() >= p.max() && !p.immune(now)) finished.add(entry.getKey());
			else updated.put(entry.getKey(), new Tracked(mob, p, paused));
		}
		finished.forEach(TRACKED::remove);
		TRACKED.putAll(updated);
	}
}
