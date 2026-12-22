package dev.aptitudes.item;

import dev.aptitudes.ability.ElementEvolution;
import dev.aptitudes.role.RoleManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/** Orbe elemental (Elementalista): clic derecho cambia al siguiente elemento dominado (igual que la tecla G). Agachado, llama a la lluvia con Rayo a nivel 3 (V103). */
public class ElementalOrbItem extends Item {
	public ElementalOrbItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient() && user instanceof ServerPlayerEntity player) {
			if (!player.isSneaking() || !ElementEvolution.callRain(player)) RoleManager.cycleElement(player);
			player.getItemCooldownManager().set(this, 10);
		}
		return TypedActionResult.success(stack, world.isClient());
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("item.aptitudes.elemental_orb.tooltip").formatted(Formatting.GRAY));
	}
}
