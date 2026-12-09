package dev.aptitudes.mob.ai;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AttackTokenRulesTest {
	private final UUID player = new UUID(0, 1), other = new UUID(0, 2);
	private final UUID a = new UUID(1, 1), b = new UUID(1, 2), c = new UUID(1, 3);

	@Test
	void capacityLimitsSimultaneousAttackers() {
		var tokens = new AttackTokenRules(2);
		assertTrue(tokens.acquire(player, a, 1, 0, 100));
		assertTrue(tokens.acquire(player, b, 1, 0, 100));
		assertFalse(tokens.acquire(player, c, 1, 0, 100));
		assertTrue(tokens.acquire(other, c, 1, 0, 100), "cada objetivo tiene su propio turno");
		tokens.release(player, a);
		assertTrue(tokens.acquire(player, c, 1, 0, 100));
	}

	@Test
	void sameHolderIsIdempotent() {
		var tokens = new AttackTokenRules(2);
		assertTrue(tokens.acquire(player, a, 1, 0, 100));
		assertTrue(tokens.acquire(player, a, 1, 5, 120));
		assertEquals(1, tokens.used(player, 10));
	}

	@Test
	void heavyCostsTwoAndOversizedCostsTheWholeCapacity() {
		var tokens = new AttackTokenRules(2);
		assertTrue(tokens.acquire(player, a, 2, 0, 100));
		assertFalse(tokens.acquire(player, b, 1, 0, 100));
		tokens.release(player, a);
		assertTrue(tokens.acquire(player, a, 9, 0, 100));
		assertEquals(2, tokens.used(player, 0));
	}

	@Test
	void leasesExpireOnTheirOwn() {
		var tokens = new AttackTokenRules(1);
		assertTrue(tokens.acquire(player, a, 1, 0, 40));
		assertFalse(tokens.acquire(player, b, 1, 39, 80));
		assertTrue(tokens.acquire(player, b, 1, 40, 80), "la ficha de a caducó en el tick 40");
		assertEquals(0, tokens.used(player, 80));
		assertEquals(0, tokens.trackedTargets(), "un objetivo sin fichas vivas no ocupa memoria");
	}

	@Test
	void removalsCleanEverything() {
		var tokens = new AttackTokenRules(2);
		tokens.acquire(player, a, 1, 0, 100);
		tokens.acquire(other, a, 1, 0, 100);
		tokens.acquire(other, b, 1, 0, 100);
		tokens.removeHolder(a);
		assertEquals(0, tokens.used(player, 0));
		assertEquals(1, tokens.used(other, 0));
		tokens.removeTarget(other);
		assertEquals(0, tokens.trackedTargets());
		tokens.release(player, c); // liberar algo que no existe no falla
	}

	@Test
	void failedAcquireOnEmptyTargetLeavesNoEntry() {
		var tokens = new AttackTokenRules(1);
		tokens.acquire(player, a, 1, 0, 100);
		tokens.removeHolder(a);
		assertEquals(0, tokens.trackedTargets());
		assertEquals(1, new AttackTokenRules(0).capacity(), "capacidad mínima 1");
	}
}
