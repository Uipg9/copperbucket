package dev.brian.copperbucket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ModConfigTest {
	@Test
	void missingFileGetsDefault() {
		String created = ModConfig.withDefaults(null);
		assertTrue(created.contains("\"addToShop\": true"), created);
		assertTrue(ModConfig.addToShop(created));
		assertEquals(created, ModConfig.withDefaults(""));
	}

	@Test
	void missingKeyIsAddedAndOtherKeysKept() {
		String merged = ModConfig.withDefaults("{\"other\": 5}");
		assertTrue(merged.contains("\"other\": 5"), merged);
		assertTrue(merged.contains("\"addToShop\": true"), merged);
	}

	@Test
	void existingKeyLeavesFileUntouched() {
		String file = "{ \"addToShop\": false, \"other\": \"x\" }";
		assertSame(file, ModConfig.withDefaults(file));
		assertFalse(ModConfig.addToShop(file));
	}

	@Test
	void badFileIsRejectedNotRewritten() {
		assertThrows(RuntimeException.class, () -> ModConfig.withDefaults("{ not json"));
		assertThrows(RuntimeException.class, () -> ModConfig.withDefaults("[1, 2]"));
	}

	@Test
	void addToShopIsEnabledUnlessExplicitlyFalse() {
		assertTrue(ModConfig.addToShop("{}"));
		assertTrue(ModConfig.addToShop("{\"addToShop\": true}"));
		assertTrue(ModConfig.addToShop("{\"addToShop\": \"no\"}"));
		assertTrue(ModConfig.addToShop("garbage {"));
		assertFalse(ModConfig.addToShop("{\"addToShop\": false}"));
	}
}
