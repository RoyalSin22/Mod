package dev.aptitudes.mob.ai;

import dev.aptitudes.mob.CustodioRules;
import dev.aptitudes.mob.ai.TelegraphedMove.Area;
import dev.aptitudes.mob.ai.TelegraphedMove.Hit;
import dev.aptitudes.mob.ai.TelegraphedMove.Reach;
import dev.aptitudes.mob.ai.TelegraphedMove.Timing;

import java.util.List;

/**
 * IA-1: repertorios de los mobs del marco y nombres de sus clips, en una clase pura para que la prueba de recursos los
 * compare con los {@code .animation.json} sin cargar Minecraft. El Custodio tiene ya su repertorio (MOB-1, {@link CustodioRules});
 * el del Escorificador es provisional hasta MOB-3.
 */
public final class MobMoves {
	private MobMoves() {}

	// Custodio (MOB-1): sus datos viven en CustodioRules; aquí se exponen para la prueba de recursos.
	public static final String CUSTODIO_ANIMATIONS = CustodioRules.ANIMATIONS;
	public static final String CUSTODIO_IDLE = CustodioRules.IDLE;
	public static final String CUSTODIO_WALK = CustodioRules.WALK;
	public static final List<TelegraphedMove> CUSTODIO = CustodioRules.MOVES;

	// Escorificador (hecho a mano en Blockbench): claves sin prefijo.
	public static final String ESCORIFICADOR_ANIMATIONS = "escorificador_hierro";
	public static final String ESCORIFICADOR_IDLE = "idle";
	public static final String ESCORIFICADOR_WALK = "walk";

	/** Golpe aplastante: brazo arriba a 0,35 s, contacto a 0,5 s; círculo de 1,6 bloques a 1,2 bloques delante. */
	public static final TelegraphedMove ESCORIFICADOR_SLAM = new TelegraphedMove("slam", "slam",
			new Timing(4, 10, 11, 8, 20, 0),
			Area.circle(1.2, 1.6, 0, 1.8),
			new Reach(0, 2.6, 1.6, 40, 1, 1),
			new Hit(1.0, .6, .2));

	public static final List<TelegraphedMove> ESCORIFICADOR = List.of(ESCORIFICADOR_SLAM);

	/** IA-2: el Escorificador rodea y flanquea; no tiene ataque a distancia, así que siempre cierra. */
	public static final TacticsRules.Profile ESCORIFICADOR_TACTICS = new TacticsRules.Profile(true, true, null, 0, 0);
	/** IA-2: perfil del Custodio (vive en {@link CustodioRules}). */
	public static final TacticsRules.Profile CUSTODIO_TACTICS = CustodioRules.TACTICS;
}
