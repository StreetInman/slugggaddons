package io.github.streetinman.skyblockpv.core.networth;

import static io.github.streetinman.skyblockpv.core.networth.SkyHelperData.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import io.github.streetinman.skyblockpv.core.model.SkyblockItem;
import io.github.streetinman.skyblockpv.core.nbt.NbtCompound;
import io.github.streetinman.skyblockpv.core.nbt.NbtReader;
import io.github.streetinman.skyblockpv.core.networth.Networth.Category;
import io.github.streetinman.skyblockpv.core.parse.ItemDecoder;

/**
 * Networth the way SkyHelper-Networth works out (it's what most bots use), ported from
 * https://github.com/Altpapier/SkyHelper-Networth (MIT). Each item is worth its price plus a share of
 * everything applied to it; pets are priced by level; wardrobe sets come from {@code loadout.armor},
 * and museum items count when the museum data is passed in.
 */
public final class NetworthCalculator {
	private static final int TOP_ITEMS = 5;

	private NetworthCalculator() {
	}

	/**
	 * @param member       the member's raw JSON from {@code /v2/skyblock/profiles}
	 * @param museumMember the member's entry from {@code /v2/skyblock/museum}, or null
	 * @param bankBalance  the profile's (co-op) bank balance, or null
	 */
	public static Networth calculate(JsonObject member, JsonObject museumMember, Double bankBalance, Prices prices, HypixelItems items) {
		Map<Category, Double> totals = new EnumMap<>(Category.class);
		List<Networth.Valued> valued = new ArrayList<>();
		JsonObject inv = obj(member, "inventory");
		JsonObject bags = obj(inv, "bag_contents");
		JsonObject shared = obj(member, "shared_inventory");
		Calc calc = new Calc(prices, items == null ? HypixelItems.EMPTY : items);

		totals.put(Category.PURSE, num(obj(member, "currencies"), "coin_purse"));
		totals.put(Category.BANK, (bankBalance == null ? 0 : bankBalance) + num(obj(member, "profile"), "bank_account"));

		calc.add(totals, valued, Category.ARMOR, decode(inv, "inv_armor"));
		List<SkyblockItem> equipment = new ArrayList<>(decode(inv, "equipment_contents"));
		List<SkyblockItem> wardrobe = new ArrayList<>();
		JsonObject loadout = obj(member, "loadout");
		JsonObject armorSets = obj(loadout, "armor");
		if (armorSets != null) {
			for (Map.Entry<String, JsonElement> set : armorSets.entrySet()) {
				if (!set.getValue().isJsonObject()) continue;
				for (String piece : new String[] {"HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS"}) {
					wardrobe.addAll(decode(set.getValue().getAsJsonObject(), piece));
				}
			}
		} else {
			wardrobe.addAll(decode(inv, "wardrobe_contents"));
		}
		JsonObject equipmentSets = obj(loadout, "equipment");
		if (equipmentSets != null) {
			for (Map.Entry<String, JsonElement> set : equipmentSets.entrySet()) {
				if (!set.getValue().isJsonObject()) continue;
				for (int i = 1; i <= 4; i++) equipment.addAll(decode(set.getValue().getAsJsonObject(), "EQUIPMENT_SLOT_" + i));
			}
		}
		calc.add(totals, valued, Category.EQUIPMENT, equipment);
		calc.add(totals, valued, Category.WARDROBE, wardrobe);
		calc.add(totals, valued, Category.INVENTORY, decode(inv, "inv_contents"));
		calc.add(totals, valued, Category.ENDER_CHEST, decode(inv, "ender_chest_contents"));
		JsonObject backpacks = obj(inv, "backpack_contents");
		if (backpacks != null) for (String key : backpacks.keySet()) calc.add(totals, valued, Category.BACKPACKS, decode(backpacks, key));
		JsonObject backpackIcons = obj(inv, "backpack_icons");
		if (backpackIcons != null) for (String key : backpackIcons.keySet()) calc.add(totals, valued, Category.BACKPACKS, decode(backpackIcons, key));
		calc.add(totals, valued, Category.ACCESSORIES, decode(bags, "talisman_bag"));
		calc.add(totals, valued, Category.PERSONAL_VAULT, decode(inv, "personal_vault_contents"));
		for (String bag : new String[] {"fishing_bag", "potion_bag", "sacks_bag", "quiver"}) calc.add(totals, valued, Category.BAGS, decode(bags, bag));
		calc.add(totals, valued, Category.MISC, decode(shared, "candy_inventory_contents"));
		calc.add(totals, valued, Category.MISC, decode(shared, "carnival_mask_inventory_contents"));
		calc.add(totals, valued, Category.MISC, toolkit(obj(obj(member, "garden_player_data"), "farming_toolkit"), calc.items));
		calc.add(totals, valued, Category.MISC, toolkit(obj(obj(member, "foraging"), "hunting_toolkit"), calc.items));
		calc.add(totals, valued, Category.MUSEUM, museum(museumMember));

		JsonElement pets = obj(member, "pets_data") == null ? null : obj(member, "pets_data").get("pets");
		if (pets != null && pets.isJsonArray()) {
			for (JsonElement pet : pets.getAsJsonArray()) {
				if (!pet.isJsonObject()) continue;
				double value;
				try {
					value = calc.pet(pet.getAsJsonObject());
				} catch (RuntimeException e) {
					continue;
				}
				totals.merge(Category.PETS, value, Double::sum);
				if (value > 0) valued.add(new Networth.Valued(petName(pet.getAsJsonObject()), value));
			}
		}

		JsonObject sacks = obj(member, "sacks_counts") != null ? obj(member, "sacks_counts") : obj(inv, "sacks_counts");
		if (sacks != null) {
			for (Map.Entry<String, JsonElement> e : sacks.entrySet()) {
				if (isNum(e.getValue()) && e.getValue().getAsDouble() > 0) {
					totals.merge(Category.SACKS, prices.sh(e.getKey()) * e.getValue().getAsDouble(), Double::sum);
				}
			}
		}
		JsonObject essence = obj(obj(member, "currencies"), "essence");
		if (essence != null) {
			for (Map.Entry<String, JsonElement> e : essence.entrySet()) {
				if (!e.getValue().isJsonObject()) continue;
				double amount = num(e.getValue().getAsJsonObject(), "current");
				totals.merge(Category.ESSENCE, prices.sh("ESSENCE_" + e.getKey().toUpperCase(Locale.ROOT)) * amount, Double::sum);
			}
		}

		Map<Category, Double> ordered = new EnumMap<>(Category.class);
		for (Category c : Category.values()) ordered.put(c, totals.getOrDefault(c, 0.0));
		double total = ordered.values().stream().mapToDouble(Double::doubleValue).sum();
		valued.sort(Comparator.comparingDouble(Networth.Valued::value).reversed());
		return new Networth(total, ordered, List.copyOf(valued.subList(0, Math.min(TOP_ITEMS, valued.size()))));
	}

	/** Value of one stack, for the item browser and tooltips. */
	public static double itemValue(SkyblockItem item, Prices prices, HypixelItems items) {
		return new Calc(prices, items == null ? HypixelItems.EMPTY : items).item(item);
	}

	private static final class Calc {
		final Prices prices;
		final HypixelItems items;

		Calc(Prices prices, HypixelItems items) {
			this.prices = prices;
			this.items = items;
		}

		double p(String id) {
			return prices.sh(id);
		}

		void add(Map<Category, Double> totals, List<Networth.Valued> valued, Category category, List<SkyblockItem> list) {
			for (SkyblockItem item : list) {
				if (item == null) continue;
				double value;
				try {
					value = item(item);
				} catch (RuntimeException e) {
					continue; // One odd item shouldn't stop the whole networth.
				}
				if (Double.isNaN(value) || Double.isInfinite(value)) continue;
				totals.merge(category, value, Double::sum);
				if (value > 0) valued.add(new Networth.Valued(item.name() == null ? item.skyblockId() : item.name(), value));
			}
			totals.putIfAbsent(category, 0.0);
		}

		double item(SkyblockItem item) {
			NbtCompound extra = item.nbt().getPath("tag", "ExtraAttributes").orElse(null);
			if (extra == null) return 0;
			if (extra.getString("petInfo").isPresent()) {
				try {
					return pet(JsonParser.parseString(extra.getString("petInfo").get()).getAsJsonObject());
				} catch (RuntimeException e) {
					return 0;
				}
			}
			String baseId = extra.getString("id").orElse(null);
			if (baseId == null || item.name() == null) return 0;
			HypixelItems.Info info = items.get(baseId);
			int count = Math.max(1, item.count());

			String id = itemId(baseId, extra);
			double base = p(id) * count;
			double price = 0;

			// Pickonimbus durability
			if (baseId.equals("PICKONIMBUS") && extra.contains("pickonimbus_durability")) {
				int durability = extra.getInt("pickonimbus_durability", 2000);
				if (durability < 2000) price += base * (durability / 2000.0 - 1);
			}
			// Prestiged Kuudra armor etc.
			if (PRESTIGES.containsKey(id) && p(id) == 0) {
				for (String prestigeItem : PRESTIGES.get(id)) {
					HypixelItems.Info found = items.get(prestigeItem);
					if (found != null) {
						price += starCosts(found.upgradeCosts());
						if (!found.prestigeCosts().isEmpty()) price += starCosts(List.of(found.prestigeCosts()));
					}
					if (p(prestigeItem) > 0) {
						price += p(prestigeItem);
						break;
					}
				}
			}
			Midas midas = MIDAS.get(id);
			if (midas != null && extra.getLong("winning_bid", 0) + extra.getLong("additional_coins", 0) >= midas.maxBid() && p(midas.type()) > 0) {
				base = p(midas.type());
			}
			if (num(extra, "collected_coins") > 0) {
				double coins = Math.min(num(extra, "collected_coins"), 1e9);
				base = p("CROWN_OF_AVARICE") + (p("CROWN_OF_AVARICE_1B") - p("CROWN_OF_AVARICE")) * (coins / 1e9);
			}

			NbtCompound enchants = extra.getCompound("enchantments").orElse(null);
			if (id.equals("ENCHANTED_BOOK") && enchants != null && !enchants.keys().isEmpty()) {
				boolean single = enchants.keys().size() == 1;
				double sum = 0;
				for (String name : enchants.keys()) {
					sum += p("ENCHANTMENT_" + name.toUpperCase(Locale.ROOT) + "_" + enchants.getInt(name, 0)) * (single ? 1 : ENCHANTMENTS);
				}
				if (sum > 0) base = sum;
			} else if (enchants != null) {
				Set<String> once = new HashSet<>();
				for (String raw : enchants.keys()) {
					String name = raw.toUpperCase(Locale.ROOT);
					int level = enchants.getInt(raw, 0);
					if (BLOCKED_ENCHANTMENTS.getOrDefault(id, List.of()).contains(name)) continue;
					if (IGNORED_ENCHANTMENTS.get(name) != null && IGNORED_ENCHANTMENTS.get(name) == level) continue;
					if (STACKING_ENCHANTMENTS.contains(name)) level = 1;
					if (name.equals("EFFICIENCY") && level >= 6 && !IGNORE_SILEX.contains(id)) {
						int silex = level - (id.equals("STONK_PICKAXE") ? 6 : 5);
						if (silex > 0) price += p("SIL_EX") * silex * SILEX;
					}
					for (Upgrade u : ENCHANTMENT_UPGRADES.getOrDefault(name, List.of())) {
						if (level >= u.tier() && (!u.oncePerItem() || once.add(u.item()))) price += p(u.item()) * ENCHANTMENT_UPGRADES_WORTH;
					}
					price += p("ENCHANTMENT_" + name + "_" + level) * ENCHANTMENTS_WORTH.getOrDefault(name, ENCHANTMENTS);
				}
			}

			price += p("POCKET_SACK_IN_A_SACK") * num(extra, "sack_pss") * POCKET_SACK_IN_A_SACK;
			price += p("WOOD_SINGULARITY") * num(extra, "wood_singularity_count") * WOOD_SINGULARITY;
			price += p("JALAPENO_BOOK") * num(extra, "jalapeno_count") * JALAPENO_BOOK;
			price += p("TRANSMISSION_TUNER") * num(extra, "tuned_transmission") * TUNED_TRANSMISSION;
			price += p("MANA_DISINTEGRATOR") * num(extra, "mana_disintegrator_count") * MANA_DISINTEGRATOR;
			if (baseId.equals("PULSE_RING") && num(extra, "thunder_charge") > 0) {
				price += p("THUNDER_IN_A_BOTTLE") * Math.floor(Math.min(num(extra, "thunder_charge"), 5_000_000) / 50_000) * THUNDER_IN_A_BOTTLE;
			}
			NbtCompound runes = extra.getCompound("runes").orElse(null);
			if (runes != null && !runes.keys().isEmpty() && !baseId.startsWith("RUNE") && !baseId.startsWith("UNIQUE_RUNE")) {
				String rune = runes.keys().iterator().next();
				price += p(("RUNE_" + rune + "_" + runes.getInt(rune, 0)).toUpperCase(Locale.ROOT)) * RUNES;
			}
			int potatoes = (int) num(extra, "hot_potato_count");
			if (potatoes > 0) {
				price += p("HOT_POTATO_BOOK") * Math.min(potatoes, 10);
				if (potatoes > 10) price += p("FUMING_POTATO_BOOK") * (potatoes - 10) * FUMING_POTATO_BOOK;
			}
			price += extra.getString("dye_item").map(d -> p(d.toUpperCase(Locale.ROOT)) * DYE).orElse(0.0);
			price += p("THE_ART_OF_WAR") * num(extra, "art_of_war_count") * ART_OF_WAR;
			price += p("THE_ART_OF_PEACE") * num(extra, "artOfPeaceApplied") * ART_OF_PEACE;
			price += p("FARMING_FOR_DUMMIES") * num(extra, "farming_for_dummies_count") * FARMING_FOR_DUMMIES;
			price += p("POLARVOID_BOOK") * num(extra, "polarvoid");
			if (num(extra, "divan_powder_coating") > 0) price += p("DIVAN_POWDER_COATING") * DIVAN_POWDER_COATING;
			if (extra.getString("talisman_enrichment").isPresent()) price += p("ACCESSORY_ENRICHMENT") * ENRICHMENT;

			List<String> lore = item.lore();
			String lastLore = lore.isEmpty() ? "" : lore.get(lore.size() - 1);
			String category = info == null ? null : info.category();
			if (num(extra, "rarity_upgrades") > 0 && !extra.contains("item_tier")
					&& ((enchants != null && !enchants.keys().isEmpty()) || (category != null && RECOMB_CATEGORIES.contains(category)) || RECOMB_IDS.contains(id)
							|| lastLore.contains("ACCESSORY") || lastLore.contains("HATCESSORY"))) {
				price += p("RECOMBOBULATOR_3000") * RECOMBOBULATOR * (id.equals("BONE_BOOMERANG") ? 0.5 : 1);
			}
			NbtCompound gems = extra.getCompound("gems").orElse(null);
			if (gems != null && info != null && !info.gemstoneSlots().isEmpty()) price += gems(gems, info, baseId);
			price += extra.getString("power_ability_scroll").map(s -> p(s) * GEMSTONE_POWER_SCROLL).orElse(0.0);
			String reforge = extra.getString("modifier").orElse(null);
			if (reforge != null && !"ACCESSORY".equals(category) && REFORGES.containsKey(reforge)) price += p(REFORGES.get(reforge));

			int stars = Math.max(level(extra, "dungeon_item_level"), level(extra, "upgrade_level"));
			if (info != null && stars > 5 && info.upgradeCosts().size() <= 5) {
				for (int i = 0; i < Math.min(stars - 5, 5); i++) price += p(MASTER_STARS.get(i));
			}
			if (info != null && !info.upgradeCosts().isEmpty() && stars > 0) {
				price += starCosts(info.upgradeCosts().subList(0, Math.min(stars, info.upgradeCosts().size())));
			}
			for (Object scroll : extra.getList("ability_scroll")) {
				if (scroll instanceof String s) price += p(s.toUpperCase(Locale.ROOT));
			}
			for (String part : new String[] {"drill_part_upgrade_module", "drill_part_fuel_tank", "drill_part_engine"}) {
				price += extra.getString(part).map(s -> p(s.toUpperCase(Locale.ROOT))).orElse(0.0);
			}
			if (num(extra, "ethermerge") > 0) price += p("ETHERWARP_CONDUIT");
			String skin = extra.getString("skin").orElse(null);
			if (skin != null && !id.contains(skin) && soulbound(extra, lore)) price += p(skin) * SOULBOUND_SKINS;
			for (String part : new String[] {"line", "hook", "sinker"}) {
				price += extra.getCompound(part).flatMap(c -> c.getString("part")).map(s -> p(s.toUpperCase(Locale.ROOT))).orElse(0.0);
			}
			price += boosters(extra);
			price += p("OVERCLOCKER_3000") * num(extra, "levelable_overclocks") * OVERCLOCKER;
			return base + price;
		}

		private String itemId(String id, NbtCompound extra) {
			if (id.equals("PARTY_HAT_SLOTH") && extra.getString("party_hat_emoji").isPresent()) {
				String emoji = id + "_" + extra.getString("party_hat_emoji").get().toUpperCase(Locale.ROOT);
				if (p(emoji) > 0) return emoji;
			}
			NbtCompound runes = extra.getCompound("runes").orElse(null);
			if ((id.equals("RUNE") || id.equals("UNIQUE_RUNE")) && runes != null && !runes.keys().isEmpty()) {
				String rune = runes.keys().iterator().next();
				return ("RUNE_" + rune + "_" + runes.getInt(rune, 0)).toUpperCase(Locale.ROOT);
			}
			if (id.equals("NEW_YEAR_CAKE")) return "NEW_YEAR_CAKE_" + extra.getInt("new_years_cake", 0);
			if (Set.of("PARTY_HAT_CRAB", "PARTY_HAT_CRAB_ANIMATED", "BALLOON_HAT_2024", "BALLOON_HAT_2025").contains(id)
					&& extra.getString("party_hat_color").isPresent()) {
				return id + "_" + extra.getString("party_hat_color").get().toUpperCase(Locale.ROOT);
			}
			if (id.equals("DCTR_SPACE_HELM") && extra.contains("edition")) return "DCTR_SPACE_HELM_EDITIONED";
			if (id.equals("DCTR_SPACE_HELM") && extra.contains("raffle_year")) return "DCTR_SPACE_HELM_RAFFLE";
			if (id.equals("CREATIVE_MIND") && !extra.contains("edition")) return "CREATIVE_MIND_UNEDITIONED";
			if (id.equals("ANCIENT_ELEVATOR") && extra.contains("edition")) return "ANCIENT_ELEVATOR_EDITIONED";

			String skin = extra.getString("skin").orElse(null);
			boolean shiny = num(extra, "is_shiny") > 0;
			List<String> variants = new ArrayList<>();
			List<String> bases = id.startsWith("STARRED_") ? List.of(id, id.substring("STARRED_".length())) : List.of(id);
			variants.addAll(bases);
			if (skin != null) {
				for (String b : bases) variants.add(b + "_SKINNED_" + skin);
				if (shiny) for (String b : bases) variants.add(b + "_SKINNED_" + skin + "_SHINY");
			}
			if (shiny) for (String b : bases) variants.add(b + "_SHINY");
			String best = variants.get(0);
			for (String v : variants) if (p(v) > p(best)) best = v;
			return best;
		}

		private double gems(NbtCompound gems, HypixelItems.Info info, String baseId) {
			Map<String, Object> remaining = new LinkedHashMap<>();
			for (String k : gems.keys()) remaining.put(k, gems.get(k));
			List<Object> unlockedRaw = new ArrayList<>(gems.getList("unlocked_slots"));
			boolean hasUnlockedList = gems.contains("unlocked_slots");
			List<String> unlocked = new ArrayList<>();
			double value = 0;
			for (HypixelItems.GemSlot slot : info.gemstoneSlots()) {
				String type = slot.slotType();
				if (type == null) continue;
				if (!slot.costs().isEmpty() && hasUnlockedList) {
					for (int i = 0; i < unlockedRaw.size(); i++) {
						if (unlockedRaw.get(i) instanceof String s && s.startsWith(type)) {
							unlocked.add(type);
							unlockedRaw.remove(i);
							break;
						}
					}
				}
				if (slot.costs().isEmpty()) unlocked.add(type);
				String key = null;
				for (String k : remaining.keySet()) {
					if (k.startsWith(type) && !k.endsWith("_gem") && !k.equals("unlocked_slots")) {
						key = k;
						break;
					}
				}
				if (key != null) {
					Object raw = remaining.get(key);
					String gemType = FLEX_GEM_SLOTS.contains(type) ? (remaining.get(key + "_gem") instanceof String s ? s : null) : type;
					String tier = raw instanceof String s ? s : raw instanceof NbtCompound c ? c.getString("quality").orElse(null) : null;
					if (gemType != null && tier != null) value += p((tier + "_" + gemType + "_GEM").toUpperCase(Locale.ROOT));
					remaining.remove(key);
					if (!slot.costs().isEmpty() && !hasUnlockedList) unlocked.add(type);
				}
			}
			boolean divan = baseId.matches("DIVAN_(HELMET|CHESTPLATE|LEGGINGS|BOOTS|PENDANT)");
			boolean kuudra = baseId.matches("((HOT|FIERY|BURNING|INFERNAL)_)?(AURORA|CRIMSON|TERROR|HOLLOW|FERVOR)_(HELMET|CHESTPLATE|LEGGINGS|BOOTS)");
			if (divan || kuudra) {
				List<HypixelItems.GemSlot> slots = new ArrayList<>(info.gemstoneSlots());
				for (String type : unlocked) {
					for (int i = 0; i < slots.size(); i++) {
						if (!type.equals(slots.get(i).slotType())) continue;
						double total = 0;
						for (HypixelItems.Cost cost : slots.get(i).costs()) {
							if ("COINS".equals(cost.type())) total += cost.coins();
							else if ("ITEM".equals(cost.type()) && cost.itemId() != null) total += p(cost.itemId().toUpperCase(Locale.ROOT)) * cost.amount();
						}
						value += total * (divan ? GEMSTONE_CHAMBERS : GEMSTONE_SLOTS);
						slots.remove(i);
						break;
					}
				}
			}
			return value;
		}

		private double starCosts(List<List<HypixelItems.Cost>> upgrades) {
			double total = 0;
			for (List<HypixelItems.Cost> star : upgrades) {
				for (HypixelItems.Cost c : star) {
					if (c.essenceType() != null) total += c.amount() * p("ESSENCE_" + c.essenceType()) * ESSENCE;
					else if (c.itemId() != null) total += c.amount() * p(c.itemId());
				}
			}
			return total;
		}

		private double boosters(NbtCompound extra) {
			double total = 0;
			NbtCompound tiers = extra.getCompound("booster_tiers").orElse(null);
			if (tiers != null && !tiers.keys().isEmpty()) {
				for (String booster : tiers.keys()) {
					String up = booster.toUpperCase(Locale.ROOT);
					List<String> ids = new ArrayList<>();
					ids.add(up + "_BOOSTER");
					for (int t = 1; t < tiers.getInt(booster, 1); t++) ids.add(up + "_BOOSTER_" + PET_TIERS.get(t));
					for (String id : ids) {
						double price = p(id);
						if (price == 0 && id.endsWith("_BOOSTER")) price = p(id + "_COMMON");
						total += price * BOOSTER;
					}
				}
				return total;
			}
			for (Object b : extra.getList("boosters")) {
				if (b instanceof String s) total += p(s.toUpperCase(Locale.ROOT) + "_BOOSTER") * BOOSTER;
			}
			return total;
		}

		double pet(JsonObject pet) {
			String type = str(pet, "type");
			String tier = str(pet, "tier");
			if (type == null || tier == null || !pet.has("exp")) return 0;
			String held = str(pet, "heldItem");
			String skin = str(pet, "skin");
			int tierIndex = PET_TIERS.indexOf(tier);
			int boosted = "PET_ITEM_TIER_BOOST".equals(held) && !type.equals("PHOENIX") ? tierIndex + 1 : tierIndex;
			String boostedName = boosted >= 0 && boosted < PET_TIERS.size() ? PET_TIERS.get(boosted) : tier;
			String baseId = tier + "_" + type;
			String skinnedId = baseId + (skin != null ? "_SKINNED_" + skin : "");

			double lvl1 = p("LVL_1_" + baseId), lvl100 = p("LVL_100_" + baseId), lvl200 = p("LVL_200_" + baseId);
			if (skin != null) {
				lvl1 = Math.max(p("LVL_1_" + skinnedId), lvl1);
				lvl100 = Math.max(p("LVL_100_" + skinnedId), lvl100);
				lvl200 = Math.max(p("LVL_200_" + skinnedId), lvl200);
			}
			double exp = num(pet, "exp");
			int maxLevel = PET_SPECIAL_LEVELS.getOrDefault(type, 100);
			int offset = RARITY_OFFSET.getOrDefault(type.equals("BINGO") ? "COMMON" : boostedName, 0);
			int level = 1;
			double totalExp = 0, xpMax = 0, xpTo100 = 0;
			for (int i = 0; i < maxLevel - 1 && offset + i < PET_LEVELS.length; i++) xpMax += PET_LEVELS[offset + i];
			for (int i = 0; i < 99 && offset + i < PET_LEVELS.length; i++) xpTo100 += PET_LEVELS[offset + i];
			for (int i = 0; i < maxLevel && offset + i < PET_LEVELS.length && i < maxLevel - 1; i++) {
				totalExp += PET_LEVELS[offset + i];
				if (totalExp > exp) break;
				level++;
			}
			level = Math.min(level, maxLevel);

			double base = level <= 100 ? lvl100 : (lvl200 != 0 ? lvl200 : lvl100);
			if (level < 100 && xpMax > 0) {
				double slope = (lvl100 - lvl1) / xpTo100;
				if (slope != 0) base = slope * exp + lvl1;
			}
			if (level > 100 && level < 200) {
				double slope = (lvl200 - lvl100) / 100;
				if (slope != 0) base = slope * (level - 100) + lvl100;
			}
			if (base == 0) {
				// Not in SkyHelper's list: fall back to the lowest BIN for the rarity.
				base = prices.of(type + ";" + tierIndex);
			}

			double price = 0;
			if (held != null) price += p(held);
			if (skin != null && SOULBOUND_PETS.contains(type)) price += p("PET_SKIN_" + skin) * SOULBOUND_PET_SKINS;
			JsonObject extra = obj(pet, "extra");
			if (type.equals("PRECURSOR_DRONE") && extra != null) {
				for (String key : extra.keySet()) if (key.endsWith("_mod")) price += p(key.substring(0, key.length() - 4).toUpperCase(Locale.ROOT));
			}
			double candy = num(pet, "candyUsed");
			if (candy > 0 && !BLOCKED_CANDY_REDUCE_PETS.contains(type) && exp - candy * 1_000_000 < xpMax) {
				price -= Math.min(base * (1 - PET_CANDY), level == 100 ? 5_000_000 : 2_500_000);
			}
			return base + price;
		}
	}

	private static boolean soulbound(NbtCompound extra, List<String> lore) {
		return num(extra, "donated_museum") > 0 || lore.contains("§8§l* §8Co-op Soulbound §8§l*") || lore.contains("§8§l* §8Soulbound §8§l*");
	}

	private static int level(NbtCompound extra, String key) {
		Object v = extra.get(key);
		if (v instanceof Number n) return n.intValue();
		if (v instanceof String s) {
			String digits = s.replaceAll("\\D", "");
			return digits.isEmpty() ? 0 : Integer.parseInt(digits);
		}
		return 0;
	}

	private static double num(NbtCompound c, String key) {
		Object v = c.get(key);
		if (v instanceof Number n) return n.doubleValue();
		if (v instanceof String s) {
			try {
				return Double.parseDouble(s);
			} catch (NumberFormatException e) {
				return 0;
			}
		}
		return 0;
	}

	/** Items in the farming/hunting toolkit are stored as bare ExtraAttributes; tools in use are on the player already. */
	private static List<SkyblockItem> toolkit(JsonObject toolkit, HypixelItems items) {
		List<SkyblockItem> out = new ArrayList<>();
		if (toolkit == null || !(toolkit.get("IS_UNLOCKED") instanceof JsonElement u) || !u.isJsonPrimitive() || !u.getAsBoolean()) return out;
		JsonObject inUse = obj(toolkit, "IN_USE");
		for (Map.Entry<String, JsonElement> category : toolkit.entrySet()) {
			if (category.getKey().equals("IN_USE") || category.getKey().equals("IS_UNLOCKED") || !category.getValue().isJsonObject()) continue;
			JsonObject used = obj(inUse, category.getKey());
			for (Map.Entry<String, JsonElement> slot : category.getValue().getAsJsonObject().entrySet()) {
				if (used != null && used.get(slot.getKey()) instanceof JsonElement b && b.isJsonPrimitive() && b.getAsBoolean()) continue;
				if (!slot.getValue().isJsonObject()) continue;
				String data = str(slot.getValue().getAsJsonObject(), "data");
				if (data == null || data.isEmpty()) continue;
				try {
					NbtCompound extra = NbtReader.decodeBase64Gzip(data);
					String id = extra.getString("id").orElse(null);
					if (id == null) continue;
					HypixelItems.Info info = items.get(id);
					Map<String, Object> display = new HashMap<>();
					display.put("Name", info != null && info.name() != null ? info.name() : id);
					Map<String, Object> tag = new HashMap<>();
					tag.put("ExtraAttributes", extra);
					tag.put("display", new NbtCompound(display));
					Map<String, Object> root = new HashMap<>();
					root.put("id", (short) 1);
					root.put("Count", (byte) 1);
					root.put("tag", new NbtCompound(tag));
					SkyblockItem item = ItemDecoder.decodeItem(new NbtCompound(root));
					if (item != null) out.add(item);
				} catch (IOException | RuntimeException ignored) {
					// Skip anything that doesn't decode.
				}
			}
		}
		return out;
	}

	/** Museum donations (not borrowed back) plus special items. */
	private static List<SkyblockItem> museum(JsonObject museumMember) {
		List<SkyblockItem> out = new ArrayList<>();
		if (museumMember == null) return out;
		JsonObject donated = obj(museumMember, "items");
		if (donated != null) {
			for (Map.Entry<String, JsonElement> e : donated.entrySet()) {
				if (!e.getValue().isJsonObject()) continue;
				JsonObject entry = e.getValue().getAsJsonObject();
				if (entry.get("borrowing") instanceof JsonElement b && b.isJsonPrimitive() && b.getAsBoolean()) continue;
				out.addAll(decode(entry, "items"));
			}
		}
		JsonElement special = museumMember.get("special");
		if (special != null && special.isJsonArray()) {
			for (JsonElement e : special.getAsJsonArray()) {
				if (e.isJsonObject()) out.addAll(decode(e.getAsJsonObject(), "items"));
			}
		}
		return out;
	}

	private static List<SkyblockItem> decode(JsonObject parent, String key) {
		JsonObject container = obj(parent, key);
		String data = container == null ? null : str(container, "data");
		if (data == null || data.isEmpty()) return List.of();
		try {
			return ItemDecoder.decodeInventory(data);
		} catch (IOException | RuntimeException e) {
			return List.of();
		}
	}

	private static String petName(JsonObject pet) {
		String type = str(pet, "type");
		String tier = str(pet, "tier");
		String[] colours = {"§f", "§a", "§9", "§5", "§6", "§d"};
		int t = tier == null ? -1 : PET_TIERS.indexOf(tier);
		String name = type.charAt(0) + type.substring(1).toLowerCase(Locale.ROOT).replace('_', ' ');
		return (t >= 0 && t < colours.length ? colours[t] : "§f") + name + " Pet";
	}

	private static JsonObject obj(JsonObject parent, String key) {
		if (parent == null) return null;
		JsonElement e = parent.get(key);
		return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
	}

	private static String str(JsonObject o, String key) {
		JsonElement e = o == null ? null : o.get(key);
		return e != null && e.isJsonPrimitive() ? e.getAsString() : null;
	}

	private static boolean isNum(JsonElement e) {
		return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber();
	}

	private static double num(JsonObject o, String key) {
		JsonElement e = o == null ? null : o.get(key);
		return isNum(e) ? e.getAsDouble() : 0;
	}
}
