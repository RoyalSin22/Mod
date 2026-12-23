package dev.aptitudes.role;

import dev.aptitudes.role.KeystoneRules.Template;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** FIX-02: qué piedra angular dispara el remate de combo (Y5) y las cifras propias de ese remate. */
public class ComboKeystoneRulesTest {
	@Test public void primaryRoleGoesBeforeSecondaryWhateverTheEnumOrder() {
		assertEquals(List.of(Template.TEMPEST, Template.CARNAGE),
				ComboKeystoneRules.candidates(Template.TEMPEST, Template.CARNAGE));
		assertEquals(List.of(Template.CARNAGE, Template.TEMPEST),
				ComboKeystoneRules.candidates(Template.CARNAGE, Template.TEMPEST));
	}

	@Test public void missingOrRepeatedTemplatesAreSkipped() {
		assertEquals(List.of(), ComboKeystoneRules.candidates(null, null));
		assertEquals(List.of(Template.LEGION), ComboKeystoneRules.candidates(Template.LEGION, null));
		assertEquals(List.of(Template.SANCTUARY), ComboKeystoneRules.candidates(null, Template.SANCTUARY));
		assertEquals(List.of(Template.SPECTER), ComboKeystoneRules.candidates(Template.SPECTER, Template.SPECTER));
	}

	@Test public void secondaryIsTriedOnlyIfThePrimaryDidNothing() {
		List<Template> tried = new ArrayList<>();
		assertEquals(Template.TEMPEST, ComboKeystoneRules.trigger(Template.TEMPEST, Template.BULWARK, tried::add));
		assertEquals(List.of(Template.TEMPEST), tried);

		tried.clear();
		assertEquals(Template.BULWARK, ComboKeystoneRules.trigger(Template.LEGION, Template.BULWARK, t -> {
			tried.add(t);
			return t == Template.BULWARK;
		}));
		assertEquals(List.of(Template.LEGION, Template.BULWARK), tried);
	}

	@Test public void nothingTriggersWhenNoEffectHappens() {
		assertNull(ComboKeystoneRules.trigger(Template.TEMPEST, Template.SANCTUARY, t -> false));
		assertNull(ComboKeystoneRules.trigger(null, null, t -> true));
	}

	/** Las 60 sendas entran en juego: todas ofrecen su propia plantilla cuando son la del rol principal. */
	@Test public void everyPathOffersItsOwnTemplateFirst() {
		int paths = 0;
		for (String role : KeystoneRules.roles()) {
			for (int path = 1; path <= 3; path++) {
				Template own = KeystoneRules.template(role, path);
				for (Template other : Template.values()) {
					assertEquals(role + path, own, ComboKeystoneRules.trigger(own, other, t -> true));
				}
				paths++;
			}
		}
		assertEquals(60, paths);
	}

	@Test public void legionHealsOnePerMinionUpToThree() {
		assertEquals(0f, ComboKeystoneRules.legionOwnerHeal(-1), 0f);
		assertEquals(0f, ComboKeystoneRules.legionOwnerHeal(0), 0f);
		assertEquals(2f, ComboKeystoneRules.legionOwnerHeal(2), 0f);
		assertEquals(3f, ComboKeystoneRules.legionOwnerHeal(3), 0f);
		assertEquals(3f, ComboKeystoneRules.legionOwnerHeal(9), 0f);
		assertEquals(4f, ComboKeystoneRules.legionMinionHeal(20f), 1e-6f);
		assertEquals(0f, ComboKeystoneRules.legionMinionHeal(-5f), 0f);
	}

	@Test public void contagionCopiesTheRemainingTimeUpToFiveSeconds() {
		assertEquals(60, ComboKeystoneRules.contagionTicks(60));
		assertEquals(100, ComboKeystoneRules.contagionTicks(100));
		assertEquals(100, ComboKeystoneRules.contagionTicks(6000));
		assertEquals(0, ComboKeystoneRules.contagionTicks(-1)); // efecto infinito: no se copia
	}

	@Test public void fortuneDoublesTheChanceOnlyForAMarkedKill() {
		assertEquals(0.25, ComboKeystoneRules.fortuneChance(0.25, false), 0);
		assertEquals(0.50, ComboKeystoneRules.fortuneChance(0.25, true), 1e-9);
		assertEquals(1.0, ComboKeystoneRules.fortuneChance(0.8, true), 0);
		assertEquals(0.0, ComboKeystoneRules.fortuneChance(0, true), 0); // desactivada en la configuración
	}

	@Test public void fortuneMarkLastsFiveSeconds() {
		long until = ComboKeystoneRules.fortuneMarkUntil(1000);
		assertTrue(ComboKeystoneRules.fortuneMarkActive(1000, until));
		assertTrue(ComboKeystoneRules.fortuneMarkActive(1100, until));
		assertFalse(ComboKeystoneRules.fortuneMarkActive(1101, until));
	}
}
