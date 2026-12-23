package dev.aptitudes.role;

import dev.aptitudes.role.KeystoneRules.Template;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Qué piedra angular dispara el remate de combo (sinergia Y5). Puro (sin Minecraft), con pruebas
 * ({@code role/ComboKeystoneRulesTest}).
 *
 * <p>Solo cuentan las plantillas con efecto propio en el remate. Manda la del rol principal y, si no sirve o no llega a
 * hacer nada (Santuario con todos sanos, Tempestad sin enemigos cerca…), se prueba la del secundario.</p>
 */
public final class ComboKeystoneRules {
	private ComboKeystoneRules() {
	}

	/** ¿La plantilla hace algo en el remate? Debe coincidir con {@code Keystones.comboEffect}. */
	public static boolean hasComboEffect(Template template) {
		if (template == null) return false;
		return switch (template) {
			case BULWARK, SPECTER, TEMPEST, SANCTUARY -> true;
			case CARNAGE, OVERLOAD, DETONATION, CONTAGION, LEGION, FORTUNE -> false;
		};
	}

	/** Plantillas que pueden dispararse, en orden de preferencia y sin repetir. {@code null} = rol sin piedra angular. */
	public static List<Template> candidates(Template primary, Template secondary) {
		List<Template> out = new ArrayList<>(2);
		if (hasComboEffect(primary)) out.add(primary);
		if (hasComboEffect(secondary) && secondary != primary) out.add(secondary);
		return out;
	}

	/**
	 * Prueba las candidatas en orden hasta que una haga efecto.
	 *
	 * @param attempt ejecuta la plantilla y dice si produjo algún efecto
	 * @return la plantilla que hizo efecto, o {@code null} si ninguna (no se debe marcar la sinergia ni gastar la espera)
	 */
	public static Template trigger(Template primary, Template secondary, Predicate<Template> attempt) {
		for (Template template : candidates(primary, secondary)) {
			if (attempt.test(template)) return template;
		}
		return null;
	}
}
