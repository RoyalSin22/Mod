package dev.aptitudes.ability;

import dev.aptitudes.Aptitudes;
import dev.aptitudes.logic.ChainRules;
import dev.aptitudes.role.Role;
import dev.aptitudes.role.RoleManager;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * INT-2 (fase C): estilo de cadena del jugador según su rol principal. Solo los cuatro roles con postura de combate (V98) tienen
 * uno propio; las cifras están en {@link ChainRules}.
 */
public final class ChainStyles {
	private ChainStyles() {}

	/** ¿Está activo el encadenamiento ({@code combatChains})? */
	public static boolean enabled() {
		return Aptitudes.config().combatChains;
	}

	public static ChainRules.Style of(ServerPlayerEntity player) {
		Role primary = RoleManager.get(player).primary();
		if (primary == null) return ChainRules.Style.NONE;
		return switch (primary) {
			case BERSERKER -> ChainRules.Style.BERSERKER;
			case LANCER -> ChainRules.Style.LANCER;
			case MONK -> ChainRules.Style.MONK;
			case MAGE -> ChainRules.Style.MAGE;
			default -> ChainRules.Style.NONE;
		};
	}
}
