package dev.aptitudes.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.aptitudes.world.StructureSkinRules.Skin;
import dev.aptitudes.world.StructureSkinRules.Tags;
import org.junit.jupiter.api.Test;

class StructureSkinRulesTest {
	@Test
	void desertAndMesaAreDifferentSkins() {
		assertEquals(Skin.DESIERTO, StructureSkinRules.skin("minecraft:desert"));
		for (String id : new String[] {"minecraft:badlands", "minecraft:eroded_badlands", "minecraft:wooded_badlands"}) {
			assertEquals(Skin.MESA, StructureSkinRules.skin(id), id);
		}
	}

	@Test
	void snowyBiomesUseSnow() {
		for (String id : new String[] {"minecraft:snowy_plains", "minecraft:snowy_taiga", "minecraft:snowy_slopes", "minecraft:snowy_beach", "minecraft:grove",
				"minecraft:frozen_peaks", "minecraft:jagged_peaks", "minecraft:ice_spikes", "minecraft:frozen_river"}) {
			assertEquals(Skin.NIEVE, StructureSkinRules.skin(id), id);
		}
	}

	@Test
	void swampsUseSwamp() {
		assertEquals(Skin.PANTANO, StructureSkinRules.skin("minecraft:swamp"));
		assertEquals(Skin.PANTANO, StructureSkinRules.skin("minecraft:mangrove_swamp"));
	}

	@Test
	void everythingElseIsTemperate() {
		for (String id : new String[] {"minecraft:plains", "minecraft:forest", "minecraft:birch_forest", "minecraft:jungle", "minecraft:savanna", "minecraft:meadow",
				"minecraft:taiga", "minecraft:cherry_grove", "minecraft:ocean", "minecraft:the_void", "", null}) {
			assertEquals(Skin.TEMPLADA, StructureSkinRules.skin(id), String.valueOf(id));
		}
	}

	@Test
	void idHandlingIsRobust() {
		assertEquals(Skin.DESIERTO, StructureSkinRules.skin("desert"), "sin espacio de nombres");
		assertEquals(Skin.DESIERTO, StructureSkinRules.skin("MINECRAFT:Desert"), "no distingue mayúsculas");
		assertEquals(Skin.TEMPLADA, StructureSkinRules.skin("othermod:desert"), "otro espacio de nombres sin etiquetas");
	}

	@Test
	void modBiomesFollowTheirTags() {
		assertEquals(Skin.DESIERTO, StructureSkinRules.skin("terralith:sandstone_valley", new Tags(true, false, false, false)));
		assertEquals(Skin.MESA, StructureSkinRules.skin("terralith:red_oasis", new Tags(false, true, false, false)));
		assertEquals(Skin.NIEVE, StructureSkinRules.skin("terralith:glacial_chasm", new Tags(false, false, true, false)));
		assertEquals(Skin.PANTANO, StructureSkinRules.skin("terralith:bog", new Tags(false, false, false, true)));
		assertEquals(Skin.TEMPLADA, StructureSkinRules.skin("terralith:alpine_grove", Tags.NONE));
		assertEquals(Skin.TEMPLADA, StructureSkinRules.skin("terralith:alpine_grove", null));
	}

	@Test
	void tagPriorityAndVanillaIdWins() {
		assertEquals(Skin.MESA, StructureSkinRules.skin("x:y", new Tags(true, true, true, true)), "mesa antes que desierto, nieve y pantano");
		assertEquals(Skin.DESIERTO, StructureSkinRules.skin("x:y", new Tags(true, false, true, true)));
		assertEquals(Skin.NIEVE, StructureSkinRules.skin("x:y", new Tags(false, false, true, true)));
		assertEquals(Skin.PANTANO, StructureSkinRules.skin("minecraft:swamp", new Tags(true, false, false, false)), "el id de vanilla manda sobre las etiquetas");
	}
}
