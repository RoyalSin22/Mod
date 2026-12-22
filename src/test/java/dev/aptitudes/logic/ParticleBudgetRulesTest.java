package dev.aptitudes.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParticleBudgetRulesTest {
	@Test
	void optionIsClampedAndZeroMeansUnlimited() {
		assertEquals(0, ParticleBudgetRules.validated(0));
		assertEquals(0, ParticleBudgetRules.validated(-5));
		assertEquals(ParticleBudgetRules.MIN_PER_SECOND, ParticleBudgetRules.validated(10));
		assertEquals(ParticleBudgetRules.MAX_PER_SECOND, ParticleBudgetRules.validated(Integer.MAX_VALUE));
		var unlimited = new ParticleBudgetRules(0);
		for (int i = 0; i < 100_000; i++) assertTrue(unlimited.tryTake(ParticleBudgetRules.COST_CHUNK));
		assertEquals(1.0, unlimited.countFactor());
	}

	@Test
	void burstIsCappedAtOneSecondAndRefillsPerTick() {
		var b = new ParticleBudgetRules(400);
		int taken = 0;
		while (b.tryTake(1)) taken++;
		assertEquals(400, taken, "margen de un segundo");
		assertFalse(b.tryTake(1));
		b.tick();
		assertEquals(20, b.tokens(), 1e-9, "400 / 20 por tick");
		for (int i = 0; i < 100; i++) b.tick();
		assertEquals(400, b.tokens(), 1e-9, "no pasa del margen");
	}

	@Test
	void chunksCostMoreThanParticles() {
		var b = new ParticleBudgetRules(200);
		int chunks = 0;
		while (b.tryTake(ParticleBudgetRules.COST_CHUNK)) chunks++;
		assertEquals(66, chunks);
	}

	@Test
	void effectsThinOutBeforeTheBucketEmpties() {
		var b = new ParticleBudgetRules(1000);
		assertEquals(1.0, b.countFactor());
		for (int i = 0; i < 600; i++) b.tryTake(1); // queda el 40 %
		assertTrue(b.countFactor() < 1.0 && b.countFactor() > ParticleBudgetRules.MIN_FACTOR);
		while (b.tryTake(1)) { }
		assertEquals(ParticleBudgetRules.MIN_FACTOR, b.countFactor(), 1e-9);
	}

	@Test
	void statsCoverTheLastFullSecond() {
		var b = new ParticleBudgetRules(200);
		for (int i = 0; i < 250; i++) b.tryTake(1);
		for (int i = 0; i < 20; i++) b.tick();
		assertEquals(200, b.lastSpent());
		assertEquals(50, b.lastDropped());
	}

	@Test
	void loweringTheOptionShrinksTheBucket() {
		var b = new ParticleBudgetRules(5000);
		b.setPerSecond(300);
		assertEquals(300, b.tokens(), 1e-9);
	}
}
