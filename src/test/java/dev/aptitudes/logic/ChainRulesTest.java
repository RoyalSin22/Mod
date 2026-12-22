package dev.aptitudes.logic;

import dev.aptitudes.logic.ChainRules.Style;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChainRulesTest {
	@Test void aHighComboHalvesTheChargeTime() {
		assertEquals(20, ChainRules.chargeTicks(20, 0, Style.NONE));
		assertEquals(20, ChainRules.chargeTicks(20, ChainRules.FAST_CHARGE_COMBO - 1, Style.NONE));
		assertEquals(10, ChainRules.chargeTicks(20, ChainRules.FAST_CHARGE_COMBO, Style.NONE));
	}

	@Test void theMageChargesFasterButNeverBelowTheMinimum() {
		assertEquals(15, ChainRules.chargeTicks(20, 0, Style.MAGE));
		assertEquals(ChargeRules.MIN_CHARGE_TICKS, ChainRules.chargeTicks(20, 10, Style.MAGE), "mitad × 0,75 = 7,5 → mínimo 10");
		assertEquals(ChargeRules.MAX_CHARGE_TICKS, ChainRules.chargeTicks(Integer.MAX_VALUE, 0, Style.NONE), "acotado");
	}

	@Test void theMonkKeepsTheFinisherOpenLonger() {
		assertEquals(60, ChainRules.finisherTicks(60, Style.NONE));
		assertEquals(90, ChainRules.finisherTicks(60, Style.MONK));
		assertEquals(ParryRules.MAX_FINISHER_TICKS, ChainRules.finisherTicks(Integer.MAX_VALUE, Style.MONK), "sin pasar del máximo");
		assertEquals(ParryRules.MIN_FINISHER_TICKS, ChainRules.finisherTicks(-5, Style.NONE));
	}

	@Test void theBerserkerGetsDoubleResourceFromAParry() {
		assertEquals(ChainRules.PARRY_RESOURCE, ChainRules.parryResource(Style.NONE));
		assertEquals(ChainRules.PARRY_RESOURCE * 2, ChainRules.parryResource(Style.BERSERKER));
	}

	@Test void onlyTheLancerPushesWithTheChargedStrike() {
		assertEquals(ChainRules.LANCER_KNOCKBACK, ChainRules.chargedKnockback(Style.LANCER));
		for (Style s : Style.values()) if (s != Style.LANCER) assertEquals(0.0, ChainRules.chargedKnockback(s), s.name());
	}
}
