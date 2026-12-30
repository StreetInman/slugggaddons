package io.github.streetinman.skyblockpv.core.networth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * The parts of Hypixel's {@code /v2/resources/skyblock/items} the networth calculator needs:
 * category, star upgrade costs, gemstone slots and prestige costs per item ID.
 */
public final class HypixelItems {
	public static final HypixelItems EMPTY = new HypixelItems(Map.of());

	/** One cost line: essence ({@code essenceType} set), an item, or coins. */
	public record Cost(String type, String essenceType, String itemId, int amount, long coins) {
	}

	/** One gemstone slot; {@code costs} is empty for slots that come unlocked. */
	public record GemSlot(String slotType, List<Cost> costs) {
	}

	/**
	 * @param upgradeCosts one entry per star, each a list of costs
	 * @param prestigeCosts costs to prestige into this item, or empty
	 */
	public record Info(String id, String name, String category, String tier, List<List<Cost>> upgradeCosts,
			List<GemSlot> gemstoneSlots, List<Cost> prestigeCosts) {
	}

	private final Map<String, Info> items;

	private HypixelItems(Map<String, Info> items) {
		this.items = items;
	}

	public Info get(String id) {
		return id == null ? null : items.get(id);
	}

	public int size() {
		return items.size();
	}

	public static HypixelItems parse(JsonObject response) {
		Map<String, Info> map = new HashMap<>();
		JsonElement list = response.get("items");
		if (list == null || !list.isJsonArray()) return EMPTY;
		for (JsonElement e : list.getAsJsonArray()) {
			if (!e.isJsonObject()) continue;
			JsonObject o = e.getAsJsonObject();
			String id = str(o, "id");
			if (id == null) continue;
			List<List<Cost>> upgrades = new ArrayList<>();
			if (o.get("upgrade_costs") instanceof JsonArray stars) {
				for (JsonElement star : stars) {
					List<Cost> costs = new ArrayList<>();
					if (star.isJsonArray()) for (JsonElement c : star.getAsJsonArray()) addCost(costs, c);
					else addCost(costs, star);
					upgrades.add(List.copyOf(costs));
				}
			}
			List<GemSlot> slots = new ArrayList<>();
			if (o.get("gemstone_slots") instanceof JsonArray gems) {
				for (JsonElement g : gems) {
					if (!g.isJsonObject()) continue;
					List<Cost> costs = new ArrayList<>();
					if (g.getAsJsonObject().get("costs") instanceof JsonArray cs) for (JsonElement c : cs) addCost(costs, c);
					slots.add(new GemSlot(str(g.getAsJsonObject(), "slot_type"), List.copyOf(costs)));
				}
			}
			List<Cost> prestige = new ArrayList<>();
			if (o.get("prestige") instanceof JsonObject p && p.get("costs") instanceof JsonArray cs) {
				for (JsonElement c : cs) addCost(prestige, c);
			}
			map.put(id, new Info(id, str(o, "name"), str(o, "category"), str(o, "tier"), List.copyOf(upgrades),
					List.copyOf(slots), List.copyOf(prestige)));
		}
		return new HypixelItems(Map.copyOf(map));
	}

	private static void addCost(List<Cost> out, JsonElement e) {
		if (!e.isJsonObject()) return;
		JsonObject c = e.getAsJsonObject();
		out.add(new Cost(str(c, "type"), str(c, "essence_type"), str(c, "item_id"),
				c.has("amount") && c.get("amount").isJsonPrimitive() ? c.get("amount").getAsInt() : 0,
				c.has("coins") && c.get("coins").isJsonPrimitive() ? c.get("coins").getAsLong() : 0));
	}

	private static String str(JsonObject o, String key) {
		JsonElement e = o.get(key);
		return e != null && e.isJsonPrimitive() ? e.getAsString() : null;
	}
}
