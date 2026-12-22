package dev.aptitudes.item;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LegacyRuneRulesTest {
	private static final Path RESOURCES = Path.of("src/main/resources");

	@Test
	void refundsOneShardPerDistinctValidRune() {
		assertEquals(0, LegacyRuneRules.refund(List.of()));
		assertEquals(0, LegacyRuneRules.refund(Arrays.asList("", null)));
		assertEquals(1, LegacyRuneRules.refund(List.of("force", "")));
		assertEquals(2, LegacyRuneRules.refund(List.of("force", "guard")));
		assertEquals(1, LegacyRuneRules.refund(List.of("force", "force")));
		assertEquals(0, LegacyRuneRules.refund(List.of("inventada")));
	}

	@Test
	void refundNeverExceedsTheSockets() {
		assertEquals(LegacyRuneRules.SOCKETS, LegacyRuneRules.refund(LegacyRuneRules.IDS));
	}

	@Test
	void onlyTheTwoRuneModifiersAreRemoved() {
		assertTrue(LegacyRuneRules.isRuneModifier("aptitudes", "rune_force"));
		assertTrue(LegacyRuneRules.isRuneModifier("aptitudes", "rune_swift"));
		assertFalse(LegacyRuneRules.isRuneModifier("minecraft", "base_attack_damage"));
		assertFalse(LegacyRuneRules.isRuneModifier("minecraft", "rune_force"));
	}

	@Test
	void theEightOldItemsAreCoveredAndLeaveNoResources() {
		assertEquals(8, new HashSet<>(LegacyRuneRules.IDS).size());
		for (String id : LegacyRuneRules.IDS) {
			String path = LegacyRuneRules.itemPath(id);
			assertFalse(Files.exists(RESOURCES.resolve("data/aptitudes/recipe/" + path + ".json")), path);
			assertFalse(Files.exists(RESOURCES.resolve("assets/aptitudes/models/item/" + path + ".json")), path);
		}
	}

	@Test
	void noDataFilePointsToARune() throws IOException {
		try (var files = Files.walk(RESOURCES.resolve("data"))) {
			for (Path file : files.filter(f -> f.toString().endsWith(".json")).toList()) {
				assertFalse(Files.readString(file).contains("aptitudes:rune_"), file.toString());
			}
		}
	}
}
