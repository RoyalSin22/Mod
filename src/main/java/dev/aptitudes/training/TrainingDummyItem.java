package dev.aptitudes.training;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import java.util.List;

/** Coloca el muñeco de entrenamiento sobre la cara pulsada, mirando al jugador. */
public class TrainingDummyItem extends Item {
	public TrainingDummyItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		if (!(context.getWorld() instanceof ServerWorld world)) return ActionResult.SUCCESS;
		BlockPos pos = context.getBlockPos().offset(context.getSide());
		TrainingDummyEntity dummy = TrainingDummies.TYPE.create(world);
		if (dummy == null) return ActionResult.FAIL;
		dummy.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, context.getPlayerYaw() + 180f, 0f);
		dummy.setHeadYaw(dummy.getYaw());
		dummy.setBodyYaw(dummy.getYaw());
		if (!world.isSpaceEmpty(dummy, dummy.getBoundingBox())) return ActionResult.FAIL;
		world.spawnEntity(dummy);
		world.playSound(null, pos, SoundEvents.ENTITY_ARMOR_STAND_PLACE, SoundCategory.BLOCKS, 0.75f, 0.8f);
		context.getStack().decrementUnlessCreative(1, context.getPlayer());
		return ActionResult.CONSUME;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("item.aptitudes.training_dummy.tooltip").formatted(Formatting.GRAY, Formatting.ITALIC));
	}
}
