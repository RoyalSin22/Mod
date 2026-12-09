package dev.aptitudes.util;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class SessionCleanupTest {
	private static final UUID A = new UUID(0, 1);
	private static final UUID B = new UUID(0, 2);

	@Test
	public void hooksRunInRegistrationOrder() {
		SessionCleanup c = new SessionCleanup();
		List<String> order = new ArrayList<>();
		c.onPlayerLeft("uno", id -> order.add("uno"));
		c.onPlayerLeft("dos", id -> order.add("dos"));
		c.onPlayerLeft("tres", id -> order.add("tres"));
		SessionCleanup.Report report = c.firePlayerLeft(A);
		assertEquals(List.of("uno", "dos", "tres"), order);
		assertEquals(3, report.ran());
		assertTrue(report.ok());
	}

	@Test
	public void aFailingHookDoesNotStopTheOthers() {
		SessionCleanup c = new SessionCleanup();
		List<String> ran = new ArrayList<>();
		c.onServerStopped("antes", () -> ran.add("antes"));
		c.onServerStopped("roto", () -> { throw new IllegalStateException("fallo"); });
		c.onServerStopped("despues", () -> ran.add("despues"));
		SessionCleanup.Report report = c.fireServerStopped();
		assertEquals(List.of("antes", "despues"), ran);
		assertEquals(3, report.ran());
		assertEquals(1, report.failures().size());
		assertEquals("roto", report.failures().get(0).name());
		assertFalse(report.ok());
	}

	@Test
	public void duplicateNamesInTheSameScopeAreRejected() {
		SessionCleanup c = new SessionCleanup();
		c.onPlayerLeft("x", id -> { });
		assertThrows(IllegalStateException.class, () -> c.onPlayerLeft("x", id -> { }));
		// El mismo nombre en otro ámbito es válido (los atajos lo usan así).
		c.onServerStopped("x", () -> { });
		assertThrows(IllegalArgumentException.class, () -> c.onEntityGone(" ", id -> { }));
		assertThrows(NullPointerException.class, () -> c.onPeriodic("nulo", null));
	}

	@Test
	public void playerMapForgetsOnLeaveAndClearsOnStop() {
		SessionCleanup c = new SessionCleanup();
		Map<UUID, Integer> map = new HashMap<>();
		assertSame(map, c.playerMap("p", map));
		map.put(A, 1);
		map.put(B, 2);
		c.fireEntityGone(A); // no es un ámbito del mapa de jugador
		assertEquals(2, map.size());
		c.firePlayerLeft(A);
		assertEquals(Map.of(B, 2), map);
		c.fireServerStopped();
		assertTrue(map.isEmpty());
	}

	@Test
	public void entityMapForgetsOnGoneOnLeaveAndClearsOnStop() {
		SessionCleanup c = new SessionCleanup();
		Map<UUID, String> map = c.entityMap("e", new HashMap<>());
		map.put(A, "criatura");
		map.put(B, "jugador");
		c.fireEntityGone(A);
		assertFalse(map.containsKey(A));
		c.firePlayerLeft(B);
		assertTrue(map.isEmpty());
		map.put(A, "otra");
		c.fireServerStopped();
		assertTrue(map.isEmpty());
		assertEquals(1, c.count(SessionCleanup.Scope.ENTITY_GONE));
		assertEquals(1, c.count(SessionCleanup.Scope.PLAYER_LEFT));
		assertEquals(1, c.count(SessionCleanup.Scope.SERVER_STOPPED));
	}

	@Test
	public void sessionOnlyClearsOnlyOnStop() {
		SessionCleanup c = new SessionCleanup();
		List<String> list = c.sessionOnly("s", new ArrayList<>());
		list.add("tarea");
		c.firePlayerLeft(A);
		c.fireEntityGone(A);
		c.firePeriodic(1_000_000);
		assertEquals(1, list.size());
		c.fireServerStopped();
		assertTrue(list.isEmpty());
	}

	@Test
	public void sessionMapClearsOnlyOnStop() {
		SessionCleanup c = new SessionCleanup();
		Map<UUID, Integer> map = c.sessionMap("m", new HashMap<>());
		map.put(A, 1);
		c.firePlayerLeft(A);
		c.fireEntityGone(A);
		c.firePeriodic(1_000_000);
		assertEquals(Map.of(A, 1), map);
		c.fireServerStopped();
		assertTrue(map.isEmpty());
		assertEquals(1, c.count(SessionCleanup.Scope.SERVER_STOPPED));
	}

	@Test
	public void readyAtMapSurvivesDisconnectAndPrunesOnlyExpired() {
		SessionCleanup c = new SessionCleanup();
		Map<UUID, Integer> ready = c.readyAtMap("r", new HashMap<>());
		ready.put(A, 100);
		ready.put(B, 500);
		c.firePlayerLeft(A); // reconectar no reinicia la espera
		assertEquals(2, ready.size());
		c.firePeriodic(100); // listo en 100 con now = 100: ya cumplida
		assertEquals(Map.of(B, 500), ready);
		c.firePeriodic(499);
		assertEquals(Map.of(B, 500), ready);
		c.fireServerStopped();
		assertTrue(ready.isEmpty());
	}

	@Test
	public void pruneExpiredKeepsEveryAnswerOfAReadyAtCheck() {
		Map<String, Long> ready = new HashMap<>();
		ready.put("pasada", 10L);
		ready.put("justa", 50L);
		ready.put("futura", 51L);
		ready.put("nula", null);
		long now = 50;
		// Antes de podar: bloqueada si listoEn > now.
		Map<String, Boolean> before = new HashMap<>();
		for (String k : List.of("pasada", "justa", "futura", "nula", "ausente")) {
			Long v = ready.get(k);
			before.put(k, v != null && v > now);
		}
		assertEquals(3, SessionCleanup.pruneExpired(ready, now));
		assertEquals(Map.of("futura", 51L), ready);
		for (Map.Entry<String, Boolean> e : before.entrySet()) {
			Long v = ready.get(e.getKey());
			assertEquals(e.getKey(), e.getValue(), v != null && v > now);
		}
	}

	@Test
	public void aHookMayRegisterAnotherWhileFiring() {
		SessionCleanup c = new SessionCleanup();
		List<String> ran = new ArrayList<>();
		c.onPeriodic("padre", now -> {
			if (c.count(SessionCleanup.Scope.PERIODIC) == 1) c.onPeriodic("hijo", t -> ran.add("hijo"));
			ran.add("padre");
		});
		c.firePeriodic(0);
		assertEquals(List.of("padre"), ran);
		c.firePeriodic(1);
		assertEquals(List.of("padre", "padre", "hijo"), ran);
	}
}
