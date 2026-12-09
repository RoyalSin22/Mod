package dev.aptitudes.mob.ai;

import dev.aptitudes.ability.AbilityState;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * IA-1: goal común de ataques avisados para mobs normales. Estados acercarse → aviso → golpe → recuperación, con el
 * reloj del servidor ({@link AttackClock}); el daño solo cae en la ventana activa y una vez por objetivo; los turnos de
 * grupo van por {@link AttackTokenRules}. Diseño en {@code docs/IA_MOBS_DISENO.md}.
 */
public final class TelegraphedAttackGoal<T extends MobEntity & TelegraphedMob> extends Goal {
	private static final Map<ServerWorld, AttackTokenRules> TOKENS = new WeakHashMap<>();
	private static final AtomicBoolean LIFECYCLE = new AtomicBoolean();
	private static final int CANCEL_TICKS = 4;
	private static final int RETRY_TICKS = 4;
	private static final int REPATH_TICKS = 8;
	private static final int NO_TOKEN_RETRY = 10;
	private static final double MAX_TURN = 30;

	private final T mob;
	private final double speed;
	private final double standDistance;
	private final Map<String, Long> readyAt = new HashMap<>();
	private AttackClock clock;
	private LivingEntity lockedTarget;
	private UUID tokenTarget;
	private long globalReadyAt, retryAt, repathAt, cancelAt = Long.MAX_VALUE;
	private float attackYaw;
	private String last;
	private int repeats;

	public TelegraphedAttackGoal(T mob, double speed) {
		this.mob = mob;
		this.speed = speed;
		double stand = Double.MAX_VALUE;
		for (TelegraphedMove move : mob.telegraphedMoves()) stand = Math.min(stand, move.reach().preferred());
		this.standDistance = stand == Double.MAX_VALUE ? 1.5 : stand;
		setControls(EnumSet.of(Control.MOVE, Control.LOOK));
		registerLifecycle();
	}

	/**
	 * Limpieza de fichas al descargar entidades y al parar el servidor. Se registra la primera vez que se crea un goal,
	 * para no tocar el registro de entidades (los eventos de Fabric admiten registros tardíos).
	 */
	private static void registerLifecycle() {
		if (!LIFECYCLE.compareAndSet(false, true)) return;
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
			AttackTokenRules tokens = TOKENS.get(world);
			if (tokens == null) return;
			if (entity instanceof TelegraphedMob) tokens.removeHolder(entity.getUuid());
			if (entity instanceof PlayerEntity) tokens.removeTarget(entity.getUuid());
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> TOKENS.keySet().removeIf(world -> world.getServer() == server));
	}

	@Override
	public boolean canStart() {
		return mob.isAlive() && valid(mob.getTarget());
	}

	@Override
	public boolean shouldContinue() {
		return mob.isAlive() && (clock != null || valid(mob.getTarget()));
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
			if (seen && distance <= standDistance) mob.getNavigation().stop();
			else mob.getNavigation().startMovingTo(target, speed);
		}
	}

	private boolean begin(ServerWorld world, LivingEntity target, TelegraphedMove move, long now, float yaw) {
		if (target instanceof PlayerEntity) {
			var tokens = TOKENS.computeIfAbsent(world, ignored -> new AttackTokenRules(AttackTokenRules.DEFAULT_CAPACITY));
			long expires = now + move.timing().duration() + AttackTokenRules.LEASE_MARGIN;
			if (!tokens.acquire(target.getUuid(), mob.getUuid(), move.reach().cost(), now, expires)) {
				// Sin turno: espera a un paso de distancia en lugar de amontonarse.
				retryAt = now + NO_TOKEN_RETRY;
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
			mob.telegraphWarning(world, move, mob.getPos().add(forward.multiply(.6 * mob.getScale())));
		}
		if (age > timing.lastActive()) release(world);
		if (strike.phase(now) == AttackClock.Phase.ACTIVE) {
			if (age == timing.impact()) mob.telegraphImpact(world, move, center(move, forward));
			sweep(world, strike, forward, now);
		}
	}

	private Vec3d center(TelegraphedMove move, Vec3d forward) {
		var area = move.area();
		double ahead = switch (area.shape()) {
			case CIRCLE -> area.offset();
			case RING -> 0;
			default -> area.radius() * .5;
		};
		return mob.getPos().add(forward.multiply(ahead * mob.getScale()));
	}

	private void sweep(ServerWorld world, AttackClock strike, Vec3d forward, long now) {
		var area = strike.move().area();
		double scale = mob.getScale(), reach = area.extent() * scale;
		Vec3d feet = mob.getPos();
		Box box = new Box(feet.x - reach, feet.y + area.minY() * scale, feet.z - reach,
				feet.x + reach, feet.y + area.maxY() * scale, feet.z + reach).expand(1e-6);
		List<LivingEntity> targets = world.getEntitiesByClass(LivingEntity.class, box, this::valid);
		for (LivingEntity target : targets) {
			if (clock != strike || !mob.isAlive()) return;
			var point = TelegraphedGeometry.contact(area, bounds(target.getBoundingBox(), feet), forward.x, forward.z, scale);
			if (point == null || !visible(world, feet, point)) continue;
			if (!strike.firstAttempt(target.getUuid(), now)) continue;
			Vec3d away = target.getPos().subtract(feet);
			hit(strike.move(), target, away.horizontalLengthSquared() <= 1e-6 ? forward : away.normalize());
		}
	}

	private void hit(TelegraphedMove move, LivingEntity target, Vec3d direction) {
		var effect = move.hit();
		float damage = (float) (mob.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) * effect.damage());
		if (!target.damage(mob.getDamageSources().mobAttack(mob), damage)) return;
		if (effect.knockback() > 0) target.takeKnockback(effect.knockback(), -direction.x, -direction.z);
		if (effect.lift() > 0) target.addVelocity(0, effect.lift(), 0);
		target.velocityModified = true;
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
