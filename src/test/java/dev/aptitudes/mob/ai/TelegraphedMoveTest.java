package dev.aptitudes.mob.ai;

import dev.aptitudes.mob.ai.TelegraphedGeometry.Bounds;
import dev.aptitudes.mob.ai.TelegraphedMove.Area;
import dev.aptitudes.mob.ai.TelegraphedMove.Hit;
import dev.aptitudes.mob.ai.TelegraphedMove.Reach;
import dev.aptitudes.mob.ai.TelegraphedMove.Timing;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Tiempos, reloj del ataque (daño solo en la ventana) y geometría de las cuatro formas. */
class TelegraphedMoveTest {
	/** Caja de 0,6 × 1,8 centrada en (x, z), como un jugador. */
	private static Bounds player(double x, double z) {
		return new Bounds(x - .3, 0, z - .3, x + .3, 1.8, z + .3);
	}

	@Test
	void timingIsValidated() {
		assertThrows(IllegalArgumentException.class, () -> new Timing(5, 4, 6, 0, 10, 0)); // aviso tras el impacto
		assertThrows(IllegalArgumentException.class, () -> new Timing(0, 4, 3, 0, 10, 0)); // ventana invertida
		assertThrows(IllegalArgumentException.class, () -> new Timing(0, 4, 10, 0, 10, 0)); // sin recuperación
		assertThrows(IllegalArgumentException.class, () -> new Timing(0, 4, 5, 5, 10, 0)); // cancela tras el golpe
		assertThrows(IllegalArgumentException.class, () -> new Reach(0, 3, 4, 30, 1, 1)); // ideal fuera del rango
		assertThrows(IllegalArgumentException.class, () -> Area.cone(3, 120, 0, 2));
		assertThrows(IllegalArgumentException.class, () -> Area.ring(3, 3, 0, 2));
		assertDoesNotThrow(() -> new Timing(0, 0, 0, 0, 1, 0));
	}

	@Test
	void clockDealsDamageOnlyInsideTheWindowAndOncePerTarget() {
		var move = MobMoves.ESCORIFICADOR_SLAM; // aviso 4, golpe 10–11, fin 20
		var clock = new AttackClock(move, 1000);
		UUID target = new UUID(0, 7);
		assertEquals(AttackClock.Phase.WINDUP, clock.phase(1000));
		assertEquals(AttackClock.Phase.WARNING, clock.phase(1004));
		assertFalse(clock.firstAttempt(target, 1009), "antes del impacto no hay daño");
		assertTrue(clock.firstAttempt(target, 1010));
		assertFalse(clock.firstAttempt(target, 1011), "un solo intento por objetivo");
		assertTrue(clock.firstAttempt(new UUID(0, 8), 1011));
		assertFalse(clock.firstAttempt(new UUID(0, 9), 1012), "tras la ventana no hay daño");
		assertEquals(AttackClock.Phase.RECOVERY, clock.phase(1012));
		assertEquals(AttackClock.Phase.DONE, clock.phase(1020));
		assertTrue(clock.cancellable(1007));
		assertFalse(clock.cancellable(1008));
		assertEquals(0, clock.age(900), "el reloj no da edades negativas");
	}

	@Test
	void coneUsesWidthReachHeightAndBoxEdge() {
		Area cone = Area.cone(3, 35, 0, 2.4);
		assertNotNull(TelegraphedGeometry.contact(cone, player(0, 2), 0, 1, 1));
		assertNull(TelegraphedGeometry.contact(cone, player(0, -2), 0, 1, 1), "detrás");
		assertNull(TelegraphedGeometry.contact(cone, player(2.5, 1), 0, 1, 1), "fuera del ángulo");
		assertNull(TelegraphedGeometry.contact(cone, player(0, 3.5), 0, 1, 1), "fuera del alcance");
		assertNotNull(TelegraphedGeometry.contact(cone, player(0, 3.2), 0, 1, 1), "el borde de la caja entra");
		assertNotNull(TelegraphedGeometry.contact(cone, player(0, 3.5), 0, 1, 1.2), "la escala amplía el alcance");
		assertNull(TelegraphedGeometry.contact(cone, new Bounds(-.3, 2.5, 1.7, .3, 4, 2.3), 0, 1, 1), "por encima");
		assertNotNull(TelegraphedGeometry.contact(cone, player(-2, 0), -1, 0, 1), "sigue al frente");
		assertNotNull(TelegraphedGeometry.contact(cone, player(0, 0), 0, 1, 1), "pegado al mob");
	}

	@Test
	void circleIsCentredAhead() {
		Area circle = Area.circle(1.2, 1.6, 0, 1.8);
		assertNotNull(TelegraphedGeometry.contact(circle, player(0, 1.2), 0, 1, 1));
		assertNotNull(TelegraphedGeometry.contact(circle, player(0, 3), 0, 1, 1), "borde: 3 − 0,3 − 1,2 = 1,5 ≤ 1,6");
		assertNull(TelegraphedGeometry.contact(circle, player(0, 3.2), 0, 1, 1));
		assertNull(TelegraphedGeometry.contact(circle, player(0, -1), 0, 1, 1), "detrás queda fuera");
	}

	@Test
	void ringSparesTheInnerCircle() {
		Area ring = Area.ring(2, 5, 0, 2);
		assertNull(TelegraphedGeometry.contact(ring, player(0, .5), 0, 1, 1), "dentro del hueco");
		assertNotNull(TelegraphedGeometry.contact(ring, player(0, 3), 0, 1, 1));
		assertNotNull(TelegraphedGeometry.contact(ring, player(-3, 0), 0, 1, 1), "todo alrededor");
		assertNotNull(TelegraphedGeometry.contact(ring, player(0, 1.8), 0, 1, 1), "la caja asoma al anillo");
		assertNull(TelegraphedGeometry.contact(ring, player(0, 5.5), 0, 1, 1));
	}

	@Test
	void lineIsANarrowRectangleAhead() {
		Area line = Area.line(5, 1, 0, 2);
		assertNotNull(TelegraphedGeometry.contact(line, player(0, 4), 0, 1, 1));
		assertNotNull(TelegraphedGeometry.contact(line, player(.7, 2), 0, 1, 1), "la caja roza el borde lateral");
		assertNull(TelegraphedGeometry.contact(line, player(1, 2), 0, 1, 1));
		assertNull(TelegraphedGeometry.contact(line, player(0, 5.5), 0, 1, 1));
		assertNull(TelegraphedGeometry.contact(line, player(0, -1), 0, 1, 1));
		assertNotNull(TelegraphedGeometry.contact(line, player(4, 0), 1, 0, 1), "girada hacia +x");
	}

	@Test
	void hitAndReachAreValidated() {
		assertThrows(IllegalArgumentException.class, () -> new Hit(-1, 0, 0));
		assertThrows(IllegalArgumentException.class, () -> new Reach(0, 3, 1, 30, 0, 1));
		assertThrows(IllegalArgumentException.class, () -> new TelegraphedMove(" ", "x",
				new Timing(0, 1, 1, 0, 2, 0), Area.cone(1, 30, 0, 1), new Reach(0, 1, 1, 30, 1, 1), new Hit(1, 0, 0)));
	}
}
