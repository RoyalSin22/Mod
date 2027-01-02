package dev.aptitudes.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.aptitudes.event.SoulFogStageRules.Stage;
import org.junit.jupiter.api.Test;

class SoulFogStageRulesTest {
	private static final long DAY = 24_000L;

	@Test
	void stagesFollowTheDefaultBossPercent() {
		assertEquals(Stage.MIST, SoulFogStageRules.stage(0, DAY, 75));
		assertEquals(Stage.MIST, SoulFogStageRules.stage(DAY * 15 / 100 - 1, DAY, 75));
		assertEquals(Stage.VEIL, SoulFogStageRules.stage(DAY * 15 / 100, DAY, 75));
		assertEquals(Stage.TIDE, SoulFogStageRules.stage(DAY * 40 / 100, DAY, 75));
		assertEquals(Stage.TIDE, SoulFogStageRules.stage(DAY * 75 / 100 - 1, DAY, 75));
		assertEquals(Stage.CALL, SoulFogStageRules.stage(DAY * 75 / 100, DAY, 75));
		assertEquals(Stage.EBB, SoulFogStageRules.stage(DAY * 90 / 100, DAY, 75));
		assertEquals(Stage.EBB, SoulFogStageRules.stage(DAY - 1, DAY, 75));
	}

	@Test
	void callStartsWithTheBossButKeepsEveryStage() {
		assertEquals(41, SoulFogStageRules.callPercent(10));
		assertEquals(89, SoulFogStageRules.callPercent(100));
		assertEquals(60, SoulFogStageRules.callPercent(60));
		// Con el Osario al 10 %, la Marea sigue existiendo (40 %) y la Llamada empieza al 41 %.
		assertEquals(Stage.TIDE, SoulFogStageRules.stage(DAY * 40 / 100, DAY, 10));
		assertEquals(Stage.CALL, SoulFogStageRules.stage(DAY * 41 / 100, DAY, 10));
		// Con el Osario al 100 %, la Llamada empieza al 89 % y el Reflujo al 90 %.
		assertEquals(Stage.CALL, SoulFogStageRules.stage(DAY * 89 / 100, DAY, 100));
		assertEquals(Stage.EBB, SoulFogStageRules.stage(DAY * 90 / 100, DAY, 100));
	}

	@Test
	void outOfRangeValuesAreClamped() {
		assertEquals(Stage.MIST, SoulFogStageRules.stage(-50, DAY, 75));
		assertEquals(Stage.MIST, SoulFogStageRules.stage(100, 0, 75));
		assertEquals(Stage.EBB, SoulFogStageRules.stage(Long.MAX_VALUE, DAY, 75));
		assertEquals(Stage.EBB, SoulFogStageRules.stage(Long.MAX_VALUE, Long.MAX_VALUE, 75));
	}

	@Test
	void stagesOnlyMoveForward() {
		Stage previous = Stage.MIST;
		for (long t = 0; t < DAY; t += 50) {
			Stage now = SoulFogStageRules.stage(t, DAY, 75);
			assertTrue(now.ordinal() >= previous.ordinal(), "retrocede en " + t);
			previous = now;
		}
	}

	@Test
	void eachStageIsAnnouncedOnceAndMistIsNever() {
		assertFalse(SoulFogStageRules.announces(-1, Stage.MIST));
		assertTrue(SoulFogStageRules.announces(Stage.MIST.ordinal(), Stage.VEIL));
		assertFalse(SoulFogStageRules.announces(Stage.VEIL.ordinal(), Stage.VEIL));
		assertFalse(SoulFogStageRules.announces(Stage.CALL.ordinal(), Stage.TIDE));
		// Si el servidor estuvo parado y salta dos etapas, avisa de la actual.
		assertTrue(SoulFogStageRules.announces(Stage.VEIL.ordinal(), Stage.CALL));
	}

	@Test
	void intensityPeaksAtTheCallAndStaysInRange() {
		for (Stage s : Stage.values()) {
			assertTrue(s.intensity() > 0f && s.intensity() <= 1f, s.name());
			assertTrue(s.intensity() <= Stage.CALL.intensity(), s.name());
		}
		assertTrue(Stage.MIST.intensity() < Stage.VEIL.intensity());
		assertTrue(Stage.VEIL.intensity() < Stage.TIDE.intensity());
		assertTrue(Stage.EBB.intensity() < Stage.CALL.intensity());
	}

	@Test
	void ordinalsRoundTripAndUnknownIsMist() {
		for (Stage s : Stage.values()) assertEquals(s, SoulFogStageRules.byOrdinal(s.ordinal()));
		assertEquals(Stage.MIST, SoulFogStageRules.byOrdinal(-1));
		assertEquals(Stage.MIST, SoulFogStageRules.byOrdinal(99));
	}
}
