package dev.aptitudes.mob;

import dev.aptitudes.boss.AttackTags.Tag;
import dev.aptitudes.mob.ai.TelegraphedMove;
import dev.aptitudes.mob.ai.TelegraphedMove.Area;
import dev.aptitudes.mob.ai.TelegraphedMove.Hit;
import dev.aptitudes.mob.ai.TelegraphedMove.Reach;
import dev.aptitudes.mob.ai.TelegraphedMove.Timing;

import java.util.List;

/**
 * MOB-1: combate del Custodio de las Cuatro Llaves sobre el marco de IA-1. Puro (sin Minecraft): tres ataques avisados
 * con sus tiempos, alcance y daño, nombres de clip y la vida extra configurable. La elección por distancia y espera la
 * hace {@code MoveSelectorRules}. Diseño en {@code docs/MOB1_CUSTODIO.md}.
 *
 * <p>Las claves de animación llevan el prefijo que escribe {@code tools/models/gen_mob_models.py}.</p>
 */
public final class CustodioRules {
	private CustodioRules() {}

	public static final String ANIMATIONS = "custodio_cuatro_llaves";
	private static final String PREFIX = "animation.custodio_cuatro_llaves.";
	public static final String IDLE = PREFIX + "idle";
	public static final String WALK = PREFIX + "walk";
	/** INT-2 (fase D): tambaleo al ser parado. Lo entrega ChatGPT ({@code docs/PROMPT_CHATGPT_TAMBALEO.md}). */
	public static final String STAGGER = PREFIX + "stagger";
	/** {@code true} cuando el clip {@link #STAGGER} ya esté en el {@code .animation.json}; hasta entonces no se dispara. */
	public static final boolean STAGGER_READY = false;

	/**
	 * Barrido de placas: cono frontal de 70° y 3,5 bloques. Las placas se abren hasta 0,7 s y cierran a 1,0 s (clip
	 * {@code keys_turn}, 30 ticks). Es el ataque de cerca.
	 */
	public static final TelegraphedMove PLATE_SWEEP = new TelegraphedMove("plate_sweep", PREFIX + "keys_turn",
			new Timing(8, 20, 21, 16, 30, 30),
			Area.cone(3.5, 35, 0, 2.4),
			new Reach(0, 3.2, 2.0, 30, 3, 1),
			new Hit(1.0, .5, 0))
			.withTags(Tag.PARRYABLE); // INT-2 (fase D): Se puede parar (aviso dorado).

	/**
	 * Pulso del núcleo: anillo de 2 a 5 bloques alrededor (pegarse a él lo esquiva). El núcleo se carga desde 0,3 s y
	 * estalla a 1,1 s (clip {@code core_pulse}, 30 ticks). Castiga quedarse a media distancia; cuesta dos turnos.
	 */
	public static final TelegraphedMove CORE_PULSE = new TelegraphedMove("core_pulse", PREFIX + "core_pulse",
			new Timing(6, 22, 23, 18, 30, 100),
			Area.ring(2, 5, 0, 2.4),
			new Reach(2, 5, 3.5, 180, 2, 2),
			new Hit(0.8, .9, .25))
			.withTags(Tag.GROUND); // INT-2 (fase D): El escudo lo bloquea, pero no se puede parar.

	/**
	 * Sello en el suelo: círculo de 2 bloques bajo el objetivo, fijado al empezar, con 1 s de aviso (del tick 4 al 24).
	 * Brazos arriba hasta 0,9 s y golpe al suelo a 1,2 s (clip {@code ground_seal}, 35 ticks). Es el ataque a distancia.
	 */
	public static final TelegraphedMove GROUND_SEAL = new TelegraphedMove("ground_seal", PREFIX + "ground_seal",
			new Timing(4, 24, 25, 20, 35, 160),
			Area.mark(2, -0.5, 2.4),
			new Reach(3, 10, 6, 60, 2, 1),
			new Hit(1.2, .3, .4))
			.withTags(Tag.UNBLOCKABLE, Tag.GROUND); // INT-2 (fase D): Atraviesa el escudo: hay que salir del círculo (aviso rojo).

	/** Repertorio; el orden decide los empates de peso. */
	public static final List<TelegraphedMove> MOVES = List.of(PLATE_SWEEP, CORE_PULSE, GROUND_SEAL);

	/**
	 * IA-2: rodea al esperar turno, flanquea y, con el Sello listo, se queda entre 4,5 y 7,5 bloques (dentro de su
	 * alcance de 3 a 10 y fuera del Barrido del jugador) en vez de pegarse.
	 */
	public static final dev.aptitudes.mob.ai.TacticsRules.Profile TACTICS =
			new dev.aptitudes.mob.ai.TacticsRules.Profile(true, true, GROUND_SEAL.id(), 4.5, 7.5);

	/** Vida extra configurable ({@code custodioHealthBonus}), en porcentaje de la vida base. */
	public static final int HEALTH_BONUS_DEFAULT = 0;
	public static final int HEALTH_BONUS_MAX = 200;

	/** Límite de la opción: 0–200 %. */
	public static int healthBonus(int percent) {
		return Math.clamp(percent, 0, HEALTH_BONUS_MAX);
	}

	/** Valor del modificador {@code ADD_MULTIPLIED_BASE} para un porcentaje (0,5 = +50 %). */
	public static double healthMultiplier(int percent) {
		return healthBonus(percent) / 100.0;
	}
}
