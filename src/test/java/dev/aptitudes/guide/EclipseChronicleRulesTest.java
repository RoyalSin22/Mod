package dev.aptitudes.guide;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** 2026-12-09: la crónica del Eclipse se anota con el Damnorath y con el Astrolabio; el sacrificio, solo con el Damnorath. */
class EclipseChronicleRulesTest {
	private static boolean shown(LoreState state, String entryId) {
		return LoreCatalog.unlocked(LoreCatalog.byId(entryId), state::isUnlocked);
	}

	@Test void theAstrolabeRevealsTheChronicleButNotTheSacrifice() {
		LoreState state = new LoreState().unlockAll(LoreRules.unlocksOnEclipseStart(false));
		assertTrue(shown(state, "event.eclipse_chronicle"));
		assertFalse(shown(state, "event.current_eclipse"), "«La llama consumió la reliquia» exige el Damnorath");
		assertFalse(shown(state, "event.first_eclipse"));
	}

	@Test void theDamnorathRevealsTheChronicleAndTheSacrifice() {
		LoreState state = new LoreState().unlockAll(LoreRules.unlocksOnEclipseStart(true));
		assertTrue(shown(state, "event.eclipse_chronicle"));
		assertTrue(shown(state, "event.current_eclipse"));
		assertTrue(shown(state, "event.first_eclipse"));
	}

	@Test void playersWhoAlreadyHadTheChronicleKeepItAfterTheMigration() {
		LoreState old = new LoreState().unlockAll(Set.of(LoreRules.LORE_ECLIPSE_SACRIFICE));
		assertFalse(shown(old, "event.eclipse_chronicle"), "sin migrar, la crónica se perdería");
		LoreState migrated = old.unlockAll(LoreRules.migrateOnJoin(old::isUnlocked));
		assertTrue(shown(migrated, "event.eclipse_chronicle"));
		assertTrue(LoreRules.migrateOnJoin(migrated::isUnlocked).isEmpty(), "la migración solo actúa una vez");
	}

	@Test void theMigrationGrantsNothingToNewPlayers() {
		assertTrue(LoreRules.migrateOnJoin(id -> false).isEmpty());
		assertTrue(LoreRules.migrateOnJoin(LoreRules.LORE_ECLIPSE_WITNESSED::equals).isEmpty());
	}

	@Test void theNewIdIsValidAndKeepsTheOldOne() {
		assertTrue(LoreRules.isValidLoreId(LoreRules.LORE_ECLIPSE_WITNESSED));
		assertEquals("eclipse_witnessed_lore", LoreRules.LORE_ECLIPSE_WITNESSED);
		assertEquals("eclipse_sacrifice_lore", LoreRules.LORE_ECLIPSE_SACRIFICE, "id guardado en los mundos: no se renombra");
	}
}
