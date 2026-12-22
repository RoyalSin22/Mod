package dev.aptitudes.logic;

import dev.aptitudes.boss.AttackTags;
import dev.aptitudes.boss.AttackTags.Tag;
import dev.aptitudes.boss.GuardRules;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ParryRulesTest {
	private final UUID player = UUID.randomUUID();
	private final UUID mob = UUID.randomUUID();

	@Test void windowMatchesThePerfectGuardOfTheBosses() {
		assertTrue(ParryRules.inWindow(0));
		assertTrue(ParryRules.inWindow(GuardRules.PERFECT_WINDOW_TICKS));
		assertFalse(ParryRules.inWindow(GuardRules.PERFECT_WINDOW_TICKS + 1));
		assertFalse(ParryRules.inWindow(GuardRules.NOT_BLOCKING));
	}

	@Test void onlyDirectMeleeFromNonBossCreaturesCanBeParried() {
		assertTrue(ParryRules.canParry(false, false, true, false));
		assertFalse(ParryRules.canParry(false, true, false, false), "proyectil o magia");
		assertFalse(ParryRules.canParry(false, true, true, true), "jefe");
	}

	@Test void playersCanBeParriedOnlyWithPvpParry() {
		assertTrue(ParryRules.canParry(true, true, true, false));
		assertFalse(ParryRules.canParry(true, false, true, false), "parada en PvP desactivada");
		assertFalse(ParryRules.canParry(true, true, false, false), "un jugador a distancia no abre parada");
	}

	@Test void timingSplitsPerfectLateAndNone() {
		int w = GuardRules.PERFECT_WINDOW_TICKS;
		assertEquals(ParryRules.Timing.PERFECT, ParryRules.timing(0, 4));
		assertEquals(ParryRules.Timing.PERFECT, ParryRules.timing(w, 4));
		assertEquals(ParryRules.Timing.LATE, ParryRules.timing(w + 1, 4));
		assertEquals(ParryRules.Timing.LATE, ParryRules.timing(w + 4, 4));
		assertEquals(ParryRules.Timing.NONE, ParryRules.timing(w + 5, 4));
		assertEquals(ParryRules.Timing.NONE, ParryRules.timing(w + 1, 0), "0 = sin parada tardía");
		assertEquals(ParryRules.Timing.NONE, ParryRules.timing(GuardRules.NOT_BLOCKING, 4));
		assertEquals(ParryRules.Timing.LATE, ParryRules.timing(w + ParryRules.MAX_LATE_TICKS, Integer.MAX_VALUE), "acotado");
		assertEquals(ParryRules.Timing.NONE, ParryRules.timing(w + ParryRules.MAX_LATE_TICKS + 1, Integer.MAX_VALUE));
	}

	@Test void stunAgainstPlayersIsCapped() {
		assertEquals(40, ParryRules.stunTicks(40, false));
		assertEquals(ParryRules.PVP_MAX_STUN_TICKS, ParryRules.stunTicks(40, true));
		assertEquals(10, ParryRules.stunTicks(10, true));
		assertEquals(0, ParryRules.stunTicks(-3, false));
		assertEquals(ParryRules.MAX_STUN_TICKS, ParryRules.stunTicks(Integer.MAX_VALUE, false));
	}

	@Test void lateFinisherIsHalfTheBonus() {
		assertEquals(1.25f, ParryRules.lateFinisherMultiplier(1.5), 1e-6);
		assertEquals(2.5f, ParryRules.lateFinisherMultiplier(99), 1e-6, "tope ×4 → ×2,5");
		assertEquals(1f, ParryRules.lateFinisherMultiplier(Double.NaN), 1e-6);
	}

	@Test void aFinisherRemembersWhichParryOpenedIt() {
		ParryRules.Book book = new ParryRules.Book();
		book.open(mob, player, 200, true);
		assertEquals(ParryRules.Timing.LATE, book.consumeTiming(mob, player, 100));
		book.open(mob, player, 200);
		assertEquals(ParryRules.Timing.PERFECT, book.consumeTiming(mob, player, 100));
		assertEquals(ParryRules.Timing.NONE, book.consumeTiming(mob, player, 100));
	}

	@Test void elitesAndChampionsLosePostureInsteadOfBeingStunned() {
		assertEquals(ParryRules.Response.STUN, ParryRules.response(false));
		assertEquals(ParryRules.Response.POSTURE, ParryRules.response(true));
		assertEquals(GuardRules.PARRY_POSTURE_DAMAGE, ParryRules.POSTURE_DAMAGE, "mismo daño de postura que el parry a los jefes");
	}

	@Test void finisherMultiplierIsClamped() {
		assertEquals(15f, ParryRules.finisherDamage(10f, 1.5), 1e-4);
		assertEquals(10f, ParryRules.finisherDamage(10f, 0.2), 1e-4, "nunca resta daño");
		assertEquals(40f, ParryRules.finisherDamage(10f, 99), 1e-4, "tope ×4");
		assertEquals(10f, ParryRules.finisherDamage(10f, Double.NaN), 1e-4, "NaN no puede dar daño NaN");
		assertEquals(1.5f, ParryRules.finisherMultiplier(1.5), 1e-6);
		assertEquals(1f, ParryRules.finisherMultiplier(Double.NaN), 1e-6);
		assertEquals(1f, ParryRules.finisherMultiplier(Double.NEGATIVE_INFINITY), 1e-6);
		assertEquals(4f, ParryRules.finisherMultiplier(Double.POSITIVE_INFINITY), 1e-6);
	}

	@Test void expiryIsComputedInLong() {
		assertEquals(100 + 60, ParryRules.expiresAt(100, 60));
		assertEquals(100 + ParryRules.MIN_FINISHER_TICKS, ParryRules.expiresAt(100, 0));
		assertEquals(100 + ParryRules.MAX_FINISHER_TICKS, ParryRules.expiresAt(100, Integer.MAX_VALUE));
		assertTrue(ParryRules.expiresAt(Integer.MAX_VALUE, Integer.MAX_VALUE) > Integer.MAX_VALUE);
	}

	@Test void aFinisherIsSingleUseAndBelongsToOnePlayer() {
		ParryRules.Book book = new ParryRules.Book();
		book.open(mob, player, 200);
		assertFalse(book.consume(mob, UUID.randomUUID(), 100), "otro jugador no puede gastarlo");
		assertTrue(book.consume(mob, player, 100));
		assertFalse(book.consume(mob, player, 100), "un solo golpe de gracia por parada");
	}

	@Test void aFinisherExpires() {
		ParryRules.Book book = new ParryRules.Book();
		book.open(mob, player, 200);
		assertTrue(book.isOpen(mob, player, 199));
		assertFalse(book.isOpen(mob, player, 200));
		assertFalse(book.consume(mob, player, 500));
	}

	@Test void pruneAndForgetReleaseMemory() {
		ParryRules.Book book = new ParryRules.Book();
		UUID other = UUID.randomUUID();
		book.open(mob, player, 100);
		book.open(other, player, 1000);
		book.prune(150);
		assertEquals(1, book.size());
		book.forget(other);
		assertEquals(0, book.size());
		book.open(mob, player, 100);
		book.clear();
		assertEquals(0, book.size());
	}

	@Test void immunityStartsAfterTheStunEnds() {
		assertEquals(100 + 40 + ParryRules.STUN_IMMUNITY_TICKS, ParryRules.immuneUntil(100, 40));
		assertEquals(100 + ParryRules.STUN_IMMUNITY_TICKS, ParryRules.immuneUntil(100, -5), "duración negativa = 0");
		assertEquals(100 + ParryRules.MAX_STUN_TICKS + ParryRules.STUN_IMMUNITY_TICKS,
				ParryRules.immuneUntil(100, Integer.MAX_VALUE), "acotado y sin desbordar");
	}

	@Test void aStunnedCreatureCannotBeStunnedAgainUntilImmunityEnds() {
		ParryRules.Book book = new ParryRules.Book();
		assertTrue(book.canStun(mob, 100), "nunca aturdida");
		book.markStunned(mob, 100, 40);
		long end = ParryRules.immuneUntil(100, 40);
		assertFalse(book.canStun(mob, 120), "sigue aturdida");
		assertFalse(book.canStun(mob, 140), "aturdimiento acabado, pero inmune");
		assertFalse(book.canStun(mob, end - 1));
		assertTrue(book.canStun(mob, end), "la inmunidad incluye solo hasta end - 1");
		assertTrue(book.canStun(UUID.randomUUID(), 120), "la inmunidad es por criatura");
	}

	@Test void immunityDoesNotBlockTheFinisher() {
		ParryRules.Book book = new ParryRules.Book();
		book.markStunned(mob, 100, 40);
		book.open(mob, player, 200);
		assertFalse(book.canStun(mob, 150));
		assertTrue(book.consume(mob, player, 150), "la parada durante la inmunidad sigue dando golpe de gracia");
	}

	@Test void immunityIsPrunedForgottenAndCleared() {
		ParryRules.Book book = new ParryRules.Book();
		UUID other = UUID.randomUUID();
		book.markStunned(mob, 0, 40);
		book.markStunned(other, 1000, 40);
		book.prune(ParryRules.immuneUntil(0, 40));
		assertEquals(1, book.immuneCount());
		book.forget(other);
		assertEquals(0, book.immuneCount());
		book.markStunned(mob, 0, 40);
		book.clear();
		assertEquals(0, book.immuneCount());
		assertTrue(book.canStun(mob, 1));
	}

	@Test void aStunnedCreatureIsStunnedOnlyForTheStunDuration() {
		ParryRules.Book book = new ParryRules.Book();
		assertFalse(book.isStunned(mob, 100), "nunca aturdida");
		book.markStunned(mob, 100, 40);
		assertTrue(book.isStunned(mob, 100));
		assertTrue(book.isStunned(mob, 139));
		assertFalse(book.isStunned(mob, 140), "el aturdimiento acaba; empieza la inmunidad");
		assertFalse(book.canStun(mob, 140));
		book.markStunned(UUID.randomUUID(), 0, Integer.MAX_VALUE);
		book.markStunned(player, 0, -10);
		assertFalse(book.isStunned(player, 0), "duración negativa = sin aturdimiento");
		book.forget(mob);
		assertFalse(book.isStunned(mob, 120));
	}

	@Test void fxPowerTellsStunFromPosture() {
		assertEquals(0f, ParryRules.fxPower(ParryRules.Response.STUN));
		assertEquals(1f, ParryRules.fxPower(ParryRules.Response.POSTURE));
	}

	// INT-2 (fase D): parada por etiquetas de los ataques avisados.
	@Test void untaggedStrikesKeepTheGeneralRule() {
		assertTrue(ParryRules.parryableStrike(null), "golpe que no viene de un ataque avisado");
		assertTrue(ParryRules.parryableStrike(AttackTags.of()), "ataque avisado sin etiquetas (NORMAL)");
		assertFalse(ParryRules.bypassesShield(null));
		assertEquals(ParryRules.Cue.NONE, ParryRules.cue(AttackTags.of()));
	}

	@Test void taggedStrikesParryOnlyWhenParryable() {
		assertTrue(ParryRules.parryableStrike(AttackTags.of(Tag.PARRYABLE)));
		assertTrue(ParryRules.parryableStrike(AttackTags.of(Tag.PARRYABLE, Tag.HEAVY)));
		assertFalse(ParryRules.parryableStrike(AttackTags.of(Tag.GROUND)), "etiquetado sin PARRYABLE: el escudo bloquea, no se para");
		assertFalse(ParryRules.parryableStrike(AttackTags.of(Tag.UNBLOCKABLE, Tag.PARRYABLE)), "UNBLOCKABLE gana");
	}

	@Test void unblockableStrikesBypassTheShieldAndCueRed() {
		assertTrue(ParryRules.bypassesShield(AttackTags.of(Tag.UNBLOCKABLE, Tag.GROUND)));
		assertFalse(ParryRules.bypassesShield(AttackTags.of(Tag.PARRYABLE)));
		assertEquals(ParryRules.Cue.DODGE, ParryRules.cue(AttackTags.of(Tag.UNBLOCKABLE, Tag.PARRYABLE)));
		assertEquals(ParryRules.Cue.PARRY, ParryRules.cue(AttackTags.of(Tag.PARRYABLE, Tag.HEAVY)));
		assertEquals(ParryRules.Cue.NONE, ParryRules.cue(AttackTags.of(Tag.GROUND)));
	}
}
