package dev.aptitudes.mob.ai;

import dev.aptitudes.mob.ai.TelegraphedMove.Area;
import dev.aptitudes.mob.ai.TelegraphedMove.Hit;
import dev.aptitudes.mob.ai.TelegraphedMove.Reach;
import dev.aptitudes.mob.ai.TelegraphedMove.Timing;

import java.util.List;

/**
 * IA-1: repertorios de los mobs del marco y nombres de sus clips, en una clase pura para que la prueba de recursos los
 * compare con los {@code .animation.json} sin cargar Minecraft. Movimientos provisionales con los clips que ya existen;
 * los repertorios propios llegan con MOB-1 (Custodio) y MOB-3 (Escorificador).
 */
public final class MobMoves {
	private MobMoves() {}

	// Custodio: el generador escribe las claves con prefijo (tools/models/gen_mob_models.py).
	public static final String CUSTODIO_ANIMATIONS = "custodio_cuatro_llaves";
	private static final String CUSTODIO_PREFIX = "animation.custodio_cuatro_llaves.";
	public static final String CUSTODIO_IDLE = CUSTODIO_PREFIX + "idle";
	public static final String CUSTODIO_WALK = CUSTODIO_PREFIX + "walk";

	/** Giro de llaves: los brazos se abren hasta 0,7 s y cierran a 1,0 s; cono frontal de 70° y 3,5 bloques. */
	public static final TelegraphedMove CUSTODIO_KEYS_TURN = new TelegraphedMove("keys_turn", CUSTODIO_PREFIX + "keys_turn",
			new Timing(8, 20, 21, 16, 30, 0),
			Area.cone(3.5, 35, 0, 2.4),
			new Reach(0, 3.2, 2.2, 30, 1, 1),
			new Hit(1.0, .5, 0));

	public static final List<TelegraphedMove> CUSTODIO = List.of(CUSTODIO_KEYS_TURN);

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
}
