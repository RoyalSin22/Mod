package dev.aptitudes.mob.ai;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * IA-1: lo que un mob ofrece a {@link TelegraphedAttackGoal}. El goal no conoce GeckoLib: la entidad dispara el clip con
 * {@code triggerAnim} en {@link #playTelegraphedMove}.
 */
public interface TelegraphedMob {
	/**
	 * Ticks de transición del controlador de acciones de GeckoLib (MOB-3). En GeckoLib 4 el clip disparado no empieza a
	 * contar hasta que termina la transición, así que cualquier valor distinto de 0 retrasa el golpe visual respecto al
	 * daño del servidor. Los clips de ataque empiezan en la pose de reposo, por lo que no hay salto visible.
	 */
	int ACTION_TRANSITION_TICKS = 0;

	/** IA-2: perfil táctico (rodear, flanquear, distancia preferida). Por defecto, ninguno: el comportamiento de IA-1. */
	default TacticsRules.Profile tactics() {
		return TacticsRules.Profile.NONE;
	}

	/** Repertorio; el orden decide los empates de peso. */
	List<TelegraphedMove> telegraphedMoves();

	/** Dispara la animación del ataque (en el servidor; GeckoLib la envía a los clientes que siguen al mob). */
	void playTelegraphedMove(TelegraphedMove move);

	/** Aviso visible y audible en el tick {@code warning}; {@code front} es un punto delante del mob. */
	default void telegraphWarning(ServerWorld world, TelegraphedMove move, Vec3d front) {
	}

	/**
	 * Cada tick entre el aviso y el impacto (MOB-1), para avisos que deben verse durante toda la carga, como la marca
	 * en el suelo; {@code center} es el centro del área y {@code age} los ticks desde el inicio.
	 */
	default void telegraphHold(ServerWorld world, TelegraphedMove move, Vec3d center, int age) {
	}

	/** Efecto del impacto en el tick {@code impact}; {@code center} es el centro del área en el suelo. */
	default void telegraphImpact(ServerWorld world, TelegraphedMove move, Vec3d center) {
	}

	/**
	 * INT-2 (fase D): el ataque se ha cortado por una parada y el mob queda aturdido {@code ticks}. La entidad dispara su
	 * clip de tambaleo si lo tiene; el goal ya lo deja quieto, así que sin clip no pasa nada.
	 */
	default void playStagger(int ticks) {
	}
}
