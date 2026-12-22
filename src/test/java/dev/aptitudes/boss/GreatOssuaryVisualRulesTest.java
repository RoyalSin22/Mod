package dev.aptitudes.boss;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** MOB-5 (F8): lo que enseña el Gran Osario en cada fase, comprobado contra el modelo y las animaciones V85. */
class GreatOssuaryVisualRulesTest {
	private static final Path ASSETS = Path.of("src/main/resources/assets/aptitudes");
	private static final String BOSS = "gran_osario_quebrado";

	private static JsonObject json(Path path) throws IOException {
		return JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
	}

	private static JsonObject animations() throws IOException {
		return json(ASSETS.resolve("animations/entity/" + BOSS + ".animation.json")).getAsJsonObject("animations");
	}

	/** Hueso → (padre, número de cubos). */
	private static Map<String, String> parents(Map<String, Integer> cubes) throws IOException {
		var geo = json(ASSETS.resolve("geo/entity/" + BOSS + ".geo.json"))
				.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
		var parents = new HashMap<String, String>();
		for (var entry : geo.getAsJsonArray("bones")) {
			JsonObject bone = entry.getAsJsonObject();
			String name = bone.get("name").getAsString();
			parents.put(name, bone.has("parent") ? bone.get("parent").getAsString() : null);
			cubes.put(name, bone.has("cubes") ? bone.getAsJsonArray("cubes").size() : 0);
		}
		return parents;
	}

	/** Un hueso se dibuja si ni él ni ninguno de sus antepasados está oculto (GeckoLib oculta también a los hijos). */
	private static int visibleCubes(int phase) throws IOException {
		var cubes = new HashMap<String, Integer>();
		var parents = parents(cubes);
		int total = 0;
		for (var bone : cubes.keySet()) {
			boolean shown = true;
			for (String b = bone; b != null; b = parents.get(b)) {
				if (GreatOssuaryVisualRules.hidden(b, phase)) shown = false;
			}
			if (shown) total += cubes.get(bone);
		}
		return total;
	}

	@Test void visibleCubesMatchTheV85Measurements() throws IOException {
		assertEquals(297, visibleCubes(1));
		assertEquals(298, visibleCubes(2));
		assertEquals(315, visibleCubes(3));
	}

	@Test void everyPhasedBoneExistsInTheModel() throws IOException {
		var cubes = new HashMap<String, Integer>();
		var parents = parents(cubes);
		for (String bone : GreatOssuaryVisualRules.PHASED_BONES) {
			assertTrue(parents.containsKey(bone), bone);
			assertTrue(cubes.get(bone) > 0, bone);
		}
		// Los engastes se ven siempre; lo que aparece es el cristal vivo.
		assertFalse(GreatOssuaryVisualRules.hidden("core_left", 1));
		assertFalse(GreatOssuaryVisualRules.hidden("core_right", 1));
		assertFalse(GreatOssuaryVisualRules.hidden("core_main_live", 1));
	}

	@Test void phasesAreClampedAndCumulative() {
		assertEquals(1, GreatOssuaryVisualRules.clampPhase(0));
		assertEquals(3, GreatOssuaryVisualRules.clampPhase(7));
		for (String bone : GreatOssuaryVisualRules.PHASED_BONES) {
			int first = GreatOssuaryVisualRules.firstPhase(bone);
			for (int phase = 1; phase <= 3; phase++) {
				assertEquals(phase < first, GreatOssuaryVisualRules.hidden(bone, phase), bone + " fase " + phase);
			}
		}
		assertFalse(GreatOssuaryVisualRules.showsFissures(2));
		assertTrue(GreatOssuaryVisualRules.showsFissures(3));
		assertTrue(Files.exists(ASSETS.resolve("textures/entity/" + BOSS + "_fisuras_fase3.png")));
	}

	/** Cada transición enciende justo lo que su fase destapa: el clip lo hace crecer desde casi cero. */
	@Test void transitionClipsGrowTheBonesTheirPhaseReveals() throws IOException {
		var clips = animations();
		assertEquals("phase_two", GreatOssuaryVisualRules.phaseClip(2));
		assertEquals("phase_three", GreatOssuaryVisualRules.phaseClip(3));
		for (String bone : GreatOssuaryVisualRules.PHASED_BONES) {
			String clip = GreatOssuaryVisualRules.phaseClip(GreatOssuaryVisualRules.firstPhase(bone));
			JsonObject channels = clips.getAsJsonObject(clip).getAsJsonObject("bones").getAsJsonObject(bone);
			assertNotNull(channels, clip + " no anima " + bone);
			var first = channels.getAsJsonObject("scale").get("0.0").getAsJsonArray();
			assertTrue(first.get(0).getAsDouble() < 0.5, clip + " debe hacer crecer " + bone);
		}
	}

	@Test void triggeredClipsExistWithTheExpectedShape() throws IOException {
		var clips = animations();
		for (String clip : List.of(GreatOssuaryVisualRules.SPAWN_CLIP, GreatOssuaryVisualRules.HURT_CLIP,
				GreatOssuaryVisualRules.DEATH_CLIP, "phase_two", "phase_three")) {
			assertTrue(clips.has(clip), clip);
		}
		assertEquals(GreatOssuaryVisualRules.SPAWN_TICKS,
				Math.round(clips.getAsJsonObject("spawn").get("animation_length").getAsDouble() * 20));
		assertEquals(GreatOssuaryVisualRules.HURT_TICKS,
				Math.round(clips.getAsJsonObject("hurt").get("animation_length").getAsDouble() * 20));
		// La sacudida va en su propio controlador: si moviera más huesos, pisaría los ataques.
		assertEquals(List.of("shock"), List.copyOf(clips.getAsJsonObject("hurt").getAsJsonObject("bones").keySet()));
		assertEquals("hold_on_last_frame", clips.getAsJsonObject("death").get("loop").getAsString());
		// La muerte de vanilla dura 20 ticks: el derrumbe tiene que caber.
		assertTrue(clips.getAsJsonObject("death").get("animation_length").getAsDouble() * 20 <= 20);
	}

	@Test void hurtDoesNotRestartBeforeItEnds() {
		assertTrue(GreatOssuaryVisualRules.hurtReady(100, 100 - GreatOssuaryVisualRules.HURT_TICKS));
		assertFalse(GreatOssuaryVisualRules.hurtReady(100, 95));
	}
}
