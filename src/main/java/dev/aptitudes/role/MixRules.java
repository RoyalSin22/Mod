package dev.aptitudes.role;

import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * V103: mezcla al vuelo. Una activa elemental deja cargado su elemento durante unos segundos; si cambias de elemento,
 * la siguiente activa que mezcla sale como la fusión de los dos. Puro (sin Minecraft); el estado está en
 * {@code ability/ElementMix}.
 */
public final class MixRules {
	public static final int WINDOW_TICKS = 80;
	/** «Cambio de marea» alarga la ventana 1 s por rango. */
	public static final int TIDE_EXTRA_TICKS = 20;

	/** Proyectil, Estallido, Ráfaga y Lanza: cargan y salen fusionadas. */
	private static final Set<String> MIXES = Set.of("elemental_bolt", "elemental_burst", "elemental_barrage", "elementalist_n3");
	/** Aura, Muro y Tótem: solo dejan el elemento cargado. */
	private static final Set<String> CHARGE_ONLY = Set.of("elemental_aura", "elementalist_n4", "elementalist_n6");

	private MixRules() {
	}

	public static int windowTicks(int tideRank) {
		return WINDOW_TICKS + TIDE_EXTRA_TICKS * Math.max(0, tideRank);
	}

	public static boolean mixes(String ability) {
		return MIXES.contains(ability);
	}

	public static boolean charges(String ability) {
		return MIXES.contains(ability) || CHARGE_ONLY.contains(ability);
	}

	/** Fusión con la que sale {@code ability}, o {@code null} si sale el elemento activo normal. {@code until} es inclusivo. */
	@Nullable
	public static Fusion fuse(@Nullable String charged, long until, long now, @Nullable String active, String ability) {
		return charged == null || now > until || !mixes(ability) ? null : Fusion.of(charged, active);
	}
}
