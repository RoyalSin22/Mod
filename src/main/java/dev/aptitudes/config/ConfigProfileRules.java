package dev.aptitudes.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * CFG-1 fase 2: perfiles de dificultad que cambian de una vez un puñado de opciones de {@link AptitudesConfig}. Normal son
 * exactamente los valores por defecto (lo comprueba {@code ConfigProfileRulesTest}); Casual y Souls solo tocan dificultad y
 * se quedan dentro de los límites de {@code validated(...)}. Las demás opciones no cambian. Cifras aprobadas por el autor
 * (2026-12-22). Los valores van como texto, igual que una edición de la pantalla ({@link ConfigFieldRules#parse}). Puro.
 */
public final class ConfigProfileRules {
	/** Perfiles. El orden es el de los botones; el id se envía al servidor y forma la clave de idioma. */
	public enum Profile {
		CASUAL, NORMAL, SOULS;

		public String id() {
			return name().toLowerCase(Locale.ROOT);
		}

		/** Perfil por su id, o {@code null} si no existe (lo que llegue del cliente se trata como no válido). */
		public static Profile byId(String id) {
			if (id == null) return null;
			for (Profile p : values()) if (p.id().equals(id)) return p;
			return null;
		}
	}

	private static final Map<Profile, Map<String, String>> VALUES = Map.of(
			Profile.CASUAL, table("14.0", "22.0", "0", "0.04", "1.2", "1.2", "0.15", "0.08", "6", "true"),
			Profile.NORMAL, table("20.0", "30.0", "25", "0.08", "1.5", "1.5", "0.25", "0.15", "4", "false"),
			Profile.SOULS, table("26.0", "38.0", "50", "0.12", "2.0", "2.0", "0.4", "0.2", "2", "false"));

	private ConfigProfileRules() {
	}

	private static Map<String, String> table(String xpBase, String roleXpBase, String soulStainLossPercent, String eliteChance,
			String eclipseHealth, String eclipseDamage, String threatHealth, String threatDamage, String parryLateTicks,
			String allowSelfRespec) {
		Map<String, String> m = new LinkedHashMap<>();
		m.put("xpBase", xpBase);
		m.put("roleXpBase", roleXpBase);
		m.put("soulStainLossPercent", soulStainLossPercent);
		m.put("eliteChance", eliteChance);
		m.put("eclipseMobHealthMultiplier", eclipseHealth);
		m.put("eclipseMobDamageMultiplier", eclipseDamage);
		m.put("threatHealthPerRing", threatHealth);
		m.put("threatDamagePerRing", threatDamage);
		m.put("parryLateTicks", parryLateTicks);
		m.put("allowSelfRespec", allowSelfRespec);
		return Collections.unmodifiableMap(m);
	}

	/** Opción → valor (como texto) del perfil, en orden estable. */
	public static Map<String, String> values(Profile profile) {
		return VALUES.get(profile);
	}
}
