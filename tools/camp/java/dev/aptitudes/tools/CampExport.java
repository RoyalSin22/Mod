package dev.aptitudes.tools;

import dev.aptitudes.dungeon.CampLayout;
import dev.aptitudes.dungeon.CampLayout.Cell;
import dev.aptitudes.dungeon.CampLayout.Kind;
import dev.aptitudes.dungeon.CampLayout.Shape;
import dev.aptitudes.dungeon.CampMaterials;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.GZIPOutputStream;
import javax.imageio.ImageIO;

/** Exporta las 28 variantes de CampLayout para revisión en WorldEdit; el plano Java sigue siendo la fuente. */
public final class CampExport {
	private static final int SIZE = CampLayout.R * 2 + 1;
	private static final int HEIGHT = CampLayout.TOP - CampLayout.BOTTOM + 1;
	private static final long PREVIEW_SEED = 75L;

	private CampExport() {}

	public static void main(String[] args) throws IOException {
		Path directory = Path.of(args.length == 0 ? "build/camps" : args[0]);
		Files.createDirectories(directory);
		Path plans = Files.createDirectories(directory.resolve("planos"));
		for (Shape shape : Shape.values()) for (Kind kind : Kind.values()) {
			String name = "camp_" + shape.name().toLowerCase(Locale.ROOT) + "_" + kind.name().toLowerCase(Locale.ROOT);
			var plan = new CampLayout(shape, kind, PREVIEW_SEED);
			export(directory.resolve(name + ".schem"), plan, CampMaterials.PLAINS);
			CampSections.write(plans.resolve(name + ".md"), plan);
		}
		Path samples = Files.createDirectories(directory.resolve("materiales"));
		CampLayout road = new CampLayout(Shape.ROAD, Kind.HUNTER, PREVIEW_SEED);
		for (CampMaterials materials : CampMaterials.values()) {
			export(samples.resolve(materials.name().toLowerCase(Locale.ROOT) + ".schem"), road, materials);
		}
		renderPlan(directory.resolve("camp_open_perimeter.png"), false);
		renderPlan(directory.resolve("camp_lights.png"), true);
		CampScenePreview.write(directory.resolve("camp_scenes.png"), PREVIEW_SEED);
		System.out.println("Exportados 28 campamentos de " + SIZE + "x" + HEIGHT + "x" + SIZE + " en " + directory.toAbsolutePath());
	}

	/** Planta de revisión de los accesos y las posiciones de las luces. */
	private static void renderPlan(Path file, boolean showLights) throws IOException {
		final int tile = 10, panel = 340, row = 365, margin = 24;
		BufferedImage image = new BufferedImage(panel * 2, row * 2, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(new Color(25, 32, 29)); g.fillRect(0, 0, image.getWidth(), image.getHeight());
		int index = 0;
		for (Shape shape : Shape.values()) {
			Kind kind = showLights ? switch (shape) {
				case CIRCLE -> Kind.HUNTER;
				case PALISADE -> Kind.WARLOCK;
				case ROAD -> Kind.RAIDED_MERCHANT;
				case TERRACE -> Kind.VEIL_CULTIST;
			} : Kind.HUNTER;
			CampLayout layout = new CampLayout(shape, kind, PREVIEW_SEED);
			int left = (index % 2) * panel + margin, top = (index / 2) * row + 36;
			g.setColor(new Color(240, 232, 209)); g.setFont(new Font("SansSerif", Font.BOLD, 16));
			String title = showLights ? switch (shape) {
				case CIRCLE -> "Círculo · cazadores";
				case PALISADE -> "Fortín · brujos";
				case ROAD -> "Camino · mercaderes";
				case TERRACE -> "Terraza · cultistas";
			} : switch (shape) {
				case CIRCLE -> "Círculo · plaza de la fogata";
				case PALISADE -> "Fortín · patio y vigía";
				case ROAD -> "Camino · paso de carros";
				case TERRACE -> "Terraza · patio y mirador";
			};
			g.drawString(title, left, top - 12);
			for (int z = -CampLayout.R; z <= CampLayout.R; z++) for (int x = -CampLayout.R; x <= CampLayout.R; x++) {
				int level = layout.elevation(x, z);
				Cell visible = layout.cell(x, level - 1, z);
				int visibleY = level - 1;
				for (int y = CampLayout.BOTTOM; y <= CampLayout.TOP; y++) {
					Cell c = layout.cell(x, y, z);
					if (c != null && c != Cell.AIR) {
						visible = c;
						visibleY = y;
					}
				}
				Color color = planColor(visible);
				boolean canvas = visible == Cell.TENT || visible == Cell.TENT_CANVAS || visible == Cell.TENT_PATCH;
				if (canvas || level > 0 && visible == Cell.FLOOR) {
					int lift = canvas ? Math.max(0, visibleY - level) * 7 : 20;
					color = new Color(color.getRed() + lift, color.getGreen() + lift, color.getBlue() + lift);
				}
				g.setColor(showLights ? color.darker().darker() : color);
				g.fillRect(left + (x + CampLayout.R) * tile, top + (z + CampLayout.R) * tile, tile, tile);
			}
			if (showLights) drawLights(g, layout, left, top, tile);
			g.setColor(new Color(122, 205, 209)); g.setStroke(new BasicStroke(2));
			for (int[] exit : new int[][] {{0, 14}, {-14, 0}, {14, 0}}) {
				int px = left + (exit[0] + CampLayout.R) * tile + tile / 2;
				int pz = top + (exit[1] + CampLayout.R) * tile + tile / 2;
				g.drawOval(px - 5, pz - 5, 10, 10);
			}
			g.setColor(new Color(240, 232, 209)); g.setFont(new Font("SansSerif", Font.PLAIN, 12));
			String legend = showLights ? "Oro: farol o fuego · turquesa: farol de almas"
					: "Círculos azules: acceso sur y salidas laterales";
			g.drawString(legend, left, top + SIZE * tile + 17);
			index++;
		}
		g.dispose();
		ImageIO.write(image, "png", file.toFile());
	}

	private static void drawLights(Graphics2D g, CampLayout layout, int left, int top, int tile) {
		for (int x = -CampLayout.R; x <= CampLayout.R; x++) for (int z = -CampLayout.R; z <= CampLayout.R; z++) {
			for (int y = 0; y <= CampLayout.TOP; y++) {
				Cell cell = layout.cell(x, y, z);
				if (cell == null) continue;
				Color glow = switch (cell) {
					case CAMPFIRE, LANTERN, HANGING_LANTERN, CANDLE -> new Color(255, 205, 112);
					case SOUL_LANTERN -> new Color(114, 240, 211);
					default -> null;
				};
				if (glow == null) continue;
				int px = left + (x + CampLayout.R) * tile + tile / 2;
				int pz = top + (z + CampLayout.R) * tile + tile / 2;
				g.setColor(glow);
				g.fillOval(px - 4, pz - 4, 8, 8);
			}
		}
	}

	private static Color planColor(Cell cell) {
		if (cell == null || cell == Cell.AIR) return new Color(70, 89, 60);
		return switch (cell) {
			case PATH -> new Color(152, 123, 92);
			case PATH_GRAVEL -> new Color(157, 147, 134);
			case PATH_STONE -> new Color(147, 146, 139);
			case PATH_EDGE -> new Color(106, 87, 63);
			case NATURAL_GROUND -> new Color(76, 95, 58);
			case FLOOR -> new Color(116, 102, 79);
			case FOUNDATION, WALL, RAMPART, BARRICADE, STAIR, STAIR_EAST, STAIR_WEST, STONEWORK, TENT_FOOTING ->
				new Color(127, 129, 121);
			case WOOD, TENT_FLOOR, TENT_SILL, WAGON_DECK, BENCH_NORTH, BENCH_SOUTH, BEAM_X -> new Color(120, 80, 49);
			case TENT, WOOL -> new Color(77, 114, 71);
			case TENT_CANVAS -> new Color(160, 151, 130);
			case TENT_PATCH -> new Color(116, 110, 99);
			case POST, WAGON_WHEEL -> new Color(65, 45, 31);
			case CAMPFIRE, LANTERN, HANGING_LANTERN, CANDLE -> new Color(234, 160, 63);
			case SOUL_LANTERN -> new Color(99, 194, 194);
			case CHEST, HIDDEN_CHEST, STASH_COVER, CARGO, HAY, SUPPLY_TRAY, INGREDIENT_SHELF -> new Color(181, 131, 59);
			case COLD_CAMPFIRE -> new Color(94, 79, 69);
			case POTTED_MUSHROOM, OFFERING_POT -> new Color(163, 69, 49);
			default -> new Color(143, 130, 104);
		};
	}

	private static void export(Path file, CampLayout layout, CampMaterials materials) throws IOException {
		Map<String, Integer> palette = new LinkedHashMap<>();
		ByteArrayOutputStream blocks = new ByteArrayOutputStream(SIZE * SIZE * HEIGHT);
		for (int y = CampLayout.BOTTOM; y <= CampLayout.TOP; y++) {
			for (int z = -CampLayout.R; z <= CampLayout.R; z++) {
				for (int x = -CampLayout.R; x <= CampLayout.R; x++) {
					String state = state(layout, materials, x, y, z);
					int index = palette.computeIfAbsent(state, ignored -> palette.size());
					writeVarInt(blocks, index);
				}
			}
		}
		try (OutputStream fileStream = Files.newOutputStream(file);
				DataOutputStream out = new DataOutputStream(new GZIPOutputStream(fileStream))) {
			compound(out, "");
			compound(out, "Schematic");
			integer(out, "Version", 3);
			integer(out, "DataVersion", 3955);
			shortValue(out, "Width", SIZE);
			shortValue(out, "Height", HEIGHT);
			shortValue(out, "Length", SIZE);
			out.writeByte(11); out.writeUTF("Offset"); out.writeInt(3);
			out.writeInt(-CampLayout.R); out.writeInt(CampLayout.BOTTOM); out.writeInt(-CampLayout.R);
			compound(out, "Blocks");
			compound(out, "Palette");
			for (var entry : palette.entrySet()) integer(out, entry.getKey(), entry.getValue());
			out.writeByte(0);
			out.writeByte(7); out.writeUTF("Data"); out.writeInt(blocks.size()); blocks.writeTo(out);
			out.writeByte(9); out.writeUTF("BlockEntities"); out.writeByte(10); out.writeInt(0);
			out.writeByte(0); out.writeByte(0); out.writeByte(0);
		}
	}

	static String state(CampLayout layout, CampMaterials materials, int x, int y, int z) {
		Cell cell = layout.cell(x, y, z);
		if (cell == null) return "minecraft:air";
		return switch (cell) {
			case AIR, RUBBLE -> "minecraft:air";
			case FLOOR, PATH_EDGE -> "minecraft:" + materials.shoulder;
			case NATURAL_GROUND -> switch (materials) {
				case DESERT -> "minecraft:sand";
				case BADLANDS -> "minecraft:red_sand";
				case TAIGA -> "minecraft:podzol";
				case SNOW -> "minecraft:snow_block";
				default -> "minecraft:grass_block";
			};
			case FOUNDATION -> "minecraft:" + materials.footing;
			case BARRICADE, STONEWORK -> "minecraft:stone_bricks";
			case WALL, WOOD, TENT_FLOOR -> "minecraft:" + materials.planks();
			case STAIR -> "minecraft:stone_brick_stairs[facing=north]";
			case STAIR_EAST -> "minecraft:stone_brick_stairs[facing=east]";
			case STAIR_WEST -> "minecraft:stone_brick_stairs[facing=west]";
			case WOOL, TENT -> "minecraft:" + CampMaterials.accent(layout.kind());
			case TENT_CANVAS -> "minecraft:" + materials.canvas;
			case TENT_PATCH -> "minecraft:" + materials.patch;
			case TENT_FOOTING -> "minecraft:" + materials.footing;
			case RAMPART -> "minecraft:chiseled_stone_bricks";
			case LADDER -> "minecraft:ladder[facing=south]";
			case CAMPFIRE -> "minecraft:campfire";
			case COLD_CAMPFIRE -> "minecraft:campfire[lit=false]";
			case ALTAR -> "minecraft:crying_obsidian";
			case CAULDRON -> "minecraft:cauldron";
			case WORKBENCH -> "minecraft:crafting_table";
			case CARGO -> "minecraft:barrel";
			case CHEST, HIDDEN_CHEST -> "minecraft:chest";
			case STASH_COVER -> materials.stashCover(layout.kind()).schematicState();
			case LANTERN -> "minecraft:lantern";
			case HANGING_LANTERN -> "minecraft:lantern[hanging=true]";
			case TARGET -> "minecraft:target";
			case SMOKER -> "minecraft:smoker[facing=south]";
			case BREWING -> "minecraft:brewing_stand";
			case CAGE -> "minecraft:iron_bars[north=%s,east=%s,south=%s,west=%s]".formatted(
					layout.cageAt(x, y, z - 1), layout.cageAt(x + 1, y, z),
					layout.cageAt(x, y, z + 1), layout.cageAt(x - 1, y, z));
			case CANDLE -> "minecraft:candle[candles=2,lit=true]";
			case ARMORY -> "minecraft:smithing_table";
			case PATH -> "minecraft:" + materials.compact;
			case PATH_GRAVEL -> "minecraft:" + materials.gravel;
			case PATH_STONE -> "minecraft:" + materials.stone;
			case POST -> "minecraft:" + materials.timber();
			case BENCH_NORTH -> "minecraft:" + materials.stairs() + "[facing=north]";
			case BENCH_SOUTH -> "minecraft:" + materials.stairs() + "[facing=south]";
			case SUPPLY_TRAY -> "minecraft:composter";
			case INGREDIENT_SHELF -> "minecraft:chiseled_bookshelf[facing=south]";
			case POTTED_MUSHROOM -> "minecraft:potted_red_mushroom";
			case OFFERING_POT -> "minecraft:flower_pot";
			case HAY -> "minecraft:hay_block";
			case BANNER -> "minecraft:black_banner";
			case CARTOGRAPHY -> "minecraft:cartography_table";
			case BEDROLL -> "minecraft:gray_carpet";
			case WAGON_DECK, TENT_SILL -> "minecraft:" + materials.slab() + "[type=top]";
			case WAGON_WHEEL -> "minecraft:blackstone_wall";
			case BEAM_X -> "minecraft:" + materials.timber() + "[axis=x]";
			case DRYING_HIDE -> "minecraft:brown_wool";
			case FLETCHING -> "minecraft:fletching_table";
			case BLAST_FURNACE -> "minecraft:blast_furnace[facing=south]";
			case FLUE -> "minecraft:cobblestone_wall";
			case DAMAGED_ANVIL -> "minecraft:damaged_anvil";
			case RITUAL_TILE -> "minecraft:polished_deepslate";
			case SOUL_LANTERN -> "minecraft:soul_lantern";
			case EXPOSED_BONE -> "minecraft:bone_block[axis=x]";
		};
	}

	private static void writeVarInt(ByteArrayOutputStream out, int value) {
		while ((value & ~0x7f) != 0) { out.write((value & 0x7f) | 0x80); value >>>= 7; }
		out.write(value);
	}
	private static void compound(DataOutputStream out, String name) throws IOException { out.writeByte(10); out.writeUTF(name); }
	private static void integer(DataOutputStream out, String name, int value) throws IOException { out.writeByte(3); out.writeUTF(name); out.writeInt(value); }
	private static void shortValue(DataOutputStream out, String name, int value) throws IOException { out.writeByte(2); out.writeUTF(name); out.writeShort(value); }
}
