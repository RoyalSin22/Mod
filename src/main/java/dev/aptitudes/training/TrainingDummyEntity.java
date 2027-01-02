package dev.aptitudes.training;

import dev.aptitudes.ability.AbilityState;
import dev.aptitudes.ability.CombatEvents;
import dev.aptitudes.item.ModItems;
import dev.aptitudes.logic.DummyMeterRules;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Muñeco de entrenamiento (ENT-1): recibe daño como una criatura, lo anota en la barra de acción de quien pega y repone
 * la vida. Sin IA, sin experiencia y sin botín; no es {@code Monster}, así que los mobs no lo atacan.
 */
public class TrainingDummyEntity extends MobEntity {
	/** Una cuenta por jugador; no se guarda. */
	private final Map<UUID, DummyMeterRules.Meter> meters = new HashMap<>();

	public TrainingDummyEntity(EntityType<? extends TrainingDummyEntity> type, World world) {
		super(type, world);
		setAiDisabled(true);
		setPersistent();
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return MobEntity.createMobAttributes()
				.add(EntityAttributes.GENERIC_MAX_HEALTH, 1024)
				.add(EntityAttributes.GENERIC_ARMOR, 0)
				.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1);
	}

	/** /summon lee un NBT vacío que volvería a encender la IA. */
	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		setAiDisabled(true);
	}

	@Override
	public void tick() {
		super.tick();
		if (getWorld().isClient() || age % 10 != 0) return;
		// Las mascotas domadas no invocadas no pasan por el tick de invocaciones: se sueltan desde aquí.
		for (TameableEntity pet : getWorld().getEntitiesByClass(TameableEntity.class, getBoundingBox().expand(32),
				t -> t.getTarget() == this && !AbilityState.isSummon(t))) {
			if (pet.getOwner() instanceof ServerPlayerEntity owner && owner.getWorld() == getWorld()) {
				AbilityState.leaveDummy(pet, owner);
			}
		}
	}

	/** Sin infestación: si no, golpearlo sería una granja de lepismas. */
	@Override
	public boolean canHaveStatusEffect(StatusEffectInstance effect) {
		return !effect.getEffectType().equals(StatusEffects.INFESTED) && super.canHaveStatusEffect(effect);
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	protected void applyDamage(DamageSource source, float amount) {
		// /kill y el vacío deben poder eliminarlo: sin reponer la vida ni dar lectura.
		if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			super.applyDamage(source, amount);
			return;
		}
		float before = getHealth() + getAbsorptionAmount();
		super.applyDamage(source, amount);
		float taken = before - (getHealth() + getAbsorptionAmount());
		setHealth(getMaxHealth());
		if (taken <= 0f) return;
		ServerPlayerEntity player = CombatEvents.ownerOf(source.getAttacker());
		if (player == null) return;
		DummyMeterRules.Reading reading = meters.computeIfAbsent(player.getUuid(), id -> new DummyMeterRules.Meter())
				.hit(getWorld().getTime(), taken);
		player.sendMessage(Text.translatable("aptitudes.dummy.reading",
				number(reading.last()), number(reading.total()), number(reading.dps())), true);
	}

	/**
	 * Agachado y con la mano vacía, el golpe directo de un jugador lo recoge en vez de medirse. Va en el evento de ataque y
	 * no en {@code damage}: así el daño de habilidades nunca lo recoge.
	 */
	static ActionResult pickUp(PlayerEntity player, World world, Hand hand, Entity entity, @Nullable EntityHitResult hit) {
		if (world.isClient() || !(entity instanceof TrainingDummyEntity dummy) || !dummy.isAlive() || player.isSpectator()
				|| !player.isSneaking() || !player.getMainHandStack().isEmpty() || !dummy.mayHandle(player)) {
			return ActionResult.PASS;
		}
		dummy.dropStack(new ItemStack(ModItems.TRAINING_DUMMY));
		dummy.discard();
		return ActionResult.SUCCESS;
	}

	/** Clic derecho con la mano vacía: cambia la armadura (se guarda con la entidad) y empieza las cuentas de cero. */
	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (hand != Hand.MAIN_HAND || !player.getMainHandStack().isEmpty() || player.isSpectator() || !mayHandle(player)) {
			return ActionResult.PASS;
		}
		if (getWorld().isClient()) return ActionResult.SUCCESS;
		EntityAttributeInstance armor = getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
		if (armor == null) return ActionResult.PASS;
		int next = DummyMeterRules.nextArmor((int) armor.getBaseValue());
		armor.setBaseValue(next);
		meters.clear();
		player.sendMessage(Text.translatable("aptitudes.dummy.armor", next), true);
		return ActionResult.CONSUME;
	}

	private boolean mayHandle(PlayerEntity player) {
		return player.canModifyBlocks() && getWorld().canPlayerModifyAt(player, getBlockPos());
	}

	private static String number(double value) {
		return String.format(Locale.ROOT, "%.1f", value);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public void pushAwayFrom(Entity entity) {
	}

	@Override
	protected void pushAway(Entity entity) {
	}

	/** Ni botes ni vagonetas se lo llevan. */
	@Override
	protected boolean canStartRiding(Entity entity) {
		return false;
	}
}
