package dev.aptitudes.world;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.boss.BossKind;
import dev.aptitudes.contract.ContractRules;
import dev.aptitudes.data.ModAttachments;
import dev.aptitudes.dungeon.CampLayout;
import dev.aptitudes.logic.ThreatRules;
import dev.aptitudes.party.PartyManager;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.ChunkRandom;
import net.minecraft.util.math.random.Xoroshiro128PlusPlusRandom;
import net.minecraft.world.GameMode;
import net.minecraft.world.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeKeys;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.util.PlacedFeatureIndexer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/** Laboratorio del mundo normal. Solo el decorador de Minecraft puede colocar los campamentos. */
final class CampNaturalQa {
	private static final int STEP = GenerationStep.Feature.SURFACE_STRUCTURES.ordinal();
	private static final List<RegistryKey<Biome>> BIOMES = List.of(BiomeKeys.PLAINS, BiomeKeys.DESERT, BiomeKeys.SAVANNA);
	private enum Phase { SEARCH, ARRIVE, UNLOAD, RETURN, DONE }

	private record Site(BlockPos pos, CampLayout plan, String biome, int count) {
		BlockPos at(int[] xyz) { return pos.add(xyz[0], xyz[1], xyz[2]); }
	}

	private final Path directory;
	private final int index;
	private final Random probes;
	private final ChunkRandom random = new ChunkRandom(new Xoroshiro128PlusPlusRandom(0));
	private final List<CampVisualQa.Shot> shots = new ArrayList<>();
	private final Set<UUID> roster = new HashSet<>();
	private final StringBuilder report = new StringBuilder("seed,biome,x,y,z,shape,kind,members,verified\n");
	private Phase phase = Phase.SEARCH;
	private int sample, ticks, attempts;
	private Site site;

	CampNaturalQa(ServerWorld world, Path directory) {
		this.directory = directory;
		probes = new Random(world.getSeed());
		var generator = world.getChunkManager().getChunkGenerator();
		var features = PlacedFeatureIndexer.collectIndexedFeatures(List.copyOf(generator.getBiomeSource().getBiomes()),
				biome -> generator.getGenerationSettings(biome).getFeatures(), true);
		var camp = world.getRegistryManager().get(RegistryKeys.PLACED_FEATURE).get(Aptitudes.id("camp"));
		index = features.get(STEP).features().indexOf(camp);
		require(index >= 0, "camp ausente del generador");
		world.setTimeOfDay(18000);
		System.out.println("CAMP NATURAL START seed=" + world.getSeed() + " index=" + index);
	}

	List<CampVisualQa.Shot> shots() { return List.copyOf(shots); }

	boolean step(ServerWorld world) throws IOException {
		var host = world.getServer().getPlayerManager().getPlayerList().getFirst();
		require(++ticks < 1200, "Tiempo agotado en " + phase + " " + site);
		switch (phase) {
			case SEARCH -> {
				site = search(world, BIOMES.get(sample));
				if (site == null) return false;
				force(world, true);
				travel(host, site.pos());
				enter(Phase.ARRIVE);
			}
			case ARRIVE, RETURN -> {
				List<MobEntity> members = occupants(world);
				// Un chunk puede estar cargado varios segundos antes de que se incorporen las entidades vecinas.
				if (members.size() < site.count() && ticks < 800) return false;
				require(members.size() == site.count(), "Grupo incompleto " + site + " miembros=" + members.size());
				checkBlocks(world);
				checkRoles(members);
				var captain = members.stream().filter(mob -> mob.getCommandTags().contains(BossKind.CAMP_CHAMPION.tag()))
						.findFirst().orElseThrow();
				require(CampEncounters.kindIndex(captain) == site.plan().kind().ordinal(), "Tipo del capitan");
				if (phase == Phase.ARRIVE) {
					require(members.stream().anyMatch(MobEntity::isAiDisabled), "Faltan durmientes");
					addShots();
					if (sample == 0) {
						members.forEach(mob -> roster.add(mob.getUuid()));
						testPair(world, host, members, captain, false);
						force(world, false);
						travel(host, world.getSpawnPos());
						enter(Phase.UNLOAD);
						return false;
					}
				} else {
					require(members.stream().allMatch(mob -> roster.contains(mob.getUuid())
							&& mob.getCommandTags().contains("aptitudes.camp.alarmed") && !mob.isAiDisabled()),
							"El grupo o su alerta cambiaron al recargar");
					testPair(world, host, members, captain, true);
				}
				force(world, false);
				report.append(world.getSeed()).append(',').append(site.biome()).append(',')
						.append(site.pos().getX()).append(',').append(site.pos().getY()).append(',')
						.append(site.pos().getZ()).append(',').append(site.plan().shape()).append(',')
						.append(site.plan().kind()).append(',').append(members.size()).append(',')
						.append(sample == 0 ? "chests+palette+reload+party+contracts" : "chests+palette+roles").append('\n');
				Files.writeString(directory.resolve("natural.csv"), report);
				System.out.println("CAMP NATURAL OK " + site.biome() + " " + site.pos().toShortString() + " " + site.plan().kind());
				attempts = 0;
				enter(++sample == BIOMES.size() ? Phase.DONE : Phase.SEARCH);
			}
			case UNLOAD -> {
				if (world.isChunkLoaded(site.pos()) || roster.stream().anyMatch(id -> world.getEntity(id) != null)) return false;
				System.out.println("CAMP NATURAL UNLOADED " + roster.size());
				force(world, true);
				travel(host, site.pos());
				enter(Phase.RETURN);
			}
			case DONE -> { return true; }
		}
		return phase == Phase.DONE;
	}

	private void force(ServerWorld world, boolean forced) {
		world.setChunkForced(site.pos().getX() >> 4, site.pos().getZ() >> 4, forced);
	}

	private void enter(Phase next) {
		ticks = 0;
		phase = next;
	}

	private static void travel(ServerPlayerEntity player, BlockPos pos) {
		player.networkHandler.requestTeleport(pos.getX() + 0.5, pos.getY() + 5, pos.getZ() + 0.5, 180, 10);
	}

	// Se preseleccionan tiradas aptas. No es una medicion de frecuencia por chunk.
	private Site search(ServerWorld world, RegistryKey<Biome> target) {
		var chunks = world.getChunkManager();
		var generator = chunks.getChunkGenerator();
		var noise = chunks.getNoiseConfig();
		for (int n = 0; n < 5000; n++) {
			int cx = probes.nextInt(1536) - 768, cz = probes.nextInt(1536) - 768;
			long population = random.setPopulationSeed(world.getSeed(), cx * 16, cz * 16);
			random.setDecoratorSeed(population, index, STEP);
			if (random.nextFloat() >= 1f / 200) continue;
			int x = cx * 16 + random.nextInt(16), z = cz * 16 + random.nextInt(16);
			if (!generator.getBiomeSource().getBiome(x >> 2, 16, z >> 2, noise.getMultiNoiseSampler()).matchesKey(target))
				continue;
			if (!flat(world, x, z)) continue;
			var plan = new CampLayout(CampLayout.Shape.values()[random.nextInt(CampLayout.Shape.values().length)],
					CampLayout.Kind.values()[random.nextInt(CampLayout.Kind.values().length)], random.nextLong());
			System.out.println("CAMP NATURAL PROBE " + target.getValue() + " " + x + " " + z);
			require(++attempts <= 30, "Sin muestra en " + target.getValue());
			world.getChunk(cx, cz);
			StructureIndex.drain(world.getServer());
			for (long packed : StructureIndex.get(world).positions("camp")) {
				var pos = BlockPos.fromLong(packed);
				if (pos.getX() != x || pos.getZ() != z || !world.getBiome(pos).matchesKey(target)) continue;
				var spawn = world.getSpawnPos();
				var cfg = Aptitudes.config();
				int ring = ThreatRules.ring(x, z, spawn.getX(), spawn.getZ(), cfg.threatRingSize, cfg.threatMaxRing);
				return new Site(pos, plan, target.getValue().getPath(), ring >= 4 ? 9 : ring >= 2 ? 7 : 5);
			}
			return null;
		}
		return null;
	}

	private static boolean flat(ServerWorld world, int x, int z) {
		var chunks = world.getChunkManager();
		int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
		for (int dx = -14; dx <= 14; dx += 14) for (int dz = -14; dz <= 14; dz += 14) {
			int height = chunks.getChunkGenerator().getHeight(x + dx, z + dz, Heightmap.Type.OCEAN_FLOOR_WG,
					world, chunks.getNoiseConfig());
			min = Math.min(min, height);
			max = Math.max(max, height);
			if (min < 63 || max - min > 2) return false;
		}
		return true;
	}

	private List<MobEntity> occupants(ServerWorld world) {
		var pos = site.pos();
		String tag = "aptitudes.camp.site." + pos.getX() + "." + pos.getZ() + "." + pos.getY();
		return world.getEntitiesByClass(MobEntity.class, new Box(pos).expand(32), mob -> mob.getCommandTags().contains(tag));
	}

	private void checkRoles(List<MobEntity> members) {
		var sentries = members.stream().filter(m -> m.getCommandTags().contains(CampEncounters.Role.SENTRY.tag)).toList();
		require(sentries.size() == 2, "Faltan centinelas");
		String kind = "aptitudes.camp.kind." + site.plan().kind().name().toLowerCase(Locale.ROOT);
		for (var mob : members) {
			require(mob.isPersistent() && mob.getCommandTags().contains(kind), "Ocupante sin tipo o sin persistencia");
			int roles = 0;
			for (CampEncounters.Role role : CampEncounters.Role.values())
				if (mob.getCommandTags().contains(role.tag)) roles++;
			require(roles == 1, "Oficio incorrecto " + mob.getCommandTags());
		}
		long armored = sentries.stream().filter(m -> !m.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
				&& !m.getEquippedStack(EquipmentSlot.CHEST).isEmpty()).count();
		require(armored >= (site.count() - 5) / 2, "Falta la armadura del anillo");
	}

	private void checkBlocks(ServerWorld world) {
		var plan = site.plan();
		var palette = CampPalette.of(world.getBiome(site.pos()), plan.kind());
		require(world.getBlockState(site.pos().add(-2, 0, 13)).equals(palette.timber()), "Madera incorrecta");
		require(world.getBlockState(site.at(plan.hiddenChest()).up()).equals(palette.stashCover()), "Pista incorrecta");
		String expected = "aptitudes:chests/camp_" + plan.kind().name().toLowerCase(Locale.ROOT);
		for (int[] position : List.of(plan.visibleChest(), plan.hiddenChest())) {
			BlockPos pos = site.at(position);
			require(world.getBlockEntity(pos) instanceof ChestBlockEntity chest && chest.getLootTable() != null
					&& chest.getLootTable().getValue().toString().equals(expected), "Cofre incorrecto " + pos);
		}
	}

	private void testPair(ServerWorld world, ServerPlayerEntity host, List<MobEntity> members, MobEntity captain,
			boolean afterReload) {
		var guest = CampGameTests.connect(world);
		try {
			host.changeGameMode(GameMode.SURVIVAL);
			var sentry = members.stream().filter(m -> m.getCommandTags().contains(CampEncounters.Role.SENTRY.tag))
					.findFirst().orElseThrow();
			guest.refreshPositionAndAngles(sentry.getX(), sentry.getY(), sentry.getZ(), 0, 0);
			CampEncounters.scan(world, List.of(host, guest));
			require(members.stream().allMatch(m -> !m.isAiDisabled() && m.getCommandTags().contains("aptitudes.camp.alarmed")),
					"La alarma no llego a todo el grupo");
			if (!afterReload) {
				require(members.stream().allMatch(m -> m.getTarget() == guest), "El grupo debe priorizar al jugador cercano");
				return;
			}
			require(PartyManager.invite(host, guest) && PartyManager.accept(guest), "Grupo de prueba");
			int kind = site.plan().kind().ordinal();
			for (var player : List.of(host, guest)) {
				var data = player.getAttachedOrCreate(ModAttachments.CONTRACTS);
				for (int i = 0; i < 2; i++) {
					var offer = new ContractRules.Offer(ContractRules.Kind.CAMP_CLEAR, ContractRules.Difficulty.NORMAL,
							(kind + i) % ContractRules.CAMP_TARGETS, 1, 0, 0, 0, 0, false, false);
					require(data.accept(i, offer), "Contrato de prueba");
				}
			}
			captain.setHealth(1);
			captain.damage(world.getDamageSources().playerAttack(host), 1000);
			require(!captain.isAlive(), "El capitan sigue vivo");
			for (var player : List.of(host, guest)) {
				var active = player.getAttachedOrCreate(ModAttachments.CONTRACTS).active();
				require(active.get(0).complete() && active.get(1).progress() == 0, "Progreso de contratos incorrecto");
			}
			System.out.println("CAMP NATURAL PARTY OK players=2 contracts=4");
		} finally {
			host.changeGameMode(GameMode.SPECTATOR);
			world.getServer().getPlayerManager().remove(guest);
		}
	}

	private void addShots() {
		var pos = site.pos();
		// La tienda sur del círculo tapa la plaza. En el camino, el eje largo va de este a oeste.
		boolean east = site.plan().shape() == CampLayout.Shape.CIRCLE || site.plan().shape() == CampLayout.Shape.ROAD;
		for (int time : new int[]{6000, 18000}) {
			String name = site.biome() + (time == 6000 ? "-day" : "-night");
			shots.add(new CampVisualQa.Shot(name, pos.getX() + (east ? 12.5 : 0.5), pos.getY(),
					pos.getZ() + (east ? 0.5 : 12.5), east ? 90 : 180, 3, time, null));
		}
		CampVisualQa.interior(shots, pos, site.plan().shape(), site.biome() + "-interior");
	}

	private static void require(boolean condition, String message) {
		if (!condition) throw new IllegalStateException(message);
	}
}
