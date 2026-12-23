package dev.aptitudes.config;

import dev.aptitudes.config.ConfigProfileRules.Profile;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** CFG-1 fase 2: los perfiles nombran opciones editables, Normal = valores por defecto y nada se sale de los límites. */
class ConfigProfileRulesTest {
	private static Field field(String name) {
		for (Field f : ConfigFieldRules.editableFields(AptitudesConfig.class)) if (f.getName().equals(name)) return f;
		return null;
	}

	private static AptitudesConfig apply(Profile profile) throws IllegalAccessException {
		AptitudesConfig c = new AptitudesConfig();
		for (Map.Entry<String, String> e : ConfigProfileRules.values(profile).entrySet()) {
			Field f = field(e.getKey());
			f.set(c, ConfigFieldRules.parse(f.getType(), e.getValue()));
		}
		return c;
	}

	@Test
	void allProfilesTouchTheSameEditableOptions() {
		var names = ConfigProfileRules.values(Profile.NORMAL).keySet();
		for (Profile p : Profile.values()) {
			assertEquals(names, ConfigProfileRules.values(p).keySet(), p.name());
			for (String name : names) assertNotNull(field(name), "no editable: " + name);
		}
	}

	@Test
	void normalIsExactlyTheDefaults() throws IllegalAccessException {
		AptitudesConfig defaults = new AptitudesConfig();
		AptitudesConfig normal = apply(Profile.NORMAL);
		for (String name : ConfigProfileRules.values(Profile.NORMAL).keySet()) {
			Field f = field(name);
			assertEquals(f.get(defaults), f.get(normal), name);
		}
	}

	@Test
	void everyValueSurvivesValidation() throws IllegalAccessException {
		for (Profile p : Profile.values()) {
			AptitudesConfig applied = apply(p);
			AptitudesConfig validated = AptitudesConfig.validated(apply(p));
			for (String name : ConfigProfileRules.values(p).keySet()) {
				Field f = field(name);
				assertEquals(f.get(applied), f.get(validated), p.name() + " · " + name + " lo recorta validated(...)");
			}
		}
	}

	@Test
	void casualIsEasierAndSoulsHarder() throws IllegalAccessException {
		AptitudesConfig casual = apply(Profile.CASUAL), normal = apply(Profile.NORMAL), souls = apply(Profile.SOULS);
		assertTrue(casual.xpBase < normal.xpBase && normal.xpBase < souls.xpBase);
		assertTrue(casual.soulStainLossPercent < normal.soulStainLossPercent && normal.soulStainLossPercent < souls.soulStainLossPercent);
		assertTrue(casual.eclipseMobDamageMultiplier < souls.eclipseMobDamageMultiplier);
		assertTrue(casual.parryLateTicks > normal.parryLateTicks && normal.parryLateTicks > souls.parryLateTicks, "ventana de parada");
	}

	@Test
	void idsRoundTripAndUnknownIsRejected() {
		for (Profile p : Profile.values()) assertEquals(p, Profile.byId(p.id()));
		assertNull(Profile.byId("hardcore"));
		assertNull(Profile.byId(null));
	}
}
