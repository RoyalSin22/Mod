package dev.aptitudes.mob.ai;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * IA-1: contrato con GeckoLib. Cada clip de un repertorio existe con su clave exacta, no es un bucle y dura lo que dice
 * {@link TelegraphedMove.Timing#duration()} (±1 tick); también existen los clips de reposo y marcha que piden las
 * entidades (el Custodio pedía claves sin prefijo y no reproducía nada).
 */
class TelegraphedClipResourcesTest {
	@Test
	void custodioClipsExistAndMatchTheirTiming() throws IOException {
		check(MobMoves.CUSTODIO_ANIMATIONS, MobMoves.CUSTODIO, List.of(MobMoves.CUSTODIO_IDLE, MobMoves.CUSTODIO_WALK));
	}

	@Test
	void escorificadorClipsExistAndMatchTheirTiming() throws IOException {
		check(MobMoves.ESCORIFICADOR_ANIMATIONS, MobMoves.ESCORIFICADOR,
				List.of(MobMoves.ESCORIFICADOR_IDLE, MobMoves.ESCORIFICADOR_WALK));
	}

	@Test
	void warningsAreReadable() {
		for (TelegraphedMove move : java.util.stream.Stream.concat(MobMoves.CUSTODIO.stream(), MobMoves.ESCORIFICADOR.stream()).toList()) {
			var t = move.timing();
			assertTrue(t.impact() - t.warning() >= 6, move.id() + ": al menos 0,3 s entre aviso e impacto");
			assertTrue(t.impact() >= 10, move.id() + ": el golpe no llega antes de 0,5 s");
		}
	}

	private static void check(String file, List<TelegraphedMove> moves, List<String> loops) throws IOException {
		JsonObject animations = json("animations/entity/" + file + ".animation.json").getAsJsonObject("animations");
		for (String loop : loops) assertTrue(animations.has(loop), file + ": falta " + loop);
		for (TelegraphedMove move : moves) {
			assertTrue(animations.has(move.clip()), file + ": falta el clip " + move.clip());
			JsonObject clip = animations.getAsJsonObject(move.clip());
			assertFalse(clip.has("loop") && clip.get("loop").isJsonPrimitive() && clip.get("loop").getAsJsonPrimitive().isBoolean()
					&& clip.get("loop").getAsBoolean(), move.clip() + " no debe ser un bucle");
			double ticks = clip.get("animation_length").getAsDouble() * 20;
			assertTrue(Math.abs(ticks - move.timing().duration()) <= 1,
					move.clip() + ": dura " + ticks + " ticks y el ataque " + move.timing().duration());
		}
	}

	private static JsonObject json(String path) throws IOException {
		InputStream in = TelegraphedClipResourcesTest.class.getResourceAsStream("/assets/aptitudes/" + path);
		assertNotNull(in, path);
		try (var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		}
	}
}
