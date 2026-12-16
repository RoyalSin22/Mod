package dev.aptitudes.world;

import dev.aptitudes.dungeon.CampLayout;
import dev.aptitudes.dungeon.CampLayout.Kind;
import dev.aptitudes.dungeon.CampLayout.Shape;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.level.LevelInfo;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/** Laboratorio del cliente. Las imágenes se toman del framebuffer del juego. */
public final class CampVisualQa implements ClientModInitializer {
	private static final boolean TERRACE_ONLY = Boolean.getBoolean("camp.visual.terrace");
	private static final boolean STASHES = Boolean.getBoolean("camp.visual.stashes");
	private static final boolean SCENES = Boolean.getBoolean("camp.visual.scenes");
	private enum Terrain { FLAT, SLOPE, STEEP, WATER, TREE_PATH, TREE_EDGE }

	private static final Long NATURAL_SEED = Long.getLong("camp.natural.seed");
	private CampNaturalQa natural;
	private volatile IllegalStateException qaFailure;

	record Shot(String name, double x, double y, double z, float yaw, float pitch, int time, BlockPos lightProbe) {}

	private record Site(BlockPos origin, Shape shape, Kind kind, Terrain terrain) {
		void addShots(List<Shot> shots) {
			interior(shots, origin, shape, (shape.name() + "-" + terrain.name()).toLowerCase(Locale.ROOT));
		}
	}

	static void interior(List<Shot> shots, BlockPos origin, Shape shape, String name) {
		double x, z, lookX, lookY, lookZ;
		switch (shape) {
			case CIRCLE -> { x = 3.5; z = 4.5; lookX = -3; lookY = 1.7; lookZ = -4; }
			case PALISADE -> { x = 2.5; z = -0.5; lookX = 8; lookY = 2.3; lookZ = -8; }
			case ROAD -> { x = 11.5; z = 1.5; lookX = -3; lookY = 1.25; lookZ = 1; }
			case TERRACE -> { x = -10.5; z = 3.5; lookX = 1.5; lookY = 3; lookZ = -7; }
			default -> throw new IllegalStateException("Forma sin cámara");
		}
		float yaw = (float) (Math.toDegrees(Math.atan2(lookZ - z, lookX - x)) - 90);
		float pitch = (float) -Math.toDegrees(Math.atan2(lookY - 1.62, Math.hypot(lookZ - z, lookX - x)));
		BlockPos lightProbe = shape == Shape.TERRACE ? origin.add(3, 5, -7) : null;
		shots.add(new Shot(name + "-day", origin.getX() + x, origin.getY(), origin.getZ() + z, yaw, pitch, 6000, lightProbe));
		shots.add(new Shot(name + "-night", origin.getX() + x, origin.getY(), origin.getZ() + z, yaw, pitch, 18000, lightProbe));
	}

	private final AtomicInteger saved = new AtomicInteger();
	private List<Shot> shots;
	private boolean requested, preparing;
	private int current, settled, ticks, finishing;

	@Override
	public void onInitializeClient() {
		if (!Boolean.getBoolean("camp.visual.qa")) return;
		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
		if (NATURAL_SEED != null) ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (natural == null) return;
			var client = MinecraftClient.getInstance();
			try {
				if (!natural.step(server.getOverworld())) return;
				var result = natural.shots();
				natural = null;
				client.execute(() -> {
					shots = result;
					position(client);
				});
			} catch (RuntimeException | IOException failure) {
				natural = null;
				qaFailure = new IllegalStateException("Campamentos naturales", failure);
			}
		});
		WorldRenderEvents.END.register(context -> capture(MinecraftClient.getInstance()));
	}

	private void tick(MinecraftClient client) {
		if (qaFailure != null) throw qaFailure;
		if (++ticks > 7200) throw new IllegalStateException("El laboratorio de campamentos superó seis minutos");
		if (!requested && client.getOverlay() == null) {
			requested = true;
			client.options.pauseOnLostFocus = false;
			client.options.hudHidden = true;
			client.options.getViewDistance().setValue(4);
			client.options.getSimulationDistance().setValue(5);
			client.options.getMaxFps().setValue(60);
			client.options.getEnableVsync().setValue(false);
			GLFW.glfwHideWindow(client.getWindow().getHandle());
			System.out.println("CAMP QA GPU " + GL11.glGetString(GL11.GL_RENDERER));
			openWorld(client);
		}
		var server = client.getServer();
		if (server == null || client.world == null || client.player == null) return;
		client.setScreen(null);
		if (!preparing) {
			preparing = true;
			server.execute(() -> {
				try {
					if (NATURAL_SEED != null) {
						natural = new CampNaturalQa(server.getOverworld(), client.runDirectory.toPath());
						return;
					}
					var result = prepare(client, server.getOverworld());
					client.execute(() -> {
						shots = result;
						position(client);
					});
				} catch (RuntimeException | IOException e) {
					qaFailure = new IllegalStateException("Falló el laboratorio de campamentos", e);
				}
			});
		}
		if (shots == null || current >= shots.size()) {
			if (shots != null && saved.get() == shots.size()) {
				if (finishing++ == 0) {
					System.out.println("CAMP QA COMPLETE captures=" + saved.get());
					server.execute(() -> {
						var spawn = server.getOverworld().getSpawnPos();
						server.getPlayerManager().getPlayerList().getFirst().networkHandler.requestTeleport(
								spawn.getX() + 0.5, spawn.getY() + 2, spawn.getZ() + 0.5, 0, 0);
					});
				} else if (finishing == 65) client.scheduleStop();
			}
			return;
		}
		Shot shot = shots.get(current);
		boolean arrived = client.player.squaredDistanceTo(shot.x(), shot.y(), shot.z()) < 0.09
				&& Math.abs(MathHelper.wrapDegrees(client.player.getYaw() - shot.yaw())) < 2.0f;
		boolean matchingTime = Math.floorMod(client.world.getTimeOfDay(), 24000) == shot.time();
		settled = arrived && matchingTime && client.worldRenderer.getCompletedChunkCount() > 0 ? settled + 1 : 0;
	}

	private void capture(MinecraftClient client) {
		if (shots == null || current >= shots.size() || settled < (NATURAL_SEED != null ? 65 : 28)) return;
		Shot shot = shots.get(current++);
		settled = 0;
		if (TERRACE_ONLY && shot.lightProbe() != null) {
			int light = client.world.getLightLevel(LightType.BLOCK, shot.lightProbe());
			if (light < 11) throw new IllegalStateException("El mirador queda oscuro: " + light);
			System.out.println("CAMP QA DOOR LIGHT " + shot.name() + "=" + light);
		}
		if (STASHES && shot.lightProbe() != null) {
			int light = client.world.getLightLevel(LightType.BLOCK, shot.lightProbe());
			System.out.println("CAMP QA STASH LIGHT " + shot.name() + "=" + light);
		}
		ScreenshotRecorder.saveScreenshot(client.runDirectory, shot.name() + ".png", client.getFramebuffer(),
				message -> {
					System.out.println("CAMP QA CAPTURE " + shot.name() + " " + message.getString());
					saved.incrementAndGet();
				});
		if (current < shots.size()) client.execute(() -> position(client));
	}

	private void position(MinecraftClient client) {
		Shot shot = shots.get(current);
		var server = client.getServer();
		if (server == null) return;
		server.execute(() -> {
			server.getOverworld().setTimeOfDay(shot.time());
			var player = server.getPlayerManager().getPlayerList().getFirst();
			player.networkHandler.requestTeleport(shot.x(), shot.y(), shot.z(), shot.yaw(), shot.pitch());
		});
	}

	private static void openWorld(MinecraftClient client) {
		var rules = new GameRules();
		rules.get(GameRules.DO_MOB_SPAWNING).set(false, null);
		rules.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
		rules.get(GameRules.DO_WEATHER_CYCLE).set(false, null);
		var info = new LevelInfo("Campamentos V93 QA", GameMode.SPECTATOR, false, Difficulty.NORMAL,
				true, rules, DataConfiguration.SAFE_MODE);
		client.createIntegratedServerLoader().createAndStart("camp-v93-" + System.currentTimeMillis(),
				info, new GeneratorOptions(NATURAL_SEED == null ? 75 : NATURAL_SEED, NATURAL_SEED != null, false),
				registries -> registries.get(RegistryKeys.WORLD_PRESET).entryOf(NATURAL_SEED == null ? WorldPresets.FLAT : WorldPresets.DEFAULT).value()
						.createDimensionsRegistryHolder(), new TitleScreen());
	}

	private static List<Shot> prepare(MinecraftClient client, ServerWorld world) throws IOException {
		int base = world.getTopY(Heightmap.Type.WORLD_SURFACE, 0, 0);
		var configured = new ConfiguredFeature<>(ModWorldGen.CAMP, DefaultFeatureConfig.INSTANCE);
		var csv = new StringBuilder("phase,terrain,shape,kind,seed,x,y,z,accepted,elapsed_ms\n");
		var shots = new ArrayList<Shot>();
		if (STASHES || SCENES) {
			var player = world.getServer().getPlayerManager().getPlayerList().getFirst();
			player.changeGameMode(GameMode.SURVIVAL);
			try {
				for (Kind kind : Kind.values()) {
					Shape shape = Shape.values()[kind.ordinal() % Shape.values().length];
					var site = new Site(origin(kind.ordinal(), base), shape, kind, Terrain.FLAT);
					long seed = measure(world, configured, site, base, SCENES ? "scene" : "stash", 0, csv);
					var random = Random.create(seed);
					random.nextInt(Shape.values().length);
					random.nextInt(Kind.values().length);
					var layout = new CampLayout(shape, kind, random.nextLong());
					BlockPos cover = verifyStash(world, site, layout, player);
					if (SCENES) {
						verifyScene(world, site, layout);
						addSceneShots(shots, site, layout);
					} else {
						addStashShots(shots, site, layout, cover);
					}
				}
			} finally {
				player.changeGameMode(GameMode.SPECTATOR);
			}
			Files.writeString(client.runDirectory.toPath().resolve("generation.csv"), csv.toString());
			return List.copyOf(shots);
		}
		if (TERRACE_ONLY) {
			int siteIndex = 14;
			for (Terrain terrain : List.of(Terrain.FLAT, Terrain.SLOPE)) {
				var site = new Site(origin(siteIndex++, base), Shape.TERRACE, Kind.VEIL_CULTIST, terrain);
				measure(world, configured, site, base, "terrace", 0, csv);
				var westStair = world.getBlockState(site.origin().add(-3, 2, -7));
				var eastStair = world.getBlockState(site.origin().add(9, 2, -8));
				if (!westStair.isOf(Blocks.STONE_BRICK_STAIRS) || westStair.get(StairsBlock.FACING) != Direction.EAST
						|| !eastStair.isOf(Blocks.STONE_BRICK_STAIRS) || eastStair.get(StairsBlock.FACING) != Direction.WEST)
					throw new IllegalStateException("Las subidas laterales no apuntan hacia el mirador");
				site.addShots(shots);
			}
			Files.writeString(client.runDirectory.toPath().resolve("generation.csv"), csv.toString());
			return List.copyOf(shots);
		}
		int siteIndex = 0;
		for (int repeat = -1; repeat < 3; repeat++) {
			for (Shape shape : Shape.values()) for (Terrain terrain : List.of(Terrain.FLAT, Terrain.SLOPE)) {
				Kind kind = switch (shape) {
					case CIRCLE -> Kind.HUNTER;
					case PALISADE -> Kind.WARLOCK;
					case ROAD -> Kind.RAIDED_MERCHANT;
					case TERRACE -> Kind.VEIL_CULTIST;
				};
				var site = new Site(origin(siteIndex++, base), shape, kind, terrain);
				measure(world, configured, site, base, repeat < 0 ? "warmup" : "measured", repeat, csv);
				if (repeat == 0) site.addShots(shots);
			}
		}
		for (Terrain terrain : List.of(Terrain.STEEP, Terrain.WATER, Terrain.TREE_PATH, Terrain.TREE_EDGE)) {
			var site = new Site(origin(siteIndex++, base), Shape.PALISADE, Kind.HUNTER, terrain);
			measure(world, configured, site, base, terrain == Terrain.TREE_EDGE ? "preservation" : "rejection", 0, csv);
		}
		Files.writeString(client.runDirectory.toPath().resolve("generation.csv"), csv.toString());
		System.out.println("CAMP QA terrain complete; 24 measured placements, 3 rejection checks, 1 tree preserved");
		return List.copyOf(shots);
	}

	private static BlockPos verifyStash(ServerWorld world, Site site, CampLayout layout, ServerPlayerEntity player) {
		int[] hidden = layout.hiddenChest(), visible = layout.visibleChest();
		BlockPos chest = site.origin().add(hidden[0], hidden[1], hidden[2]);
		BlockPos exposedChest = site.origin().add(visible[0], visible[1], visible[2]);
		BlockPos cover = chest.up();
		var coverState = world.getBlockState(cover);
		var chestState = world.getBlockState(chest);
		if (!(world.getBlockEntity(chest) instanceof ChestBlockEntity buried)
				|| !(world.getBlockEntity(exposedChest) instanceof ChestBlockEntity exposed)
				|| buried.getLootTable() == null || !buried.getLootTable().equals(exposed.getLootTable())) {
			throw new IllegalStateException("Cofres o botín incorrectos: " + site.kind());
		}
		var loot = buried.getLootTable();
		if (chestState.createScreenHandlerFactory(world, chest) != null || !world.breakBlock(cover, false))
			throw new IllegalStateException("La cubierta debe cerrar el cofre y poder retirarse: " + site.kind());
		var factory = chestState.createScreenHandlerFactory(world, chest);
		var menu = factory == null ? null : factory.createMenu(1, player.getInventory(), player);
		if (menu == null || buried.getLootTable() != null || buried.isEmpty())
			throw new IllegalStateException("El cofre debe abrirse y generar su botín: " + site.kind());
		menu.onClosed(player);
		world.setBlockState(cover, coverState);
		System.out.println("CAMP QA STASH OPEN " + site.kind() + " " + loot.getValue());
		return cover;
	}

	private static void verifyScene(ServerWorld world, Site site, CampLayout layout) {
		BlockPos start = site.origin().add(layout.sceneX(), 0, layout.sceneZ());
		boolean present = switch (site.kind()) {
			case HUNTER -> world.getBlockState(start.add(0, 0, 2)).isOf(Blocks.CRAFTING_TABLE);
			case WARLOCK -> {
				var shelf = world.getBlockState(start.add(3, 0, 0));
				yield shelf.isOf(Blocks.CHISELED_BOOKSHELF) && shelf.get(HorizontalFacingBlock.FACING) == Direction.SOUTH
						&& world.getBlockState(start.add(4, 1, 1)).isOf(Blocks.POTTED_RED_MUSHROOM);
			}
			case BANDIT -> world.getBlockState(start.add(3, 0, 0)).isOf(Blocks.CRAFTING_TABLE);
			case RAIDED_MERCHANT -> {
				var fire = world.getBlockState(start.add(1, 0, 2));
				yield fire.isOf(Blocks.CAMPFIRE) && !fire.get(CampfireBlock.LIT);
			}
			case DESERTER -> world.getBlockState(start.add(5, 0, 2)).isOf(Blocks.CARTOGRAPHY_TABLE)
					&& world.getBlockState(start.add(3, 0, 4)).isOf(Blocks.BARREL);
			case VEIL_CULTIST -> world.getBlockState(start.add(0, 0, 3)).isOf(Blocks.FLOWER_POT)
					&& world.getBlockState(start.add(4, 0, 3)).isOf(Blocks.FLOWER_POT);
			case RELIC_SEEKER -> world.getBlockState(start.add(4, 1, 2)).isOf(Blocks.BONE_BLOCK);
		};
		if (!present) throw new IllegalStateException("Detalle de escena ausente: " + site.kind());
		System.out.println("CAMP QA SCENE " + site.kind() + " " + site.shape());
	}

	private static void addSceneShots(List<Shot> shots, Site site, CampLayout layout) {
		Kind kind = site.kind();
		double cameraX = switch (kind) {
			case BANDIT, DESERTER -> 6.5;
			case RAIDED_MERCHANT -> 2.5;
			default -> 3;
		};
		double x = site.origin().getX() + layout.sceneX() + cameraX;
		double y = site.origin().getY();
		double z = site.origin().getZ() + layout.sceneZ() + 6.5;
		float yaw = (float) (Math.toDegrees(Math.atan2(-4.5, 2.5 - cameraX)) - 90);
		String name = "scene-" + kind.name().toLowerCase(Locale.ROOT);
		shots.add(new Shot(name + "-day", x, y, z, yaw, 10, 6000, null));
		shots.add(new Shot(name + "-night", x, y, z, yaw, 10, 18000, null));
	}

	private static void addStashShots(List<Shot> shots, Site site, CampLayout layout, BlockPos cover) {
		double x = site.origin().getX() + layout.sceneX() + 2.5;
		double y = site.origin().getY();
		double z = site.origin().getZ() + layout.sceneZ() + 5.5;
		double dx = cover.getX() + 0.5 - x, dz = cover.getZ() + 0.5 - z;
		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90);
		float pitch = (float) Math.toDegrees(Math.atan2(0.92, Math.hypot(dx, dz)));
		String name = "stash-" + site.kind().name().toLowerCase(Locale.ROOT);
		shots.add(new Shot(name + "-day", x, y, z, yaw, pitch, 6000, cover.up()));
		shots.add(new Shot(name + "-night", x, y, z, yaw, pitch, 18000, cover.up()));
	}

	private static BlockPos origin(int index, int base) {
		return new BlockPos(64 + index % 6 * 64, base + 1, 64 + index / 6 * 64);
	}

	private static long measure(ServerWorld world, ConfiguredFeature<?, ?> feature, Site site, int base,
			String phase, int repeat, StringBuilder csv) {
		terrain(world, site, base);
		BlockPos at = site.origin();
		long seed = seedFor(site.shape(), site.kind(), Math.max(0, repeat) * 107L);
		long start = System.nanoTime();
		boolean accepted = feature.generate(world, world.getChunkManager().getChunkGenerator(), Random.create(seed), at);
		double elapsed = (System.nanoTime() - start) / 1_000_000.0;
		boolean expected = site.terrain() == Terrain.FLAT || site.terrain() == Terrain.SLOPE || site.terrain() == Terrain.TREE_EDGE;
		if (site.terrain() == Terrain.TREE_PATH || site.terrain() == Terrain.TREE_EDGE) {
			BlockPos trunk = tree(site);
			for (int i = 0; i < 7; i++)
				if (!world.getBlockState(trunk.add(0, i, 0)).isOf(Blocks.ACACIA_LOG))
					throw new IllegalStateException("Tronco cortado en " + trunk);
			if (!accepted && !world.getBlockState(at.add(-2, 0, 13)).isAir())
				throw new IllegalStateException("Colocación parcial al rechazar el sitio");
		}
		if (accepted != expected) throw new IllegalStateException("Resultado inesperado " + site + " accepted=" + accepted);
		csv.append(String.format(Locale.ROOT, "%s,%s,%s,%s,%d,%d,%d,%d,%s,%.4f%n", phase, site.terrain(),
				site.shape(), site.kind(), seed, at.getX(), at.getY(), at.getZ(), accepted, elapsed));
		return seed;
	}

	private static void terrain(ServerWorld world, Site site, int base) {
		BlockPos center = site.origin();
		for (int x = -18; x <= 18; x++) for (int z = -18; z <= 18; z++) {
			int rise = switch (site.terrain()) {
				case SLOPE -> x < -5 ? 0 : x < 6 ? 1 : 2;
				case STEEP -> x < 0 ? 0 : 3;
				default -> 1;
			};
			for (int y = 0; y < rise; y++) {
				var block = y == rise - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT;
				world.setBlockState(new BlockPos(center.getX() + x, base + y, center.getZ() + z), block.getDefaultState());
			}
		}
		if (site.terrain() == Terrain.WATER) world.setBlockState(center, Blocks.WATER.getDefaultState());
		for (int cx = (center.getX() - 18) >> 4; cx <= (center.getX() + 18) >> 4; cx++) {
			for (int cz = (center.getZ() - 18) >> 4; cz <= (center.getZ() + 18) >> 4; cz++) {
				Heightmap.populateHeightmaps(world.getChunk(cx, cz), Set.of(Heightmap.Type.WORLD_SURFACE_WG));
			}
		}
		// Simular la vegetación colocada por el vecino después de calcular la altura del terreno.
		if (site.terrain() == Terrain.TREE_PATH || site.terrain() == Terrain.TREE_EDGE)
			for (int i = 0; i < 7; i++) world.setBlockState(tree(site).add(0, i, 0), Blocks.ACACIA_LOG.getDefaultState());
	}

	private static BlockPos tree(Site site) {
		return site.terrain() == Terrain.TREE_PATH ? site.origin().add(12, 0, 0) : site.origin().add(-5, 0, -11);
	}

	private static long seedFor(Shape shape, Kind kind, long start) {
		for (long seed = start; ; seed++) {
			var r = Random.create(seed);
			if (r.nextInt(Shape.values().length) == shape.ordinal() && r.nextInt(Kind.values().length) == kind.ordinal())
				return seed;
		}
	}
}
