package dev.aptitudes.role;

import dev.aptitudes.role.KeystoneRules.Template;
import org.junit.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/** FIX-02: qué piedra angular dispara el remate de combo (Y5). */
public class ComboKeystoneRulesTest {
	@Test public void primaryRoleGoesBeforeSecondaryWhateverTheEnumOrder() {
		assertEquals(List.of(Template.TEMPEST, Template.BULWARK),
				ComboKeystoneRules.candidates(Template.TEMPEST, Template.BULWARK));
		assertEquals(List.of(Template.BULWARK, Template.TEMPEST),
				ComboKeystoneRules.candidates(Template.BULWARK, Template.TEMPEST));
	}

	@Test public void templateWithoutComboEffectDoesNotHideTheOtherRole() {
		assertEquals(List.of(Template.TEMPEST), ComboKeystoneRules.candidates(Template.CARNAGE, Template.TEMPEST));
		assertEquals(List.of(Template.SPECTER), ComboKeystoneRules.candidates(Template.SPECTER, Template.OVERLOAD));
	}

	@Test public void missingRepeatedOrIneffectiveTemplatesAreSkipped() {
		assertEquals(List.of(), ComboKeystoneRules.candidates(null, null));
		assertEquals(List.of(), ComboKeystoneRules.candidates(Template.LEGION, Template.FORTUNE));
		assertEquals(List.of(Template.SANCTUARY), ComboKeystoneRules.candidates(null, Template.SANCTUARY));
		assertEquals(List.of(Template.SPECTER), ComboKeystoneRules.candidates(Template.SPECTER, Template.SPECTER));
	}

	@Test public void secondaryIsTriedOnlyIfThePrimaryDidNothing() {
		List<Template> tried = new ArrayList<>();
		assertEquals(Template.TEMPEST, ComboKeystoneRules.trigger(Template.TEMPEST, Template.BULWARK, tried::add));
		assertEquals(List.of(Template.TEMPEST), tried);

		tried.clear();
		assertEquals(Template.BULWARK, ComboKeystoneRules.trigger(Template.SANCTUARY, Template.BULWARK, t -> {
			tried.add(t);
			return t == Template.BULWARK;
		}));
		assertEquals(List.of(Template.SANCTUARY, Template.BULWARK), tried);
	}

	@Test public void nothingTriggersWhenNoEffectHappens() {
		assertNull(ComboKeystoneRules.trigger(Template.TEMPEST, Template.SANCTUARY, t -> false));
		assertNull(ComboKeystoneRules.trigger(Template.CARNAGE, Template.LEGION, t -> true));
	}

	/** Las 60 sendas y todas sus parejas de roles distintos: si alguna plantilla sirve, siempre se elige una que sirve. */
	@Test public void everyPairOfPathsPicksAnEffectiveTemplateIfThereIsOne() {
		EnumSet<Template> effective = EnumSet.of(Template.BULWARK, Template.SPECTER, Template.TEMPEST, Template.SANCTUARY);
		int withoutEffect = 0;
		int usablePairs = 0;
		for (String a : KeystoneRules.roles()) {
			for (int pa = 1; pa <= 3; pa++) {
				Template first = KeystoneRules.template(a, pa);
				if (!effective.contains(first)) withoutEffect++;
				for (String b : KeystoneRules.roles()) {
					if (a.equals(b)) continue;
					for (int pb = 1; pb <= 3; pb++) {
						Template second = KeystoneRules.template(b, pb);
						Template expected = effective.contains(first) ? first : effective.contains(second) ? second : null;
						if (expected != null && a.compareTo(b) < 0) usablePairs++;
						assertEquals(a + pa + "+" + b + pb, expected, ComboKeystoneRules.trigger(first, second, t -> true));
					}
				}
			}
		}
		assertEquals(32, withoutEffect);
		assertEquals(1230, usablePairs); // parejas sin orden; antes 655 elegían una plantilla sin efecto
	}
}
