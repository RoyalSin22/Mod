package dev.aptitudes.event;

/**
 * Lluvia de brasas: criaturas del Nether que aparecen durante el evento (decisión del autor). Puro (sin Minecraft).
 * Pesos sobre 100; la tirada va de 0 a 99.
 */
public final class EmberMobRules {
	/** Criaturas del Nether vanilla del evento. Se añaden al final: el orden no guarda datos. */
	public enum EmberMob { ZOMBIFIED_PIGLIN, HOGLIN, PIGLIN_BRUTE, BLAZE, GHAST, MAGMA_CUBE, WITHER_SKELETON, ESCORIFICADOR }

	/** Tope de criaturas del evento cerca de cada jugador. */
	public static final int MAX_NEARBY = 4;

	private EmberMobRules() {}

	/** GEN-2: peso de una criatura con la escala {@code modSpawnScale} (solo cambia el Escorificador, que es del mod). */
	public static int weight(EmberMob mob, int scale) {
		return mob == EmberMob.ESCORIFICADOR ? dev.aptitudes.mob.SpawnTableRules.scaled(weight(mob), scale) : weight(mob);
	}

	/** GEN-2: suma de pesos con la escala dada; la tirada va de 0 a {@code total(scale) - 1}. */
	public static int total(int scale) {
		int sum = 0;
		for (EmberMob mob : EmberMob.values()) sum += weight(mob, scale);
		return sum;
	}

	/** GEN-2: criatura elegida con una tirada de 0 a {@code total(scale) - 1} (fuera de rango se ajusta). */
	public static EmberMob choose(int roll, int scale) {
		int r = Math.max(0, Math.min(total(scale) - 1, roll));
		int acc = 0;
		for (EmberMob mob : EmberMob.values()) {
			acc += weight(mob, scale);
			if (r < acc) return mob;
		}
		return EmberMob.ZOMBIFIED_PIGLIN;
	}

	/** Criatura elegida con una tirada de 0 a 99 (fuera de rango se ajusta). */
	public static EmberMob choose(int roll) {
		int r = Math.max(0, Math.min(99, roll));
		int acc = 0;
		for (EmberMob mob : EmberMob.values()) {
			acc += weight(mob);
			if (r < acc) return mob;
		}
		return EmberMob.ZOMBIFIED_PIGLIN;
	}

	/** Pesos: suman 100. Los piglins y los hoglins son los más comunes; los jefes menores, los menos. */
	public static int weight(EmberMob mob) {
		return switch (mob) {
			case ZOMBIFIED_PIGLIN -> 15;
			case HOGLIN -> 15;
			case PIGLIN_BRUTE -> 10;
			case BLAZE -> 15;
			case GHAST -> 10;
			case MAGMA_CUBE -> 15;
			case WITHER_SKELETON -> 10;
			case ESCORIFICADOR -> dev.aptitudes.mob.SpawnTableRules.EMBER_ESCORIFICADOR_WEIGHT; // v65; GEN-2: tabla única
		};
	}
}
