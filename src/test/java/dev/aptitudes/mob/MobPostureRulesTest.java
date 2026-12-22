package dev.aptitudes.mob;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aptitudes.boss.AttackTags;
import dev.aptitudes.boss.PostureRules;
import dev.aptitudes.mob.MobPostureRules.Kind;
import dev.aptitudes.mob.MobPostureRules.Side;
import dev.aptitudes.mob.MobPostureRules.Zone;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** MEC-1: postura y puntos débiles de los mobs del mod. */
class MobPostureRulesTest {
	private static final double EPS = 1e-9;

	@Test void separationFollowsMinecraftYaw() {
		// Yaw 0 mira a +Z: un punto en +Z está de frente, en −Z por la espalda.
		assertEquals(0, MobPostureRules.separation(0, 0, 1), EPS);
		assertEquals(180, MobPostureRules.separation(0, 0, -1), EPS);
		assertEquals(90, MobPostureRules.separation(0, 1, 0), EPS);
		// Yaw 90 mira a −X.
		assertEquals(0, MobPostureRules.separation(90, -1, 0), EPS);
		assertEquals(180, MobPostureRules.separation(90, 1, 0), EPS);
		// Yaw sin envolver y punto en el centro.
		assertEquals(0, MobPostureRules.separation(360 + 90, -1, 0), 1e-6);
		assertEquals(0, MobPostureRules.separation(45, 0, 0), EPS);
	}

	@Test void zonesCheckHeightAndSide() {
		Zone front = new Zone(0.4, 0.6, Side.FRONT, 60);
		assertTrue(MobPostureRules.inZone(front, 0.5, 30));
		assertTrue(MobPostureRules.inZone(front, 0.4, 60));
		assertFalse(MobPostureRules.inZone(front, 0.5, 61));
		assertFalse(MobPostureRules.inZone(front, 0.7, 0));
		assertFalse(MobPostureRules.inZone(front, Double.NaN, 0));
		Zone back = new Zone(0.5, 1, Side.BACK, 60);
		assertTrue(MobPostureRules.inZone(back, 0.8, 120));
		assertTrue(MobPostureRules.inZone(back, 0.8, 180));
		assertFalse(MobPostureRules.inZone(back, 0.8, 119));
		Zone any = new Zone(0.7, 1, Side.ANY, 180);
		assertTrue(MobPostureRules.inZone(any, 0.9, 0));
		assertTrue(MobPostureRules.inZone(any, 0.9, 180));
		assertFalse(MobPostureRules.weakHit(null, 0.5, 0));
	}

	@Test void zonesAndProfilesRejectNonsense() {
		assertThrows(IllegalArgumentException.class, () -> new Zone(0.6, 0.4, Side.ANY, 180));
		assertThrows(IllegalArgumentException.class, () -> new Zone(-0.1, 0.4, Side.ANY, 180));
		assertThrows(IllegalArgumentException.class, () -> new Zone(0.1, 1.2, Side.ANY, 180));
		assertThrows(IllegalArgumentException.class, () -> new Zone(0.1, 0.4, Side.FRONT, 200));
		assertThrows(IllegalArgumentException.class, () -> new MobPostureRules.Profile(0, new Zone(0.1, 0.4, Side.ANY, 180)));
	}

	@Test void weakPointsDoubleThePostureAndAddAQuarterOfDamage() {
		assertEquals(6, MobPostureRules.postureDamage(6, false), EPS);
		assertEquals(12, MobPostureRules.postureDamage(6, true), EPS);
		assertEquals(0, MobPostureRules.postureDamage(-3, true), EPS);
		assertEquals(0, MobPostureRules.postureDamage(Double.NaN, true), EPS);
		assertEquals(1.25f, MobPostureRules.damageMultiplier(true));
		assertEquals(1.0f, MobPostureRules.damageMultiplier(false));
	}

	/** Cada punto débil pide un lado distinto: el Custodio de frente, el Escorificador por la espalda, el Errante desde donde sea. */
	@Test void eachMobHasItsWeakPoint() {
		assertTrue(MobPostureRules.weakHit(Kind.CUSTODIO, 0.5, 10));
		assertFalse(MobPostureRules.weakHit(Kind.CUSTODIO, 0.5, 170));
		assertTrue(MobPostureRules.weakHit(Kind.ESCORIFICADOR, 0.8, 170));
		assertFalse(MobPostureRules.weakHit(Kind.ESCORIFICADOR, 0.8, 10));
		assertTrue(MobPostureRules.weakHit(Kind.OSARIO, 0.7, 20));
		assertTrue(MobPostureRules.weakHit(Kind.ERRANTE, 0.9, 170));
		assertFalse(MobPostureRules.weakHit(Kind.ERRANTE, 0.3, 0));
		for (Kind kind : Kind.values()) assertTrue(kind.profile().maxPosture() > 0, kind.name());
	}

	@Test void mobPostureStunsShorterThanBosses() {
		var fresh = PostureRules.Posture.fresh(20);
		var r = PostureRules.drain(fresh, 25, AttackTags.of(), 100, MobPostureRules.STUN_TICKS, MobPostureRules.IMMUNITY_TICKS);
		assertTrue(r.broke());
		assertEquals(100 + MobPostureRules.STUN_TICKS, r.state().stunnedUntil());
		assertEquals(100 + MobPostureRules.STUN_TICKS + MobPostureRules.IMMUNITY_TICKS, r.state().immuneUntil());
		assertTrue(MobPostureRules.STUN_TICKS < PostureRules.STUN_TICKS);
		// Ni aturdido ni inmune vuelve a romperse.
		assertFalse(PostureRules.drain(r.state(), 99, AttackTags.of(), 120, 40, 160).broke());
		assertFalse(PostureRules.drain(r.state(), 99, AttackTags.of(), 200, 40, 160).broke());
		assertTrue(PostureRules.drain(r.state(), 99, AttackTags.of(), 100 + 40 + 160, 40, 160).broke());
		// La versión de jefes y élites no cambia.
		var boss = PostureRules.drain(fresh, 25, AttackTags.of(), 100);
		assertEquals(100 + PostureRules.STUN_TICKS, boss.state().stunnedUntil());
		assertEquals(100 + PostureRules.STUN_TICKS + PostureRules.IMMUNITY_TICKS, boss.state().immuneUntil());
		// Tiempos negativos cuentan como 0.
		assertEquals(100, PostureRules.drain(fresh, 25, AttackTags.of(), 100, -5, -5).state().stunnedUntil());
	}

	// ---------------------------------------------------------------- Contra los modelos reales

	private static final Path GEO = Path.of("src/main/resources/assets/aptitudes/geo/entity");

	/** Altura (fracción de la caja de colisión) del centro de los cubos de un hueso; {@code cube} = índice o −1 para todos. */
	private static double boneCenter(String model, String bone, int cube, double hitboxBlocks) throws IOException {
		JsonObject geo = JsonParser.parseString(Files.readString(GEO.resolve(model + ".geo.json"), StandardCharsets.UTF_8))
				.getAsJsonObject().getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
		for (var e : geo.getAsJsonArray("bones")) {
			JsonObject b = e.getAsJsonObject();
			if (!b.get("name").getAsString().equals(bone)) continue;
			var cubes = b.getAsJsonArray("cubes");
			double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
			for (int i = 0; i < cubes.size(); i++) {
				if (cube >= 0 && i != cube) continue;
				var c = cubes.get(i).getAsJsonObject();
				double y = c.getAsJsonArray("origin").get(1).getAsDouble(), h = c.getAsJsonArray("size").get(1).getAsDouble();
				lo = Math.min(lo, y);
				hi = Math.max(hi, y + h);
			}
			return (lo + hi) / 2 / 16 / hitboxBlocks;
		}
		throw new AssertionError("no hay hueso " + bone + " en " + model);
	}

	private static void assertInside(Kind kind, double y) {
		Zone z = kind.profile().weakPoint();
		assertTrue(y >= z.yMin() && y <= z.yMax(), kind + ": el hueso está a " + y + " fuera de " + z.yMin() + "–" + z.yMax());
	}

	/** Las cajas de colisión son las de NewMobs, OsarioEntities y EscorificadorRules. */
	@Test void weakZonesSitOnTheRealBones() throws IOException {
		assertInside(Kind.CUSTODIO, boneCenter("custodio_cuatro_llaves", "body", 1, 2.35));
		assertInside(Kind.ESCORIFICADOR, boneCenter("escorificador_hierro", "chimney", 0, EscorificadorRules.HEIGHT));
		assertInside(Kind.OSARIO, boneCenter("osario_quebrado", "chest_core", -1, 1.8));
		assertInside(Kind.ERRANTE, boneCenter("errante_velado", "head", -1, 1.85));
	}
}
