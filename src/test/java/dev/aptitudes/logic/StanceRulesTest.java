package dev.aptitudes.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StanceRulesTest {
	@Test
	void timerResetsOnEngagementAndDecaysToZero() {
		assertEquals(StanceRules.HOLD_TICKS, StanceRules.nextTimer(0, true));
		assertEquals(StanceRules.HOLD_TICKS, StanceRules.nextTimer(5, true));
		assertEquals(4, StanceRules.nextTimer(5, false));
		assertEquals(0, StanceRules.nextTimer(0, false));
		int t = StanceRules.HOLD_TICKS;
		for (int i = 0; i < StanceRules.HOLD_TICKS; i++) t = StanceRules.nextTimer(t, false);
		assertEquals(0, t);
	}

	@Test
	void stanceNeedsWeaponTimerAndFreeLocomotion() {
		assertTrue(StanceRules.active(10, true, false));
		assertFalse(StanceRules.active(0, true, false));
		assertFalse(StanceRules.active(10, false, false));
		assertFalse(StanceRules.active(10, true, true));
	}

	@Test
	void anyBlockingStateBlocks() {
		assertFalse(StanceRules.blocked(false, false, false, false, false, false, false, false));
		assertTrue(StanceRules.blocked(true, false, false, false, false, false, false, false));
		assertTrue(StanceRules.blocked(false, true, false, false, false, false, false, false));
		assertTrue(StanceRules.blocked(false, false, true, false, false, false, false, false));
		assertTrue(StanceRules.blocked(false, false, false, true, false, false, false, false));
		assertTrue(StanceRules.blocked(false, false, false, false, true, false, false, false));
		assertTrue(StanceRules.blocked(false, false, false, false, false, true, false, false));
		assertTrue(StanceRules.blocked(false, false, false, false, false, false, true, false));
		assertTrue(StanceRules.blocked(false, false, false, false, false, false, false, true));
	}

	@Test
	void everyStanceHasAnAnimationName() {
		for (StanceRules.Stance s : StanceRules.Stance.values()) {
			assertTrue(s.animation().startsWith("stance_"));
			assertTrue(PlayerAnimIds.ALL.contains(s.animation()));
		}
	}

	// EST-1
	@Test
	void everyRoleHasAStance() {
		String[] keys = {"berserker", "mage", "assassin", "herbalist", "engineer", "lancer", "swordsman", "paladin", "necromancer",
				"druid", "merchant", "monk", "shapeshifter", "gunslinger", "weapon_summoner", "hunter", "bard", "warlock", "tamer",
				"elementalist"};
		for (String key : keys) assertNotNull(StanceRules.forRole(key), key);
		assertEquals(StanceRules.Template.ARCANE_FOCUS, StanceRules.forRole("elementalist").template(), "el Chamán, tras V103");
		assertNull(StanceRules.forRole(null));
		assertEquals(keys.length, StanceRules.Stance.values().length);
	}

	@Test
	void templatesFollowTheApprovedTable() {
		assertEquals(StanceRules.Template.HEAVY, StanceRules.forRole("berserker").template());
		assertEquals(StanceRules.Template.BLADE_GUARD, StanceRules.forRole("lancer").template());
		assertEquals(StanceRules.Template.LIGHT_BLADE, StanceRules.forRole("monk").template());
		assertEquals(StanceRules.Template.ARCANE_FOCUS, StanceRules.forRole("weapon_summoner").template());
		assertEquals(StanceRules.Template.MARKSMAN, StanceRules.forRole("gunslinger").template());
		assertEquals(StanceRules.Template.SUPPORT, StanceRules.forRole("tamer").template());
	}

	@Test
	void phaseNeedsTheOwnWeaponAndIgnoresSprinting() {
		assertEquals(StanceRules.Phase.NONE, StanceRules.phase(false, false, 30));
		assertEquals(StanceRules.Phase.NONE, StanceRules.phase(true, true, 30));
		assertEquals(StanceRules.Phase.COMBAT, StanceRules.phase(true, false, 1));
		assertEquals(StanceRules.Phase.IDLE, StanceRules.phase(true, false, 0));
	}

	@Test
	void everyTemplateHasAnEdgeADrawbackAndAnIdleEffect() {
		for (StanceRules.Template t : StanceRules.Template.values()) {
			var combat = StanceRules.effects(t, StanceRules.Phase.COMBAT);
			assertTrue(combat.stream().anyMatch(e -> e.amount() > 0), t + ": ventaja");
			assertTrue(combat.stream().anyMatch(e -> e.amount() < 0), t + ": contrapartida");
			assertFalse(StanceRules.effects(t, StanceRules.Phase.IDLE).isEmpty(), t + ": fuera de combate");
			assertTrue(StanceRules.effects(t, StanceRules.Phase.NONE).isEmpty());
			for (StanceRules.Phase p : StanceRules.Phase.values())
				assertEquals(StanceRules.effects(t, p).size(),
						StanceRules.effects(t, p).stream().map(StanceRules.Effect::stat).distinct().count(), t + " " + p + ": una vez cada stat");
		}
	}

	@Test
	void approvedNumbersAndSmallMultipliers() {
		assertEquals(0.08, StanceRules.amount(StanceRules.Template.LIGHT_BLADE, StanceRules.Phase.COMBAT, StanceRules.Stat.ATTACK_SPEED), 1e-9);
		assertEquals(-2, StanceRules.amount(StanceRules.Template.LIGHT_BLADE, StanceRules.Phase.COMBAT, StanceRules.Stat.ARMOR), 1e-9);
		assertEquals(0.5, StanceRules.amount(StanceRules.Template.BLADE_GUARD, StanceRules.Phase.COMBAT, StanceRules.Stat.ENTITY_REACH), 1e-9);
		assertEquals(-0.06, StanceRules.amount(StanceRules.Template.HEAVY, StanceRules.Phase.COMBAT, StanceRules.Stat.MOVE_SPEED), 1e-9);
		assertEquals(1.25, StanceRules.multiplier(StanceRules.Template.ARCANE_FOCUS, StanceRules.Phase.IDLE, StanceRules.Stat.ENERGY_REGEN), 1e-9);
		assertEquals(1.10, StanceRules.multiplier(StanceRules.Template.SUPPORT, StanceRules.Phase.COMBAT, StanceRules.Stat.HEALING), 1e-9);
		assertEquals(0.95, StanceRules.multiplier(StanceRules.Template.SUPPORT, StanceRules.Phase.COMBAT, StanceRules.Stat.MELEE_DAMAGE), 1e-9);
		assertEquals(1.0, StanceRules.multiplier(StanceRules.Template.SUPPORT, StanceRules.Phase.NONE, StanceRules.Stat.HEALING), 1e-9);
		for (StanceRules.Template t : StanceRules.Template.values())
			for (StanceRules.Phase p : StanceRules.Phase.values())
				for (StanceRules.Effect e : StanceRules.effects(t, p))
					if (e.stat() != StanceRules.Stat.ARMOR && e.stat() != StanceRules.Stat.SAFE_FALL && e.stat() != StanceRules.Stat.LUCK
							&& e.stat() != StanceRules.Stat.ENTITY_REACH)
						assertTrue(Math.abs(e.amount()) <= 0.25, t + " " + e);
	}
}
