package dev.aptitudes.mob;

import dev.aptitudes.mob.ai.MoveSelectorRules;
import dev.aptitudes.mob.ai.TelegraphedGeometry;
import dev.aptitudes.mob.ai.TelegraphedGeometry.Bounds;
import dev.aptitudes.mob.ai.TelegraphedMove;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static dev.aptitudes.mob.CustodioRules.*;
import static org.junit.jupiter.api.Assertions.*;

/** MOB-1: cifras, elección por distancia y espera, y áreas de los tres ataques del Custodio. */
class CustodioRulesTest {
	private static MoveSelectorRules.Context at(double distance, double angle) {
		return new MoveSelectorRules.Context(distance, angle, true, Map.of(), 0, 1000, null, 0);
	}

	private static Set<String> reachable(MoveSelectorRules.Context c) {
		Set<String> ids = new HashSet<>();
		for (long sample = 0; sample < 400; sample++) {
			var move = MoveSelectorRules.choose(MOVES, c, sample);
			if (move != null) ids.add(move.id());
		}
		return ids;
	}

	private static Bounds player(double x, double z) {
		return new Bounds(x - .3, 0, z - .3, x + .3, 1.8, z + .3);
	}

	@Test
	void designedFiguresHold() {
		assertEquals(70, PLATE_SWEEP.area().halfAngle() * 2, 1e-9, "cono de 70°");
		assertEquals(3.5, PLATE_SWEEP.area().radius(), 1e-9);
		assertEquals(2, CORE_PULSE.area().inner(), 1e-9);
		assertEquals(5, CORE_PULSE.area().radius(), 1e-9);
		assertEquals(2, GROUND_SEAL.area().radius(), 1e-9);
		assertTrue(GROUND_SEAL.area().anchoredAtTarget(), "el sello va bajo el objetivo");
		var seal = GROUND_SEAL.timing();
		assertEquals(20, seal.impact() - seal.warning(), "1 s de aviso del sello");
		for (TelegraphedMove move : MOVES) {
			var t = move.timing();
			assertTrue(t.impact() - t.warning() >= 6, move.id() + ": aviso legible");
			assertTrue(t.impact() >= 10, move.id());
		}
	}

	@Test
	void distancePicksTheAttack() {
		assertEquals(Set.of("plate_sweep"), reachable(at(1.2, 0)), "pegado: solo el barrido (el pulso no alcanza dentro del anillo)");
		assertEquals(Set.of("plate_sweep", "core_pulse"), reachable(at(2.5, 0)));
		assertEquals(Set.of("core_pulse", "ground_seal"), reachable(at(4, 0)));
		assertEquals(Set.of("ground_seal"), reachable(at(8, 0)));
		assertEquals(Set.of(), reachable(at(12, 0)), "fuera de alcance: se acerca");
		assertEquals(Set.of(), reachable(at(Double.NaN, 0)), "sin objetivo");
	}

	@Test
	void anglesAndCooldownsLimitTheChoice() {
		assertEquals(Set.of("core_pulse"), reachable(at(2.5, 90)), "de lado solo el pulso, que rodea al Custodio");
		var pulseResting = new MoveSelectorRules.Context(4, 0, true, Map.of("core_pulse", 1100L), 0, 1000, null, 0);
		assertEquals(Set.of("ground_seal"), reachable(pulseResting));
		var allResting = new MoveSelectorRules.Context(4, 0, true, Map.of(), 1001, 1000, null, 0);
		assertEquals(Set.of(), reachable(allResting), "espera global");
	}

	@Test
	void pulseSparesTheInnerCircleAndSealFollowsItsMark() {
		assertNull(TelegraphedGeometry.contact(CORE_PULSE.area(), player(0, 1), 0, 1, 1), "pegado al Custodio no hay pulso");
		assertNotNull(TelegraphedGeometry.contact(CORE_PULSE.area(), player(-3.5, 0), 0, 1, 1), "el pulso rodea");
		// Cajas relativas a la marca: dentro, en el borde y fuera.
		assertNotNull(TelegraphedGeometry.contact(GROUND_SEAL.area(), player(0, 0), 0, 1, 1));
		assertNotNull(TelegraphedGeometry.contact(GROUND_SEAL.area(), player(2.2, 0), 0, 1, 1), "borde: 1,9 ≤ 2");
		assertNull(TelegraphedGeometry.contact(GROUND_SEAL.area(), player(2.6, 0), 0, 1, 1), "salir de la marca lo esquiva");
		assertNull(TelegraphedGeometry.contact(GROUND_SEAL.area(), new Bounds(-.3, 3, -.3, .3, 4.8, .3), 0, 1, 1),
				"saltar no basta si se está muy alto, pero un salto normal sí toca");
	}

	@Test
	void healthBonusIsClamped() {
		assertEquals(0, healthBonus(-5));
		assertEquals(200, healthBonus(999));
		assertEquals(.5, healthMultiplier(50), 1e-9);
		assertEquals(2.0, healthMultiplier(Integer.MAX_VALUE), 1e-9);
		assertEquals(0, healthMultiplier(HEALTH_BONUS_DEFAULT), 1e-9, "por defecto no cambia el balance");
	}
}
