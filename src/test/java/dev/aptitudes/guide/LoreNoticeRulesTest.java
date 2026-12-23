package dev.aptitudes.guide;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/** MEM-1: avisos en el chat al desbloquear lore por un evento. */
class LoreNoticeRulesTest {
	private static final List<String> WITH_NOTICE = List.of(LoreRules.LORE_SOUL_FOG_TRIGGER, LoreRules.LORE_EMBER_RAIN_TRIGGER,
			LoreRules.LORE_CUSTODIAN_DEFEATED, LoreRules.LORE_ARTIFACT_FOUND, LoreRules.LORE_ECLIPSE_SACRIFICE,
			LoreRules.LORE_ECLIPSE_AFTERMATH);

	@Test
	void sixEventsHaveANotice() {
		assertEquals("lore.aptitudes.soul_fog_trigger", LoreRules.noticeKey(LoreRules.LORE_SOUL_FOG_TRIGGER));
		assertEquals("lore.aptitudes.behelit_found", LoreRules.noticeKey(LoreRules.LORE_ARTIFACT_FOUND));
		for (String id : WITH_NOTICE) assertNotNull(LoreRules.noticeKey(id), id);
	}

	@Test
	void otherEntriesUnlockSilently() {
		assertNull(LoreRules.noticeKey(null));
		assertNull(LoreRules.noticeKey(LoreRules.LORE_ECLIPSE_WITNESSED));
		assertNull(LoreRules.noticeKey(LoreRules.LORE_CRYPT_CLEARED));
		assertNull(LoreRules.noticeKey("no_existe"));
	}

	@Test
	void everyNoticeIsTranslated() {
		for (String lang : new String[] {"en_us", "es_es", "pt_br", "fr_fr", "de_de"}) {
			JsonObject json = lang(lang);
			for (String id : WITH_NOTICE) {
				String key = LoreRules.noticeKey(id);
				assertTrue(json.has(key), lang + " sin " + key);
			}
		}
	}

	private static JsonObject lang(String code) {
		InputStream in = LoreNoticeRulesTest.class.getResourceAsStream("/assets/aptitudes/lang/" + code + ".json");
		assertNotNull(in, code);
		try (var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		} catch (IOException e) {
			throw new AssertionError(e);
		}
	}
}
