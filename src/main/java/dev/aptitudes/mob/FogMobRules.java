package dev.aptitudes.mob;

/**
 * Reparto de la Niebla de almas (v65): Osario Quebrado (10 %), Errante Velado (10 %) y el resto son los no muertos
 * vanilla de siempre. Puro (sin Minecraft); la tirada va de 0 a 99.
 */
public final class FogMobRules {
	/** Variantes nuevas de la niebla. */
	public enum Variant { OSARIO, ERRANTE, VANILLA }

	/** Porcentaje del Errante Velado (justo después del Osario). Provisional. */
	public static final int ERRANTE_PERCENT = SpawnTableRules.FOG_ERRANTE_PERCENT; // GEN-2: cifra en la tabla única

	private FogMobRules() {}

	/** GEN-2: como {@link #choose(int)} con la escala {@code modSpawnScale} (100 = el reparto de siempre). */
	public static Variant choose(int roll, int scale) {
		int[] p = SpawnTableRules.sharedPercents(OsarioRules.PERCENT, ERRANTE_PERCENT, scale);
		// Mismo orden que choose(int): el Osario mira la tirada sin acotar; el Errante, la tirada acotada.
		if (roll >= 0 && roll < p[0]) return Variant.OSARIO;
		int r = Math.max(0, Math.min(99, roll));
		return r < p[0] + p[1] ? Variant.ERRANTE : Variant.VANILLA;
	}

	public static Variant choose(int roll) {
		if (OsarioRules.spawnsOsario(roll)) return Variant.OSARIO;
		int r = Math.max(0, Math.min(99, roll));
		return r < OsarioRules.PERCENT + ERRANTE_PERCENT ? Variant.ERRANTE : Variant.VANILLA;
	}
}
