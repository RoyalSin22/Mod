package dev.aptitudes.logic;

import dev.aptitudes.logic.GatherRules.Harvest;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** FIX-08: colocar y romper en bucle no completa las pruebas de Herbolista (500) ni de Druida (300). */
class GatherRulesTest {
	private static final UUID PLAYER = new UUID(0, 1);
	private static final String WORLD = "minecraft:overworld";

	@Test
	void grownWinsOverTheFlowerTag() {
		assertEquals(Harvest.GROWN, GatherRules.classify(true, true)); // antorcha brillante madura
		assertEquals(Harvest.GROWN, GatherRules.classify(true, false));
		assertEquals(Harvest.FLOWER, GatherRules.classify(false, true));
		assertEquals(Harvest.NONE, GatherRules.classify(false, false));
	}

	@Test
	void matureCropsAreNeverPenalized() {
		assertFalse(GatherRules.diminishes(Harvest.GROWN));
		assertTrue(GatherRules.harvestCounts(Harvest.GROWN, false));
		// Una marca vieja en esa posición tampoco puede quitarle la prueba.
		assertTrue(GatherRules.harvestCounts(Harvest.GROWN, true));
	}

	@Test
	void onlyFlowersNobodyPlacedCount() {
		assertTrue(GatherRules.diminishes(Harvest.FLOWER));
		assertTrue(GatherRules.harvestCounts(Harvest.FLOWER, false));
		assertFalse(GatherRules.harvestCounts(Harvest.FLOWER, true));
		assertFalse(GatherRules.harvestCounts(Harvest.NONE, false));
	}

	@Test
	void flowerLoopGivesOneTrialPointAndLittleXp() {
		PlacedBlockLog log = new PlacedBlockLog(100);
		XpDiminishing diminishing = new XpDiminishing();
		int trial = 0;
		int xp = 0;
		for (int i = 0; i < 500; i++) { // la primera flor es natural; las demás, la misma recolocada (2 por segundo)
			boolean placed = log.consume(WORLD, 7L);
			if (GatherRules.harvestCounts(Harvest.FLOWER, placed)) trial++;
			xp += diminishing.scale(PLAYER, "herbalist/flower", 2, i * 10L, 1200, 20, 0.1);
			log.mark(WORLD, 7L);
		}
		assertEquals(1, trial);
		assertTrue(xp < 200, "XP del bucle: " + xp); // sin freno serían 1000
	}

	@Test
	void replantingCountsAgainOnlyAfterFellingTheTree() {
		PlacedBlockLog planted = new PlacedBlockLog(100);
		int trial = 0;
		for (int i = 0; i < 300; i++) if (planted.markNew(WORLD, i % 2)) trial++; // alternar dos huecos tampoco vale
		assertEquals(2, trial);
		planted.consume(WORLD, 0L); // el árbol creció y se taló
		assertTrue(planted.markNew(WORLD, 0L));
		assertFalse(planted.markNew(WORLD, 1L));
	}
}
