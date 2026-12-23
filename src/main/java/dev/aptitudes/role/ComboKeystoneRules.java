package dev.aptitudes.role;

import dev.aptitudes.role.KeystoneRules.Template;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Qué piedra angular dispara el remate de combo (sinergia Y5) y las cifras propias de ese remate. Puro (sin Minecraft),
 * con pruebas ({@code role/ComboKeystoneRulesTest}). Diseño en {@code docs/FIX02_REMATE_ANGULAR.md}.
 *
 * <p>Manda la del rol principal y, si no llega a hacer nada (Santuario con todos sanos, Legión sin esbirros…), se prueba
 * la del secundario. Las demás cifras (cura, daño, duración…) son las de la configuración {@code keystone*}.</p>
 */
public final class ComboKeystoneRules {
	/** Legión: distancia a la que los esbirros se benefician. */
	public static final double LEGION_RADIUS = 16.0;
	private static final float LEGION_MINION_HEAL = 0.20f;
	private static final int LEGION_OWNER_HEAL_MAX = 3;
	private static final int CONTAGION_MAX_TICKS = 100;
	private static final int FORTUNE_MARK_TICKS = 100;
	private static final double FORTUNE_MULTIPLIER = 2.0;

	private ComboKeystoneRules() {
	}

	/** Plantillas que pueden dispararse, en orden de preferencia y sin repetir. {@code null} = rol sin piedra angular. */
	public static List<Template> candidates(Template primary, Template secondary) {
		List<Template> out = new ArrayList<>(2);
		if (primary != null) out.add(primary);
		if (secondary != null && secondary != primary) out.add(secondary);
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

	/** Legión: vida que recupera cada esbirro. */
	public static float legionMinionHeal(float maxHealth) {
		return Math.max(0f, maxHealth) * LEGION_MINION_HEAL;
	}

	/** Legión: vida que recupera el dueño, 1 por esbirro cercano hasta 3. */
	public static float legionOwnerHeal(int minions) {
		return Math.max(0, Math.min(LEGION_OWNER_HEAL_MAX, minions));
	}

	/** Contagio: duración que se copia, la restante hasta 5 s (0 = no se copia; los efectos infinitos valen −1). */
	public static int contagionTicks(int remaining) {
		return Math.max(0, Math.min(CONTAGION_MAX_TICKS, remaining));
	}

	/** Fortuna: probabilidad de botín extra; el doble si la víctima llevaba la marca del remate. */
	public static double fortuneChance(double configured, boolean marked) {
		return marked ? Math.min(1.0, configured * FORTUNE_MULTIPLIER) : configured;
	}

	/** Fortuna: último tick en que vale la marca. */
	public static long fortuneMarkUntil(long now) {
		return now + FORTUNE_MARK_TICKS;
	}

	public static boolean fortuneMarkActive(long now, long until) {
		return now <= until;
	}
}
