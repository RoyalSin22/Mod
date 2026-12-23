package dev.aptitudes.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EclipseCountdownRulesTest {
	@Test void optionIsClamped() {
		assertEquals(0, EclipseCountdownRules.validated(-5));
		assertEquals(60, EclipseCountdownRules.validated(60));
		assertEquals(EclipseCountdownRules.MAX_SECONDS, EclipseCountdownRules.validated(10_000));
	}

	@Test void zeroSecondsStartsAtOnce() {
		long at = EclipseCountdownRules.startAt(1000, 0);
		assertTrue(EclipseCountdownRules.due(1000, at));
	}

	@Test void sixtySecondsCountDown() {
		long at = EclipseCountdownRules.startAt(1000, 60);
		assertEquals(2200, at);
		assertEquals(60, EclipseCountdownRules.remainingSeconds(1000, at));
		assertEquals(30, EclipseCountdownRules.remainingSeconds(1600, at));
		assertEquals(1, EclipseCountdownRules.remainingSeconds(2199, at));
		assertFalse(EclipseCountdownRules.due(2199, at));
		assertTrue(EclipseCountdownRules.due(2200, at));
		assertFalse(EclipseCountdownRules.due(5000, EclipseCountdownRules.NONE));
	}

	@Test void announcesOnlyAtTheMarks() {
		for (long s : new long[] {60, 30, 10, 5, 4, 3, 2, 1}) assertTrue(EclipseCountdownRules.announceAt(s), "s=" + s);
		for (long s : new long[] {59, 31, 11, 6, 0}) assertFalse(EclipseCountdownRules.announceAt(s), "s=" + s);
	}

	@Test void checkingOncePerSecondHitsEveryMark() {
		long at = EclipseCountdownRules.startAt(10, 60);
		int announced = 0;
		for (long now = 10; now < at; now += 20) if (EclipseCountdownRules.announceAt(EclipseCountdownRules.remainingSeconds(now, at))) announced++;
		assertEquals(8, announced);
	}
}
