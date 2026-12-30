package io.github.streetinman.skyblockpv.core.networth;

import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Item prices in coins.
 *
 * @param bazaar    bazaar product ID → instant-sell price
 * @param lowestBin item ID → lowest Buy It Now auction price. Pets use keys like {@code ENDER_DRAGON;4}.
 * @param networth  SkyHelper's price list (what most networth bots use), keys upper-cased: items,
 *                  enchantments ({@code ENCHANTMENT_SHARPNESS_7}), pets by level
 *                  ({@code LVL_100_LEGENDARY_ENDER_DRAGON}), skins, runes. Empty if it couldn't load.
 */
public record Prices(Map<String, Double> bazaar, Map<String, Double> lowestBin, Map<String, Double> networth) {

	public Prices(Map<String, Double> bazaar, Map<String, Double> lowestBin) {
		this(bazaar, lowestBin, Map.of());
	}

	/** Price for networth: SkyHelper's list first (it's what other bots use), then bazaar or lowest BIN. */
	public double nw(String id) {
		if (id == null) return 0;
		Double price = networth.get(id);
		return price != null ? price : of(id);
	}

	/** Like {@link #nw} but 0 for anything SkyHelper's list doesn't have, matching how it prices modifiers. */
	public double sh(String id) {
		if (id == null) return 0;
		Double price = networth.isEmpty() ? null : networth.get(id);
		return price != null ? price : networth.isEmpty() ? of(id) : 0;
	}

	public boolean hasNetworthList() {
		return !networth.isEmpty();
	}

	/** Bazaar price if the item is sold there, else lowest BIN, else 0. */
	public double of(String id) {
		if (id == null) return 0;
		Double price = bazaar.get(id);
		if (price == null || price <= 0) price = lowestBin.get(id);
		return price == null ? 0 : price;
	}

	public boolean has(String id) {
		return id != null && (bazaar.containsKey(id) || lowestBin.containsKey(id));
	}

	/** Reads {@code /v2/skyblock/bazaar}: {@code products.<id>.quick_status.sellPrice}. */
	public static Map<String, Double> parseBazaar(JsonObject response) {
		Map<String, Double> prices = new java.util.HashMap<>();
		JsonObject products = response.has("products") ? response.getAsJsonObject("products") : new JsonObject();
		for (Map.Entry<String, JsonElement> e : products.entrySet()) {
			JsonObject quick = e.getValue().getAsJsonObject().getAsJsonObject("quick_status");
			if (quick != null && quick.has("sellPrice")) prices.put(e.getKey(), quick.get("sellPrice").getAsDouble());
		}
		return Map.copyOf(prices);
	}

	/** Reads SkyHelper's {@code pricesV2.json} ({@code {"item_id": price}}, lower case) with upper-case keys. */
	public static Map<String, Double> parseNetworthList(JsonObject response) {
		Map<String, Double> prices = new java.util.HashMap<>();
		for (Map.Entry<String, JsonElement> e : response.entrySet()) {
			if (e.getValue().isJsonPrimitive() && e.getValue().getAsJsonPrimitive().isNumber()) {
				prices.put(e.getKey().toUpperCase(java.util.Locale.ROOT), e.getValue().getAsDouble());
			}
		}
		return Map.copyOf(prices);
	}

	/** Reads a flat {@code {"ITEM_ID": price}} lowest-BIN list (the NEU format). */
	public static Map<String, Double> parseLowestBin(JsonObject response) {
		Map<String, Double> prices = new java.util.HashMap<>();
		for (Map.Entry<String, JsonElement> e : response.entrySet()) {
			if (e.getValue().isJsonPrimitive() && e.getValue().getAsJsonPrimitive().isNumber()) {
				prices.put(e.getKey(), e.getValue().getAsDouble());
			}
		}
		return Map.copyOf(prices);
	}
}
