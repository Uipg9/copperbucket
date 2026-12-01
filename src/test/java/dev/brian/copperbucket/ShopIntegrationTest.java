package dev.brian.copperbucket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

/** Guards {@code shopkeeper/integration.json}, read by the optional Shopkeeper mod. */
class ShopIntegrationTest {
	private static final Set<String> TIERS = Set.of("basics", "underground", "deep", "rare");

	private static JsonObject read(String resource) throws IOException {
		try (InputStream in = ShopIntegrationTest.class.getResourceAsStream(resource)) {
			assertNotNull(in, resource + " missing from the classpath");
			return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		}
	}

	@Test
	void entriesAreValidAndMatchRegisteredItems() throws IOException {
		JsonArray items = read("/shopkeeper/integration.json").getAsJsonArray("items");
		JsonObject lang = read("/assets/" + Copperbucket.MOD_ID + "/lang/en_us.json");
		assertFalse(items.isEmpty());
		List<String> ids = new ArrayList<>();
		for (JsonElement element : items) {
			JsonObject entry = element.getAsJsonObject();
			String id = entry.get("id").getAsString();
			ids.add(id);
			assertTrue(id.startsWith(Copperbucket.MOD_ID + ":"), id);
			String path = id.substring(Copperbucket.MOD_ID.length() + 1);
			assertTrue(lang.has(Copperbucket.langKey("item", path)), "no registered item for " + id);
			assertTrue(TIERS.contains(entry.get("tier").getAsString()), id);
			int buy = entry.get("buy").getAsInt();
			assertTrue(buy > 0, id);
			if (entry.has("sell")) {
				int sell = entry.get("sell").getAsInt();
				assertTrue(sell >= 0 && sell < buy, id + " must sell for less than it costs");
			}
		}
		assertEquals(List.of("copperbucket:copper_bucket"), ids);
	}
}
