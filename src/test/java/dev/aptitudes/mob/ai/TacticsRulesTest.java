package dev.aptitudes.mob.ai;

import dev.aptitudes.mob.CustodioRules;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** IA-2: rodear, flanquear y distancia preferida. */
class TacticsRulesTest {
	private static final double EPS = 1e-9;

	@Test void bearingAndOffsetAreInverse() {
		for (double angle : new double[] {0, 45, 90, 135, 180, -45, -90, -135}) {
			double[] o = TacticsRules.offset(angle, 4);
			assertEquals(4, Math.hypot(o[0], o[1]), EPS);
			assertEquals(0, TacticsRules.wrap(TacticsRules.bearing(10, 20, 10 + o[0], 20 + o[1]) - angle), 1e-6, "ángulo " + angle);
		}
		// Convención de Minecraft: 0° es +Z, 90° es −X.
		assertEquals(0, TacticsRules.bearing(0, 0, 0, 5), EPS);
		assertEquals(90, TacticsRules.bearing(0, 0, -5, 0), EPS);
	}

	@Test void wrapStaysInHalfOpenRange() {
		assertEquals(180, TacticsRules.wrap(180), EPS);
		assertEquals(180, TacticsRules.wrap(-180), EPS);
		assertEquals(-170, TacticsRules.wrap(190), EPS);
		assertEquals(10, TacticsRules.wrap(730), EPS);
		assertEquals(0, TacticsRules.wrap(-360), EPS);
	}

	@Test void orbitSideSwitchesOverTimeAndDiffersBetweenMobs() {
		long seed = 12345L;
		int first = TacticsRules.orbitSide(seed, 0);
		assertTrue(first == 1 || first == -1);
		// Dentro de un tramo no cambia; tras ORBIT_SWITCH ticks sí.
		long phase = Math.floorMod(seed, TacticsRules.ORBIT_SWITCH);
		long start = TacticsRules.ORBIT_SWITCH - phase;
		int a = TacticsRules.orbitSide(seed, start);
		assertEquals(a, TacticsRules.orbitSide(seed, start + TacticsRules.ORBIT_SWITCH - 1));
		assertEquals(-a, TacticsRules.orbitSide(seed, start + TacticsRules.ORBIT_SWITCH));
		// Mobs distintos no giran todos en el mismo sentido.
		var sides = new HashSet<Integer>();
		for (long s = 0; s < 8; s++) sides.add(TacticsRules.orbitSide(s, 1000));
		assertEquals(2, sides.size());
	}

	@Test void orbitStepsAroundTheTarget() {
		assertEquals(TacticsRules.ORBIT_STEP, TacticsRules.orbitBearing(0, 1), EPS);
		assertEquals(-TacticsRules.ORBIT_STEP, TacticsRules.orbitBearing(0, -1), EPS);
		assertEquals(TacticsRules.wrap(170 + TacticsRules.ORBIT_STEP), TacticsRules.orbitBearing(170, 1), EPS);
		assertEquals(2 + TacticsRules.ORBIT_MARGIN, TacticsRules.orbitRadius(2), EPS);
		assertEquals(TacticsRules.ORBIT_MARGIN, TacticsRules.orbitRadius(-1), EPS);
	}

	@Test void flankGoesToTheNearestSideOnlyWhenAligned() {
		// Ya separado: sigue su camino.
		assertFalse(TacticsRules.needsFlank(100, 0));
		assertEquals(100, TacticsRules.flankBearing(100, 0), EPS);
		// Alineado por la derecha: al costado derecho del otro.
		assertTrue(TacticsRules.needsFlank(20, 0));
		assertEquals(TacticsRules.FLANK_ANGLE, TacticsRules.flankBearing(20, 0), EPS);
		// Alineado por la izquierda: al izquierdo.
		assertEquals(-TacticsRules.FLANK_ANGLE, TacticsRules.flankBearing(-20, 0), EPS);
		// Justo detrás del otro (mismo ángulo): elige un costado, a FLANK_ANGLE.
		assertEquals(TacticsRules.FLANK_ANGLE, Math.abs(TacticsRules.wrap(TacticsRules.flankBearing(0, 0))), EPS);
		// Cruzando el ±180.
		assertEquals(TacticsRules.wrap(170 + TacticsRules.FLANK_ANGLE), TacticsRules.flankBearing(-175, 170), EPS);
	}

	@Test void spacingKeepsTheBandOnlyWithTheRangedMoveReady() {
		var p = new TacticsRules.Profile(true, true, "seal", 4, 8);
		assertEquals(TacticsRules.Spacing.APPROACH, TacticsRules.spacing(p, 2, false));
		assertEquals(TacticsRules.Spacing.BACK_OFF, TacticsRules.spacing(p, 2, true));
		assertEquals(TacticsRules.Spacing.HOLD, TacticsRules.spacing(p, 4, true));
		assertEquals(TacticsRules.Spacing.HOLD, TacticsRules.spacing(p, 8, true));
		assertEquals(TacticsRules.Spacing.APPROACH, TacticsRules.spacing(p, 9, true));
		assertEquals(6, TacticsRules.keepTarget(p), EPS);
		// Sin ataque a distancia o sin perfil, siempre se acerca (IA-1).
		assertEquals(TacticsRules.Spacing.APPROACH, TacticsRules.spacing(TacticsRules.Profile.NONE, 1, true));
		assertEquals(TacticsRules.Spacing.APPROACH, TacticsRules.spacing(MobMoves.ESCORIFICADOR_TACTICS, 1, true));
	}

	@Test void profilesRejectInvalidBands() {
		assertThrows(IllegalArgumentException.class, () -> new TacticsRules.Profile(true, true, "x", 5, 4));
		assertThrows(IllegalArgumentException.class, () -> new TacticsRules.Profile(true, true, "x", -1, 4));
		assertFalse(TacticsRules.Profile.NONE.circles());
		assertFalse(TacticsRules.Profile.NONE.keepsDistance());
	}

	/** El Custodio guarda una franja donde su Sello llega y el Barrido no: si no, se quedaría parado sin atacar. */
	@Test void custodioBandFitsItsRangedMove() {
		var p = MobMoves.CUSTODIO_TACTICS;
		assertTrue(p.circles() && p.flanks() && p.keepsDistance());
		TelegraphedMove ranged = MobMoves.CUSTODIO.stream().filter(m -> m.id().equals(p.rangedMove())).findFirst().orElseThrow();
		assertSame(CustodioRules.GROUND_SEAL, ranged);
		assertTrue(p.keepMin() >= ranged.reach().minRange());
		assertTrue(p.keepMax() <= ranged.reach().maxRange());
		assertTrue(p.keepMin() > CustodioRules.PLATE_SWEEP.reach().maxRange());
		var escorificador = MobMoves.ESCORIFICADOR_TACTICS;
		assertTrue(escorificador.circles() && escorificador.flanks());
		assertFalse(escorificador.keepsDistance());
	}

	@Test void tokenHoldersListsOnlyLiveLeases() {
		var tokens = new AttackTokenRules(2);
		UUID player = UUID.randomUUID(), a = UUID.randomUUID(), b = UUID.randomUUID();
		assertTrue(tokens.holders(player, 0).isEmpty());
		assertTrue(tokens.acquire(player, a, 1, 0, 50));
		assertTrue(tokens.acquire(player, b, 1, 0, 20));
		assertEquals(new HashSet<>(java.util.List.of(a, b)), new HashSet<>(tokens.holders(player, 10)));
		assertEquals(java.util.List.of(a), tokens.holders(player, 30));
		assertTrue(tokens.holders(player, 60).isEmpty());
		assertEquals(0, tokens.trackedTargets());
	}
}
