package dev.aptitudes.guide;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** V71 (T7b): el catálogo de Crónicas es coherente con los desbloqueos y con los textos de los idiomas. */
class LoreCatalogTest {
	private static final List<String> LOCALES = List.of("en_us", "es_es", "es_mx", "pt_br", "fr_fr", "de_de");

	@Test void idsAreUniqueAndSourcesAreRealUnlocks() {
		Set<String> ids = new HashSet<>();
		for (LoreCatalog.Entry e : LoreCatalog.ENTRIES) {
			assertTrue(ids.add(e.id()), "repetida " + e.id());
			assertTrue(e.source().equals(LoreCatalog.STARTER) || e.source().equals(LoreCatalog.NEVER)
					|| LoreRules.isValidLoreId(e.source()), "fuente desconocida " + e.source() + " en " + e.id());
		}
		assertEquals(21, LoreCatalog.total(), "LOR-2 añade tres entradas: Tres Torres y campamentos");
	}

	@Test void everyUnlockOfTheGameRevealsAtLeastOneEntry() {
		for (String unlock : LoreRules.validLoreIds()) {
			if (unlock.equals(LoreRules.MARKER_ECLIPSE_SURVIVED)) continue; // marca interna: no revela entradas por sí sola
			assertTrue(LoreCatalog.ENTRIES.stream().anyMatch(e -> e.source().equals(unlock)), "sin entradas: " + unlock);
		}
	}

	@Test void starterEntriesAreAlwaysVisibleAndNeverOnesNeverAre() {
		assertEquals(3, LoreCatalog.unlockedCount(id -> false));
		assertFalse(LoreCatalog.unlocked(LoreCatalog.byId("arc2.unfinished_oath"), id -> false));
		assertTrue(LoreCatalog.unlocked(LoreCatalog.byId("arc2.unfinished_oath"), LoreRules.LORE_UNFINISHED_OATH::equals));
		assertFalse(LoreCatalog.unlocked(new LoreCatalog.Entry("x", LoreCatalog.Kind.LORE, LoreCatalog.NEVER), id -> true));
		assertTrue(LoreCatalog.unlocked(LoreCatalog.byId("cosmology.essence_within"), id -> false));
	}

	@Test void aSourceRevealsExactlyItsEntries() {
		Set<String> has = Set.of(LoreRules.LORE_CRYPT_CLEARED);
		Set<String> shown = new HashSet<>();
		for (LoreCatalog.Entry e : LoreCatalog.ENTRIES) if (LoreCatalog.unlocked(e, has::contains) && !e.source().isEmpty()) shown.add(e.id());
		assertEquals(Set.of("chronology.council_three_ways", "faction.concordance", "cosmology.veil_frontier", "faction.permanence"), shown);
	}

	@Test void everyEntryHasTitleAndBodyInEveryLanguage() throws IOException {
		for (String locale : LOCALES) {
			JsonObject lang = JsonParser.parseString(Files.readString(
					Path.of("src/main/resources/assets/aptitudes/lang/" + locale + ".json"), StandardCharsets.UTF_8)).getAsJsonObject();
			for (LoreCatalog.Entry e : LoreCatalog.ENTRIES) {
				for (String key : new String[] {e.titleKey(), e.bodyKey()}) {
					assertTrue(lang.has(key), locale + ": falta " + key);
					assertFalse(lang.get(key).getAsString().isBlank(), locale + ": vacío " + key);
				}
			}
		}
	}

	@Test void unknownIdIsNull() {
		assertNull(LoreCatalog.byId("no.existe"));
	}

	@Test
	void eachCryptEntryHasItsOwnHintSource() {
		java.util.Map<String, String> expected = java.util.Map.of(
				"chronology.council_three_ways", LoreRules.LORE_MARSHAL_FALLEN,
				"faction.concordance", LoreRules.LORE_CAMP_CHAMPION_DEFEATED,
				"cosmology.veil_frontier", LoreRules.LORE_SOUL_FOG_TRIGGER,
				"faction.permanence", LoreRules.LORE_CUSTODIAN_DEFEATED);
		for (LoreCatalog.Entry e : LoreCatalog.ENTRIES) {
			String hint = LoreCatalog.hintSource(e);
			org.junit.jupiter.api.Assertions.assertEquals(expected.get(e.id()), hint, e.id());
			org.junit.jupiter.api.Assertions.assertFalse(LoreCatalog.partial(e, id -> false), e.id());
			if (hint == null) continue;
			org.junit.jupiter.api.Assertions.assertEquals(LoreRules.LORE_CRYPT_CLEARED, e.source(), e.id());
			org.junit.jupiter.api.Assertions.assertTrue(LoreRules.isValidLoreId(hint), hint);
			var onlyHint = java.util.Set.of(hint);
			var withCrypt = java.util.Set.of(hint, LoreRules.LORE_CRYPT_CLEARED);
			org.junit.jupiter.api.Assertions.assertTrue(LoreCatalog.partial(e, onlyHint::contains), e.id());
			org.junit.jupiter.api.Assertions.assertFalse(LoreCatalog.unlocked(e, onlyHint::contains), e.id());
			org.junit.jupiter.api.Assertions.assertFalse(LoreCatalog.partial(e, withCrypt::contains), e.id());
		}
	}

	@Test
	void aHintDoesNotOpenTheOtherCryptEntries() {
		var custodian = java.util.Set.of(LoreRules.LORE_CUSTODIAN_DEFEATED);
		int partial = 0;
		for (LoreCatalog.Entry e : LoreCatalog.ENTRIES) if (LoreCatalog.partial(e, custodian::contains)) partial++;
		org.junit.jupiter.api.Assertions.assertEquals(1, partial);
	}

	@Test
	void leadingParagraphsStopsAtTheRequestedBlankLine() {
		org.junit.jupiter.api.Assertions.assertEquals("uno\n\ndos", LoreCatalog.leadingParagraphs("uno\n\ndos\n\ntres", 2));
		org.junit.jupiter.api.Assertions.assertEquals("uno\n\ndos", LoreCatalog.leadingParagraphs("uno\n\ndos", 5));
		org.junit.jupiter.api.Assertions.assertEquals("uno", LoreCatalog.leadingParagraphs("uno\n\ndos", 0));
	}

	@Test
	void firstParagraphStopsAtTheBlankLine() {
		org.junit.jupiter.api.Assertions.assertEquals("uno", LoreCatalog.firstParagraph("uno\n\ndos"));
		org.junit.jupiter.api.Assertions.assertEquals("uno", LoreCatalog.firstParagraph("uno"));
	}
}
