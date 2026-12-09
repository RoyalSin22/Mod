package dev.aptitudes.util;

import dev.aptitudes.Aptitudes;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Conecta {@link SessionCleanup} con los eventos de Fabric (OPT-1). Se registra una sola vez en la inicialización.
 *
 * <p>Las criaturas se olvidan al descargarse y, por si la descarga no saltara al morir, también en {@code AFTER_DEATH}
 * (olvidar dos veces es inocuo). Los jugadores quedan fuera de esos dos eventos: su estado se olvida al desconectar,
 * como hasta ahora, y no al morir ni al cambiar de dimensión.</p>
 */
public final class SessionCleanupHooks {
	private SessionCleanupHooks() {
	}

	public static void register() {
		SessionCleanup cleanup = SessionCleanup.global();
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
				log("desconexión", cleanup.firePlayerLeft(handler.getPlayer().getUuid())));
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
			if (!(entity instanceof PlayerEntity)) log("descarga", cleanup.fireEntityGone(entity.getUuid()));
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (!(entity instanceof PlayerEntity)) log("muerte", cleanup.fireEntityGone(entity.getUuid()));
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTicks() % SessionCleanup.PERIOD_TICKS == 0) log("poda", cleanup.firePeriodic(server.getTicks()));
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> log("parada", cleanup.fireServerStopped()));
	}

	private static void log(String when, SessionCleanup.Report report) {
		for (SessionCleanup.Failure failure : report.failures())
			Aptitudes.LOGGER.error("Fallo al limpiar '{}' ({})", failure.name(), when, failure.error());
	}
}
