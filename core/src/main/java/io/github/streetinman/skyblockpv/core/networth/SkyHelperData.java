package io.github.streetinman.skyblockpv.core.networth;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Constants ported from SkyHelper-Networth (MIT, Copyright (c) 2022 Altpapier,
 * https://github.com/Altpapier/SkyHelper-Networth) so totals line up with the bots that use it.
 */
final class SkyHelperData {
	private SkyHelperData() {
	}

	/** Share of an applied item's price that counts toward the item it was applied to. */
	static final double ENRICHMENT = 0.5, FARMING_FOR_DUMMIES = 0.5, OVERCLOCKER = 0.9, GEMSTONE_POWER_SCROLL = 0.5,
			WOOD_SINGULARITY = 0.5, ART_OF_WAR = 0.6, FUMING_POTATO_BOOK = 0.6, GEMSTONE_SLOTS = 0.6, RUNES = 0.6,
			TUNED_TRANSMISSION = 0.7, POCKET_SACK_IN_A_SACK = 0.7, ESSENCE = 0.75, SILEX = 0.75, ART_OF_PEACE = 0.8,
			DIVAN_POWDER_COATING = 0.8, ENCHANTMENT_UPGRADES_WORTH = 0.8, JALAPENO_BOOK = 0.8, MANA_DISINTEGRATOR = 0.8,
			RECOMBOBULATOR = 0.8, THUNDER_IN_A_BOTTLE = 0.8, ENCHANTMENTS = 0.85, BOOSTER = 0.8, DYE = 0.9,
			GEMSTONE_CHAMBERS = 0.9, PET_CANDY = 0.65, SOULBOUND_PET_SKINS = 0.8, SOULBOUND_SKINS = 0.8;

	static final Map<String, Double> ENCHANTMENTS_WORTH = Map.of("COUNTER_STRIKE", 0.2, "BIG_BRAIN", 0.35, "ULTIMATE_INFERNO", 0.35,
			"OVERLOAD", 0.35, "ULTIMATE_SOUL_EATER", 0.35, "ULTIMATE_FATAL_TEMPO", 0.65);

	static final Map<String, List<String>> BLOCKED_ENCHANTMENTS = Map.of(
			"BONE_BOOMERANG", List.of("OVERLOAD", "POWER", "ULTIMATE_SOUL_EATER"),
			"DEATH_BOW", List.of("OVERLOAD", "POWER", "ULTIMATE_SOUL_EATER"),
			"GARDENING_AXE", List.of("REPLENISH"), "GARDENING_HOE", List.of("REPLENISH"),
			"ADVANCED_GARDENING_AXE", List.of("REPLENISH"), "ADVANCED_GARDENING_HOE", List.of("REPLENISH"));
	static final Map<String, Integer> IGNORED_ENCHANTMENTS = Map.of("SCAVENGER", 5);
	static final Set<String> STACKING_ENCHANTMENTS = Set.of("EXPERTISE", "COMPACT", "ABSORB", "CULTIVATING", "CHAMPION", "HECATOMB", "TOXOPHILITE");
	static final Set<String> IGNORE_SILEX = Set.of("PROMISING_SPADE", "PROMISING_AXE");
	static final List<String> MASTER_STARS = List.of("FIRST_MASTER_STAR", "SECOND_MASTER_STAR", "THIRD_MASTER_STAR", "FOURTH_MASTER_STAR", "FIFTH_MASTER_STAR");
	static final Set<String> RECOMB_CATEGORIES = Set.of("ACCESSORY", "NECKLACE", "GLOVES", "BRACELET", "BELT", "CLOAK", "VACUUM");
	static final Set<String> RECOMB_IDS = Set.of("DIVAN_HELMET", "DIVAN_CHESTPLATE", "DIVAN_LEGGINGS", "DIVAN_BOOTS",
			"FERMENTO_HELMET", "FERMENTO_CHESTPLATE", "FERMENTO_LEGGINGS", "FERMENTO_BOOTS", "SHADOW_ASSASSIN_CLOAK", "STARRED_SHADOW_ASSASSIN_CLOAK");
	static final Set<String> FLEX_GEM_SLOTS = Set.of("COMBAT", "OFFENSIVE", "DEFENSIVE", "MINING", "UNIVERSAL", "CHISEL");

	/** Enchantment → (upgrade item, tier it's needed from, counted once per item). */
	record Upgrade(String item, int tier, boolean oncePerItem) {
	}

	private static final List<Upgrade> TURBO = List.of(new Upgrade("TURBO_GOURD", 6, true), new Upgrade("ENCHANTED_TURBO_GOURD", 7, true));
	static final Map<String, List<Upgrade>> ENCHANTMENT_UPGRADES = Map.ofEntries(
			Map.entry("SCAVENGER", List.of(new Upgrade("GOLDEN_BOUNTY", 6, false))),
			Map.entry("PESTERMINATOR", List.of(new Upgrade("PESTHUNTING_GUIDE", 6, false))),
			Map.entry("LUCK_OF_THE_SEA", List.of(new Upgrade("GOLD_BOTTLE_CAP", 7, false))),
			Map.entry("PISCARY", List.of(new Upgrade("TROUBLED_BUBBLE", 7, false))),
			Map.entry("FRAIL", List.of(new Upgrade("SEVERED_PINCER", 7, false))),
			Map.entry("SPIKED_HOOK", List.of(new Upgrade("OCTOPUS_TENDRIL", 7, false))),
			Map.entry("CHARM", List.of(new Upgrade("CHAIN_END_TIMES", 6, false))),
			Map.entry("SMITE", List.of(new Upgrade("SEVERED_HAND", 7, false))),
			Map.entry("ENDER_SLAYER", List.of(new Upgrade("ENDSTONE_IDOL", 7, false))),
			Map.entry("BANE_OF_ARTHROPODS", List.of(new Upgrade("ENSNARED_SNAIL", 7, false))),
			Map.entry("VENOMOUS", List.of(new Upgrade("FATEFUL_STINGER", 7, false))),
			Map.entry("TURBO_WHEAT", TURBO), Map.entry("TURBO_CARROT", TURBO), Map.entry("TURBO_POTATO", TURBO),
			Map.entry("TURBO_PUMPKIN", TURBO), Map.entry("TURBO_MELON", TURBO), Map.entry("TURBO_MUSHROOMS", TURBO),
			Map.entry("TURBO_COCOA", TURBO), Map.entry("TURBO_CACTI", TURBO), Map.entry("TURBO_CANE", TURBO),
			Map.entry("TURBO_WARTS", TURBO), Map.entry("TURBO_SUNFLOWER", TURBO), Map.entry("TURBO_MOONFLOWER", TURBO),
			Map.entry("TURBO_ROSE", TURBO),
			Map.entry("THORNS", List.of(new Upgrade("PRICKLY_CREEPER", 4, false))),
			Map.entry("SCUBA", List.of(new Upgrade("VIBRANT_CORAL", 6, false))),
			Map.entry("FOREST_PLEDGE", List.of(new Upgrade("WATER_HYACINTH", 6, false))),
			Map.entry("KARMA", List.of(new Upgrade("FORESTS_FAVOR", 6, false))),
			Map.entry("STEALTH", List.of(new Upgrade("DISTANT_ECHO", 6, false))),
			Map.entry("BUTCHER", List.of(new Upgrade("NATURE_SPIRIT", 7, false))),
			Map.entry("CRITICAL", List.of(new Upgrade("POINTY_EYE", 7, false))));

	record Midas(long maxBid, String type) {
	}

	static final Map<String, Midas> MIDAS = Map.of("MIDAS_SWORD", new Midas(50_000_000, "MIDAS_SWORD_50M"),
			"STARRED_MIDAS_SWORD", new Midas(250_000_000, "STARRED_MIDAS_SWORD_250M"),
			"MIDAS_STAFF", new Midas(100_000_000, "MIDAS_STAFF_100M"),
			"STARRED_MIDAS_STAFF", new Midas(500_000_000, "STARRED_MIDAS_STAFF_500M"));

	static final List<String> PET_TIERS = List.of("COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC", "DIVINE", "SPECIAL", "VERY_SPECIAL", "ULTIMATE");
	static final Map<String, Integer> PET_SPECIAL_LEVELS = Map.of("GOLDEN_DRAGON", 200, "JADE_DRAGON", 200, "ROSE_DRAGON", 200);
	static final Set<String> SOULBOUND_PETS = Set.of("GRANDMA_WOLF", "KUUDRA", "BINGO");
	static final Set<String> BLOCKED_CANDY_REDUCE_PETS = Set.of("ENDER_DRAGON", "GOLDEN_DRAGON", "SCATHA", "JADE_DRAGON", "ROSE_DRAGON");
	static final Map<String, Integer> RARITY_OFFSET = Map.of("COMMON", 0, "UNCOMMON", 6, "RARE", 11, "EPIC", 16, "LEGENDARY", 20,
			"MYTHIC", 20, "SPECIAL", 20, "VERY_SPECIAL", 20);
	static final int[] PET_LEVELS = {
			100, 110, 120, 130, 145, 160, 175, 190, 210, 230, 250, 275, 300, 330, 360, 400,
			440, 490, 540, 600, 660, 730, 800, 880, 960, 1050, 1150, 1260, 1380, 1510, 1650, 1800,
			1960, 2130, 2310, 2500, 2700, 2920, 3160, 3420, 3700, 4000, 4350, 4750, 5200, 5700, 6300, 7000,
			7800, 8700, 9700, 10800, 12000, 13300, 14700, 16200, 17800, 19500, 21300, 23200, 25200, 27400, 29800, 32400,
			35200, 38200, 41400, 44800, 48400, 52200, 56200, 60400, 64800, 69400, 74200, 79200, 84700, 90700, 97200, 104200,
			111700, 119700, 128200, 137200, 146700, 156700, 167700, 179700, 192700, 206700, 221700, 237700, 254700, 272700, 291700, 311700,
			333700, 357700, 383700, 411700, 441700, 476700, 516700, 561700, 611700, 666700, 726700, 791700, 861700, 936700, 1016700, 1101700,
			1191700, 1286700, 1386700, 1496700, 1616700, 1746700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700,
			1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700,
			1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700,
			1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700,
			1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700,
			1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700,
			1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700, 1886700
	};

	static final Map<String, String> REFORGES = Map.ofEntries(
			Map.entry("stiff", "HARDENED_WOOD"),
			Map.entry("trashy", "OVERFLOWING_TRASH_CAN"),
			Map.entry("salty", "SALT_CUBE"),
			Map.entry("aote_stone", "AOTE_STONE"),
			Map.entry("blazing", "BLAZEN_SPHERE"),
			Map.entry("waxed", "BLAZE_WAX"),
			Map.entry("rooted", "BURROWING_SPORES"),
			Map.entry("calcified", "CALCIFIED_HEART"),
			Map.entry("candied", "CANDY_CORN"),
			Map.entry("perfect", "DIAMOND_ATOM"),
			Map.entry("fleet", "DIAMONITE"),
			Map.entry("fabled", "DRAGON_CLAW"),
			Map.entry("spiked", "DRAGON_SCALE"),
			Map.entry("royal", "DWARVEN_TREASURE"),
			Map.entry("warped", "ENDSTONE_GEODE"),
			Map.entry("coldfusion", "ENTROPY_SUPPRESSOR"),
			Map.entry("blooming", "FLOWERING_BOUQUET"),
			Map.entry("fanged", "FULL_JAW_FANGING_KIT"),
			Map.entry("jaded", "JADERALD"),
			Map.entry("jerry_stone", "JERRY_STONE"),
			Map.entry("magnetic", "LAPIS_CRYSTAL"),
			Map.entry("earthy", "LARGE_WALNUT"),
			Map.entry("groovy", "MANGROVE_GEM"),
			Map.entry("fortified", "METEOR_SHARD"),
			Map.entry("gilded", "MIDAS_JEWEL"),
			Map.entry("cubic", "MOLTEN_CUBE"),
			Map.entry("moonglade", "MOONGLADE_JEWEL"),
			Map.entry("lunar", "MOONSTONE"),
			Map.entry("necrotic", "NECROMANCER_BROOCH"),
			Map.entry("fruitful", "ONYX"),
			Map.entry("precise", "OPTICAL_LENS"),
			Map.entry("mossy", "OVERGROWN_GRASS"),
			Map.entry("pitchin", "PITCHIN_KOI"),
			Map.entry("undead", "PREMIUM_FLESH"),
			Map.entry("blood_soaked", "PRESUMED_GALLON_OF_RED_PAINT"),
			Map.entry("mithraic", "PURE_MITHRIL"),
			Map.entry("reinforced", "RARE_DIAMOND"),
			Map.entry("ridiculous", "RED_NOSE"),
			Map.entry("loving", "RED_SCARF"),
			Map.entry("auspicious", "ROCK_GEMSTONE"),
			Map.entry("treacherous", "RUSTY_ANCHOR"),
			Map.entry("headstrong", "SALMON_OPAL"),
			Map.entry("strengthened", "SEARING_STONE"),
			Map.entry("glistening", "SHINY_PRISM"),
			Map.entry("bustling", "SKYMART_BROCHURE"),
			Map.entry("spiritual", "SPIRIT_DECOY"),
			Map.entry("squeaky", "SQUEAKY_TOY"),
			Map.entry("sunny", "SUNSTONE"),
			Map.entry("suspicious", "SUSPICIOUS_VIAL"),
			Map.entry("snowy", "TERRY_SNOWGLOBE"),
			Map.entry("dimensional", "TITANIUM_TESSERACT"),
			Map.entry("ambered", "AMBER_MATERIAL"),
			Map.entry("beady", "BEADY_EYES"),
			Map.entry("blessed", "BLESSED_FRUIT"),
			Map.entry("bulky", "BULKY_STONE"),
			Map.entry("buzzing", "CLIPPED_WINGS"),
			Map.entry("erudite", "DAEDALUS_NOTES"),
			Map.entry("submerged", "DEEP_SEA_ORB"),
			Map.entry("renowned", "DRAGON_HORN"),
			Map.entry("festive", "FROZEN_BAUBLE"),
			Map.entry("giant", "GIANT_TOOTH"),
			Map.entry("lustrous", "GLEAMING_CRYSTAL"),
			Map.entry("bountiful", "GOLDEN_BALL"),
			Map.entry("chomp", "KUUDRA_MANDIBLE"),
			Map.entry("lucky", "LUCKY_DICE"),
			Map.entry("mantid", "MANTID_CLAW"),
			Map.entry("stellar", "PETRIFIED_STARFALL"),
			Map.entry("scraped", "POCKET_ICEBERG"),
			Map.entry("ancient", "PRECURSOR_GEAR"),
			Map.entry("refined", "REFINED_AMBER"),
			Map.entry("empowered", "SADAN_BROOCH"),
			Map.entry("withered", "WITHER_BLOOD"),
			Map.entry("glacial", "FRIGID_HUSK"),
			Map.entry("heated", "HOT_STUFF"),
			Map.entry("blood_shot", "SHRIVELED_CORNEA"),
			Map.entry("overpriced", "OVERPRICED_DRINK"),
			Map.entry("deep_fried", "HASHBROWN"),
			Map.entry("geometric", "GEOMETRIC_ODDITY"),
			Map.entry("thorny", "BLOOMING_THORNS"),
			Map.entry("sticky", "EXTREMELY_MILD_ADHESIVE"),
			Map.entry("majestic", "MORNING_DEW"),
			Map.entry("marshy", "MARSHROOM"),
			Map.entry("oxidizing", "OXIDIZING_SUBSTANCE"),
			Map.entry("lively", "LIVING_ALLOY"),
			Map.entry("slimy", "SLIMERALD"),
			Map.entry("polished", "CROSSGUARD_POLISH"),
			Map.entry("dirty", "DIRT_BOTTLE"),
			Map.entry("moil", "MOIL_LOG"),
			Map.entry("toil", "TOIL_LOG"),
			Map.entry("greater_spook", "BOO_STONE"),
			Map.entry("knowledgeable", "WATERMENS_ENCYCLOPEDIA"),
			Map.entry("tangled", "GORDIAN_KNOT"),
			Map.entry("slippery", "BLADE_OIL")
	);

	static final Map<String, List<String>> PRESTIGES = Map.ofEntries(
			Map.entry("HOT_CRIMSON_CHESTPLATE", List.of("CRIMSON_CHESTPLATE")),
			Map.entry("HOT_CRIMSON_HELMET", List.of("CRIMSON_HELMET")),
			Map.entry("HOT_CRIMSON_LEGGINGS", List.of("CRIMSON_LEGGINGS")),
			Map.entry("HOT_CRIMSON_BOOTS", List.of("CRIMSON_BOOTS")),
			Map.entry("BURNING_CRIMSON_CHESTPLATE", List.of("HOT_CRIMSON_CHESTPLATE", "CRIMSON_CHESTPLATE")),
			Map.entry("BURNING_CRIMSON_HELMET", List.of("HOT_CRIMSON_HELMET", "CRIMSON_HELMET")),
			Map.entry("BURNING_CRIMSON_LEGGINGS", List.of("HOT_CRIMSON_LEGGINGS", "CRIMSON_LEGGINGS")),
			Map.entry("BURNING_CRIMSON_BOOTS", List.of("HOT_CRIMSON_BOOTS", "CRIMSON_BOOTS")),
			Map.entry("FIERY_CRIMSON_CHESTPLATE", List.of("BURNING_CRIMSON_CHESTPLATE", "HOT_CRIMSON_CHESTPLATE", "CRIMSON_CHESTPLATE")),
			Map.entry("FIERY_CRIMSON_HELMET", List.of("BURNING_CRIMSON_HELMET", "HOT_CRIMSON_HELMET", "CRIMSON_HELMET")),
			Map.entry("FIERY_CRIMSON_LEGGINGS", List.of("BURNING_CRIMSON_LEGGINGS", "HOT_CRIMSON_LEGGINGS", "CRIMSON_LEGGINGS")),
			Map.entry("FIERY_CRIMSON_BOOTS", List.of("BURNING_CRIMSON_BOOTS", "HOT_CRIMSON_BOOTS", "CRIMSON_BOOTS")),
			Map.entry("INFERNAL_CRIMSON_CHESTPLATE", List.of("FIERY_CRIMSON_CHESTPLATE", "BURNING_CRIMSON_CHESTPLATE", "HOT_CRIMSON_CHESTPLATE", "CRIMSON_CHESTPLATE")),
			Map.entry("INFERNAL_CRIMSON_HELMET", List.of("FIERY_CRIMSON_HELMET", "BURNING_CRIMSON_HELMET", "HOT_CRIMSON_HELMET", "CRIMSON_HELMET")),
			Map.entry("INFERNAL_CRIMSON_LEGGINGS", List.of("FIERY_CRIMSON_LEGGINGS", "BURNING_CRIMSON_LEGGINGS", "HOT_CRIMSON_LEGGINGS", "CRIMSON_LEGGINGS")),
			Map.entry("INFERNAL_CRIMSON_BOOTS", List.of("FIERY_CRIMSON_BOOTS", "BURNING_CRIMSON_BOOTS", "HOT_CRIMSON_BOOTS", "CRIMSON_BOOTS")),
			Map.entry("HOT_TERROR_CHESTPLATE", List.of("TERROR_CHESTPLATE")),
			Map.entry("HOT_TERROR_HELMET", List.of("TERROR_HELMET")),
			Map.entry("HOT_TERROR_LEGGINGS", List.of("TERROR_LEGGINGS")),
			Map.entry("HOT_TERROR_BOOTS", List.of("TERROR_BOOTS")),
			Map.entry("BURNING_TERROR_CHESTPLATE", List.of("HOT_TERROR_CHESTPLATE", "TERROR_CHESTPLATE")),
			Map.entry("BURNING_TERROR_HELMET", List.of("HOT_TERROR_HELMET", "TERROR_HELMET")),
			Map.entry("BURNING_TERROR_LEGGINGS", List.of("HOT_TERROR_LEGGINGS", "TERROR_LEGGINGS")),
			Map.entry("BURNING_TERROR_BOOTS", List.of("HOT_TERROR_BOOTS", "TERROR_BOOTS")),
			Map.entry("FIERY_TERROR_CHESTPLATE", List.of("BURNING_TERROR_CHESTPLATE", "HOT_TERROR_CHESTPLATE", "TERROR_CHESTPLATE")),
			Map.entry("FIERY_TERROR_HELMET", List.of("BURNING_TERROR_HELMET", "HOT_TERROR_HELMET", "TERROR_HELMET")),
			Map.entry("FIERY_TERROR_LEGGINGS", List.of("BURNING_TERROR_LEGGINGS", "HOT_TERROR_LEGGINGS", "TERROR_LEGGINGS")),
			Map.entry("FIERY_TERROR_BOOTS", List.of("BURNING_TERROR_BOOTS", "HOT_TERROR_BOOTS", "TERROR_BOOTS")),
			Map.entry("INFERNAL_TERROR_CHESTPLATE", List.of("FIERY_TERROR_CHESTPLATE", "BURNING_TERROR_CHESTPLATE", "HOT_TERROR_CHESTPLATE", "TERROR_CHESTPLATE")),
			Map.entry("INFERNAL_TERROR_HELMET", List.of("FIERY_TERROR_HELMET", "BURNING_TERROR_HELMET", "HOT_TERROR_HELMET", "TERROR_HELMET")),
			Map.entry("INFERNAL_TERROR_LEGGINGS", List.of("FIERY_TERROR_LEGGINGS", "BURNING_TERROR_LEGGINGS", "HOT_TERROR_LEGGINGS", "TERROR_LEGGINGS")),
			Map.entry("INFERNAL_TERROR_BOOTS", List.of("FIERY_TERROR_BOOTS", "BURNING_TERROR_BOOTS", "HOT_TERROR_BOOTS", "TERROR_BOOTS")),
			Map.entry("HOT_FERVOR_CHESTPLATE", List.of("FERVOR_CHESTPLATE")),
			Map.entry("HOT_FERVOR_HELMET", List.of("FERVOR_HELMET")),
			Map.entry("HOT_FERVOR_LEGGINGS", List.of("FERVOR_LEGGINGS")),
			Map.entry("HOT_FERVOR_BOOTS", List.of("FERVOR_BOOTS")),
			Map.entry("BURNING_FERVOR_CHESTPLATE", List.of("HOT_FERVOR_CHESTPLATE", "FERVOR_CHESTPLATE")),
			Map.entry("BURNING_FERVOR_HELMET", List.of("HOT_FERVOR_HELMET", "FERVOR_HELMET")),
			Map.entry("BURNING_FERVOR_LEGGINGS", List.of("HOT_FERVOR_LEGGINGS", "FERVOR_LEGGINGS")),
			Map.entry("BURNING_FERVOR_BOOTS", List.of("HOT_FERVOR_BOOTS", "FERVOR_BOOTS")),
			Map.entry("FIERY_FERVOR_CHESTPLATE", List.of("BURNING_FERVOR_CHESTPLATE", "HOT_FERVOR_CHESTPLATE", "FERVOR_CHESTPLATE")),
			Map.entry("FIERY_FERVOR_HELMET", List.of("BURNING_FERVOR_HELMET", "HOT_FERVOR_HELMET", "FERVOR_HELMET")),
			Map.entry("FIERY_FERVOR_LEGGINGS", List.of("BURNING_FERVOR_LEGGINGS", "HOT_FERVOR_LEGGINGS", "FERVOR_LEGGINGS")),
			Map.entry("FIERY_FERVOR_BOOTS", List.of("BURNING_FERVOR_BOOTS", "HOT_FERVOR_BOOTS", "FERVOR_BOOTS")),
			Map.entry("INFERNAL_FERVOR_CHESTPLATE", List.of("FIERY_FERVOR_CHESTPLATE", "BURNING_FERVOR_CHESTPLATE", "HOT_FERVOR_CHESTPLATE", "FERVOR_CHESTPLATE")),
			Map.entry("INFERNAL_FERVOR_HELMET", List.of("FIERY_FERVOR_HELMET", "BURNING_FERVOR_HELMET", "HOT_FERVOR_HELMET", "FERVOR_HELMET")),
			Map.entry("INFERNAL_FERVOR_LEGGINGS", List.of("FIERY_FERVOR_LEGGINGS", "BURNING_FERVOR_LEGGINGS", "HOT_FERVOR_LEGGINGS", "FERVOR_LEGGINGS")),
			Map.entry("INFERNAL_FERVOR_BOOTS", List.of("FIERY_FERVOR_BOOTS", "BURNING_FERVOR_BOOTS", "HOT_FERVOR_BOOTS", "FERVOR_BOOTS")),
			Map.entry("HOT_HOLLOW_CHESTPLATE", List.of("HOLLOW_CHESTPLATE")),
			Map.entry("HOT_HOLLOW_HELMET", List.of("HOLLOW_HELMET")),
			Map.entry("HOT_HOLLOW_LEGGINGS", List.of("HOLLOW_LEGGINGS")),
			Map.entry("HOT_HOLLOW_BOOTS", List.of("HOLLOW_BOOTS")),
			Map.entry("BURNING_HOLLOW_CHESTPLATE", List.of("HOT_HOLLOW_CHESTPLATE", "HOLLOW_CHESTPLATE")),
			Map.entry("BURNING_HOLLOW_HELMET", List.of("HOT_HOLLOW_HELMET", "HOLLOW_HELMET")),
			Map.entry("BURNING_HOLLOW_LEGGINGS", List.of("HOT_HOLLOW_LEGGINGS", "HOLLOW_LEGGINGS")),
			Map.entry("BURNING_HOLLOW_BOOTS", List.of("HOT_HOLLOW_BOOTS", "HOLLOW_BOOTS")),
			Map.entry("FIERY_HOLLOW_CHESTPLATE", List.of("BURNING_HOLLOW_CHESTPLATE", "HOT_HOLLOW_CHESTPLATE", "HOLLOW_CHESTPLATE")),
			Map.entry("FIERY_HOLLOW_HELMET", List.of("BURNING_HOLLOW_HELMET", "HOT_HOLLOW_HELMET", "HOLLOW_HELMET")),
			Map.entry("FIERY_HOLLOW_LEGGINGS", List.of("BURNING_HOLLOW_LEGGINGS", "HOT_HOLLOW_LEGGINGS", "HOLLOW_LEGGINGS")),
			Map.entry("FIERY_HOLLOW_BOOTS", List.of("BURNING_HOLLOW_BOOTS", "HOT_HOLLOW_BOOTS", "HOLLOW_BOOTS")),
			Map.entry("INFERNAL_HOLLOW_CHESTPLATE", List.of("FIERY_HOLLOW_CHESTPLATE", "BURNING_HOLLOW_CHESTPLATE", "HOT_HOLLOW_CHESTPLATE", "HOLLOW_CHESTPLATE")),
			Map.entry("INFERNAL_HOLLOW_HELMET", List.of("FIERY_HOLLOW_HELMET", "BURNING_HOLLOW_HELMET", "HOT_HOLLOW_HELMET", "HOLLOW_HELMET")),
			Map.entry("INFERNAL_HOLLOW_LEGGINGS", List.of("FIERY_HOLLOW_LEGGINGS", "BURNING_HOLLOW_LEGGINGS", "HOT_HOLLOW_LEGGINGS", "HOLLOW_LEGGINGS")),
			Map.entry("INFERNAL_HOLLOW_BOOTS", List.of("FIERY_HOLLOW_BOOTS", "BURNING_HOLLOW_BOOTS", "HOT_HOLLOW_BOOTS", "HOLLOW_BOOTS")),
			Map.entry("HOT_AURORA_CHESTPLATE", List.of("AURORA_CHESTPLATE")),
			Map.entry("HOT_AURORA_HELMET", List.of("AURORA_HELMET")),
			Map.entry("HOT_AURORA_LEGGINGS", List.of("AURORA_LEGGINGS")),
			Map.entry("HOT_AURORA_BOOTS", List.of("AURORA_BOOTS")),
			Map.entry("BURNING_AURORA_CHESTPLATE", List.of("HOT_AURORA_CHESTPLATE", "AURORA_CHESTPLATE")),
			Map.entry("BURNING_AURORA_HELMET", List.of("HOT_AURORA_HELMET", "AURORA_HELMET")),
			Map.entry("BURNING_AURORA_LEGGINGS", List.of("HOT_AURORA_LEGGINGS", "AURORA_LEGGINGS")),
			Map.entry("BURNING_AURORA_BOOTS", List.of("HOT_AURORA_BOOTS", "AURORA_BOOTS")),
			Map.entry("FIERY_AURORA_CHESTPLATE", List.of("BURNING_AURORA_CHESTPLATE", "HOT_AURORA_CHESTPLATE", "AURORA_CHESTPLATE")),
			Map.entry("FIERY_AURORA_HELMET", List.of("BURNING_AURORA_HELMET", "HOT_AURORA_HELMET", "AURORA_HELMET")),
			Map.entry("FIERY_AURORA_LEGGINGS", List.of("BURNING_AURORA_LEGGINGS", "HOT_AURORA_LEGGINGS", "AURORA_LEGGINGS")),
			Map.entry("FIERY_AURORA_BOOTS", List.of("BURNING_AURORA_BOOTS", "HOT_AURORA_BOOTS", "AURORA_BOOTS")),
			Map.entry("INFERNAL_AURORA_CHESTPLATE", List.of("FIERY_AURORA_CHESTPLATE", "BURNING_AURORA_CHESTPLATE", "HOT_AURORA_CHESTPLATE", "AURORA_CHESTPLATE")),
			Map.entry("INFERNAL_AURORA_HELMET", List.of("FIERY_AURORA_HELMET", "BURNING_AURORA_HELMET", "HOT_AURORA_HELMET", "AURORA_HELMET")),
			Map.entry("INFERNAL_AURORA_LEGGINGS", List.of("FIERY_AURORA_LEGGINGS", "BURNING_AURORA_LEGGINGS", "HOT_AURORA_LEGGINGS", "AURORA_LEGGINGS")),
			Map.entry("INFERNAL_AURORA_BOOTS", List.of("FIERY_AURORA_BOOTS", "BURNING_AURORA_BOOTS", "HOT_AURORA_BOOTS", "AURORA_BOOTS"))
	);
}
