package dev.aptitudes.mob.ai;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * IA-1: «turnos» de grupo. Cada objetivo admite como mucho {@link #capacity()} fichas a la vez; un ataque consume las
 * fichas de su {@link TelegraphedMove.Reach#cost()}. Las fichas son arrendamientos con caducidad, así que un mob que
 * desaparece sin liberar no bloquea el turno para siempre y el mapa queda acotado. Puro; una instancia por mundo,
 * usada solo desde el hilo del servidor.
 */
public final class AttackTokenRules {
	/** Atacantes simultáneos por jugador para los mobs del marco (decisión de diseño, sin opción por ahora). */
	public static final int DEFAULT_CAPACITY = 2;
	/** Margen tras la duración del ataque antes de que la ficha caduque sola. */
	public static final int LEASE_MARGIN = 20;

	private record Lease(int cost, long expires) {}

	private final int capacity;
	private final Map<UUID, Map<UUID, Lease>> byTarget = new HashMap<>();

	public AttackTokenRules(int capacity) {
		this.capacity = Math.max(1, capacity);
	}

	public int capacity() {
		return capacity;
	}

	/**
	 * Intenta reservar turno. Idempotente para el mismo mob (renueva la caducidad). Un coste mayor que la capacidad se
	 * trata como la capacidad entera.
	 */
	public boolean acquire(UUID target, UUID holder, int cost, long now, long expires) {
		Map<UUID, Lease> leases = byTarget.computeIfAbsent(target, ignored -> new HashMap<>());
		purge(leases, now);
		int need = Math.clamp(cost, 1, capacity);
		Lease own = leases.get(holder);
		int used = 0;
		for (Lease lease : leases.values()) used += lease.cost();
		if (own != null) used -= own.cost();
		if (used + need > capacity) {
			if (leases.isEmpty()) byTarget.remove(target);
			return false;
		}
		leases.put(holder, new Lease(need, Math.max(expires, now + 1)));
		return true;
	}

	public void release(UUID target, UUID holder) {
		Map<UUID, Lease> leases = byTarget.get(target);
		if (leases == null) return;
		leases.remove(holder);
		if (leases.isEmpty()) byTarget.remove(target);
	}

	public void removeTarget(UUID target) {
		byTarget.remove(target);
	}

	public void removeHolder(UUID holder) {
		for (Iterator<Map<UUID, Lease>> it = byTarget.values().iterator(); it.hasNext(); ) {
			Map<UUID, Lease> leases = it.next();
			leases.remove(holder);
			if (leases.isEmpty()) it.remove();
		}
	}

	/** Fichas ocupadas ahora sobre un objetivo (purga las caducadas). */
	public int used(UUID target, long now) {
		Map<UUID, Lease> leases = byTarget.get(target);
		if (leases == null) return 0;
		purge(leases, now);
		if (leases.isEmpty()) {
			byTarget.remove(target);
			return 0;
		}
		int used = 0;
		for (Lease lease : leases.values()) used += lease.cost();
		return used;
	}

	/** IA-2: quién tiene turno ahora sobre un objetivo (purga las caducadas; copia, en orden de llegada no garantizado). */
	public List<UUID> holders(UUID target, long now) {
		Map<UUID, Lease> leases = byTarget.get(target);
		if (leases == null) return List.of();
		purge(leases, now);
		if (leases.isEmpty()) {
			byTarget.remove(target);
			return List.of();
		}
		return new ArrayList<>(leases.keySet());
	}

	/** Número de objetivos con alguna ficha registrada (para pruebas y diagnóstico). */
	public int trackedTargets() {
		return byTarget.size();
	}

	private static void purge(Map<UUID, Lease> leases, long now) {
		leases.values().removeIf(lease -> lease.expires() <= now);
	}
}
