package dev.aptitudes.mob;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * ENT-1: muñeco de entrenamiento. Sin IA de movimiento ni de ataque, vida altísima y no muere de verdad: cada golpe que
 * la quitaría vida se devuelve al máximo en el mismo tick, así que nunca da XP, baja de logro ni suelta botín (no
 * necesita tabla de botín). El daño real ya lo mide la telemetría de combate (V94, {@code CombatEvents}, que escucha
 * cualquier {@link net.minecraft.entity.LivingEntity}); esta clase solo añade la lectura visible: número flotante por
 * golpe y total/DPS en la barra de acción ({@link TrainingDummyFx}). Agachado + clic derecho reinicia el contador del
 * jugador, no la entidad. Diseño en {@code docs/ENT1_MUNECO_ENTRENAMIENTO.md}.
 */
public final class TrainingDummyEntity extends PathAwareEntity implements GeoEntity {
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.training_dummy.idle");

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private final Map<UUID, TrainingDummyRules.Counter> counters = new HashMap<>();

	public TrainingDummyEntity(EntityType<? extends PathAwareEntity> type, World world) {
		super(type, world);
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return PathAwareEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 1_000_000.0)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
	}

	@Override
	protected void initGoals() {
		// Sin objetivos: no se mueve, no mira, no ataca. goalSelector y targetSelector quedan vacíos a propósito.
	}

	/** Lectura del jugador que le está golpeando ahora (crea la suya si es la primera vez). */
	TrainingDummyRules.Counter counterOf(UUID player) {
		return counters.computeIfAbsent(player, id -> new TrainingDummyRules.Counter());
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		float before = getHealth();
		boolean applied = super.damage(source, amount);
		if (!applied) return false;
		float dealt = before - getHealth();
		// ENT-1 (T2): nunca muere de verdad; se repone al máximo en el mismo tick en que la golpean.
		if (getHealth() < getMaxHealth()) setHealth(getMaxHealth());
		if (dealt > 0 && getWorld() instanceof ServerWorld world && source.getAttacker() instanceof ServerPlayerEntity player) {
			TrainingDummyFx.onHit(world, this, player, dealt);
		}
		return true;
	}

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (!getWorld().isClient && player.isSneaking() && getWorld() instanceof ServerWorld world
				&& player instanceof ServerPlayerEntity serverPlayer) {
			TrainingDummyFx.reset(world, this, serverPlayer);
			return ActionResult.SUCCESS;
		}
		return super.interactMob(player, hand);
	}

	@Override
	public boolean canImmediatelyDespawn(double distance) {
		return false;
	}

	@Override
	public boolean isPersistent() {
		return true;
	}

	/** Centro del muñeco, para colocar el número flotante y el objetivo de la cámara. */
	Vec3d topCenter() {
		return getPos().add(0, getHeight() + 0.2, 0);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "idle", 5, state -> state.setAndContinue(IDLE)));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}
}
