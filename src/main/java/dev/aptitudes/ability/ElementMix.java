package dev.aptitudes.ability;

import dev.aptitudes.role.Element;
import dev.aptitudes.role.Fusion;
import dev.aptitudes.role.MixRules;
import dev.aptitudes.role.RoleManager;
import dev.aptitudes.util.SessionCleanup;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * V103: carga de la mezcla al vuelo por jugador, en memoria (reglas en {@link MixRules}). Las activas consultan
 * {@link #fusionFor} al lanzarse; {@link #commit} gasta o renueva la carga cuando el lanzamiento ya se ha aceptado, así
 * que un Proyectil que no encuentra objetivo no la pierde.
 */
public final class ElementMix {
	private record Charge(Element element, long until) {
	}

	private static final Map<UUID, Charge> CHARGES =
			SessionCleanup.global().playerMap("elementalist.mix", new HashMap<>());

	private ElementMix() {
	}

	/** Fusión con la que saldría {@code ability} ahora mismo, o {@code null} si sale el elemento activo normal. */
	@Nullable
	static Fusion fusionFor(ServerPlayerEntity p, Element active, String ability) {
		Charge charge = CHARGES.get(p.getUuid());
		return charge == null ? null
				: MixRules.fuse(charge.element().key(), charge.until(), KitSupport.now(p), active.key(), ability);
	}

	/** Tras aceptar el lanzamiento: gasta la carga si hubo fusión o deja cargado el elemento activo. Devuelve la fusión. */
	@Nullable
	static Fusion commit(ServerPlayerEntity p, Element active, String ability) {
		if (!MixRules.charges(ability)) return null;
		Fusion fusion = fusionFor(p, active, ability);
		if (fusion != null) {
			CHARGES.remove(p.getUuid());
		} else {
			int tide = RoleManager.activeRank(p, "elementalist_n1");
			CHARGES.put(p.getUuid(), new Charge(active, KitSupport.now(p) + MixRules.windowTicks(tide)));
		}
		return fusion;
	}

	/** Texto del HUD: la fusión que está lista o el elemento cargado ({@code null} si no hay carga). */
	@Nullable
	static String hudKey(ServerPlayerEntity p, Element active) {
		Charge charge = CHARGES.get(p.getUuid());
		if (charge == null || KitSupport.now(p) > charge.until()) return null;
		Fusion ready = Fusion.of(charge.element().key(), active.key());
		return ready != null ? ready.translationKey(ElementEvolution.level(p, ready)) : charge.element().translationKey();
	}

	public static void clear(ServerPlayerEntity p) {
		CHARGES.remove(p.getUuid());
	}
}
