package dev.aptitudes.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * COOP-1: criterio único de contribución en multijugador. Dos niveles, sin clases de Minecraft:
 * <ul>
 *   <li><b>Presencia</b> (XP, contratos y bestiario): misma dimensión y a una distancia máxima de la criatura.</li>
 *   <li><b>Participación</b> (recompensas de jefe): además, aportar un porcentaje de la vida del jefe.</li>
 * </ul>
 */
public final class ContributionRules {
	/** Las curaciones, los golpes recibidos o las invocaciones solos no bastan si no hay este aporte propio. */
	public static final int OWN_PERCENT = 2;
	private static final int MIN_PERCENT = 1, MAX_PERCENT = 100;

	/** De dónde sale un aporte. */
	public enum Source { DAMAGE, SUPPORT, TAKEN, SUMMONS }

	/** Vida quitada al jefe, curada a otros, recibida o bloqueada del jefe, y quitada por las invocaciones. */
	public record Contribution(float damage, float support, float taken, float summons) {
		public static final Contribution NONE = new Contribution(0, 0, 0, 0);

		public Contribution plus(Source source, float amount) {
			if (!(amount > 0) || Float.isInfinite(amount)) return this;
			return switch (source) {
				case DAMAGE -> new Contribution(damage + amount, support, taken, summons);
				case SUPPORT -> new Contribution(damage, support + amount, taken, summons);
				case TAKEN -> new Contribution(damage, support, taken + amount, summons);
				case SUMMONS -> new Contribution(damage, support, taken, summons + amount);
			};
		}

		/** Lo que el jugador hizo en persona (sin invocaciones). */
		public float own() {
			return damage + support + taken;
		}
	}

	private ContributionRules() {
	}

	/** ¿Está presente? Con {@code range} 0 o menos no hay límite de distancia ni de dimensión. */
	public static boolean present(boolean sameDimension, double distanceSquared, int range) {
		if (range <= 0) return true;
		return sameDimension && distanceSquared <= (double) range * range;
	}

	public static <K> void add(Map<K, Contribution> credit, K player, Source source, float amount) {
		if (!(amount > 0) || Float.isInfinite(amount)) return;
		credit.put(player, credit.getOrDefault(player, Contribution.NONE).plus(source, amount));
	}

	/** ¿{@code amount} llega al {@code minPercent} % (acotado a 1–100) de {@code maxHealth}? */
	public static boolean reaches(float amount, float maxHealth, int minPercent) {
		if (Float.isNaN(amount) || Float.isNaN(maxHealth) || amount <= 0 || maxHealth <= 0) return false;
		int p = Math.max(MIN_PERCENT, Math.min(MAX_PERCENT, minPercent));
		return amount >= (double) maxHealth * p / 100.0;
	}

	/**
	 * ¿Participó? Le basta con su aporte propio; el de sus invocaciones se suma entero solo si el propio llega al
	 * {@link #OWN_PERCENT} %, para que nadie lo gane sin estar en el combate.
	 */
	public static boolean eligible(Contribution c, float maxHealth, int minPercent) {
		return reaches(c.own(), maxHealth, minPercent)
				|| reaches(c.own(), maxHealth, OWN_PERCENT) && reaches(c.own() + c.summons(), maxHealth, minPercent);
	}

	/**
	 * Cierra el reparto: devuelve quién participó, en el orden de {@code credit}, y vacía {@code credit}, de modo que un
	 * segundo reparto no entrega nada.
	 */
	public static <K> List<K> settle(Map<K, Contribution> credit, float maxHealth, int minPercent) {
		List<K> winners = new ArrayList<>();
		for (Map.Entry<K, Contribution> entry : credit.entrySet()) {
			if (eligible(entry.getValue(), maxHealth, minPercent)) winners.add(entry.getKey());
		}
		credit.clear();
		return winners;
	}
}
