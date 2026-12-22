package dev.aptitudes.mob;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aptitudes.mob.ai.MobMoves;
import dev.aptitudes.mob.ai.TelegraphedMob;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MOB-3: la caja de colisión del Escorificador se ajusta a su modelo y el golpe visual de {@code slam} cae en el mismo
 * tick en que el servidor aplica el daño. Lee los JSON reales del mod (sin Minecraft).
 */
class EscorificadorResourcesTest {
	private static final String GEO = "geo/entity/escorificador_hierro.geo.json";
	private static final String ANIMATIONS = "animations/entity/escorificador_hierro.animation.json";

	@Test
	void hitboxMatchesTheBodyAndHead() throws IOException {
		double headTop = 0, torsoHalf = 0, visualHalf = 0;
		for (JsonElement element : json(GEO).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) {
			JsonObject bone = element.getAsJsonObject();
			String name = bone.get("name").getAsString();
			if (!bone.has("cubes")) continue;
			for (JsonElement c : bone.getAsJsonArray("cubes")) {
				JsonArray origin = c.getAsJsonObject().getAsJsonArray("origin"), size = c.getAsJsonObject().getAsJsonArray("size");
				double x0 = origin.get(0).getAsDouble(), x1 = x0 + size.get(0).getAsDouble();
				double top = origin.get(1).getAsDouble() + size.get(1).getAsDouble();
				double half = Math.max(Math.abs(x0), Math.abs(x1));
				visualHalf = Math.max(visualHalf, half);
				if (!name.equals("chimney")) headTop = Math.max(headTop, top);
				if (name.equals("body")) torsoHalf = Math.max(torsoHalf, half);
			}
		}
		headTop /= 16;
		torsoHalf /= 16;
		visualHalf /= 16;
		assertEquals(headTop, EscorificadorRules.HEIGHT, .1, "la caja llega a la coronilla (sin la chimenea)");
		assertTrue(EscorificadorRules.WIDTH >= torsoHalf * 2 * .8, "la caja cubre casi todo el torso");
		assertTrue(EscorificadorRules.WIDTH <= visualHalf * 2, "la caja no es más ancha que el modelo");
	}

	@Test
	void slamHitsOnTheServerImpactTick() throws IOException {
		var timing = MobMoves.ESCORIFICADOR_SLAM.timing();
		JsonObject bones = json(ANIMATIONS).getAsJsonObject("animations").getAsJsonObject("slam").getAsJsonObject("bones");
		// El cuerpo baja al máximo en el instante del golpe.
		int lowest = tickOf(bones.getAsJsonObject("root").getAsJsonObject("position"), 1, false);
		assertEquals(timing.impact(), lowest, "la raíz llega abajo del todo en el tick de impacto");
		// El brazo está en alto durante el aviso y ya ha bajado al impactar.
		JsonObject arm = bones.getAsJsonObject("arm_right").getAsJsonObject("rotation");
		int raised = tickOf(arm, 0, false);
		assertTrue(raised >= timing.warning() && raised < timing.impact(), "el brazo en alto se ve durante el aviso");
		assertTrue(Math.abs(valueAt(arm, timing.impact(), 0)) < 10, "al impactar el brazo ya está abajo");
	}

	@Test
	void actionClipsStartWithoutTransition() {
		assertEquals(0, TelegraphedMob.ACTION_TRANSITION_TICKS,
				"una transición retrasaría el clip de GeckoLib 4 respecto al daño del servidor");
	}

	/** Tick del fotograma con el valor mínimo (o máximo) del eje dado. */
	private static int tickOf(JsonObject keys, int axis, boolean max) {
		double best = max ? -Double.MAX_VALUE : Double.MAX_VALUE;
		int tick = -1;
		for (Map.Entry<String, JsonElement> e : keys.entrySet()) {
			double v = vector(e.getValue()).get(axis).getAsDouble();
			if (max ? v > best : v < best) {
				best = v;
				tick = (int) Math.round(Double.parseDouble(e.getKey()) * 20);
			}
		}
		return tick;
	}

	private static double valueAt(JsonObject keys, int tick, int axis) {
		for (Map.Entry<String, JsonElement> e : keys.entrySet()) {
			if (Math.round(Double.parseDouble(e.getKey()) * 20) == tick) return vector(e.getValue()).get(axis).getAsDouble();
		}
		throw new AssertionError("no hay fotograma clave en el tick " + tick);
	}

	private static JsonArray vector(JsonElement value) {
		return value.isJsonArray() ? value.getAsJsonArray() : value.getAsJsonObject().getAsJsonArray("vector");
	}

	private static JsonObject json(String path) throws IOException {
		InputStream in = EscorificadorResourcesTest.class.getResourceAsStream("/assets/aptitudes/" + path);
		assertNotNull(in, path);
		try (var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		}
	}
}
