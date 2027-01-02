package dev.aptitudes.contract;

import com.mojang.serialization.JsonOps;
import dev.aptitudes.contract.ContractRules.Difficulty;
import dev.aptitudes.contract.ContractRules.Kind;
import dev.aptitudes.contract.ContractRules.Offer;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** ECO-2: contratos de entrega de sobrantes (trofeos, emblemas, plantillas y vales). */
class TrophyContractRulesTest {
	@Test
	void trophyIsAppendedAtTheEndBecauseKindsAreSavedByOrdinal() {
		assertEquals(Kind.CAMP_CLEAR.ordinal() + 1, Kind.TROPHY.ordinal());
		assertEquals(Kind.values().length - 1, Kind.TROPHY.ordinal());
		// Los ordinales ya guardados no cambian.
		assertEquals(1, Kind.DELIVERY.ordinal());
		assertEquals(11, Kind.SOUL_FOG.ordinal());
		assertEquals(12, Kind.CAMP_CLEAR.ordinal());
	}

	@Test
	void onlyHardEliteAndLegendaryOfferTrophies() {
		for (Difficulty d : Difficulty.values()) {
			assertEquals(d.ordinal() >= Difficulty.HARD.ordinal(), ContractRules.kindsFor(d).contains(Kind.TROPHY), d.name());
			assertEquals(1, ContractRules.goal(Kind.TROPHY, d, 2), d.name());
		}
	}

	@Test
	void trophyOffersPayAFixedAmountAtAnyRankWithoutVoucherOrEmblem() {
		assertEquals(8, ContractRules.TROPHY_TARGETS);
		Set<Integer> targets = new HashSet<>();
		Set<Difficulty> difficulties = new HashSet<>();
		for (int reputation : new int[] {0, 100, 300, 700}) {
			for (long day = 0; day < 2000; day++) {
				for (Offer o : ContractRules.dailyOffers(new UUID(3, 5), day, reputation, 2)) {
					if (o.kind() != Kind.TROPHY) continue;
					int s = o.difficulty().ordinal() + 1;
					assertEquals(10, o.emeralds());
					assertEquals(6, o.fragments());
					assertEquals(15 + s * 10, o.roleXp());
					assertEquals(10 + s * 10, o.reputation());
					assertEquals(1, o.goal());
					assertFalse(o.voucher());
					assertFalse(o.emblem());
					assertTrue(o.target() >= 0 && o.target() < ContractRules.TROPHY_TARGETS);
					targets.add(o.target());
					difficulties.add(o.difficulty());
				}
			}
		}
		assertEquals(ContractRules.TROPHY_TARGETS, targets.size());
		assertEquals(Set.of(Difficulty.HARD, Difficulty.ELITE, Difficulty.LEGENDARY), difficulties);
	}

	@Test
	void onlyDeliveryAndTrophyAreHandedInAndNeverAdvanceByEvents() {
		for (Kind kind : Kind.values()) {
			assertEquals(kind == Kind.DELIVERY || kind == Kind.TROPHY, ContractRules.isHandIn(kind), kind.name());
		}
		assertTrue(ContractRules.canDeliver(1, 1));
		assertFalse(ContractRules.canDeliver(0, 1));
	}

	@Test
	void anAcceptedTrophyContractSurvivesSaving() {
		ContractData data = new ContractData();
		data.refreshDay(3, 2);
		Offer offer = new Offer(Kind.TROPHY, Difficulty.HARD, 7, 1, 10, 6, 45, 40, false, false);
		assertTrue(data.accept(0, offer));
		var json = ContractData.CODEC.encodeStart(JsonOps.INSTANCE, data).getOrThrow();
		ContractData loaded = ContractData.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
		assertEquals(offer, loaded.active().getFirst().offer());
	}
}
