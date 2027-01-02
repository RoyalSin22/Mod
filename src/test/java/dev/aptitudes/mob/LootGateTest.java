package dev.aptitudes.mob;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LootGateTest {
	@Test public void erranteNeedsPlayerKillAndAFogThatAllowsItsVeil() {
		assertTrue(LootGate.erranteDrops(true, false, true));
		assertFalse(LootGate.erranteDrops(false, false, true));
		assertFalse(LootGate.erranteDrops(true, true, true));
		assertFalse(LootGate.erranteDrops(true, false, false)); // natural o de una Niebla ya cerrada
	}

	@Test public void osarioOnlyDropsWhenBornDuringTheEvent() {
		assertTrue(LootGate.osarioDrops(true));
		assertFalse(LootGate.osarioDrops(false));
	}

	@Test public void extraRollNeverBeatsTheNormalDeath() {
		LootGate closed = (causedByPlayer, adminKill) -> false;
		LootGate open = (causedByPlayer, adminKill) -> true;
		assertFalse(LootGate.extraRollAllowed(closed, false));
		assertTrue(LootGate.extraRollAllowed(open, false));
		// Las criaturas sin filtro propio conservan su tirada extra.
		assertTrue(LootGate.extraRollAllowed(new Object(), false));
	}

	@Test public void extraRollIsJudgedAsAPlayerKillAndKeepsTheAdminKillFlag() {
		StringBuilder asked = new StringBuilder();
		LootGate.extraRollAllowed((LootGate) (causedByPlayer, adminKill) -> {
			asked.append(causedByPlayer).append(' ').append(adminKill);
			return true;
		}, true);
		assertEquals("true true", asked.toString());
	}
}
