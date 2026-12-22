package dev.aptitudes.mob.ai;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aptitudes.boss.AttackTags;
import dev.aptitudes.boss.AttackTags.Tag;
import dev.aptitudes.logic.ParryRules;
import dev.aptitudes.mob.CustodioRules;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * INT-2 (fase D): etiquetas de los ataques avisados (decisión del autor), daño que atraviesa el escudo y contrato del clip de
 * tambaleo que entrega ChatGPT.
 */
class StrikeTagsTest {
	@Test
	void movesWithoutTagsAreNormalAndWithTagsCopies() {
		var plain = new TelegraphedMove("x", "x", new TelegraphedMove.Timing(0, 10, 10, 0, 20, 0),
				TelegraphedMove.Area.circle(0, 1, 0, 1), new TelegraphedMove.Reach(0, 2, 1, 30, 1, 1), new TelegraphedMove.Hit(1, 0, 0));
		assertEquals(Set.of(Tag.NORMAL), plain.tags());
		var tagged = plain.withTags(Tag.PARRYABLE);
		assertEquals(Set.of(Tag.PARRYABLE), tagged.tags());
		assertEquals(plain.timing(), tagged.timing());
		assertThrows(UnsupportedOperationException.class, () -> tagged.tags().add(Tag.HEAVY), "inmutable");
	}

	@Test
	void custodioAndEscorificadorUseTheApprovedTags() {
		assertEquals(ParryRules.Cue.PARRY, ParryRules.cue(CustodioRules.PLATE_SWEEP.tags()), "barrido de placas: se para");
		assertFalse(ParryRules.parryableStrike(CustodioRules.CORE_PULSE.tags()), "pulso del núcleo: se bloquea, no se para");
		assertFalse(ParryRules.bypassesShield(CustodioRules.CORE_PULSE.tags()));
		assertTrue(ParryRules.bypassesShield(CustodioRules.GROUND_SEAL.tags()), "sello en el suelo: se esquiva");
		assertEquals(AttackTags.of(Tag.PARRYABLE, Tag.HEAVY), MobMoves.ESCORIFICADOR_SLAM.tags());
	}

	@Test
	void unblockableDamageTypeBypassesShields() throws IOException {
		var id = MobMoves.UNBLOCKABLE_STRIKE_ID;
		JsonObject type = json("/data/aptitudes/damage_type/" + id + ".json");
		assertEquals("aptitudes." + id, type.get("message_id").getAsString());
		JsonObject tag = json("/data/minecraft/tags/damage_type/bypasses_shield.json");
		assertFalse(tag.get("replace").getAsBoolean());
		assertTrue(tag.getAsJsonArray("values").toString().contains("\"aptitudes:" + id + "\""));
		for (String locale : new String[] {"en_us", "es_es", "pt_br", "fr_fr", "de_de"}) {
			JsonObject lang = json("/assets/aptitudes/lang/" + locale + ".json");
			assertTrue(lang.has("death.attack.aptitudes." + id), locale);
			assertTrue(lang.has("death.attack.aptitudes." + id + ".player"), locale);
		}
	}

	@Test
	void staggerClipsExistOnceMarkedReady() throws IOException {
		if (MobMoves.CUSTODIO_STAGGER_READY) stagger(MobMoves.CUSTODIO_ANIMATIONS, MobMoves.CUSTODIO_STAGGER);
		if (MobMoves.ESCORIFICADOR_STAGGER_READY) stagger(MobMoves.ESCORIFICADOR_ANIMATIONS, MobMoves.ESCORIFICADOR_STAGGER);
		assertEquals(40, MobMoves.STAGGER_TICKS, "igual que parryStunTicks por defecto");
	}

	private static void stagger(String file, String clipName) throws IOException {
		JsonObject animations = json("/assets/aptitudes/animations/entity/" + file + ".animation.json").getAsJsonObject("animations");
		assertTrue(animations.has(clipName), file + ": falta " + clipName);
		JsonObject clip = animations.getAsJsonObject(clipName);
		assertFalse(clip.has("loop") && clip.get("loop").isJsonPrimitive() && clip.get("loop").getAsJsonPrimitive().isBoolean()
				&& clip.get("loop").getAsBoolean(), clipName + " no debe ser un bucle");
		double ticks = clip.get("animation_length").getAsDouble() * 20;
		assertTrue(Math.abs(ticks - MobMoves.STAGGER_TICKS) <= 1, clipName + ": dura " + ticks + " ticks");
	}

	private static JsonObject json(String path) throws IOException {
		InputStream in = StrikeTagsTest.class.getResourceAsStream(path);
		assertNotNull(in, path);
		try (var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		}
	}
}
