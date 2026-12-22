package dev.aptitudes.guide;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** LOR-2 (2026-12-16): cada hook de las Tres Torres y de los campamentos revela exactamente su entrada. */
class TowerCampLoreRulesTest {
	private static boolean shown(String entryId, LoreState state) {
		return LoreCatalog.unlocked(LoreCatalog.byId(entryId), state::isUnlocked);
	}

	@Test void theColossusRevealsTheMarshalOnly() {
		LoreState state = new LoreState().unlockAll(LoreRules.unlocksOnColossusFallen());
		assertTrue(shown("tower.marshal", state));
		assertFalse(shown("tower.faceless_vassals", state));
		assertFalse(shown("camp.raiders", state));
	}

	@Test void aVassalRevealsTheVassalsOnly() {
		LoreState state = new LoreState().unlockAll(LoreRules.unlocksOnVassalFallen());
		assertTrue(shown("tower.faceless_vassals", state));
		assertFalse(shown("tower.marshal", state));
	}

	@Test void aCampChampionRevealsTheCampsOnly() {
		LoreState state = new LoreState().unlockAll(LoreRules.unlocksOnCampChampionDefeated());
		assertTrue(shown("camp.raiders", state));
		assertFalse(shown("tower.marshal", state));
	}

	@Test void theNewIdsAreValidAndDistinctFromTheOldOnes() {
		for (String id : new String[] {LoreRules.LORE_MARSHAL_FALLEN, LoreRules.LORE_VASSAL_FALLEN, LoreRules.LORE_CAMP_CHAMPION_DEFEATED}) {
			assertTrue(LoreRules.isValidLoreId(id), id);
		}
		assertEquals(3, java.util.Set.of(LoreRules.LORE_MARSHAL_FALLEN, LoreRules.LORE_VASSAL_FALLEN, LoreRules.LORE_CAMP_CHAMPION_DEFEATED).size());
	}

	@Test void theNewEntriesExistInTheCatalog() {
		assertNotNull(LoreCatalog.byId("tower.marshal"));
		assertNotNull(LoreCatalog.byId("tower.faceless_vassals"));
		assertNotNull(LoreCatalog.byId("camp.raiders"));
	}
}
