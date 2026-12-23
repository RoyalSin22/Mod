package dev.aptitudes.guide;

import dev.aptitudes.data.ModAttachments;
import dev.aptitudes.network.LorePayload;
import java.util.Set;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/**
 * Gestor de desbloqueos de lore del Grimorio (v67, T7a).
 *
 * <p>Desbloquea entradas de lore en eventos: encuentros con NPCs, derrotas de jefes, finales de eventos
 * mundiales. Valida en el servidor antes de escribir.
 */
public final class LoreManager {
	private LoreManager() {
	}

	/** Registra los hooks de sincronización de lore. */
	public static void register() {
		// Al conectarse, migrar lo que haga falta y sincronizar el estado de lore del jugador.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			Set<String> migrated = LoreRules.migrateOnJoin(id -> isUnlocked(player, id));
			if (!migrated.isEmpty()) unlockAll(player, migrated, false); // sin avisos: no es un evento nuevo
			sync(player);
		});
	}

	/**
	 * Desbloquea una entrada de lore para un jugador.
	 *
	 * @param player jugador del servidor
	 * @param loreId id de la entrada de lore
	 */
	public static void unlock(ServerPlayerEntity player, String loreId) {
		if (!LoreRules.isValidLoreId(loreId)) return;
		unlockAll(player, Set.of(loreId));
	}

	/**
	 * Desbloquea múltiples entradas de lore para un jugador.
	 *
	 * @param player jugador del servidor
	 * @param loreIds ids de las entradas de lore
	 */
	public static void unlockAll(ServerPlayerEntity player, Set<String> loreIds) {
		unlockAll(player, loreIds, true);
	}

	/** @param notify si se avisa en el chat de las entradas recién desbloqueadas que tienen aviso (MEM-1) */
	private static void unlockAll(ServerPlayerEntity player, Set<String> loreIds, boolean notify) {
		LoreState state = player.getAttachedOrCreate(ModAttachments.LORE);
		LoreState updated = state.unlockAll(loreIds);
		if (updated != state) {
			player.setAttached(ModAttachments.LORE, updated);
			sync(player); // V71: el Grimorio del cliente se entera al momento
			if (notify) {
				for (String id : loreIds) {
					String key = LoreRules.noticeKey(id);
					// Solo lo que no estaba desbloqueado antes: el aviso sale una vez por jugador.
					if (key != null && !state.isUnlocked(id)) {
						player.sendMessage(Text.translatable(key).formatted(Formatting.DARK_PURPLE, Formatting.ITALIC), false);
					}
				}
			}
		}
	}

	/**
	 * Desbloquea lore al hablar con el aldeano del gremio.
	 *
	 * @param player jugador del servidor
	 * @param whichEvent cuál evento se activó ("fog" o "rain")
	 */
	public static void unlocksOnGuildmasterTalk(ServerPlayerEntity player, String whichEvent) {
		Set<String> toUnlock = LoreRules.unlocksOnGuildmasterTalk(whichEvent);
		if (!toUnlock.isEmpty()) {
			unlockAll(player, toUnlock);
		}
	}

	/** Desbloquea lore al encontrar/derrotar al Custodio. */
	public static void unlocksOnCustodianEncounter(ServerPlayerEntity player) {
		unlockAll(player, LoreRules.unlocksOnCustodianEncounter());
	}

	/** Desbloquea lore al completar la cámara de diamante. */
	public static void unlocksOnDiamondChamberComplete(ServerPlayerEntity player) {
		unlockAll(player, LoreRules.unlocksOnDiamondChamberComplete());
	}

	/** Desbloquea lore al sacrificar el Damnorath en la Hoguera. */
	public static void unlocksOnDamnorathSacrifice(ServerPlayerEntity player) {
		unlockAll(player, LoreRules.unlocksOnDamnorathSacrifice());
	}

	/** D-13: al empezar un Eclipse; solo el sacrificio del Damnorath desbloquea la entrada del sacrificio. */
	public static void unlocksOnEclipseStart(ServerPlayerEntity player, boolean damnorathSacrifice) {
		unlockAll(player, LoreRules.unlocksOnEclipseStart(damnorathSacrifice));
	}

	/** Desbloquea lore al finalizar el Eclipse (evento global). */
	public static void unlocksOnEclipseEnd(ServerPlayerEntity player) {
		unlockAll(player, LoreRules.unlocksOnEclipseEnd());
	}

	/** Desbloquea lore al superar la Cripta de la Niebla (V69). */
	public static void unlocksOnCryptCleared(ServerPlayerEntity player) {
		unlockAll(player, LoreRules.unlocksOnCryptCleared());
	}

	/** V72: sobrevivir a un Eclipse; el segundo revela el lore del segundo arco. */
	public static void unlocksOnEclipseSurvived(ServerPlayerEntity player) {
		unlockAll(player, LoreRules.unlocksOnEclipseSurvived(id -> isUnlocked(player, id)));
	}

	/** LOR-2: vencer al Coloso de las Tres Torres. */
	public static void unlocksOnColossusFallen(ServerPlayerEntity player) {
		unlockAll(player, LoreRules.unlocksOnColossusFallen());
	}

	/** LOR-2: caer un Guardián Desmontado de las Tres Torres. */
	public static void unlocksOnVassalFallen(ServerPlayerEntity player) {
		unlockAll(player, LoreRules.unlocksOnVassalFallen());
	}

	/** LOR-2: vencer al campeón de un campamento. */
	public static void unlocksOnCampChampionDefeated(ServerPlayerEntity player) {
		unlockAll(player, LoreRules.unlocksOnCampChampionDefeated());
	}

	/** Retorna True si un lore está desbloqueado para el jugador. */
	public static boolean isUnlocked(ServerPlayerEntity player, String loreId) {
		LoreState state = player.getAttachedOrCreate(ModAttachments.LORE);
		return state.isUnlocked(loreId);
	}

	/** Envía el estado de lore del jugador al cliente. */
	public static void sync(ServerPlayerEntity player) {
		if (!ServerPlayNetworking.canSend(player, LorePayload.ID)) return;
		LoreState state = player.getAttachedOrCreate(ModAttachments.LORE);
		ServerPlayNetworking.send(player, new LorePayload(state));
	}
}
