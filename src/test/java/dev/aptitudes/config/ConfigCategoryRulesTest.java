package dev.aptitudes.config;

import dev.aptitudes.config.ConfigCategoryRules.Category;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** CFG-1: cada opción editable tiene categoría y la tabla no nombra opciones que no existen. */
class ConfigCategoryRulesTest {
	@Test
	void everyEditableOptionHasACategory() {
		for (Field f : ConfigFieldRules.editableFields(AptitudesConfig.class)) {
			assertNotNull(ConfigCategoryRules.of(f.getName()), "opción sin categoría en ConfigCategoryRules: " + f.getName());
		}
	}

	@Test
	void tableOnlyNamesRealOptions() {
		Set<String> names = new HashSet<>();
		for (Field f : AptitudesConfig.class.getFields()) {
			if (!Modifier.isStatic(f.getModifiers())) names.add(f.getName());
		}
		for (String name : ConfigCategoryRules.allFields()) assertTrue(names.contains(name), "la tabla nombra una opción que no existe: " + name);
		assertNull(ConfigCategoryRules.of("configRevision"), "configRevision es interno");
	}

	@Test
	void everyCategoryHasOptions() {
		for (Category c : Category.values()) assertFalse(ConfigCategoryRules.fields(c).isEmpty(), c.name());
	}

	@Test
	void someOptionsLandWhereExpected() {
		assertEquals(Category.PROGRESSION, ConfigCategoryRules.of("maxSkillLevel"));
		assertEquals(Category.COMBAT, ConfigCategoryRules.of("parryEnabled"));
		assertEquals(Category.ROLES, ConfigCategoryRules.of("keystoneTempestDamage"));
		assertEquals(Category.EVENTS, ConfigCategoryRules.of("eclipseEnabled"));
		assertEquals(Category.WORLD, ConfigCategoryRules.of("custodianTempleAridOnly"));
		assertEquals(Category.BOSSES, ConfigCategoryRules.of("osarioBossEnabled"));
		assertEquals(Category.INTERFACE, ConfigCategoryRules.of("damageNumbers"));
		assertEquals(Category.PERFORMANCE, ConfigCategoryRules.of("summonBudget"));
	}

	@Test
	void buttonCyclesThroughAllAndBack() {
		Category c = null;
		for (Category expected : Category.values()) {
			c = ConfigCategoryRules.next(c, false);
			assertEquals(expected, c);
		}
		assertNull(ConfigCategoryRules.next(c, false), "tras la última vuelve a «todas»");
		assertEquals(Category.PERFORMANCE, ConfigCategoryRules.next(null, true));
		assertNull(ConfigCategoryRules.next(Category.PROGRESSION, true));
	}
}
