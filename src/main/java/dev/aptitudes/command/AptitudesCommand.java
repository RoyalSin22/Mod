package dev.aptitudes.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;
import dev.aptitudes.Aptitudes;
import dev.aptitudes.data.PlayerAttribute;
import dev.aptitudes.data.PlayerProgress;
import dev.aptitudes.data.ProgressRules;
import dev.aptitudes.data.Skill;
import dev.aptitudes.logic.ProgressManager;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Arrays;
import java.util.Locale;
import java.util.OptionalLong;

import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
import static com.mojang.brigadier.arguments.StringArgumentType.getString;
import static com.mojang.brigadier.arguments.StringArgumentType.word;
import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/**
 * <pre>
 * /aptitudes                                   (alias /skills) resumen propio
 * /aptitudes allocate &lt;atributo&gt; [cantidad]
 * /aptitudes respec                            si allowSelfRespec = true
 * /aptitudes locate &lt;estructura&gt;            (nivel de permiso 2)
 * /aptitudes place &lt;estructura&gt;             (nivel de permiso 2)
 * /aptitudes worldgen report &lt;radio&gt;        (nivel de permiso 2; radio en bloques)
 * /aptitudes admin show|reset|respec &lt;jugador&gt;   (nivel de permiso 2)
 * /aptitudes admin setlevel &lt;jugador&gt; &lt;habilidad&gt; &lt;nivel&gt;
 * /aptitudes admin addxp &lt;jugador&gt; &lt;habilidad&gt; &lt;cantidad&gt;
 * /aptitudes admin addpoints &lt;jugador&gt; &lt;cantidad&gt;
 * /aptitudes admin reload
 * </pre>
 */
public final class AptitudesCommand {
	private static final DynamicCommandExceptionType UNKNOWN_SKILL =
			new DynamicCommandExceptionType(v -> Text.translatable("aptitudes.cmd.unknown_skill", v));
	private static final DynamicCommandExceptionType UNKNOWN_ATTRIBUTE =
			new DynamicCommandExceptionType(v -> Text.translatable("aptitudes.cmd.unknown_attribute", v));

	private static final SuggestionProvider<ServerCommandSource> SKILLS = (ctx, builder) ->
			CommandSource.suggestMatching(Arrays.stream(Skill.values()).map(Skill::key), builder);
	private static final DynamicCommandExceptionType UNKNOWN_STRUCTURE =
			new DynamicCommandExceptionType(v -> Text.translatable("aptitudes.cmd.unknown_structure", v));
	private static final SuggestionProvider<ServerCommandSource> STRUCTURES = (ctx, builder) ->
			CommandSource.suggestMatching(dev.aptitudes.world.StructureLocateRules.KINDS, builder);
	private static final SuggestionProvider<ServerCommandSource> ATTRIBUTES = (ctx, builder) ->
			CommandSource.suggestMatching(Arrays.stream(PlayerAttribute.values()).map(PlayerAttribute::key), builder);

	private AptitudesCommand() {
	}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		LiteralCommandNode<ServerCommandSource> root = dispatcher.register(literal("aptitudes")
				.executes(ctx -> show(ctx.getSource(), ctx.getSource().getPlayerOrThrow()))
				.then(literal("allocate")
						.then(argument("attribute", word()).suggests(ATTRIBUTES)
								.executes(ctx -> allocate(ctx, 1))
								.then(argument("amount", integer(1, 100))
										.executes(ctx -> allocate(ctx, getInteger(ctx, "amount"))))))
				.then(literal("respec").executes(AptitudesCommand::selfRespec))
				.then(literal("admin").requires(src -> src.hasPermissionLevel(2))
						.then(literal("show").then(argument("player", EntityArgumentType.player())
								.executes(ctx -> show(ctx.getSource(), EntityArgumentType.getPlayer(ctx, "player")))))
						.then(literal("reset").then(argument("player", EntityArgumentType.player())
								.executes(AptitudesCommand::adminReset)))
						.then(literal("respec").then(argument("player", EntityArgumentType.player())
								.executes(AptitudesCommand::adminRespec)))
						.then(literal("setlevel").then(argument("player", EntityArgumentType.player())
								.then(argument("skill", word()).suggests(SKILLS)
										.then(argument("level", integer(0))
												.executes(AptitudesCommand::adminSetLevel)))))
						.then(literal("addxp").then(argument("player", EntityArgumentType.player())
								.then(argument("skill", word()).suggests(SKILLS)
										.then(argument("amount", integer(1))
												.executes(AptitudesCommand::adminAddXp)))))
						.then(literal("addpoints").then(argument("player", EntityArgumentType.player())
								.then(argument("amount", integer())
										.executes(AptitudesCommand::adminAddPoints))))
						.then(literal("reload").executes(AptitudesCommand::adminReload)))
				// v41: eventos rotativos (consultar es libre; iniciar y detener exige permiso de administrador).
				.then(literal("event")
						.executes(ctx -> eventStatus(ctx))
						.then(literal("status").executes(ctx -> eventStatus(ctx)))
						.then(literal("stop").requires(src -> src.hasPermissionLevel(2)).executes(ctx -> eventStop(ctx)))
						.then(literal("start").requires(src -> src.hasPermissionLevel(2))
								.then(argument("event", word()).suggests((c, b) -> CommandSource.suggestMatching(
										java.util.Arrays.stream(dev.aptitudes.event.WorldEventKind.values()).map(dev.aptitudes.event.WorldEventKind::id), b))
										.executes(ctx -> eventStart(ctx, getString(ctx, "event"))))))
				// v40: pantalla de configuración (cualquiera puede verla; solo los operadores pueden cambiar valores).
				.then(literal("config").executes(AptitudesCommand::openConfig))
				// V77: localizar y generar las estructuras del mod (son Features: el /locate de vanilla no las conoce).
				.then(literal("locate").requires(src -> src.hasPermissionLevel(2))
						.then(argument("structure", word()).suggests(STRUCTURES)
								.executes(ctx -> locate(ctx, getString(ctx, "structure")))))
				.then(literal("place").requires(src -> src.hasPermissionLevel(2))
						.then(argument("structure", word()).suggests(STRUCTURES)
								.executes(ctx -> placeStructure(ctx, getString(ctx, "structure")))))
				// GEN-1: medición de la generación de las estructuras ya indexadas.
				.then(literal("worldgen").requires(src -> src.hasPermissionLevel(2))
						.then(literal("report").then(argument("radius", integer(16, 100_000))
								.executes(ctx -> worldgenReport(ctx, getInteger(ctx, "radius"))))))
				.then(TutorialCommand.branch())
				.then(SynergyCommand.branch())
				.then(TelemetryCommand.branch()) // V94
				.then(GroundMessageCommand.branch())
				// v34: el Eclipse. Consultar es libre; iniciar y detener exige permiso de administrador.
				.then(literal("eclipse")
						.executes(AptitudesCommand::eclipseStatus)
						.then(literal("status").executes(AptitudesCommand::eclipseStatus))
						.then(literal("next").executes(AptitudesCommand::eclipseStatus))
						.then(literal("start").requires(src -> src.hasPermissionLevel(2))
								.executes(AptitudesCommand::eclipseStart))
						.then(literal("stop").requires(src -> src.hasPermissionLevel(2))
								.executes(AptitudesCommand::eclipseStop))));

		// Alias. Brigadier no ejecuta "executes" de un nodo redirigido sin argumentos,
		// por eso el alias declara su propio executes.
		dispatcher.register(literal("skills")
				.executes(ctx -> show(ctx.getSource(), ctx.getSource().getPlayerOrThrow()))
				.redirect(root));
	}

	// ------------------------------------------------------------- Jugador

	private static int show(ServerCommandSource source, ServerPlayerEntity target) {
		PlayerProgress progress = ProgressManager.get(target);
		ProgressRules rules = ProgressManager.rules();
		source.sendFeedback(() -> Text.translatable("aptitudes.cmd.header", target.getDisplayName())
				.formatted(Formatting.GOLD), false);
		for (Skill s : Skill.values()) {
			int level = progress.getLevel(s);
			source.sendFeedback(() -> Text.translatable("aptitudes.cmd.skill_line",
					Text.translatable(s.translationKey()), level, progress.getXp(s), rules.xpToNext(level)), false);
		}
		for (PlayerAttribute a : PlayerAttribute.values()) {
			source.sendFeedback(() -> Text.translatable("aptitudes.cmd.attribute_line",
					Text.translatable(a.translationKey()), progress.getAllocated(a), rules.maxPointsPerAttribute())
					.formatted(Formatting.AQUA), false);
		}
		source.sendFeedback(() -> Text.translatable("aptitudes.cmd.points",
				ProgressManager.availablePoints(progress)).formatted(Formatting.GREEN), false);
		return 1;
	}

	private static int allocate(CommandContext<ServerCommandSource> ctx, int amount) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		PlayerAttribute attribute = parseAttribute(getString(ctx, "attribute"));
		int assigned = ProgressManager.allocate(player, attribute, amount);
		if (assigned <= 0) {
			ctx.getSource().sendError(Text.translatable("aptitudes.cmd.allocate_fail"));
			return 0;
		}
		ctx.getSource().sendFeedback(() -> Text.translatable("aptitudes.cmd.allocated",
				assigned, Text.translatable(attribute.translationKey())), false);
		return assigned;
	}

	private static int selfRespec(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		if (!Aptitudes.config().allowSelfRespec && !ctx.getSource().hasPermissionLevel(2)) {
			ctx.getSource().sendError(Text.translatable("aptitudes.cmd.respec_disabled"));
			return 0;
		}
		ProgressManager.respec(player);
		ctx.getSource().sendFeedback(() -> Text.translatable("aptitudes.cmd.respec_done"), false);
		return 1;
	}

	// --------------------------------------------------------------- Admin

	private static int adminReset(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
		ProgressManager.reset(player);
		ctx.getSource().sendFeedback(() -> Text.translatable("aptitudes.cmd.reset", player.getDisplayName()), true);
		return 1;
	}

	private static int adminRespec(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
		ProgressManager.respec(player);
		ctx.getSource().sendFeedback(() -> Text.translatable("aptitudes.cmd.respec_done"), true);
		return 1;
	}

	private static int adminSetLevel(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
		Skill skill = parseSkill(getString(ctx, "skill"));
		int level = Math.min(getInteger(ctx, "level"), Aptitudes.config().maxSkillLevel);
		ProgressManager.setLevel(player, skill, level);
		ctx.getSource().sendFeedback(() -> Text.translatable("aptitudes.cmd.setlevel",
				Text.translatable(skill.translationKey()), player.getDisplayName(), level), true);
		return 1;
	}

	private static int adminAddXp(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
		Skill skill = parseSkill(getString(ctx, "skill"));
		int amount = getInteger(ctx, "amount");
		ProgressManager.addXp(player, skill, amount, true); // ignora el filtro de creativo
		ctx.getSource().sendFeedback(() -> Text.translatable("aptitudes.cmd.addxp",
				amount, Text.translatable(skill.translationKey()), player.getDisplayName()), true);
		return 1;
	}

	private static int adminAddPoints(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = EntityArgumentType.getPlayer(ctx, "player");
		int amount = getInteger(ctx, "amount");
		ProgressManager.addBonusPoints(player, amount);
		ctx.getSource().sendFeedback(() -> Text.translatable("aptitudes.cmd.addpoints",
				amount, player.getDisplayName()), true);
		return 1;
	}

	/** Si lo conocido está más lejos de esto (bloques), se busca también en terreno sin explorar. */
	private static final int LOCATE_KNOWN_OK_BLOCKS = 600;

	/**
	 * La fortaleza y el templo solo consultan el índice de estructuras generadas: buscar nuevos candidatos generando chunks
	 * síncronamente podía congelar el servidor. Las estructuras pequeñas conservan la búsqueda activa de V77.
	 * Las coordenadas se pueden pulsar para teletransportarse.
	 */
	private static int locate(CommandContext<ServerCommandSource> ctx, String kind) throws CommandSyntaxException {
		if (!dev.aptitudes.world.StructureLocateRules.isKind(kind)) throw UNKNOWN_STRUCTURE.create(kind);
		ServerCommandSource src = ctx.getSource();
		net.minecraft.server.world.ServerWorld world = src.getWorld();
		int px = (int) src.getPosition().x, pz = (int) src.getPosition().z;
		Text name = Text.translatable("aptitudes.structure." + kind);
		dev.aptitudes.world.StructureIndex.drain(src.getServer());
		var known = dev.aptitudes.world.StructureLocateRules.nearest(dev.aptitudes.world.StructureIndex.get(world).positions(kind), px, pz);
		if (!dev.aptitudes.world.StructureLocateRules.searchable(kind)
				|| !dev.aptitudes.world.StructureLocateRules.shouldSearch(known, LOCATE_KNOWN_OK_BLOCKS)) {
			if (known.isEmpty()) {
				src.sendFeedback(() -> Text.translatable("aptitudes.cmd.locate_none", name, kind).formatted(Formatting.YELLOW), false);
				return 0;
			}
			reportFound(src, name, known.get());
			return known.get().distance();
		}
		String owner = src.getEntity() != null ? src.getEntity().getUuidAsString() : "console";
		src.sendFeedback(() -> Text.translatable("aptitudes.cmd.locate_searching", name).formatted(Formatting.GRAY), false);
		var fallback = known;
		dev.aptitudes.world.StructureSearch.start(owner, world, kind, px, pz,
				hit -> reportFound(src, name, hit),
				blocks -> {
					if (fallback.isPresent()) reportFound(src, name, fallback.get());
					else src.sendFeedback(() -> Text.translatable("aptitudes.cmd.locate_partial", blocks, name).formatted(Formatting.YELLOW), false);
				},
				blocks -> src.sendFeedback(() -> Text.translatable("aptitudes.cmd.locate_progress", blocks).formatted(Formatting.GRAY), false));
		return 1;
	}

	private static void reportFound(ServerCommandSource src, Text name, dev.aptitudes.world.StructureLocateRules.Hit hit) {
		net.minecraft.util.math.BlockPos pos = net.minecraft.util.math.BlockPos.fromLong(hit.pos());
		src.sendFeedback(() -> Text.translatable("aptitudes.cmd.locate_found", name, coordinates(pos), hit.distance()), false);
	}

	/** Coordenadas entre corchetes que teletransportan al pulsarlas (como el /locate de vanilla). */
	private static Text coordinates(net.minecraft.util.math.BlockPos pos) {
		return net.minecraft.text.Texts.bracketed(Text.translatable("chat.coordinates", pos.getX(), pos.getY(), pos.getZ())).styled(s -> s
				.withColor(Formatting.GREEN)
				.withClickEvent(new net.minecraft.text.ClickEvent(net.minecraft.text.ClickEvent.Action.RUN_COMMAND,
						"/tp @s " + pos.getX() + " " + (pos.getY() + 2) + " " + pos.getZ()))
				.withHoverEvent(new net.minecraft.text.HoverEvent(net.minecraft.text.HoverEvent.Action.SHOW_TEXT, Text.translatable("chat.coordinates.tooltip"))));
	}

	/** V77: genera la estructura en un sitio llano cercano al jugador (para probarla sin explorar). */
	private static int placeStructure(CommandContext<ServerCommandSource> ctx, String kind) throws CommandSyntaxException {
		if (!dev.aptitudes.world.StructureLocateRules.isKind(kind)) throw UNKNOWN_STRUCTURE.create(kind);
		ServerCommandSource src = ctx.getSource();
		net.minecraft.server.world.ServerWorld world = src.getWorld();
		var key = net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.CONFIGURED_FEATURE, Aptitudes.id(kind));
		var feature = world.getRegistryManager().get(net.minecraft.registry.RegistryKeys.CONFIGURED_FEATURE).get(key);
		if (feature == null) throw UNKNOWN_STRUCTURE.create(kind);
		final boolean fortress = "three_towers".equals(kind);
		final boolean desertTemple = "custodian_temple".equals(kind);
		final boolean large = fortress || desertTemple;
		final int minRadius = large ? 96 : 24, maxRadius = large ? 192 : 96;
		int bx = (int) src.getPosition().x, bz = (int) src.getPosition().z;
		for (int[] off : dev.aptitudes.world.StructureLocateRules.placementOffsets(large ? 12 : 60, minRadius, maxRadius, world.getTime() ^ bx * 31L ^ bz)) {
			int x = bx + off[0], z = bz + off[1];
			if (!large) world.getChunk(x >> 4, z >> 4);
			int y = large ? 0 : world.getTopY(net.minecraft.world.Heightmap.Type.WORLD_SURFACE_WG, x, z);
			net.minecraft.util.math.BlockPos origin = new net.minecraft.util.math.BlockPos(x, y, z);
			net.minecraft.util.math.BlockPos largeOrigin = fortress
					? dev.aptitudes.world.ThreeTowersFeature.placeAt(world, world.getChunkManager().getChunkGenerator(), x, z)
					: desertTemple ? dev.aptitudes.world.DesertTempleFeature.placeAt(world, world.getChunkManager().getChunkGenerator(), x, z) : null;
			boolean placed = large ? largeOrigin != null
					: feature.generate(world, world.getChunkManager().getChunkGenerator(), world.getRandom(), origin);
			if (placed) {
				dev.aptitudes.world.StructureIndex.drain(src.getServer());
				Text name = Text.translatable("aptitudes.structure." + kind);
				net.minecraft.util.math.BlockPos placedOrigin = large ? largeOrigin : origin;
				src.sendFeedback(() -> Text.translatable("aptitudes.cmd.place_ok", name, coordinates(placedOrigin)), true);
				return 1;
			}
		}
		src.sendFeedback(() -> Text.translatable("aptitudes.cmd.place_fail", maxRadius).formatted(Formatting.RED), false);
		return 0;
	}

	/** GEN-1: recuento, separación y tiempo de colocación de lo ya generado alrededor de la fuente del comando. */
	private static int worldgenReport(CommandContext<ServerCommandSource> ctx, int radius) {
		ServerCommandSource src = ctx.getSource();
		int px = (int) src.getPosition().x, pz = (int) src.getPosition().z;
		dev.aptitudes.world.StructureIndex.drain(src.getServer());
		var index = dev.aptitudes.world.StructureIndex.get(src.getWorld());
		src.sendFeedback(() -> Text.translatable("aptitudes.cmd.worldgen_header", radius, px, pz).formatted(Formatting.GOLD), false);
		int total = 0;
		for (String kind : dev.aptitudes.world.StructureLocateRules.KINDS) {
			var s = dev.aptitudes.world.WorldgenReportRules.summarize(kind, index.positions(kind),
					pos -> index.nanos(kind, pos), px, pz, radius);
			Text name = Text.translatable("aptitudes.structure." + kind);
			total += s.count();
			if (s.count() == 0) {
				src.sendFeedback(() -> Text.translatable("aptitudes.cmd.worldgen_none", name).formatted(Formatting.GRAY), false);
				continue;
			}
			String distance = s.meanNearest().isPresent()
					? String.format(Locale.ROOT, "%.0f", s.meanNearest().getAsDouble()) : "-";
			src.sendFeedback(() -> Text.translatable("aptitudes.cmd.worldgen_line", name, s.count(), distance,
					millis(s.p50()), millis(s.p95()), s.samples()), false);
		}
		src.sendFeedback(() -> Text.translatable("aptitudes.cmd.worldgen_note").formatted(Formatting.GRAY), false);
		return total;
	}

	private static String millis(OptionalLong nanos) {
		return nanos.isPresent() ? String.format(Locale.ROOT, "%.2f", nanos.getAsLong() / 1_000_000.0) : "-";
	}

	private static int adminReload(CommandContext<ServerCommandSource> ctx) {
		Aptitudes.reloadConfig();
		dev.aptitudes.config.ConfigSync.syncAll(ctx.getSource().getServer()); // v40: los clientes ven los valores nuevos
		ProgressManager.refreshAll(ctx.getSource().getServer());
		ctx.getSource().getServer().getPlayerManager().getPlayerList().forEach(dev.aptitudes.role.RoleManager::refresh);
		ctx.getSource().sendFeedback(() -> Text.translatable("aptitudes.cmd.reload"), true);
		return 1;
	}

	// ------------------------------------------------------------- Parsing

	private static Skill parseSkill(String key) throws CommandSyntaxException {
		return Skill.byKey(key).orElseThrow(() -> UNKNOWN_SKILL.create(key));
	}

	private static PlayerAttribute parseAttribute(String key) throws CommandSyntaxException {
		return PlayerAttribute.byKey(key).orElseThrow(() -> UNKNOWN_ATTRIBUTE.create(key));
	}

	// ------------------------------------------------------------------ Eclipse (v34)

	private static int eclipseStatus(CommandContext<ServerCommandSource> ctx) {
		ctx.getSource().sendFeedback(() -> dev.aptitudes.event.EclipseManager.status(ctx.getSource().getServer()), false);
		return 1;
	}

	private static int eclipseStart(CommandContext<ServerCommandSource> ctx) {
		if (!dev.aptitudes.event.EclipseManager.forceStart(ctx.getSource().getServer())) {
			ctx.getSource().sendError(Text.translatable("eclipse.aptitudes.command.already_active"));
			return 0;
		}
		ctx.getSource().sendFeedback(() -> Text.translatable("eclipse.aptitudes.command.started"), true);
		return 1;
	}

	private static int eclipseStop(CommandContext<ServerCommandSource> ctx) {
		if (!dev.aptitudes.event.EclipseManager.forceStop(ctx.getSource().getServer())) {
			ctx.getSource().sendError(Text.translatable("eclipse.aptitudes.command.not_active"));
			return 0;
		}
		ctx.getSource().sendFeedback(() -> Text.translatable("eclipse.aptitudes.command.stopped"), true);
		return 1;
	}

	private static int openConfig(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
		ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
		dev.aptitudes.config.ConfigSync.sync(player);
		if (net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player, dev.aptitudes.network.OpenConfigPayload.ID)) {
			net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new dev.aptitudes.network.OpenConfigPayload());
		}
		return 1;
	}

	// ------------------------------------------------------------------ Eventos rotativos (v41)

	private static int eventStatus(CommandContext<ServerCommandSource> ctx) {
		ctx.getSource().sendFeedback(() -> dev.aptitudes.event.WorldEventManager.status(ctx.getSource().getServer()), false);
		return 1;
	}

	private static int eventStart(CommandContext<ServerCommandSource> ctx, String id) {
		dev.aptitudes.event.WorldEventKind kind = dev.aptitudes.event.WorldEventKind.byId(id);
		if (kind == null) {
			ctx.getSource().sendError(Text.translatable("event.aptitudes.command.unknown", id));
			return 0;
		}
		if (!dev.aptitudes.event.WorldEventManager.forceStart(ctx.getSource().getServer(), kind)) {
			ctx.getSource().sendError(Text.translatable("event.aptitudes.command.busy"));
			return 0;
		}
		ctx.getSource().sendFeedback(() -> Text.translatable("event.aptitudes.command.started",
				Text.translatable("event.aptitudes." + kind.id() + ".name")), true);
		return 1;
	}

	private static int eventStop(CommandContext<ServerCommandSource> ctx) {
		if (!dev.aptitudes.event.WorldEventManager.forceStop(ctx.getSource().getServer())) {
			ctx.getSource().sendError(Text.translatable("event.aptitudes.command.none"));
			return 0;
		}
		ctx.getSource().sendFeedback(() -> Text.translatable("event.aptitudes.command.stopped"), true);
		return 1;
	}
}
