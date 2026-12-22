package dev.aptitudes.mob;

import dev.aptitudes.mob.ai.MobMoves;
import dev.aptitudes.mob.ai.TelegraphedAttackGoal;
import dev.aptitudes.mob.ai.TelegraphedMob;
import dev.aptitudes.mob.ai.TelegraphedMove;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/** Escorificador de Hierro (Nether y Lluvia de brasas): torso de hierro y roca; la rejilla se enciende antes del golpe aplastante. */
public class EscorificadorEntity extends HostileEntity implements GeoEntity, TelegraphedMob {
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop(MobMoves.ESCORIFICADOR_IDLE);
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop(MobMoves.ESCORIFICADOR_WALK);

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	public EscorificadorEntity(EntityType<? extends HostileEntity> type, World world) {
		super(type, world);
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 40)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.21)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24);
	}

	@Override
	protected void initGoals() {
		goalSelector.add(2, new TelegraphedAttackGoal<>(this, 1.0));
		goalSelector.add(6, new WanderAroundFarGoal(this, 0.8));
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12f));
		goalSelector.add(8, new LookAroundGoal(this));
		targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	public dev.aptitudes.mob.ai.TacticsRules.Profile tactics() {
		return MobMoves.ESCORIFICADOR_TACTICS;
	}

	@Override
	public List<TelegraphedMove> telegraphedMoves() {
		return MobMoves.ESCORIFICADOR;
	}

	@Override
	public void playTelegraphedMove(TelegraphedMove move) {
		triggerAnim("action", move.clip());
	}

	@Override
	public void playStagger(int ticks) {
		if (MobMoves.ESCORIFICADOR_STAGGER_READY) triggerAnim("action", MobMoves.ESCORIFICADOR_STAGGER);
	}

	/** IA-1: la rejilla «se enciende» antes del golpe (llamas y chasquido de horno). */
	@Override
	public void telegraphWarning(ServerWorld world, TelegraphedMove move, Vec3d front) {
		world.spawnParticles(ParticleTypes.FLAME, getX(), getBodyY(.7), getZ(), 10, .25, .2, .25, .01);
		if (!isSilent()) world.playSound(null, getX(), getY(), getZ(), SoundEvents.BLOCK_BLASTFURNACE_FIRE_CRACKLE,
				getSoundCategory(), 1.2f, .8f);
	}

	@Override
	public void telegraphImpact(ServerWorld world, TelegraphedMove move, Vec3d center) {
		world.spawnParticles(ParticleTypes.LAVA, center.x, center.y + .1, center.z, 4, .6, .05, .6, 0);
		world.spawnParticles(ParticleTypes.LARGE_SMOKE, center.x, center.y + .2, center.z, 6, .6, .1, .6, .02);
		if (!isSilent()) world.playSound(null, center.x, center.y, center.z, SoundEvents.ENTITY_IRON_GOLEM_ATTACK,
				getSoundCategory(), 1f, .6f);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "move", 5,
				state -> state.setAndContinue(state.isMoving() ? WALK : IDLE)));
		AnimationController<EscorificadorEntity> actions = new AnimationController<>(this, "action", ACTION_TRANSITION_TICKS,
				state -> PlayState.STOP);
		for (TelegraphedMove move : MobMoves.ESCORIFICADOR) actions.triggerableAnim(move.clip(), RawAnimation.begin().thenPlay(move.clip()));
		// INT-2 (fase D): el tambaleo solo se registra cuando el clip ya está en el .animation.json (lo entrega ChatGPT).
		if (MobMoves.ESCORIFICADOR_STAGGER_READY) actions.triggerableAnim(MobMoves.ESCORIFICADOR_STAGGER, RawAnimation.begin().thenPlay(MobMoves.ESCORIFICADOR_STAGGER));
		controllers.add(actions);
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}
}
