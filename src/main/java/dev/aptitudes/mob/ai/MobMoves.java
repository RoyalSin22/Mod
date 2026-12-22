package dev.aptitudes.mob.ai;

import dev.aptitudes.boss.AttackTags.Tag;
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
	public static final String CUSTODIO_STAGGER = CustodioRules.STAGGER;
	public static final boolean CUSTODIO_STAGGER_READY = CustodioRules.STAGGER_READY;
	public static final List<TelegraphedMove> CUSTODIO = CustodioRules.MOVES;

	// Escorificador (hecho a mano en Blockbench): claves sin prefijo.
	public static final String ESCORIFICADOR_ANIMATIONS = "escorificador_hierro";
	public static final String ESCORIFICADOR_IDLE = "idle";
	public static final String ESCORIFICADOR_WALK = "walk";
	/** INT-2 (fase D): tambaleo al ser parado. Lo entrega ChatGPT ({@code docs/PROMPT_CHATGPT_TAMBALEO.md}). */
	public static final String ESCORIFICADOR_STAGGER = "stagger";
	/** {@code true} cuando el clip ya esté en el {@code .animation.json}; hasta entonces no se dispara. */
	public static final boolean ESCORIFICADOR_STAGGER_READY = false;
	/** Duración del clip de tambaleo: el aturdimiento por defecto de la parada ({@code parryStunTicks} = 40). */
	public static final int STAGGER_TICKS = 40;
	/** INT-2 (fase D): id del tipo de daño de los ataques {@code UNBLOCKABLE} ({@code data/aptitudes/damage_type}). */
	public static final String UNBLOCKABLE_STRIKE_ID = "unblockable_strike";

	/** Golpe aplastante: brazo arriba a 0,35 s, contacto a 0,5 s; círculo de 1,6 bloques a 1,2 bloques delante. */
	public static final TelegraphedMove ESCORIFICADOR_SLAM = new TelegraphedMove("slam", "slam",
			new Timing(4, 10, 11, 8, 20, 0),
			Area.circle(1.2, 1.6, 0, 1.8),
			new Reach(0, 2.6, 1.6, 40, 1, 1),
			new Hit(1.0, .6, .2))
			.withTags(Tag.PARRYABLE, Tag.HEAVY); // INT-2 (fase D): se puede parar (aviso dorado).

	public static final List<TelegraphedMove> ESCORIFICADOR = List.of(ESCORIFICADOR_SLAM);

	/** IA-2: el Escorificador rodea y flanquea; no tiene ataque a distancia, así que siempre cierra. */
	public static final TacticsRules.Profile ESCORIFICADOR_TACTICS = new TacticsRules.Profile(true, true, null, 0, 0);
	/** IA-2: perfil del Custodio (vive en {@link CustodioRules}). */
	public static final TacticsRules.Profile CUSTODIO_TACTICS = CustodioRules.TACTICS;
}
