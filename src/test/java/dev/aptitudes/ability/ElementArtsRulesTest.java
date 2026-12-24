package dev.aptitudes.ability;

import dev.aptitudes.ability.ElementArtsRules.Threat;
import dev.aptitudes.role.ElementTable;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** V103 (fase 4): Guarda, Reacción, Técnica y supremas del Chamán. */
class ElementArtsRulesTest {
	@Test
	void everyElementGuardsAgainstSomethingDifferent() {
		Set<Threat> seen = EnumSet.noneOf(Threat.class);
		for (String element : List.of("fire", "water", "wind", "lightning", "earth", "light", "shadow")) {
			assertTrue(ElementTable.selectable(element), element);
			Threat threat = ElementArtsRules.guarded(element);
			assertNotNull(threat, element);
			assertTrue(seen.add(threat), element);
		}
		assertEquals(EnumSet.allOf(Threat.class), seen);
		assertNull(ElementArtsRules.guarded("magma"));
	}

	@Test
	void guardIsWeakerAgainstCommonHits() {
		assertEquals(0.8f, ElementArtsRules.guard(Threat.FIRE, 1), 1e-6);
		assertEquals(0.4f, ElementArtsRules.guard(Threat.WITHER_OR_POISON, 3), 1e-6);
		assertEquals(0.9f, ElementArtsRules.guard(Threat.MELEE, 1), 1e-6);
		assertEquals(0.7f, ElementArtsRules.guard(Threat.BACKSTAB, 3), 1e-6);
		assertEquals(1f, ElementArtsRules.guard(Threat.PROJECTILE, 0), 1e-6);
	}

	@Test
	void reactionCannotBePermanent() {
		assertTrue(ElementArtsRules.REACTION_COOLDOWN_TICKS > ElementArtsRules.REACTION_TICKS);
		assertFalse(ElementArtsRules.reactionReady(339, 340));
		assertTrue(ElementArtsRules.reactionReady(340, 340));
	}

	@Test
	void repeatedHitsRespectTheVanillaInvulnerability() {
		// Minecraft ignora un segundo golpe igual durante 10 ticks.
		assertTrue(ElementArtsRules.STORM_INTERVAL_TICKS >= 10);
		assertTrue(ElementArtsRules.SECOND / 2 >= 10);
		assertEquals(80, ElementArtsRules.STORM_BOLTS * ElementArtsRules.STORM_INTERVAL_TICKS);
	}

	@Test
	void dualitySharesHalfOfItsDamage() {
		assertEquals(6f, ElementArtsRules.dualityHeal(12, 1), 1e-6);
		assertEquals(2f, ElementArtsRules.dualityHeal(12, 3), 1e-6);
		assertEquals(0f, ElementArtsRules.dualityHeal(12, 0), 1e-6);
		assertEquals(0f, ElementArtsRules.dualityHeal(0, 2), 1e-6);
	}

	@Test
	void hurricanePullNeverPushesAndStopsUpClose() {
		assertEquals(0, ElementArtsRules.hurricanePull(0), 1e-9);
		assertEquals(0, ElementArtsRules.hurricanePull(1.49), 1e-9);
		assertEquals(0.3, ElementArtsRules.hurricanePull(1.5), 1e-9);
		assertEquals(0.6, ElementArtsRules.hurricanePull(3), 1e-9);
		assertEquals(0.9, ElementArtsRules.hurricanePull(4.5), 1e-9);
		assertEquals(0.9, ElementArtsRules.hurricanePull(7), 1e-9);
	}
}
