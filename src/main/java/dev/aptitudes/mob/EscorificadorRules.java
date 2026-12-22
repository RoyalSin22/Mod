package dev.aptitudes.mob;

/**
 * MOB-3: medidas del Escorificador de Hierro. Puro (sin Minecraft), para que {@code EscorificadorResourcesTest} compare
 * la caja de colisión con el modelo y el tick de impacto de {@code slam} con su animación. Diseño en
 * {@code docs/MOB3_ESCORIFICADOR.md}.
 */
public final class EscorificadorRules {
	private EscorificadorRules() {}

	/**
	 * Caja de colisión en bloques. Cubre casi todo el torso (±0,82 bloques con las hombreras) y llega a la coronilla (2,69 bloques); la chimenea
	 * (hasta 3,25) y los puños abiertos quedan fuera a propósito, como en el gólem de hierro vanilla (1,4 × 2,7).
	 */
	public static final float WIDTH = 1.4f;
	public static final float HEIGHT = 2.7f;
}
