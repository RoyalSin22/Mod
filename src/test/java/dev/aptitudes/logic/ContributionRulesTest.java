package dev.aptitudes.logic;

import dev.aptitudes.logic.ContributionRules.Contribution;
import dev.aptitudes.logic.ContributionRules.Source;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ContributionRulesTest {
	private static Contribution of(float damage, float support, float taken, float summons) {
		return new Contribution(damage, support, taken, summons);
	}

	@Test void presenceNeedsSameDimensionAndRange() {
		assertTrue(ContributionRules.present(true, 64 * 64, 64));
		assertFalse(ContributionRules.present(true, 64 * 64 + 1, 64));
		assertFalse(ContributionRules.present(false, 0, 64));
		assertTrue(ContributionRules.present(false, 1e12, 0), "0 = sin límite");
	}

	@Test void needsTheMinimumShare() {
		assertFalse(ContributionRules.reaches(33.9f, 340f, 10));
		assertTrue(ContributionRules.reaches(34f, 340f, 10));
		assertFalse(ContributionRules.reaches(0f, 340f, 10));
		assertFalse(ContributionRules.reaches(50f, 0f, 10));
		assertFalse(ContributionRules.reaches(Float.NaN, 340f, 10));
		assertFalse(ContributionRules.reaches(-5f, 340f, 10));
		assertTrue(ContributionRules.reaches(3.4f, 340f, 1));
		assertTrue(ContributionRules.reaches(340f, 340f, 500), "un porcentaje fuera de rango se acota a 100");
		assertFalse(ContributionRules.reaches(339f, 340f, 500));
	}

	@Test void damageSupportAndTankingAddUp() {
		assertTrue(ContributionRules.eligible(of(10, 14, 10, 0), 340f, 10), "10 + 14 + 10 = 10 % exacto");
		assertTrue(ContributionRules.eligible(of(0, 34, 0, 0), 340f, 10), "solo curando");
		assertTrue(ContributionRules.eligible(of(0, 0, 34, 0), 340f, 10), "solo aguantando golpes");
		assertFalse(ContributionRules.eligible(of(10, 10, 10, 0), 340f, 10));
	}

	@Test void summonsCountOnlyWithTwoPercentOfOwnEffort() {
		assertTrue(ContributionRules.eligible(of(6.8f, 0, 0, 27.25f), 340f, 10));
		assertFalse(ContributionRules.eligible(of(6.75f, 0, 0, 300f), 340f, 10));
		assertFalse(ContributionRules.eligible(of(0, 0, 0, 340f), 340f, 10));
		assertTrue(ContributionRules.eligible(of(3.4f, 0, 0, 0), 340f, 1), "con un mínimo del 1 % no se exige el 2 % propio");
	}

	@Test void invalidAmountsAreIgnored() {
		Map<String, Contribution> credit = new LinkedHashMap<>();
		ContributionRules.add(credit, "ana", Source.DAMAGE, 0f);
		ContributionRules.add(credit, "ana", Source.SUPPORT, -3f);
		ContributionRules.add(credit, "ana", Source.TAKEN, Float.NaN);
		ContributionRules.add(credit, "ana", Source.SUMMONS, Float.POSITIVE_INFINITY);
		assertTrue(credit.isEmpty());
	}

	@Test void settlesOnceInOrder() {
		Map<String, Contribution> credit = new LinkedHashMap<>();
		ContributionRules.add(credit, "ana", Source.DAMAGE, 30f);
		ContributionRules.add(credit, "luis", Source.TAKEN, 100f);
		ContributionRules.add(credit, "eva", Source.DAMAGE, 1f);
		ContributionRules.add(credit, "ana", Source.DAMAGE, 4f);
		assertEquals(of(34, 0, 0, 0), credit.get("ana"));
		assertEquals(List.of("ana", "luis"), ContributionRules.settle(credit, 340f, 10));
		assertEquals(List.of(), ContributionRules.settle(credit, 340f, 10), "un segundo reparto no entrega nada");
	}
}
