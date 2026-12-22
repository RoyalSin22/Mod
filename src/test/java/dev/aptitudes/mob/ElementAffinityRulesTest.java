package dev.aptitudes.mob;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aptitudes.guide.BestiaryRules;
import dev.aptitudes.role.ElementRules;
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

	@Test void fusionsAverageTheirTwoElements() {
		String e = "aptitudes:escorificador_hierro";
		// Hielo (débil) + Fuego (resiste): se compensan.
		assertEquals(1.0, ElementAffinityRules.multiplier(e, "ice", "fire"), EPS);
		assertEquals(1.25, ElementAffinityRules.multiplier(e, "ice", "water"), EPS);
		assertEquals((1.25 + 1.0) / 2, ElementAffinityRules.multiplier(e, "ice", "light"), EPS);
		assertEquals(0.75, ElementAffinityRules.multiplier(e, "fire", "magma"), EPS);
	}

	/** Dos debilidades y dos resistencias por criatura, sin repetir, sin el Veneno retirado y con elementos que existen. */
	@Test void everyEntryIsWellFormed() {
		assertEquals(8, ElementAffinityRules.TABLE.size());
		assertEquals(14, ElementAffinityRules.ELEMENTS.size());
		ElementAffinityRules.TABLE.forEach((entity, a) -> {
			assertEquals(2, a.weak().size(), entity);
			assertEquals(2, a.resist().size(), entity);
			Set<String> all = new HashSet<>(a.weak());
			all.addAll(a.resist());
			assertEquals(4, all.size(), entity + " repite un elemento");
			for (String id : all) {
				assertTrue(ElementAffinityRules.ELEMENTS.contains(id), entity + ": elemento desconocido " + id);
				assertTrue(ElementRules.selectable(id), entity + ": " + id + " no se puede elegir (retirado)");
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

	/** Los nombres que pinta la carta («element.aptitudes.<id>») existen en inglés y en español. */
	@Test void elementNamesAreTranslated() throws IOException {
		for (String locale : new String[] {"en_us", "es_es", "pt_br", "fr_fr", "de_de"}) {
			JsonObject lang = JsonParser.parseString(Files.readString(
					Path.of("src/main/resources/assets/aptitudes/lang/" + locale + ".json"), StandardCharsets.UTF_8)).getAsJsonObject();
			for (var a : ElementAffinityRules.TABLE.values()) {
				for (String id : a.weak()) assertTrue(lang.has("element.aptitudes." + id), locale + ": " + id);
				for (String id : a.resist()) assertTrue(lang.has("element.aptitudes." + id), locale + ": " + id);
			}
			assertTrue(lang.has("bestiary.aptitudes.affinity.weak"), locale);
			assertTrue(lang.has("bestiary.aptitudes.affinity.resist"), locale);
		}
	}
}
