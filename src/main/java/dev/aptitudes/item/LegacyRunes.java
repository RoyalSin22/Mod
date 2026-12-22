package dev.aptitudes.item;

import dev.aptitudes.Aptitudes;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Conversión de los mundos anteriores a la retirada de las runas.
 *
 * <p>Los objetos {@code rune_*} son alias de registro del Fragmento de alma: al cargar un inventario, un cofre o un objeto
 * en el suelo, la runa ya se lee como fragmento. Las armas con runas engarzadas se limpian al estar en el inventario de un
 * jugador (también las que saca de un cofre) y devuelven un fragmento por runa.</p>
 */
public final class LegacyRunes {
	private static final int INTERVAL_TICKS = 100;

	private LegacyRunes() {
	}

	/** Debe llamarse durante la inicialización, con los objetos ya registrados y el registro sin congelar. */
	public static void register() {
		for (String id : LegacyRuneRules.IDS) {
			Registries.ITEM.addAlias(Aptitudes.id(LegacyRuneRules.itemPath(id)), Aptitudes.id("soul_shard"));
		}
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTicks() % INTERVAL_TICKS != 0) return;
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) cleanInventory(player);
		});
	}

	private static void cleanInventory(ServerPlayerEntity player) {
		if (!player.isAlive()) return;
		PlayerInventory inventory = player.getInventory();
		boolean changed = false;
		int refund = 0;
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			NbtComponent data = stack.get(DataComponentTypes.CUSTOM_DATA);
			if (data == null || !data.contains(LegacyRuneRules.DATA_KEY)) continue;
			refund += strip(stack, data) * stack.getCount();
			changed = true;
		}
		if (!changed) return;
		inventory.markDirty();
		if (refund <= 0) return;
		inventory.offerOrDrop(new ItemStack(ModItems.SOUL_SHARD, refund));
		player.sendMessage(Text.translatable("aptitudes.legacy_runes.refund", refund).formatted(Formatting.GOLD), false);
	}

	/** Quita del arma los datos y los modificadores de las runas; devuelve los fragmentos que corresponden. */
	private static int strip(ItemStack stack, NbtComponent data) {
		NbtCompound stored = data.copyNbt().getCompound(LegacyRuneRules.DATA_KEY);
		List<String> slots = new ArrayList<>(LegacyRuneRules.SOCKETS);
		for (int i = 0; i < LegacyRuneRules.SOCKETS; i++) slots.add(stored.getString("slot_" + i));
		NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.remove(LegacyRuneRules.DATA_KEY));

		AttributeModifiersComponent modifiers = stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
		if (modifiers != null) {
			List<AttributeModifiersComponent.Entry> kept = new ArrayList<>();
			for (AttributeModifiersComponent.Entry entry : modifiers.modifiers()) {
				var id = entry.modifier().id();
				if (!LegacyRuneRules.isRuneModifier(id.getNamespace(), id.getPath())) kept.add(entry);
			}
			if (kept.size() != modifiers.modifiers().size()) {
				stack.set(DataComponentTypes.ATTRIBUTE_MODIFIERS, new AttributeModifiersComponent(kept, modifiers.showInTooltip()));
			}
		}
		return LegacyRuneRules.refund(slots);
	}
}
