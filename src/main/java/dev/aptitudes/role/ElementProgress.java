package dev.aptitudes.role;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * V103: progreso persistente de los elementos del Chamán, aparte de {@link RoleData} (su códec casi no admite más campos).
 *
 * @param swapsUsed   cambios de elemento gastados
 * @param affinity    puntos de afinidad por id de elemento; se conservan al quitar el elemento
 * @param lastRainDay día de juego en que se llamó a la lluvia por última vez ({@code -1} = nunca)
 */
public record ElementProgress(int swapsUsed, Map<String, Double> affinity, long lastRainDay) {
	public static final ElementProgress EMPTY = new ElementProgress(0, Map.of(), -1);

	public static final Codec<ElementProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("swaps_used", 0).forGetter(ElementProgress::swapsUsed),
			Codec.unboundedMap(Codec.STRING, Codec.DOUBLE).optionalFieldOf("affinity", Map.of())
					.forGetter(ElementProgress::affinity),
			Codec.LONG.optionalFieldOf("last_rain_day", -1L).forGetter(ElementProgress::lastRainDay)
	).apply(instance, ElementProgress::new));

	public ElementProgress {
		swapsUsed = Math.max(0, swapsUsed);
		Map<String, Double> clean = new HashMap<>();
		affinity.forEach((element, points) -> clean.put(element, AffinityRules.clamp(points)));
		affinity = Map.copyOf(clean);
	}

	public double points(String element) {
		return affinity.getOrDefault(element, 0.0);
	}

	public int level(String element) {
		return AffinityRules.level(points(element));
	}

	public ElementProgress withSwapUsed() {
		return new ElementProgress(swapsUsed + 1, affinity, lastRainDay);
	}

	public ElementProgress withPoints(String element, double points) {
		Map<String, Double> next = new HashMap<>(affinity);
		next.put(element, points);
		return new ElementProgress(swapsUsed, next, lastRainDay);
	}

	public ElementProgress withRainDay(long day) {
		return new ElementProgress(swapsUsed, affinity, day);
	}
}
