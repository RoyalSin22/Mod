package dev.aptitudes.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.LongConsumer;

/**
 * Registro común de limpieza del estado en memoria (OPT-1, {@code docs/AUDITORIA_MEMORIA.md} §5). Lógica pura, sin
 * Minecraft: cada sistema declara aquí qué hay que olvidar cuando un jugador se va, cuando una criatura desaparece,
 * cuando para el servidor o periódicamente; {@code SessionCleanupHooks} lo conecta con los eventos de Fabric.
 *
 * <p>Hilos: el registro ocurre al cargar las clases (normalmente en el hilo del servidor o en la inicialización) y los
 * disparos en el hilo del servidor. Las listas son {@link CopyOnWriteArrayList}: se recorren sin bloqueos y admiten que
 * un gancho cargue una clase que registre otro gancho durante un disparo (se ejecutará a partir del siguiente).</p>
 *
 * <p>Un gancho que lanza una excepción no impide que se ejecuten los demás; el fallo queda en el {@link Report} para
 * que quien dispara lo registre.</p>
 */
public final class SessionCleanup {
	/** Cada cuántos ticks se disparan los ganchos periódicos (1 min). */
	public static final int PERIOD_TICKS = 1200;

	private static final SessionCleanup GLOBAL = new SessionCleanup();

	public enum Scope { PLAYER_LEFT, ENTITY_GONE, SERVER_STOPPED, PERIODIC }

	/** Resultado de un disparo: ganchos ejecutados y los que fallaron. */
	public record Report(int ran, List<Failure> failures) {
		public boolean ok() {
			return failures.isEmpty();
		}
	}

	public record Failure(String name, RuntimeException error) {}

	private record Hook<T>(String name, T action) {}

	private final Set<String> names = ConcurrentHashMap.newKeySet();
	private final List<Hook<Consumer<UUID>>> playerLeft = new CopyOnWriteArrayList<>();
	private final List<Hook<Consumer<UUID>>> entityGone = new CopyOnWriteArrayList<>();
	private final List<Hook<Runnable>> serverStopped = new CopyOnWriteArrayList<>();
	private final List<Hook<LongConsumer>> periodic = new CopyOnWriteArrayList<>();

	/** Instancia del mod. Las pruebas crean la suya con el constructor. */
	public static SessionCleanup global() {
		return GLOBAL;
	}

	// ------------------------------------------------------------------ Registro

	/** Un jugador se desconecta (también ocurre para todos al parar el servidor). */
	public void onPlayerLeft(String name, Consumer<UUID> action) {
		playerLeft.add(new Hook<>(claim(Scope.PLAYER_LEFT, name), Objects.requireNonNull(action, "action")));
	}

	/** Una criatura (no jugador) muere o se descarga. */
	public void onEntityGone(String name, Consumer<UUID> action) {
		entityGone.add(new Hook<>(claim(Scope.ENTITY_GONE, name), Objects.requireNonNull(action, "action")));
	}

	/** El servidor ha parado: todo lo que dependa del mundo cerrado debe desaparecer. */
	public void onServerStopped(String name, Runnable action) {
		serverStopped.add(new Hook<>(claim(Scope.SERVER_STOPPED, name), Objects.requireNonNull(action, "action")));
	}

	/** Cada {@link #PERIOD_TICKS} ticks del servidor; recibe el tick actual. */
	public void onPeriodic(String name, LongConsumer action) {
		periodic.add(new Hook<>(claim(Scope.PERIODIC, name), Objects.requireNonNull(action, "action")));
	}

	/** Mapa indexado por jugador: se olvida al desconectar y se vacía al parar. Devuelve el mismo mapa. */
	public <V> Map<UUID, V> playerMap(String name, Map<UUID, V> map) {
		Objects.requireNonNull(map, "map");
		onPlayerLeft(name, map::remove);
		onServerStopped(name, map::clear);
		return map;
	}

	/**
	 * Mapa indexado por criatura (puede contener jugadores): se olvida cuando la criatura muere o se descarga, cuando
	 * el jugador se desconecta, y se vacía al parar. Devuelve el mismo mapa.
	 */
	public <V> Map<UUID, V> entityMap(String name, Map<UUID, V> map) {
		Objects.requireNonNull(map, "map");
		onEntityGone(name, map::remove);
		onPlayerLeft(name, map::remove);
		onServerStopped(name, map::clear);
		return map;
	}

	/** Mapa que solo vive mientras dura el servidor: se vacía al parar. Devuelve el mismo mapa. */
	public <K, V> Map<K, V> sessionMap(String name, Map<K, V> map) {
		Objects.requireNonNull(map, "map");
		onServerStopped(name, map::clear);
		return map;
	}

	/** Lista que solo vive mientras dura el servidor: se vacía al parar. Devuelve la misma lista. */
	public <E> List<E> sessionOnly(String name, List<E> collection) {
		Objects.requireNonNull(collection, "collection");
		onServerStopped(name, collection::clear);
		return collection;
	}

	/**
	 * Esperas en memoria (valor = tick en que vuelve a estar listo): <b>no</b> se borran al desconectar, para que
	 * reconectar no reinicie la espera; se vacían al parar y se podan periódicamente las ya cumplidas.
	 */
	public <K, N extends Number> Map<K, N> readyAtMap(String name, Map<K, N> map) {
		Objects.requireNonNull(map, "map");
		onServerStopped(name, map::clear);
		onPeriodic(name, now -> pruneExpired(map, now));
		return map;
	}

	/**
	 * Quita las entradas cuyo tick de «listo» ya pasó ({@code valor <= now}) o es nulo. Para una espera que se
	 * consulta como {@code listoEn > now ⇒ bloqueado}, quitar esas entradas no cambia ninguna respuesta.
	 *
	 * @return número de entradas quitadas
	 */
	public static int pruneExpired(Map<?, ? extends Number> map, long now) {
		int before = map.size();
		map.values().removeIf(v -> v == null || v.longValue() <= now);
		return before - map.size();
	}

	// ------------------------------------------------------------------ Disparo

	public Report firePlayerLeft(UUID player) {
		return fire(playerLeft, action -> action.accept(player));
	}

	public Report fireEntityGone(UUID entity) {
		return fire(entityGone, action -> action.accept(entity));
	}

	public Report fireServerStopped() {
		return fire(serverStopped, Runnable::run);
	}

	public Report firePeriodic(long now) {
		return fire(periodic, action -> action.accept(now));
	}

	/** Número de ganchos registrados en un ámbito (diagnóstico y pruebas). */
	public int count(Scope scope) {
		return switch (scope) {
			case PLAYER_LEFT -> playerLeft.size();
			case ENTITY_GONE -> entityGone.size();
			case SERVER_STOPPED -> serverStopped.size();
			case PERIODIC -> periodic.size();
		};
	}

	private static <T> Report fire(List<Hook<T>> hooks, Consumer<T> run) {
		int ran = 0;
		List<Failure> failures = new ArrayList<>(0);
		for (Hook<T> hook : hooks) {
			ran++;
			try {
				run.accept(hook.action());
			} catch (RuntimeException e) {
				failures.add(new Failure(hook.name(), e));
			}
		}
		return new Report(ran, List.copyOf(failures));
	}

	private String claim(Scope scope, String name) {
		if (name == null || name.isBlank()) throw new IllegalArgumentException("nombre de gancho vacío");
		if (!names.add(scope + ":" + name))
			throw new IllegalStateException("gancho de limpieza duplicado: " + scope + ":" + name);
		return name;
	}
}
