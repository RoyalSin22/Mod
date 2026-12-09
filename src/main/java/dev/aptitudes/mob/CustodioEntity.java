package dev.aptitudes.mob;

import dev.aptitudes.mob.ai.MobMoves;
import dev.aptitudes.mob.ai.TelegraphedAttackGoal;
import dev.aptitudes.mob.ai.TelegraphedMob;
import dev.aptitudes.mob.ai.TelegraphedMove;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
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

/**
 * Custodio de las Cuatro Llaves (v65): guardián de piedra y cobre de los templos sellados. No vaga; defiende su sello.
 * IA-1: ataca con el marco común de ataques avisados ({@link TelegraphedAttackGoal}); su JSON de animaciones usa claves
 * con prefijo ({@link MobMoves#CUSTODIO_IDLE}).
 */
public class CustodioEntity extends HostileEntity implements GeoEntity, TelegraphedMob {
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop(MobMoves.CUSTODIO_IDLE);
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop(MobMoves.CUSTODIO_WALK);

	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	public CustodioEntity(EntityType<? extends HostileEntity> type, World world) {
		super(type, world);
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 80)
				.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8)
				.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2)
				.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24);
	}

	@Override
	protected void initGoals() {
		goalSelector.add(2, new TelegraphedAttackGoal<>(this, 1.0));
		goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12f));
		goalSelector.add(8, new LookAroundGoal(this));
		targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	public List<TelegraphedMove> telegraphedMoves() {
		return MobMoves.CUSTODIO;
	}

	@Override
	public void playTelegraphedMove(TelegraphedMove move) {
		triggerAnim("action", move.clip());
	}

	@Override
	public void telegraphWarning(ServerWorld world, TelegraphedMove move, Vec3d front) {
		world.spawnParticles(ParticleTypes.WAX_ON, front.x, getBodyY(.6), front.z, 8, .35, .25, .35, .02);
		if (!isSilent()) world.playSound(null, getX(), getY(), getZ(), SoundEvents.BLOCK_COPPER_BULB_TURN_ON,
				getSoundCategory(), .9f, .7f);
	}

	@Override
	public void telegraphImpact(ServerWorld world, TelegraphedMove move, Vec3d center) {
		world.spawnParticles(ParticleTypes.SWEEP_ATTACK, center.x, getBodyY(.45), center.z, 2, .5, .1, .5, 0);
		if (!isSilent()) world.playSound(null, getX(), getY(), getZ(), SoundEvents.ENTITY_IRON_GOLEM_ATTACK,
				getSoundCategory(), 1f, .8f);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "move", 5,
				state -> state.setAndContinue(state.isMoving() ? WALK : IDLE)));
		AnimationController<CustodioEntity> actions = new AnimationController<>(this, "action", 2,
				state -> PlayState.STOP);
		for (TelegraphedMove move : MobMoves.CUSTODIO) actions.triggerableAnim(move.clip(), RawAnimation.begin().thenPlay(move.clip()));
		controllers.add(actions);
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}
}
