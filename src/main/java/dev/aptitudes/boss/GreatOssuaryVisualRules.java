package dev.aptitudes.boss;

import java.util.List;

/**
 * MOB-5 (F8): qué muestra el Gran Osario en cada fase. Lógica pura, sin Minecraft, para poder probarla con el modelo real.
 *
 * <p>El modelo V85 lleva las tres fases a la vez. En la fase I solo late el cristal del pecho ({@code core_main_live}). La
 * fase II enciende el cristal izquierdo, y la fase III el derecho, los dos brazos que brotan de las masas y las fisuras
 * verdes. Los engastes ({@code core_left}, {@code core_right}) se ven siempre: lo que aparece es el cristal vivo. Con esto
 * la pose de reposo enseña 297, 298 y 315 cubos, las cifras medidas en {@code docs/V85_GRAN_OSARIO_MEDIDAS.md}.</p>
 */
public final class GreatOssuaryVisualRules {
	private GreatOssuaryVisualRules() {
	}

	public static final String CORE_LEFT_LIVE = "core_left_live";
	public static final String CORE_RIGHT_LIVE = "core_right_live";
	public static final String P3_ARM_A = "p3_arm_a";
	public static final String P3_ARM_B = "p3_arm_b";

	/** Huesos que solo existen a partir de una fase, en el orden en que se comprueban. */
	public static final List<String> PHASED_BONES = List.of(CORE_LEFT_LIVE, CORE_RIGHT_LIVE, P3_ARM_A, P3_ARM_B);

	/** Clip de entrada en escena (la mano sale antes que el cráneo). */
	public static final String SPAWN_CLIP = "spawn";
	/** Sacudida al recibir daño: solo mueve el hueso {@code shock}, así que no corta los ataques. */
	public static final String HURT_CLIP = "hurt";
	/** Derrumbe; se queda en el último fotograma. */
	public static final String DEATH_CLIP = "death";
	/** Ticks que dura {@link #SPAWN_CLIP} (3 s). Mientras tanto el jefe ni anda ni ataca. */
	public static final int SPAWN_TICKS = 60;
	/** Ticks que dura {@link #HURT_CLIP} (0,4 s). Una sacudida nueva no empieza antes. */
	public static final int HURT_TICKS = 8;
	/** Edad mínima antes de lanzar {@link #SPAWN_CLIP}, para que los clientes cercanos ya sigan a la entidad. */
	public static final int SPAWN_TRIGGER_AGE = 2;

	/** Fase acotada a 1–3 (un valor raro del servidor no debe dejar el modelo a medias). */
	public static int clampPhase(int phase) {
		return Math.max(1, Math.min(3, phase));
	}

	/** Primera fase en la que se ve el hueso; 1 para los que no dependen de la fase. */
	public static int firstPhase(String bone) {
		return switch (bone) {
			case CORE_LEFT_LIVE -> 2;
			case CORE_RIGHT_LIVE, P3_ARM_A, P3_ARM_B -> 3;
			default -> 1;
		};
	}

	public static boolean hidden(String bone, int phase) {
		return clampPhase(phase) < firstPhase(bone);
	}

	/** Las fisuras verdes ({@code gran_osario_quebrado_fisuras_fase3.png}) solo se dibujan en la fase III. */
	public static boolean showsFissures(int phase) {
		return clampPhase(phase) >= 3;
	}

	/** Clip de la transición al entrar en {@code newPhase}. */
	public static String phaseClip(int newPhase) {
		return clampPhase(newPhase) >= 3 ? "phase_three" : "phase_two";
	}

	/** Si una sacudida puede empezar ya: la anterior ha terminado. */
	public static boolean hurtReady(long now, long lastHurt) {
		return now - lastHurt >= HURT_TICKS;
	}
}
