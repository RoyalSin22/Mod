package dev.aptitudes.mob.ai;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.ability.AbilityState;
import dev.aptitudes.boss.AttackTags;
import dev.aptitudes.logic.ParryRules;
import dev.aptitudes.util.SessionCleanup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * IA-1: goal común de ataques avisados para mobs normales. Estados acercarse → aviso → golpe → recuperación, con el
 * reloj del servidor ({@link AttackClock}); el daño solo cae en la ventana activa y una vez por objetivo; los turnos de
 * grupo van por {@link AttackTokenRules}. Diseño en {@code docs/IA_MOBS_DISENO.md}.
 *
 * <p>IA-2: con {@code mobTactics} activada, el perfil del mob ({@link TelegraphedMob#tactics()}) decide cómo se mueve
 * fuera del ataque: rodea al objetivo si su turno está lleno, se acerca por un costado si otro ya lo ataca y guarda su
 * franja de distancia cuando tiene listo un ataque a distancia. Reglas en {@link TacticsRules}.</p>
 */
public final class TelegraphedAttackGoal<T extends MobEntity & TelegraphedMob> extends Goal {
	private static final Map<ServerWorld, AttackTokenRules> TOKENS = new WeakHashMap<>();
	private static final int CANCEL_TICKS = 4;
	private static final int RETRY_TICKS = 4;
	private static final int REPATH_TICKS = 8;
	private static final int NO_TOKEN_RETRY = 10;
	private static final double MAX_TURN = 30;
	/**
	 * INT-2 (fase D): goal de cada mob del marco por UUID, para que la parada pueda cortarle el ataque. No es un
	 * {@code WeakHashMap}: el goal apunta a su mob y la clave nunca se liberaría. Se limpia con {@link SessionCleanup}; es
	 * concurrente porque algunas estructuras crean mobs desde los hilos de generación.
	 */
	private static final Map<UUID, TelegraphedAttackGoal<?>> GOALS = new java.util.concurrent.ConcurrentHashMap<>();
	/** INT-2 (fase D): daño de un ataque {@code UNBLOCKABLE}; lleva la etiqueta {@code minecraft:bypasses_shield}. */
	public static final RegistryKey<DamageType> UNBLOCKABLE_STRIKE =
			RegistryKey.of(RegistryKeys.DAMAGE_TYPE, Identifier.of("aptitudes", MobMoves.UNBLOCKABLE_STRIKE_ID));
	/** Avisos (decisión D2): dorado = se puede parar, rojo = hay que esquivar. */
	private static final DustParticleEffect CUE_PARRY = new DustParticleEffect(new Vector3f(1f, .79f, .29f), 1.1f);
	private static final DustParticleEffect CUE_DODGE = new DustParticleEffect(new Vector3f(.9f, .12f, .08f), 1.3f);
	private static final int CUE_EVERY = 5;

	private final T mob;
	private final double speed;
	private final double standDistance;
	private final Map<String, Long> readyAt = new HashMap<>();
	private AttackClock clock;
	private LivingEntity lockedTarget;
	private Vec3d anchor;
	private UUID tokenTarget;
	private long globalReadyAt, retryAt, repathAt, cancelAt = Long.MAX_VALUE;
	private float attackYaw;
	private String last;
	private int repeats;
	/** Etiquetas del golpe que se está aplicando ahora mismo (dentro de {@code target.damage}), para la parada. */
	private Set<AttackTags.Tag> hitTags;
	private long staggerUntil;

	public TelegraphedAttackGoal(T mob, double speed) {
		this.mob = mob;
		this.speed = speed;
		double stand = Double.MAX_VALUE;
		for (TelegraphedMove move : mob.telegraphedMoves()) stand = Math.min(stand, move.reach().preferred());
		this.standDistance = stand == Double.MAX_VALUE ? 1.5 : stand;
		setControls(EnumSet.of(Control.MOVE, Control.LOOK));
		GOALS.put(mob.getUuid(), this);
	}

	// Limpieza de fichas con el registro común (OPT-1): al morir o descargarse un mob, al irse un jugador y al parar.
	// Las fichas además caducan solas, así que un evento perdido no deja un turno bloqueado.
	static {
		SessionCleanup cleanup = SessionCleanup.global();
		cleanup.onEntityGone("mob_ai.attack_tokens.holder", id -> TOKENS.values().forEach(tokens -> tokens.removeHolder(id)));
		cleanup.onPlayerLeft("mob_ai.attack_tokens.target", id -> TOKENS.values().forEach(tokens -> tokens.removeTarget(id)));
		cleanup.onServerStopped("mob_ai.attack_tokens", TOKENS::clear);
		// Solo se quita si el goal guardado es de un mob ya retirado: al recargar un chunk, el mob nuevo (mismo UUID) ya se
		// ha registrado y no se debe borrar.
		cleanup.onEntityGone("mob_ai.goals", id -> GOALS.computeIfPresent(id, (key, goal) -> goal.mob.isRemoved() ? null : goal));
		cleanup.onServerStopped("mob_ai.goals", GOALS::clear);
	}

	/**
	 * INT-2 (fase D): etiquetas del ataque avisado de {@code attacker} que está golpeando ahora mismo, o {@code null} si
	 * el daño no viene de uno (mob fuera del marco, golpe vanilla). Solo vale durante la llamada a {@code damage}, que es
	 * cuando la parada lo consulta.
	 */
	public static Set<AttackTags.Tag> strikeTags(LivingEntity attacker) {
		TelegraphedAttackGoal<?> goal = attacker instanceof MobEntity mob ? live(mob) : null;
		return goal == null ? null : goal.hitTags;
	}

	/**
	 * INT-2 (fase D): una parada ha aturdido a {@code attacker}. Si es un mob del marco, corta el ataque en curso (con su
	 * espera completa), lo deja quieto {@code ticks} y reproduce su tambaleo.
	 *
	 * @return {@code true} si el mob es del marco
	 */
	public static boolean stagger(LivingEntity attacker, int ticks) {
		TelegraphedAttackGoal<?> goal = attacker instanceof MobEntity mob ? live(mob) : null;
		if (goal == null || ticks <= 0 || !(attacker.getWorld() instanceof ServerWorld world)) return false;
		goal.beginStagger(world, world.getTime(), ticks);
		return true;
	}

	private static TelegraphedAttackGoal<?> live(MobEntity mob) {
		TelegraphedAttackGoal<?> goal = GOALS.get(mob.getUuid());
		return goal != null && goal.mob == mob ? goal : null;
	}

	private void beginStagger(ServerWorld world, long now, int ticks) {
		if (clock != null) finish(world, now, false);
		staggerUntil = Math.max(staggerUntil, now + ticks);
		mob.getNavigation().stop();
		mob.playStagger(ticks);
		world.spawnParticles(ParticleTypes.CRIT, mob.getX(), mob.getBodyY(.8), mob.getZ(), 12, .4, .3, .4, .2);
	}

	private boolean staggered(long now) {
		return now < staggerUntil;
	}

	@Override
	public boolean canStart() {
		return mob.isAlive() && valid(mob.getTarget());
	}

	@Override
	public boolean shouldContinue() {
		return mob.isAlive() && (clock != null || staggered(mob.getWorld().getTime()) || valid(mob.getTarget()));
	}

	@Override
	public boolean shouldRunEveryTick() {
		return true;
	}

	@Override
	public void stop() {
		if (clock != null && mob.getWorld() instanceof ServerWorld world) finish(world, world.getTime(), true);
		mob.getNavigation().stop();
		mob.setAttacking(false);
		repathAt = 0;
	}

	@Override
	public void tick() {
		if (!(mob.getWorld() instanceof ServerWorld world)) return;
		long now = world.getTime();
		if (staggered(now)) {
			mob.getNavigation().stop();
			return;
		}
		if (clock != null) {
			tickAttack(world, now);
			return;
		}
		LivingEntity target = mob.getTarget();
		if (!valid(target)) return;
		mob.setAttacking(true);
		double dx = target.getX() - mob.getX(), dz = target.getZ() - mob.getZ();
		double distance = Math.hypot(dx, dz) / mob.getScale();
		float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
		boolean seen = mob.getVisibilityCache().canSee(target);
		turnToward(target, yaw);
		if (seen && now >= retryAt) {
			retryAt = now + RETRY_TICKS;
			float angle = Math.abs(MathHelper.wrapDegrees(yaw - mob.getBodyYaw()));
			var context = new MoveSelectorRules.Context(distance, angle, true, readyAt, globalReadyAt, now, last, repeats);
			TelegraphedMove move = MoveSelectorRules.choose(mob.telegraphedMoves(), context, mob.getUuid().getLeastSignificantBits() ^ now);
			if (move != null && begin(world, target, move, now, yaw)) return;
		}
		if (now >= repathAt) {
			repathAt = now + REPATH_TICKS;
			reposition(world, target, distance, seen, now);
		}
	}

	/** Movimiento fuera del ataque: el de IA-1, o el táctico de IA-2 si el perfil y la opción lo permiten. */
	private void reposition(ServerWorld world, LivingEntity target, double distance, boolean seen, long now) {
		TacticsRules.Profile profile = Aptitudes.config().mobTactics ? mob.tactics() : TacticsRules.Profile.NONE;
		double scale = mob.getScale();
		double bearing = TacticsRules.bearing(target.getX(), target.getZ(), mob.getX(), mob.getZ());
		if (profile.circles() && turnFull(world, target, now)) {
			int side = TacticsRules.orbitSide(mob.getUuid().getMostSignificantBits(), now);
			moveAround(target, TacticsRules.orbitBearing(bearing, side), TacticsRules.orbitRadius(standDistance) * scale);
			repathAt = now + TacticsRules.ORBIT_REPATH;
			return;
		}
		switch (TacticsRules.spacing(profile, distance, rangedReady(profile, now))) {
			case BACK_OFF -> {
				moveAround(target, bearing, TacticsRules.keepTarget(profile) * scale);
				return;
			}
			case HOLD -> {
				if (seen) {
					mob.getNavigation().stop();
					return;
				}
			}
			case APPROACH -> {
			}
		}
		if (seen && distance <= standDistance) {
			mob.getNavigation().stop();
			return;
		}
		Double other = profile.flanks() ? otherAttackerBearing(world, target, now) : null;
		if (other != null && TacticsRules.needsFlank(bearing, other)) {
			moveAround(target, TacticsRules.flankBearing(bearing, other), standDistance * scale);
			return;
		}
		mob.getNavigation().startMovingTo(target, speed);
	}

	/** Camina hasta el punto a {@code radius} bloques del objetivo en el ángulo dado (visto desde el objetivo). */
	private void moveAround(LivingEntity target, double bearing, double radius) {
		double[] offset = TacticsRules.offset(bearing, radius);
		mob.getNavigation().startMovingTo(target.getX() + offset[0], target.getY(), target.getZ() + offset[1], speed);
	}

	/** El turno de este jugador está lleno (solo los jugadores tienen turnos). */
	private boolean turnFull(ServerWorld world, LivingEntity target, long now) {
		if (!(target instanceof PlayerEntity)) return false;
		AttackTokenRules tokens = TOKENS.get(world);
		return tokens != null && tokens.used(target.getUuid(), now) >= tokens.capacity();
	}

	/** El ataque a distancia del perfil está fuera de espera. */
	private boolean rangedReady(TacticsRules.Profile profile, long now) {
		if (!profile.keepsDistance()) return false;
		return now >= globalReadyAt && now >= readyAt.getOrDefault(profile.rangedMove(), 0L);
	}

	/** Ángulo (visto desde el objetivo) de otro mob que ya tiene turno sobre él, o null si no hay ninguno. */
	private Double otherAttackerBearing(ServerWorld world, LivingEntity target, long now) {
		if (!(target instanceof PlayerEntity)) return null;
		AttackTokenRules tokens = TOKENS.get(world);
		if (tokens == null) return null;
		for (UUID holder : tokens.holders(target.getUuid(), now)) {
			if (holder.equals(mob.getUuid())) continue;
			Entity other = world.getEntity(holder);
			if (other != null && other.isAlive()) {
				return TacticsRules.bearing(target.getX(), target.getZ(), other.getX(), other.getZ());
			}
		}
		return null;
	}

	private boolean begin(ServerWorld world, LivingEntity target, TelegraphedMove move, long now, float yaw) {
		if (target instanceof PlayerEntity) {
			var tokens = TOKENS.computeIfAbsent(world, ignored -> new AttackTokenRules(AttackTokenRules.DEFAULT_CAPACITY));
			long expires = now + move.timing().duration() + AttackTokenRules.LEASE_MARGIN;
			if (!tokens.acquire(target.getUuid(), mob.getUuid(), move.reach().cost(), now, expires)) {
				retryAt = now + NO_TOKEN_RETRY;
				// IA-2: con tácticas, el turno lleno se resuelve rodeando (reposition) en el mismo tick.
				if (Aptitudes.config().mobTactics && mob.tactics().circles()) {
					repathAt = now;
					return false;
				}
				// Sin turno: espera a un paso de distancia en lugar de amontonarse.
				Vec3d away = mob.getPos().subtract(target.getPos()).multiply(1, 0, 1);
				if (away.horizontalLengthSquared() > 1e-6) {
					Vec3d stand = target.getPos().add(away.normalize().multiply((standDistance + 1.5) * mob.getScale()));
					mob.getNavigation().startMovingTo(stand.x, stand.y, stand.z, speed);
					repathAt = now + NO_TOKEN_RETRY;
				}
				return false;
			}
			tokenTarget = target.getUuid();
		}
		lockedTarget = target;
		anchor = move.area().anchoredAtTarget() ? target.getPos() : null;
		clock = new AttackClock(move, now);
		cancelAt = Long.MAX_VALUE;
		attackYaw = yaw;
		face(yaw);
		mob.getNavigation().stop();
		mob.playTelegraphedMove(move);
		return true;
	}

	private void tickAttack(ServerWorld world, long now) {
		AttackClock strike = clock;
		TelegraphedMove move = strike.move();
		var timing = move.timing();
		int age = strike.age(now);
		mob.getNavigation().stop();
		face(attackYaw);
		if (now >= cancelAt || strike.phase(now) == AttackClock.Phase.DONE) {
			finish(world, now, cancelAt != Long.MAX_VALUE);
			return;
		}
		if (cancelAt != Long.MAX_VALUE) return;
		if (strike.cancellable(now) && !valid(lockedTarget)) {
			cancelAt = now + CANCEL_TICKS;
			release(world);
			return;
		}
		Vec3d forward = Vec3d.fromPolar(0, attackYaw);
		if (age == timing.warning()) {
			mob.telegraphWarning(world, move, anchor != null ? anchor : mob.getPos().add(forward.multiply(.6 * mob.getScale())));
		}
		if (strike.phase(now) == AttackClock.Phase.WARNING) {
			mob.telegraphHold(world, move, center(move, forward), age);
			if ((age - timing.warning()) % CUE_EVERY == 0) cue(world, move, center(move, forward), age == timing.warning());
		}
		if (age > timing.lastActive()) release(world);
		if (strike.phase(now) == AttackClock.Phase.ACTIVE) {
			if (age == timing.impact()) mob.telegraphImpact(world, move, center(move, forward));
			sweep(world, strike, forward, now);
		}
	}

	/**
	 * INT-2 (fase D, decisión D2): aviso común por etiquetas, encima del aviso propio del mob. Dorado alrededor del mob si
	 * se puede parar; rojo en el área si atraviesa el escudo. Sin etiquetas no se dibuja nada.
	 */
	private void cue(ServerWorld world, TelegraphedMove move, Vec3d center, boolean first) {
		switch (ParryRules.cue(move.tags())) {
			case PARRY -> world.spawnParticles(CUE_PARRY, mob.getX(), mob.getBodyY(.75), mob.getZ(), first ? 14 : 5,
					.45 * mob.getScale(), .35, .45 * mob.getScale(), 0);
			case DODGE -> {
				double r = move.area().radius() * mob.getScale() * .6;
				world.spawnParticles(CUE_DODGE, center.x, center.y + .15, center.z, first ? 24 : 10, r, .05, r, 0);
				if (first) world.spawnParticles(ParticleTypes.SMALL_FLAME, center.x, center.y + .1, center.z, 6, r * .5, 0, r * .5, .01);
			}
			case NONE -> { }
		}
	}

	private Vec3d center(TelegraphedMove move, Vec3d forward) {
		if (anchor != null) return anchor;
		var area = move.area();
		double ahead = switch (area.shape()) {
			case CIRCLE -> area.offset();
			case RING, MARK -> 0;
			default -> area.radius() * .5;
		};
		return mob.getPos().add(forward.multiply(ahead * mob.getScale()));
	}

	private void sweep(ServerWorld world, AttackClock strike, Vec3d forward, long now) {
		var area = strike.move().area();
		double scale = mob.getScale(), reach = area.extent() * scale;
		// Origen del área: los pies del mob, o la marca fijada bajo el objetivo.
		Vec3d origin = anchor != null ? anchor : mob.getPos();
		Box box = new Box(origin.x - reach, origin.y + area.minY() * scale, origin.z - reach,
				origin.x + reach, origin.y + area.maxY() * scale, origin.z + reach).expand(1e-6);
		List<LivingEntity> targets = world.getEntitiesByClass(LivingEntity.class, box, this::valid);
		for (LivingEntity target : targets) {
			if (clock != strike || !mob.isAlive()) return;
			var point = TelegraphedGeometry.contact(area, bounds(target.getBoundingBox(), origin), forward.x, forward.z, scale);
			if (point == null || !visible(world, origin, point)) continue;
			if (!strike.firstAttempt(target.getUuid(), now)) continue;
			Vec3d away = target.getPos().subtract(origin);
			hit(strike.move(), target, away.horizontalLengthSquared() <= 1e-6 ? forward : away.normalize());
		}
	}

	private void hit(TelegraphedMove move, LivingEntity target, Vec3d direction) {
		var effect = move.hit();
		float damage = (float) (mob.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * effect.damage());
		boolean landed;
		hitTags = move.tags();
		try {
			landed = target.damage(source(move), damage);
		} finally {
			hitTags = null;
		}
		if (!landed) return;
		if (effect.knockback() > 0) target.takeKnockback(effect.knockback(), -direction.x, -direction.z);
		if (effect.lift() > 0) target.addVelocity(0, effect.lift(), 0);
		target.velocityModified = true;
	}

	/** Golpe normal del mob, o uno que atraviesa el escudo si el ataque es {@code UNBLOCKABLE} (INT-2, fase D). */
	private DamageSource source(TelegraphedMove move) {
		if (ParryRules.bypassesShield(move.tags())) {
			var entry = mob.getWorld().getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).getEntry(UNBLOCKABLE_STRIKE);
			if (entry.isPresent()) return new DamageSource(entry.get(), mob, mob);
		}
		return mob.getDamageSources().mobAttack(mob);
	}

	private static TelegraphedGeometry.Bounds bounds(Box box, Vec3d origin) {
		return new TelegraphedGeometry.Bounds(box.minX - origin.x, box.minY - origin.y, box.minZ - origin.z,
				box.maxX - origin.x, box.maxY - origin.y, box.maxZ - origin.z);
	}

	private boolean visible(ServerWorld world, Vec3d from, TelegraphedGeometry.Point point) {
		Vec3d start = from.add(0, point.y(), 0), end = from.add(point.x(), point.y(), point.z());
		return world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER,
				RaycastContext.FluidHandling.NONE, mob)).getType() == HitResult.Type.MISS;
	}

	/**
	 * Objetivo golpeable. Misma regla que el Osario: {@link AbilityState#shouldBlockTarget} es el único filtro común;
	 * fuera de jugadores, solo el objetivo actual, el fijado o una invocación que ataca a este mob. Así el área no daña
	 * a otros mobs del marco ni a hostiles cercanos.
	 */
	private boolean valid(LivingEntity target) {
		if (target == null || target == mob || target instanceof TelegraphedMob || target.isRemoved() || !target.isAlive()
				|| target.getWorld() != mob.getWorld() || !target.isAttackable() || mob.isTeammate(target)
				|| !mob.canTarget(target) || AbilityState.shouldBlockTarget(mob, target)) return false;
		if (target instanceof PlayerEntity player) return !player.isCreative() && !player.isSpectator();
		return target == mob.getTarget() || target == lockedTarget
				|| target instanceof MobEntity summon && AbilityState.isSummon(summon) && summon.getTarget() == mob;
	}

	private void turnToward(LivingEntity target, float yaw) {
		mob.getLookControl().lookAt(target, 30, 30);
		float delta = MathHelper.wrapDegrees(yaw - mob.getBodyYaw());
		face(mob.getBodyYaw() + (float) Math.clamp(delta, -MAX_TURN, MAX_TURN));
	}

	private void face(float yaw) {
		mob.setYaw(yaw);
		mob.setBodyYaw(yaw);
		mob.setHeadYaw(yaw);
	}

	private void finish(ServerWorld world, long now, boolean cancelled) {
		TelegraphedMove move = clock.move();
		long from = cancelled && cancelAt != Long.MAX_VALUE ? cancelAt - CANCEL_TICKS : now;
		int cooldown = move.timing().cooldown(), global = MoveSelectorRules.GLOBAL_COOLDOWN;
		readyAt.put(move.id(), from + (cancelled ? cooldown / 2 : cooldown));
		globalReadyAt = from + (cancelled ? global / 2 : global);
		if (!cancelled) {
			repeats = move.id().equals(last) ? repeats + 1 : 1;
			last = move.id();
		}
		release(world);
		clock = null;
		lockedTarget = null;
		anchor = null;
		cancelAt = Long.MAX_VALUE;
	}

	private void release(ServerWorld world) {
		if (tokenTarget == null) return;
		AttackTokenRules tokens = TOKENS.get(world);
		if (tokens != null) tokens.release(tokenTarget, mob.getUuid());
		tokenTarget = null;
	}

	/** Hay un ataque en curso (para que la entidad no dispare otras acciones encima). */
	public boolean busy() {
		return clock != null;
	}
}
