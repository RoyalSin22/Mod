package dev.aptitudes.mob;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.logic.AttributeApplier;
import dev.aptitudes.mob.ai.TelegraphedAttackGoal;
import dev.aptitudes.mob.ai.TelegraphedMob;
import dev.aptitudes.mob.ai.TelegraphedMove;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * Custodio de las Cuatro Llaves (v65): guardián de piedra y cobre de los templos. No vaga; defiende su cámara.
 * IA-1 y MOB-1: ataca con el marco común de ataques avisados ({@link TelegraphedAttackGoal}) y tres ataques propios
 * ({@link CustodioRules}): Barrido de placas, Pulso del núcleo y Sello en el suelo. Avisos con partículas vanilla.
 */
public class CustodioEntity extends HostileEntity implements GeoEntity, TelegraphedMob {
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop(CustodioRules.IDLE);
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop(CustodioRules.WALK);
	private static final Identifier HEALTH_BONUS = Aptitudes.id("custodio_health_bonus");
	/** Color del núcleo ritual (ámbar) para los avisos. */
	private static final DustParticleEffect CORE = new DustParticleEffect(new Vector3f(1f, .69f, .25f), 1.2f);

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

	/** MOB-1: vida extra configurable ({@code custodioHealthBonus}) al aparecer; el guardián del templo suma la suya después. */
	@Override
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason,
			@Nullable EntityData entityData) {
		EntityData data = super.initialize(world, difficulty, spawnReason, entityData);
		AttributeApplier.set(getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH), HEALTH_BONUS,
				CustodioRules.healthMultiplier(Aptitudes.config().custodioHealthBonus),
				EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE);
		setHealth(getMaxHealth());
		return data;
	}

	@Override
	public dev.aptitudes.mob.ai.TacticsRules.Profile tactics() {
		return CustodioRules.TACTICS;
	}

	@Override
	public List<TelegraphedMove> telegraphedMoves() {
		return CustodioRules.MOVES;
	}

	@Override
	public void playTelegraphedMove(TelegraphedMove move) {
		triggerAnim("action", move.clip());
	}

	@Override
	public void playStagger(int ticks) {
		if (CustodioRules.STAGGER_READY) triggerAnim("action", CustodioRules.STAGGER);
	}

	@Override
	public void telegraphWarning(ServerWorld world, TelegraphedMove move, Vec3d front) {
		if (move == CustodioRules.PLATE_SWEEP) {
			// Las placas se abren: virutas de cobre delante.
			world.spawnParticles(ParticleTypes.WAX_ON, front.x, getBodyY(.6), front.z, 10, .4, .3, .4, .02);
			sound(world, SoundEvents.BLOCK_COPPER_BULB_TURN_ON, .9f, .7f);
		} else if (move == CustodioRules.CORE_PULSE) {
			// El núcleo se enciende en el pecho.
			world.spawnParticles(CORE, getX(), getBodyY(.55), getZ(), 12, .25, .25, .25, 0);
			sound(world, SoundEvents.BLOCK_BEACON_POWER_SELECT, 1f, 1.4f);
		} else {
			sound(world, SoundEvents.BLOCK_COPPER_BULB_TURN_ON, 1f, .5f);
		}
	}

	@Override
	public void telegraphHold(ServerWorld world, TelegraphedMove move, Vec3d center, int age) {
		if (age % 3 != 0) return;
		if (move == CustodioRules.CORE_PULSE) {
			world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getBodyY(.55), getZ(), 3, .2, .2, .2, .05);
			// Bordes del anillo en el suelo: interior (zona segura) y exterior.
			ring(world, center, CustodioRules.CORE_PULSE.area().inner() * getScale(), 10, CORE);
			ring(world, center, CustodioRules.CORE_PULSE.area().radius() * getScale(), 20, CORE);
		} else if (move == CustodioRules.GROUND_SEAL) {
			// La marca bajo el objetivo, visible durante todo el segundo de aviso.
			ring(world, center, CustodioRules.GROUND_SEAL.area().radius() * getScale(), 14, CORE);
			world.spawnParticles(ParticleTypes.ENCHANT, center.x, center.y + .2, center.z, 4, .6, 0, .6, .4);
		}
	}

	@Override
	public void telegraphImpact(ServerWorld world, TelegraphedMove move, Vec3d center) {
		if (move == CustodioRules.PLATE_SWEEP) {
			world.spawnParticles(ParticleTypes.SWEEP_ATTACK, center.x, getBodyY(.45), center.z, 3, .6, .1, .6, 0);
			sound(world, SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1f, .8f);
		} else if (move == CustodioRules.CORE_PULSE) {
			ring(world, center, 3.5 * getScale(), 24, ParticleTypes.CLOUD);
			world.spawnParticles(ParticleTypes.EXPLOSION, getX(), getBodyY(.55), getZ(), 1, 0, 0, 0, 0);
			sound(world, SoundEvents.ENTITY_IRON_GOLEM_ATTACK, 1.2f, .5f);
		} else {
			ring(world, center, CustodioRules.GROUND_SEAL.area().radius() * getScale(), 16, ParticleTypes.CRIT);
			world.spawnParticles(ParticleTypes.CLOUD, center.x, center.y + .1, center.z, 10, .8, .05, .8, .02);
			sound(world, SoundEvents.BLOCK_ANVIL_LAND, .7f, .6f);
		}
	}

	private void ring(ServerWorld world, Vec3d center, double radius, int points,
			net.minecraft.particle.ParticleEffect particle) {
		for (int i = 0; i < points; i++) {
			double a = i * 2 * Math.PI / points;
			world.spawnParticles(particle, center.x + Math.cos(a) * radius, center.y + .15, center.z + Math.sin(a) * radius,
					1, 0, 0, 0, 0);
		}
	}

	private void sound(ServerWorld world, SoundEvent sound, float volume, float pitch) {
		if (!isSilent()) world.playSound(null, getX(), getY(), getZ(), sound, getSoundCategory(), volume, pitch);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "move", 5,
				state -> state.setAndContinue(state.isMoving() ? WALK : IDLE)));
		// Sin transición: en GeckoLib 4 retrasaría el clip respecto al daño del servidor (MOB-3).
		AnimationController<CustodioEntity> actions = new AnimationController<>(this, "action", ACTION_TRANSITION_TICKS,
				state -> PlayState.STOP);
		for (TelegraphedMove move : CustodioRules.MOVES) actions.triggerableAnim(move.clip(), RawAnimation.begin().thenPlay(move.clip()));
		// INT-2 (fase D): el tambaleo solo se registra cuando el clip ya está en el .animation.json (lo entrega ChatGPT).
		if (CustodioRules.STAGGER_READY) actions.triggerableAnim(CustodioRules.STAGGER, RawAnimation.begin().thenPlay(CustodioRules.STAGGER));
		controllers.add(actions);
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}
}
