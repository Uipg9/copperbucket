package dev.brian.copperbucket;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import net.fabricmc.loader.api.FabricLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * {@code config/copperbucket.json}. Only holds {@code addToShop}, which the Shopkeeper mod reads to decide
 * whether this mod's {@code shopkeeper/integration.json} is used. Missing file or key means enabled.
 */
public final class ModConfig {
	public static final String ADD_TO_SHOP = "addToShop";
	private static final Logger LOGGER = LoggerFactory.getLogger(Copperbucket.MOD_ID);
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private ModConfig() {
	}

	/** Creates the file with defaults if missing, or adds missing keys. Never throws. */
	public static void initialize() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve(Copperbucket.MOD_ID + ".json");
		try {
			String existing = Files.exists(file) ? Files.readString(file, StandardCharsets.UTF_8) : null;
			String merged = withDefaults(existing);
			if (!merged.equals(existing)) {
				Files.writeString(file, merged, StandardCharsets.UTF_8);
			}
		} catch (IOException | RuntimeException e) {
			LOGGER.warn("Could not read or update {}, leaving it as is: {}", file, e.toString());
		}
	}

	/**
	 * Returns the file content with defaults filled in, or {@code existing} unchanged if nothing was missing.
	 * {@code null} or blank input gives the full default file.
	 *
	 * @throws RuntimeException if {@code existing} is not a JSON object
	 */
	public static String withDefaults(String existing) {
		JsonObject root;
		if (existing == null || existing.isBlank()) {
			root = new JsonObject();
		} else {
			JsonElement parsed = JsonParser.parseString(existing);
			if (!parsed.isJsonObject()) {
				throw new IllegalArgumentException("config root is not a JSON object");
			}
			root = parsed.getAsJsonObject();
			if (root.has(ADD_TO_SHOP)) {
				return existing;
			}
		}
		root.add(ADD_TO_SHOP, new JsonPrimitive(true));
		return GSON.toJson(root) + "\n";
	}

	/** Same rule Shopkeeper applies: enabled unless {@code addToShop} is literally {@code false}. */
	public static boolean addToShop(String json) {
		try {
			JsonElement parsed = JsonParser.parseString(json);
			if (parsed.isJsonObject()) {
				JsonElement value = parsed.getAsJsonObject().get(ADD_TO_SHOP);
				return !(value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()
					&& !value.getAsBoolean());
			}
		} catch (RuntimeException e) {
			// Unreadable file: treat as missing.
		}
		return true;
	}
}
