package dev.aptitudes.role;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * V103: progreso persistente de los elementos del Chamán, aparte de {@link RoleData} (su códec casi no admite más campos).
 * Por ahora guarda los cambios de elemento gastados; la afinidad por uso se añadirá aquí en la fase 2.
 */
public record ElementProgress(int swapsUsed) {
	public static final ElementProgress EMPTY = new ElementProgress(0);

	public static final Codec<ElementProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.INT.optionalFieldOf("swaps_used", 0).forGetter(ElementProgress::swapsUsed)
	).apply(instance, ElementProgress::new));

	public ElementProgress {
		swapsUsed = Math.max(0, swapsUsed);
	}

	public ElementProgress withSwapUsed() {
		return new ElementProgress(swapsUsed + 1);
	}
}
