package dev.aptitudes.party;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PartyRulesTest {
	@Test
	public void shareIsClampedAndRoundedDownToFivePercentSteps() {
		assertEquals(0, PartyRules.sharePercent(-5));
		assertEquals(10, PartyRules.sharePercent(14));
		assertEquals(50, PartyRules.sharePercent(75));
	}

	@Test
	public void sharedXpUsesLongArithmeticAndNeverExceedsTheSourceAmount() {
		assertEquals(0, PartyRules.sharedXp(-10, 50));
		assertEquals(12, PartyRules.sharedXp(25, 50));
		assertEquals(Integer.MAX_VALUE / 2, PartyRules.sharedXp(Integer.MAX_VALUE, 50));
	}

	@Test
	public void sourceKeepsFullXpAndEachOtherMemberReceivesAnAdditionalShareOnce() {
		assertEquals(125, PartyRules.memberXp(100, 25, true, 25));
		assertEquals(50, PartyRules.memberXp(100, 25, false, 25));
		assertEquals(Integer.MAX_VALUE, PartyRules.memberXp(Integer.MAX_VALUE, 50, true, 50));
	}

	@Test
	public void sourceXpAddsTheGroupBonusExactlyOnce() {
		assertEquals(125, PartyRules.sourceXp(100, 25));
		assertEquals(Integer.MAX_VALUE, PartyRules.sourceXp(Integer.MAX_VALUE, 25));
		assertEquals(0, PartyRules.sourceXp(-1, 25));
	}

	@Test
	public void partyBonusCountsConnectedMembersBeyondTheLeaderAndCaps() {
		assertEquals(0.0, PartyRules.bonus(0, 0.05, 0.20), 1e-9);
		assertEquals(0.0, PartyRules.bonus(1, 0.05, 0.20), 1e-9);
		assertEquals(0.15, PartyRules.bonus(4, 0.05, 0.20), 1e-9);
		assertEquals(0.20, PartyRules.bonus(5, 0.05, 0.20), 1e-9);
	}

	/** FIX-05: la resonancia multiplica la bonificación (20 % → 23 %), no la XP total, y puede no añadir nada. */
	@Test
	public void resonanceOnlyCountsWhenItAddsXp() {
		assertEquals(3, PartyRules.resonanceExtraXp(101, 0.20, 1.15f)); // 23,23 frente a 20,2
		assertEquals(2, PartyRules.resonanceExtraXp(100, 0.20, 1.15f)); // 1,15f queda justo por debajo de 1,15: 22,99… da 22
		assertEquals(0, PartyRules.resonanceExtraXp(100, 0.20, 1.0f)); // sin resonancia
		assertEquals(0, PartyRules.resonanceExtraXp(100, 0.0, 1.15f)); // sin bonificación de grupo
		assertEquals(0, PartyRules.resonanceExtraXp(10, 0.20, 1.15f)); // 2,3 y 2,0 redondean a 2
		assertEquals(0, PartyRules.resonanceExtraXp(0, 0.20, 1.15f));
	}

	@Test
	public void malformedBonusValuesCannotCreateXp() {
		assertEquals(0, PartyRules.bonusXp(100, Double.NaN));
		assertEquals(0, PartyRules.bonusXp(100, -1));
	}
}
