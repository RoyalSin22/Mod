package dev.aptitudes.dungeon;

import dev.aptitudes.dungeon.CampLayout.Kind;
import java.util.Locale;

/** Materiales vanilla de campamento. Los mismos perfiles se usan para generar y exportar. */
public enum CampMaterials {
	PLAINS("oak", "packed_mud", "gravel", "andesite", "coarse_dirt", "cobblestone", "light_gray", "gray"),
	BIRCH("birch", "packed_mud", "gravel", "andesite", "rooted_dirt", "cobblestone", "light_gray", "white"),
	TAIGA("spruce", "coarse_dirt", "gravel", "andesite", "podzol", "cobblestone", "brown", "gray"),
	JUNGLE("jungle", "packed_mud", "gravel", "mossy_cobblestone", "rooted_dirt", "mossy_cobblestone", "brown", "light_gray"),
	SWAMP("mangrove", "packed_mud", "gravel", "mossy_cobblestone", "rooted_dirt", "mossy_cobblestone", "gray", "brown"),
	SAVANNA("acacia", "packed_mud", "gravel", "andesite", "coarse_dirt", "cobblestone", "light_gray", "brown"),
	DESERT("acacia", "smooth_sandstone", "sandstone", "cut_sandstone", "sandstone", "sandstone", "white", "light_gray"),
	BADLANDS("acacia", "terracotta", "orange_terracotta", "red_sandstone", "red_terracotta", "red_sandstone", "brown", "light_gray"),
	SNOW("spruce", "coarse_dirt", "gravel", "andesite", "podzol", "cobblestone", "white", "light_gray");

	public final String compact, gravel, stone, shoulder, footing, canvas, patch;
	private final String wood;

	CampMaterials(String wood, String compact, String gravel, String stone, String shoulder, String footing,
			String canvas, String patch) {
		this.wood = wood;
		this.compact = compact;
		this.gravel = gravel;
		this.stone = stone;
		this.shoulder = shoulder;
		this.footing = footing;
		this.canvas = canvas + "_wool";
		this.patch = patch + "_wool";
	}

	public String planks() { return wood + "_planks"; }
	public String slab() { return wood + "_slab"; }
	public String stairs() { return wood + "_stairs"; }
	public String timber() { return "stripped_" + wood + "_log"; }

	public enum Grain { NONE, X, Z }

	public record StashCover(String block, Grain grain) {
		public String schematicState() {
			String id = "minecraft:" + block;
			return grain == Grain.NONE ? id : id + "[axis=" + grain.name().toLowerCase(Locale.ROOT) + "]";
		}
	}

	public StashCover stashCover(Kind kind) {
		return switch (kind) {
			case HUNTER -> new StashCover("hay_block", Grain.X);
			case WARLOCK -> new StashCover(timber(), Grain.Z);
			case BANDIT -> new StashCover(this == DESERT ? "cut_sandstone"
					: this == BADLANDS ? "cut_red_sandstone" : "mossy_cobblestone", Grain.NONE);
			case RAIDED_MERCHANT -> new StashCover("brown_wool", Grain.NONE);
			case DESERTER -> new StashCover(timber(), Grain.X);
			case VEIL_CULTIST -> new StashCover("chiseled_deepslate", Grain.NONE);
			case RELIC_SEEKER -> new StashCover(this == DESERT ? "terracotta"
					: this == BADLANDS ? "brown_terracotta" : "packed_mud", Grain.NONE);
		};
	}

	public static String accent(Kind kind) {
		return switch (kind) {
			case HUNTER -> "green_wool";
			case WARLOCK -> "purple_wool";
			case BANDIT -> "red_wool";
			case RAIDED_MERCHANT -> "yellow_wool";
			case DESERTER -> "gray_wool";
			case VEIL_CULTIST -> "black_wool";
			case RELIC_SEEKER -> "brown_wool";
		};
	}
}
