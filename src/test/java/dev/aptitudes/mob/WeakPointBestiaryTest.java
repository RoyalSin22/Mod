package dev.aptitudes.mob;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aptitudes.guide.BestiaryRules;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** MEC-1: la línea del punto débil en la carta del bestiario. */
class WeakPointBestiaryTest {
	@Test
	void mapsTheFourModMobs() {
		assertEquals(MobPostureRules.Kind.CUSTODIO, MobPostureRules.byEntityId("aptitudes:custodio_cuatro_llaves"));
		assertEquals(MobPostureRules.Kind.ESCORIFICADOR, MobPostureRules.byEntityId("aptitudes:escorificador_hierro"));
		assertEquals(MobPostureRules.Kind.OSARIO, MobPostureRules.byEntityId("aptitudes:osario_quebrado"));
		assertEquals(MobPostureRules.Kind.ERRANTE, MobPostureRules.byEntityId("aptitudes:errante_velado"));
	}

	@Test
	void othersHaveNoWeakPointLine() {
		assertNull(MobPostureRules.byEntityId(null));
		assertNull(MobPostureRules.byEntityId("aptitudes:gran_osario_quebrado"));
		assertNull(MobPostureRules.byEntityId("minecraft:zombie"));
	}

	@Test
	void everyPostureKindHasABestiaryEntry() {
		Set<MobPostureRules.Kind> found = EnumSet.noneOf(MobPostureRules.Kind.class);
		for (BestiaryRules.Entry entry : BestiaryRules.entries()) {
			MobPostureRules.Kind kind = MobPostureRules.byEntityId(entry.entity());
			if (kind != null) found.add(kind);
		}
		assertEquals(EnumSet.allOf(MobPostureRules.Kind.class), found);
	}

	@Test
	void everyKeyIsTranslated() {
		for (String lang : new String[] {"en_us", "es_es", "pt_br", "fr_fr", "de_de"}) {
			JsonObject json = lang(lang);
			for (MobPostureRules.Kind kind : MobPostureRules.Kind.values()) {
				String key = MobPostureRules.weakPointKey(kind);
				assertTrue(json.has(key), lang + " sin " + key);
				assertTrue(!json.get(key).getAsString().contains("%"), key + " no lleva argumentos");
			}
		}
	}

	private static JsonObject lang(String code) {
		InputStream in = WeakPointBestiaryTest.class.getResourceAsStream("/assets/aptitudes/lang/" + code + ".json");
		assertNotNull(in, code);
		try (var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		} catch (java.io.IOException e) {
			throw new AssertionError(e);
		}
	}
}
