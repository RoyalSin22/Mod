package dev.aptitudes.mob;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aptitudes.guide.BestiaryRules;
import dev.aptitudes.role.ElementTable;
import dev.aptitudes.role.Fusion;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** MEC-2: debilidades y resistencias a los elementos. */
class ElementAffinityRulesTest {
	private static final double EPS = 1e-9;

	@Test void weakAndResistMultipliers() {
		assertEquals(1.25, ElementAffinityRules.multiplier("aptitudes:custodio_cuatro_llaves", "lightning"), EPS);
		assertEquals(0.75, ElementAffinityRules.multiplier("aptitudes:custodio_cuatro_llaves", "fire"), EPS);
		assertEquals(1.0, ElementAffinityRules.multiplier("aptitudes:custodio_cuatro_llaves", "sound"), EPS);
		// Sin tabla, sin elemento o sin entidad: neutro.
		assertEquals(1.0, ElementAffinityRules.multiplier("minecraft:zombie", "fire"), EPS);
		assertEquals(1.0, ElementAffinityRules.multiplier("aptitudes:escorificador_hierro", null), EPS);
		assertEquals(1.0, ElementAffinityRules.multiplier(null, "fire"), EPS);
	}

	@Test void fusionsUseTheirOwnAffinityOrTheAverage() {
		String e = "aptitudes:escorificador_hierro";
		assertEquals(1.25, ElementAffinityRules.fusionMultiplier(e, Fusion.ICE), EPS);
		assertEquals(0.75, ElementAffinityRules.fusionMultiplier(e, Fusion.MAGMA), EPS);
		// Agua (débil) + Fuego (resiste): se compensan. Agua (débil) + Rayo (neutro): la mitad.
		assertEquals(1.0, ElementAffinityRules.fusionMultiplier(e, Fusion.CALDERA), EPS);
		assertEquals(1.125, ElementAffinityRules.fusionMultiplier(e, Fusion.DISCHARGE), EPS);
		assertEquals(1.0, ElementAffinityRules.fusionMultiplier("minecraft:zombie", Fusion.ICE), EPS);
		// Coloso: la debilidad propia a Imán manda sobre la media de Tierra (resiste) y Rayo (débil).
		assertEquals(1.25, ElementAffinityRules.fusionMultiplier("aptitudes:faceless_colossus", Fusion.MAGNET), EPS);
	}

	/** Dos debilidades y dos resistencias por criatura, sin repetir, y solo con elementos y fusiones que existen (V103). */
	@Test void everyEntryIsWellFormed() {
		assertEquals(8, ElementAffinityRules.TABLE.size());
		ElementAffinityRules.TABLE.forEach((entity, a) -> {
			assertEquals(2, a.weak().size(), entity);
			assertEquals(2, a.resist().size(), entity);
			Set<String> all = new HashSet<>(a.weak());
			all.addAll(a.resist());
			assertEquals(a.weak().size() + a.resist().size(), all.size(), entity + " repite un elemento");
			for (String id : all) {
				assertTrue(ElementTable.selectable(id) || ElementTable.isAdvanced(id) || Fusion.byKey(id) != null,
						entity + ": elemento desconocido " + id);
			}
		});
		assertThrows(IllegalArgumentException.class,
				() -> new ElementAffinityRules.Affinity(java.util.List.of("fire"), java.util.List.of("fire")));
	}

	/** Cada criatura de la tabla tiene su carta en el bestiario (ahí se muestran sus afinidades). */
	@Test void everyEntryHasABestiaryCard() {
		Set<String> carded = BestiaryRules.entries().stream().map(BestiaryRules.Entry::entity)
				.filter(java.util.Objects::nonNull).collect(Collectors.toSet());
		for (String entity : ElementAffinityRules.TABLE.keySet()) assertTrue(carded.contains(entity), entity);
	}

	/** Los nombres que pinta la carta existen en inglés y en español. */
	@Test void elementNamesAreTranslated() throws IOException {
		for (String locale : new String[] {"en_us", "es_es", "pt_br", "fr_fr", "de_de"}) {
			JsonObject lang = JsonParser.parseString(Files.readString(
					Path.of("src/main/resources/assets/aptitudes/lang/" + locale + ".json"), StandardCharsets.UTF_8)).getAsJsonObject();
			for (var a : ElementAffinityRules.TABLE.values()) {
				for (String id : a.weak()) assertTrue(lang.has(ElementAffinityRules.nameKey(id)), locale + ": " + id);
				for (String id : a.resist()) assertTrue(lang.has(ElementAffinityRules.nameKey(id)), locale + ": " + id);
			}
			assertTrue(lang.has("bestiary.aptitudes.affinity.weak"), locale);
			assertTrue(lang.has("bestiary.aptitudes.affinity.resist"), locale);
		}
	}
}
