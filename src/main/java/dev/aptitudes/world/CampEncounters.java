package dev.aptitudes.world;

import dev.aptitudes.dungeon.CampLayout;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Etiquetas persistentes y alarma local del campamento. No añade IA global ni mixins. */
public final class CampEncounters {
	private static final String PREFIX = "aptitudes.camp.";
	private static final String SITE = PREFIX + "site.";
	private static final String KIND = PREFIX + "kind.";
	private static final String ROLE_PREFIX = PREFIX + "role.";
	private static final String ALARMED = PREFIX + "alarmed";
	private static final int SIGHT_RADIUS = 24, SITE_RADIUS = 32;

	enum Role {
		CAPTAIN("captain"), SENTRY("sentry"), SLEEPER("sleeper"), PATROL("patrol"), GUARD("guard");

		final String tag;
		Role(String name) { this.tag = ROLE_PREFIX + name; }
	}

	private record Witness(MobEntity mob, ServerPlayerEntity player, double distanceSquared) {}

	private CampEncounters() {}

	static void mark(MobEntity mob, CampLayout.Kind kind, Role role, BlockPos origin) {
		if (mob == null) return;
		mob.addCommandTag(KIND + kind.name().toLowerCase(java.util.Locale.ROOT));
		mob.addCommandTag(role.tag);
		mob.addCommandTag(SITE + origin.getX() + "." + origin.getZ() + "." + origin.getY());
		if (role == Role.SLEEPER || role == Role.GUARD) mob.setAiDisabled(true);
	}

	public static int kindIndex(MobEntity mob) {
		if (!mob.getCommandTags().contains(Role.CAPTAIN.tag)) return -1;
		for (int i = 0; i < CampLayout.Kind.values().length; i++)
			if (mob.getCommandTags().contains(KIND + CampLayout.Kind.values()[i].name().toLowerCase(java.util.Locale.ROOT)))
				return i;
		return -1;
	}

	public static void init() {
		ServerTickEvents.END_WORLD_TICK.register(world -> {
			if (world.getTime() % 20 == 0) scan(world, world.getPlayers());
		});
	}

	static void scan(ServerWorld world, List<ServerPlayerEntity> players) {
		Map<String, Witness> alarms = new HashMap<>();
		Map<MobEntity, Witness> localWakes = new IdentityHashMap<>();
		for (ServerPlayerEntity player : players) {
			if (!player.isAlive() || player.isSpectator() || player.isCreative()) continue;
			for (MobEntity mob : world.getEntitiesByClass(MobEntity.class, player.getBoundingBox().expand(SIGHT_RADIUS),
					candidate -> candidate.isAlive() && site(candidate.getCommandTags()) != null)) {
				double distance = mob.squaredDistanceTo(player);
				if (distance >= SIGHT_RADIUS * SIGHT_RADIUS) continue;
				Set<String> tags = mob.getCommandTags();
				if (mob.isAiDisabled() && (tags.contains(Role.GUARD.tag) && distance < 64
						|| tags.contains(Role.SLEEPER.tag) && (distance < 16 || mob.getHealth() < mob.getMaxHealth()))) {
					localWakes.merge(mob, new Witness(mob, player, distance), CampEncounters::nearest);
				}
				// La vista abre el aviso. Una alarma ya comunicada alcanza a los
				// que se carguen más tarde aunque el jugador haya doblado una esquina.
				boolean watch = tags.contains(Role.CAPTAIN.tag) || tags.contains(Role.SENTRY.tag);
				if (tags.contains(ALARMED) || watch && mob.canSee(player)) {
					alarms.merge(site(tags), new Witness(mob, player, distance), CampEncounters::nearest);
				}
			}
		}
		alarms.forEach((site, witness) -> alert(world, site, witness));
		localWakes.forEach((mob, witness) -> {
			if (mob.isAiDisabled()) wake(mob, witness.player());
		});
	}

	private static String site(Set<String> tags) {
		for (String tag : tags) if (tag.startsWith(SITE)) return tag;
		return null;
	}

	private static Witness nearest(Witness a, Witness b) {
		return a.distanceSquared() <= b.distanceSquared() ? a : b;
	}

	private static void alert(ServerWorld world, String site, Witness witness) {
		MobEntity source = witness.mob();
		// Usamos la coordenada de origen escrita en la etiqueta. Un vigía que persigue
		// a un jugador lejos de su puesto sigue avisando al grupo que dejó atrás.
		BlockPos center = siteOrigin(site, source.getBlockPos());
		List<MobEntity> members = world.getEntitiesByClass(MobEntity.class, new Box(center).expand(SITE_RADIUS),
				mob -> mob.isAlive() && mob.getCommandTags().contains(site));
		boolean alreadyAlerted = source.getCommandTags().contains(ALARMED);
		for (MobEntity member : members) {
			if (member.getCommandTags().contains(ALARMED)) alreadyAlerted = true;
			else if (member.addCommandTag(ALARMED)) wake(member, witness.player());
		}
		if (source.addCommandTag(ALARMED)) wake(source, witness.player());
		if (!alreadyAlerted) {
			world.playSound(null, source.getBlockPos(), SoundEvents.BLOCK_BELL_USE, SoundCategory.HOSTILE, 0.8f, 0.9f);
		}
	}

	private static BlockPos siteOrigin(String site, BlockPos fallback) {
		String[] coords = site.substring(SITE.length()).split("\\.");
		if (coords.length < 2 || coords.length > 3) return fallback;
		try {
			int y = coords.length == 3 ? Integer.parseInt(coords[2]) : fallback.getY();
			return new BlockPos(Integer.parseInt(coords[0]), y, Integer.parseInt(coords[1]));
		} catch (NumberFormatException ignored) {
			return fallback;
		}
	}

	private static void wake(MobEntity mob, ServerPlayerEntity player) {
		mob.setAiDisabled(false);
		mob.setTarget(player);
	}
}
