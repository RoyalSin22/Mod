package dev.aptitudes.guide;

import dev.aptitudes.guide.BestiaryRules.Kind;
import dev.aptitudes.guide.BestiaryRules.Rarity;
import dev.aptitudes.guide.BestiaryRules.Section;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** v67 (G1): revelado progresivo de las cartas del bestiario por número de muertes. */
public class BestiaryRevealRulesTest {
	@Test public void creaturesRevealInFourSteps() {
		assertEquals(1, BestiaryRules.revealAt(Kind.CREATURE, Section.IDENTITY));
		assertEquals(3, BestiaryRules.revealAt(Kind.CREATURE, Section.STATS));
		assertEquals(5, BestiaryRules.revealAt(Kind.CREATURE, Section.TIPS));
		assertEquals(10, BestiaryRules.revealAt(Kind.CREATURE, Section.LORE));
		assertEquals(BestiaryRules.revealAt(Kind.CREATURE, Section.LORE), BestiaryRules.revealAt(Kind.ELITE, Section.LORE));
	}

	@Test public void bossesRevealAlmostEverythingAtOnce() {
		assertEquals(1, BestiaryRules.revealAt(Kind.BOSS, Section.IDENTITY));
		assertEquals(1, BestiaryRules.revealAt(Kind.BOSS, Section.STATS));
		assertEquals(1, BestiaryRules.revealAt(Kind.BOSS, Section.TIPS));
		assertEquals(2, BestiaryRules.revealAt(Kind.BOSS, Section.LORE));
	}

	@Test public void revealedAndMissing() {
		assertFalse(BestiaryRules.revealed(Kind.CREATURE, Section.IDENTITY, 0));
		assertTrue(BestiaryRules.revealed(Kind.CREATURE, Section.IDENTITY, 1));
		assertFalse(BestiaryRules.revealed(Kind.CREATURE, Section.STATS, 2));
		assertTrue(BestiaryRules.revealed(Kind.CREATURE, Section.STATS, 3));
		assertEquals(3, BestiaryRules.killsMissing(Kind.CREATURE, Section.STATS, 0));
		assertEquals(1, BestiaryRules.killsMissing(Kind.CREATURE, Section.STATS, 2));
		assertEquals(0, BestiaryRules.killsMissing(Kind.CREATURE, Section.STATS, 99));
		assertEquals(5, BestiaryRules.killsMissing(Kind.CREATURE, Section.LORE, 5));
		assertEquals("un recuento negativo cuenta como cero", 10, BestiaryRules.killsMissing(Kind.CREATURE, Section.LORE, -4));
	}

	@Test public void thresholdsNeverDecrease() {
		for (Kind kind : Kind.values()) {
			int previous = 0;
			for (Section s : Section.values()) {
				int at = BestiaryRules.revealAt(kind, s);
				assertTrue(kind + " " + s, at >= previous);
				previous = at;
			}
		}
	}

	private static BestiaryRules.Entry entry(String id) {
		return BestiaryRules.entries().stream().filter(e -> e.id().equals(id)).findFirst().orElseThrow();
	}

	private static int[] table(Rarity r) {
		return new int[] {r.at(Section.IDENTITY), r.at(Section.STATS), r.at(Section.TIPS), r.at(Section.LORE)};
	}

	@Test public void rarityTables() {
		org.junit.Assert.assertArrayEquals(new int[] {1, 3, 5, 10}, table(Rarity.COMMON));
		org.junit.Assert.assertArrayEquals(new int[] {1, 2, 3, 5}, table(Rarity.RARE));
		org.junit.Assert.assertArrayEquals(new int[] {1, 1, 1, 2}, table(Rarity.GUARDIAN));
		org.junit.Assert.assertArrayEquals(new int[] {1, 1, 1, 1}, table(Rarity.EXCEPTIONAL));
	}

	@Test public void rarityOfEntries() {
		assertEquals(Rarity.RARE, BestiaryRules.rarityOf(entry("custodio")));
		assertEquals(Rarity.EXCEPTIONAL, BestiaryRules.rarityOf(entry("gran_osario_quebrado")));
		assertEquals(Rarity.GUARDIAN, BestiaryRules.rarityOf(entry("faceless_colossus")));
		assertEquals(Rarity.COMMON, BestiaryRules.rarityOf(entry("osario_quebrado")));
	}

	@Test public void raritiesNeverDecreaseBetweenSections() {
		for (Rarity r : Rarity.values()) {
			int previous = 0;
			for (Section s : Section.values()) {
				assertTrue(r + " " + s, r.at(s) >= previous);
				previous = r.at(s);
			}
		}
	}

	@Test public void custodioRevealsByRarity() {
		BestiaryRules.Entry c = entry("custodio");
		assertTrue(BestiaryRules.revealed(c, Section.IDENTITY, 1));
		assertFalse(BestiaryRules.revealed(c, Section.STATS, 1));
		assertTrue(BestiaryRules.revealed(c, Section.STATS, 2));
		assertFalse(BestiaryRules.revealed(c, Section.TIPS, 2));
		assertTrue(BestiaryRules.revealed(c, Section.TIPS, 3));
		assertFalse(BestiaryRules.revealed(c, Section.LORE, 4));
		assertTrue(BestiaryRules.revealed(c, Section.LORE, 5));
		assertEquals(3, BestiaryRules.killsMissing(c, Section.LORE, 2));
		assertEquals(5, BestiaryRules.killsMissing(c, Section.LORE, -1));
	}
}
