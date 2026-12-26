package dev.aptitudes.mob;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * ENT-1: lectura de daño del muñeco de entrenamiento, solo en el servidor. Un número flotante ({@code text_display} de
 * vanilla, como en {@code message/GroundMessages}) aparece sobre el muñeco en cada golpe y se retira solo a los
 * {@link #NUMBER_LIFETIME_TICKS}; la barra de acción del jugador muestra el total y el DPS de la sesión actual
 * ({@link TrainingDummyRules}). Sin cliente nuevo: el número flotante es una entidad vanilla.
 */
public final class TrainingDummyFx {
	/** Cuánto dura el número flotante antes de retirarse (0,8 s). */
	private static final int NUMBER_LIFETIME_TICKS = 16;

	private record Pending(Entity entity, int removeAt) {
	}

	private static final List<Pending> PENDING = new ArrayList<>();

	private TrainingDummyFx() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(TrainingDummyFx::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
			for (Pending p : PENDING) p.entity().discard();
			PENDING.clear();
		});
	}

	private static void tick(MinecraftServer server) {
		if (PENDING.isEmpty()) return;
		int now = server.getTicks();
		PENDING.removeIf(p -> {
			if (now >= p.removeAt() || p.entity().isRemoved()) {
				p.entity().discard();
				return true;
			}
			return false;
		});
	}

	/** Un golpe de {@code attacker} al muñeco {@code dummy} por {@code amount} de daño. */
	public static void onHit(ServerWorld world, TrainingDummyEntity dummy, ServerPlayerEntity attacker, double amount) {
		if (world.getServer() == null) return;
		int tick = world.getServer().getTicks();
		TrainingDummyRules.Counter counter = dummy.counterOf(attacker.getUuid());
		counter.addHit(tick, amount);
		spawnNumber(world, dummy, amount);
		sendReadout(attacker, counter, tick);
	}

	/** Agachado + clic derecho: reinicia el contador del jugador que entrena (no la vida ni la entidad del muñeco). */
	public static void reset(ServerWorld world, TrainingDummyEntity dummy, ServerPlayerEntity player) {
		dummy.counterOf(player.getUuid()).reset();
		player.sendMessage(Text.translatable("mob.aptitudes.training_dummy.reset").formatted(Formatting.GRAY), true);
	}

	private static void spawnNumber(ServerWorld world, TrainingDummyEntity dummy, double amount) {
		DisplayEntity.TextDisplayEntity text = EntityType.TEXT_DISPLAY.create(world);
		if (text == null || world.getServer() == null) return;
		Vec3d pos = dummy.topCenter().add((world.random.nextDouble() - 0.5) * 0.4, world.random.nextDouble() * 0.3,
				(world.random.nextDouble() - 0.5) * 0.4);
		text.setPosition(pos.x, pos.y, pos.z);
		text.setVelocity(0, 0.06, 0);
		text.setNoGravity(true);
		Text content = Text.literal(String.format(Locale.ROOT, "%.1f", amount)).formatted(Formatting.YELLOW, Formatting.BOLD);
		NbtCompound tag = new NbtCompound();
		text.writeNbt(tag);
		tag.putString("text", Text.Serialization.toJsonString(content, world.getRegistryManager()));
		tag.putString("billboard", "center");
		tag.putInt("background", 0);
		tag.putBoolean("shadow", true);
		tag.putFloat("view_range", 0.5f);
		text.readNbt(tag);
		world.spawnEntity(text);
		PENDING.add(new Pending(text, world.getServer().getTicks() + NUMBER_LIFETIME_TICKS));
	}

	private static void sendReadout(ServerPlayerEntity player, TrainingDummyRules.Counter counter, int tick) {
		player.sendMessage(Text.translatable("mob.aptitudes.training_dummy.readout",
						String.format(Locale.ROOT, "%.0f", counter.total()), counter.hits(),
						String.format(Locale.ROOT, "%.1f", counter.dps(tick)))
				.formatted(Formatting.GOLD), true);
	}
}
