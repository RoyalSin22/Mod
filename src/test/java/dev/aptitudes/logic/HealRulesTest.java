package dev.aptitudes.logic;

import dev.aptitudes.logic.CombatTelemetryRules.Sample;
import dev.aptitudes.logic.HealRules.Kind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HealRulesTest {
	@Test
	void onlyActiveSupportGetsTheStanceBonus() {
		for (Kind kind : Kind.values()) {
			assertEquals(kind == Kind.SUPPORT, kind.stanceBonus(), kind.name());
		}
	}

	@Test
	void onlySupportGivesASignal() {
		assertTrue(Kind.SUPPORT.signal());
		assertTrue(Kind.SUPPORT_PERIODIC.signal());
		assertFalse(Kind.SUPPORT_MEASURED.signal());
		assertFalse(Kind.SELF.signal());
		assertFalse(Kind.LIFESTEAL.signal());
		assertFalse(Kind.REGEN.signal());
		assertFalse(Kind.ITEM.signal());
		assertFalse(Kind.PET.signal());
	}

	@Test
	void theBonusOnlyScalesSupport() {
		assertEquals(11.0f, HealRules.amount(Kind.SUPPORT, 10, 1.10), 1e-6);
		assertEquals(10.0f, HealRules.amount(Kind.LIFESTEAL, 10, 1.10), 1e-6);
		assertEquals(10.0f, HealRules.amount(Kind.REGEN, 10, 1.10), 1e-6);
	}

	@Test
	void nothingIsHealedOnADeadTargetOrWithoutAmount() {
		assertFalse(HealRules.applies(0, 4));
		assertFalse(HealRules.applies(10, 0));
		assertFalse(HealRules.applies(10, -1));
		assertFalse(HealRules.applies(10, Float.NaN));
		assertTrue(HealRules.applies(10, 1));
	}

	@Test
	void telemetryKeepsSupportApartFromTheRest() {
		Sample s = new Sample();
		s.addHeal(Kind.SUPPORT, 6, 2);
		s.addHeal(Kind.SUPPORT_PERIODIC, 1, 0);
		s.addHeal(Kind.SUPPORT_MEASURED, 3, 0);
		s.addHeal(Kind.LIFESTEAL, 5, 9);
		s.addHeal(Kind.ITEM, 4, 0);
		assertEquals(10, s.healEffective, 1e-9);
		assertEquals(2, s.healOver, 1e-9);
		assertEquals(5, s.otherHeal(Kind.LIFESTEAL), 1e-9);
		assertEquals(4, s.otherHeal(Kind.ITEM), 1e-9);
		assertEquals(0, s.otherHeal(Kind.SELF), 0);

		Sample group = new Sample();
		group.merge(s);
		group.merge(s);
		assertEquals(10, group.otherHeal(Kind.LIFESTEAL), 1e-9);
		assertEquals(20, group.healEffective, 1e-9);
	}
}
