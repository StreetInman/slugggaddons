package io.github.streetinman.skyblockpv.core.networth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import io.github.streetinman.skyblockpv.core.TestNbt;
import io.github.streetinman.skyblockpv.core.model.SkyblockItem;
import io.github.streetinman.skyblockpv.core.networth.Networth.Category;
import io.github.streetinman.skyblockpv.core.parse.ItemDecoder;

class NetworthCalculatorTest {
	private static final Prices PRICES = new Prices(Map.of(), Map.of(), Map.ofEntries(
			Map.entry("HYPERION", 470_000_000.0), Map.entry("RECOMBOBULATOR_3000", 6_000_000.0),
			Map.entry("HOT_POTATO_BOOK", 80_000.0), Map.entry("FUMING_POTATO_BOOK", 1_000_000.0),
			Map.entry("ENCHANTMENT_ULTIMATE_WISE_5", 2_000_000.0), Map.entry("PERFECT_SAPPHIRE_GEM", 15_000_000.0),
			Map.entry("FINE_JADE_GEM", 50_000.0), Map.entry("FIRST_MASTER_STAR", 10_000_000.0),
			Map.entry("IMPLOSION_SCROLL", 30_000_000.0), Map.entry("ENCHANTED_DIAMOND", 1_000.0),
			Map.entry("ESSENCE_WITHER", 3_000.0), Map.entry("LVL_1_LEGENDARY_ENDER_DRAGON", 400_000_000.0),
			Map.entry("LVL_100_LEGENDARY_ENDER_DRAGON", 500_000_000.0), Map.entry("PET_ITEM_TIER_BOOST", 80_000_000.0),
			Map.entry("NECRON_HELMET", 100_000_000.0)));

	private static final HypixelItems ITEMS = HypixelItems.parse(JsonParser.parseString("""
			{"items": [
			 {"id": "HYPERION", "category": "SWORD", "gemstone_slots": [{"slot_type": "COMBAT", "costs": [{"type": "COINS", "coins": 250000}]}, {"slot_type": "JADE"}],
			  "upgrade_costs": [[{"type": "ESSENCE", "essence_type": "WITHER", "amount": 100}], [{"type": "ESSENCE", "essence_type": "WITHER", "amount": 200}],
			    [{"type": "ESSENCE", "essence_type": "WITHER", "amount": 300}], [{"type": "ESSENCE", "essence_type": "WITHER", "amount": 400}],
			    [{"type": "ESSENCE", "essence_type": "WITHER", "amount": 500}]]}
			]}
			""").getAsJsonObject());

	@Test
	@SuppressWarnings("unchecked")
	void addsEverythingAppliedToAnItemLikeSkyHelper() throws Exception {
		Map<String, Object> hype = TestNbt.enchanted(267, "HYPERION", "ultimate_wise", 5);
		Map<String, Object> extra = (Map<String, Object>) ((Map<String, Object>) hype.get("tag")).get("ExtraAttributes");
		extra.put("rarity_upgrades", 1);
		extra.put("hot_potato_count", 15);
		extra.put("upgrade_level", 6);
		extra.put("ability_scroll", List.of("IMPLOSION_SCROLL"));
		Map<String, Object> gems = new LinkedHashMap<>();
		gems.put("COMBAT_0", "PERFECT");
		gems.put("COMBAT_0_gem", "SAPPHIRE");
		gems.put("JADE_0", new LinkedHashMap<>(Map.of("quality", "FINE", "uuid", "x")));
		extra.put("gems", gems);

		double value = NetworthCalculator.itemValue(decode(hype), PRICES, ITEMS);
		double expected = 470e6 + 2e6 * 0.85 + 6e6 * 0.8 + 10 * 80_000 + 5 * 1e6 * 0.6 + 10e6 + 30e6 + 15e6 + 50_000
				+ (100 + 200 + 300 + 400 + 500) * 3_000 * 0.75;
		assertEquals(expected, value, 1e-3);
	}

	@Test
	void countsWardrobeLoadoutsPetsByLevelSacksEssenceAndMuseum() throws Exception {
		Map<String, Object> diamonds = TestNbt.item(264, "ENCHANTED_DIAMOND", "§aEnchanted Diamond");
		diamonds.put("Count", (byte) 64);
		String helmet = TestNbt.inventory(Arrays.asList(TestNbt.item(397, "NECRON_HELMET", "§6Necron's Helmet")));
		JsonObject member = JsonParser.parseString("""
				{"currencies": {"coin_purse": 1000, "essence": {"WITHER": {"current": 10}}},
				 "profile": {"bank_account": 500},
				 "inventory": {"inv_contents": {"data": "%s"}, "sacks_counts": {"ENCHANTED_DIAMOND": 100, "FLAG": true}},
				 "loadout": {"armor": {"0": {"HELMET": {"data": "%s"}}}},
				 "pets_data": {"pets": [{"type": "ENDER_DRAGON", "tier": "LEGENDARY", "exp": 30000000, "heldItem": "PET_ITEM_TIER_BOOST"}]}}
				""".formatted(TestNbt.inventory(Arrays.asList(diamonds, null)), helmet)).getAsJsonObject();
		JsonObject museum = JsonParser.parseString("{\"items\": {\"NECRON_HELMET\": {\"items\": {\"data\": \"%s\"}}}}".formatted(helmet)).getAsJsonObject();

		Networth nw = NetworthCalculator.calculate(member, museum, 5_000.0, PRICES, ITEMS);

		assertEquals(5_500, nw.categories().get(Category.BANK), 1e-6);
		assertEquals(64_000, nw.categories().get(Category.INVENTORY), 1e-6);
		assertEquals(100_000_000, nw.categories().get(Category.WARDROBE), 1e-6);
		assertEquals(100_000_000, nw.categories().get(Category.MUSEUM), 1e-6);
		assertEquals(100_000, nw.categories().get(Category.SACKS), 1e-6);
		assertEquals(30_000, nw.categories().get(Category.ESSENCE), 1e-6);
		assertEquals(580_000_000, nw.categories().get(Category.PETS), 1e-6);
		assertTrue(nw.topItems().getFirst().name().contains("Ender dragon"));
	}

	@Test
	void interpolatesPetPriceBelowLevel100() {
		JsonObject member = JsonParser.parseString("""
				{"pets_data": {"pets": [{"type": "ENDER_DRAGON", "tier": "LEGENDARY", "exp": 0}]}}
				""").getAsJsonObject();
		Networth nw = NetworthCalculator.calculate(member, null, null, PRICES, ITEMS);
		assertEquals(400_000_000, nw.categories().get(Category.PETS), 1e-6);
	}

	@Test
	void parsesPriceSources() {
		var bazaar = Prices.parseBazaar(JsonParser.parseString(
				"{\"products\": {\"HOT_POTATO_BOOK\": {\"quick_status\": {\"sellPrice\": 79000.5}}}}").getAsJsonObject());
		assertEquals(79000.5, bazaar.get("HOT_POTATO_BOOK"));
		var bin = Prices.parseLowestBin(JsonParser.parseString("{\"HYPERION\": 470000000, \"ENDER_DRAGON;4\": 1}").getAsJsonObject());
		assertEquals(470_000_000.0, bin.get("HYPERION"));
		var sh = Prices.parseNetworthList(JsonParser.parseString("{\"lvl_100_legendary_ender_dragon\": 5}").getAsJsonObject());
		assertEquals(5.0, sh.get("LVL_100_LEGENDARY_ENDER_DRAGON"));
		assertEquals(0, new Prices(bazaar, bin).of("NOPE"));
	}

	private static SkyblockItem decode(Map<String, Object> item) throws Exception {
		return ItemDecoder.decodeInventory(TestNbt.inventory(Arrays.asList(item))).getFirst();
	}
}
