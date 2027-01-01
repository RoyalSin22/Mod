package dev.aptitudes.world;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** ECO-2: la ficha de expedición tiene receta y el Damnorath sale garantizado en el cofre de diamante. */
class EconomyEcoTwoResourcesTest {
	private static final Path DATA = Path.of("src/main/resources/data/aptitudes");

	@Test
	void expeditionTokenIsMadeAtTheGuildDesk() throws IOException {
		JsonObject recipe = json(DATA.resolve("recipe/expedition_token.json"));
		assertEquals("aptitudes:guild_crafting_shapeless", recipe.get("type").getAsString());
		Map<String, Integer> counts = new HashMap<>();
		for (JsonElement e : recipe.getAsJsonArray("ingredients")) {
			counts.merge(e.getAsJsonObject().get("item").getAsString(), 1, Integer::sum);
		}
		assertEquals(Map.of("minecraft:compass", 1, "aptitudes:soul_shard", 2, "minecraft:paper", 2), counts);
		assertEquals("aptitudes:expedition_token", recipe.getAsJsonObject("result").get("id").getAsString());
		assertEquals(1, recipe.getAsJsonObject("result").get("count").getAsInt());
	}

	@Test
	void diamondChamberChestAlwaysHoldsExactlyOneDamnorath() throws IOException {
		var pools = json(DATA.resolve("loot_table/chests/custodian_diamond.json")).getAsJsonArray("pools");
		List<JsonObject> holders = new ArrayList<>();
		for (JsonElement pool : pools) {
			for (JsonElement entry : pool.getAsJsonObject().getAsJsonArray("entries")) {
				var name = entry.getAsJsonObject().get("name");
				if (name != null && name.getAsString().equals("aptitudes:resonador_del_umbral")) {
					holders.add(pool.getAsJsonObject());
				}
			}
		}
		assertEquals(1, holders.size());
		JsonObject pool = holders.getFirst();
		assertEquals(1, pool.get("rolls").getAsInt());
		assertFalse(pool.has("conditions"));
		assertFalse(pool.has("bonus_rolls"));
		assertEquals(1, pool.getAsJsonArray("entries").size());
		JsonObject entry = pool.getAsJsonArray("entries").get(0).getAsJsonObject();
		assertFalse(entry.has("conditions"));
		assertFalse(entry.has("functions"));
	}

	private static JsonObject json(Path path) throws IOException {
		try (var reader = Files.newBufferedReader(path)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		}
	}
}
