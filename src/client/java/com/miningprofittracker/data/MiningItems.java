package com.miningprofittracker.data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SkyBlock item IDs (as they appear in the Bazaar and in {@code sacks_counts})
 * that this mod treats as "mining" output, mapped to a display name.
 * Only items in this map are shown on the HUD and counted towards profit.
 */
public final class MiningItems {
	private MiningItems() {
	}

	public static final Map<String, String> DISPLAY_NAMES = build();

	// {bazaar-id-suffix, display name} - full id is "<TIER>_" + suffix, e.g. "ROUGH_RUBY_GEM".
	private static final String[][] GEMSTONES = {
			{"RUBY_GEM", "Ruby"},
			{"AMBER_GEM", "Amber"},
			{"SAPPHIRE_GEM", "Sapphire"},
			{"AMETHYST_GEM", "Amethyst"},
			{"JADE_GEM", "Jade"},
			{"TOPAZ_GEM", "Topaz"},
			{"AQUAMARINE_GEM", "Aquamarine"},
			{"CITRINE_GEM", "Citrine"},
			{"ONYX_GEM", "Onyx"},
			{"PERIDOT_GEM", "Peridot"},
	};

	private static Map<String, String> build() {
		Map<String, String> m = new LinkedHashMap<>();

		// Ores & base blocks
		m.put("COAL", "Coal");
		m.put("IRON_INGOT", "Iron");
		m.put("GOLD_INGOT", "Gold");
		m.put("DIAMOND", "Diamond");
		m.put("EMERALD", "Emerald");
		m.put("REDSTONE", "Redstone");
		m.put("QUARTZ", "Nether Quartz");
		m.put("OBSIDIAN", "Obsidian");
		m.put("GLOWSTONE_DUST", "Glowstone Dust");
		m.put("GRAVEL", "Gravel");
		m.put("HARD_STONE", "Hard Stone");
		m.put("MYCEL", "Mycelium");
		m.put("NETHERRACK", "Netherrack");
		m.put("ICE", "Ice");
		m.put("SULPHUR_ORE", "Sulphur Ore");

		// Dwarven Mines / Glacite metals
		m.put("MITHRIL_ORE", "Mithril Ore");
		m.put("TITANIUM_ORE", "Titanium Ore");
		m.put("UMBER", "Umber");
		m.put("TUNGSTEN", "Tungsten");
		m.put("GLACITE", "Glacite");

		// Enchanted (160x-compressed) forms - these have their own sack entries
		// and Bazaar prices, and are worth tracking separately from the raw ore.
		m.put("ENCHANTED_COAL", "Enchanted Coal");
		m.put("ENCHANTED_IRON", "Enchanted Iron");
		m.put("ENCHANTED_GOLD", "Enchanted Gold");
		m.put("ENCHANTED_DIAMOND", "Enchanted Diamond");
		m.put("ENCHANTED_EMERALD", "Enchanted Emerald");
		m.put("ENCHANTED_REDSTONE", "Enchanted Redstone");
		m.put("ENCHANTED_QUARTZ", "Enchanted Quartz");
		m.put("ENCHANTED_OBSIDIAN", "Enchanted Obsidian");
		m.put("ENCHANTED_GLOWSTONE", "Enchanted Glowstone");
		m.put("ENCHANTED_HARD_STONE", "Enchanted Hard Stone");
		m.put("ENCHANTED_MYCELIUM", "Enchanted Mycelium");
		m.put("ENCHANTED_NETHERRACK", "Enchanted Netherrack");
		m.put("ENCHANTED_LAPIS_LAZULI", "Enchanted Lapis Lazuli");
		m.put("ENCHANTED_MITHRIL", "Enchanted Mithril");
		m.put("ENCHANTED_TITANIUM", "Enchanted Titanium");
		m.put("ENCHANTED_UMBER", "Enchanted Umber");
		m.put("ENCHANTED_TUNGSTEN", "Enchanted Tungsten");
		m.put("ENCHANTED_GLACITE", "Enchanted Glacite");

		// Crystal Hollows gemstones - every quality tier, not just Rough.
		for (String[] gem : GEMSTONES) {
			String id = gem[0];
			String name = gem[1];
			m.put("ROUGH_" + id, "Rough " + name + " Gemstone");
			m.put("FLAWED_" + id, "Flawed " + name + " Gemstone");
			m.put("FINE_" + id, "Fine " + name + " Gemstone");
			m.put("FLAWLESS_" + id, "Flawless " + name + " Gemstone");
			m.put("PERFECT_" + id, "Perfect " + name + " Gemstone");
		}
		m.put("LAPIS_CRYSTAL", "Lapis Crystal");

		// Glacite Mineshaft loot
		m.put("GLACITE_SHARD", "Glacite Shard");
		m.put("GLACITE_JEWEL", "Glacite Jewel");
		m.put("GLACITE_AMALGAMATION", "Glacite Amalgamation");
		m.put("TREASURITE", "Treasurite");

		// Fossils
		m.put("CLAW_FOSSIL", "Claw Fossil");
		m.put("CLUBBED_FOSSIL", "Clubbed Fossil");
		m.put("FOOTPRINT_FOSSIL", "Footprint Fossil");
		m.put("SPINE_FOSSIL", "Spine Fossil");
		m.put("TUSK_FOSSIL", "Tusk Fossil");
		m.put("UGLY_FOSSIL", "Ugly Fossil");
		m.put("WEBBED_FOSSIL", "Webbed Fossil");

		return Map.copyOf(m);
	}

	public static String displayName(String skyblockId) {
		return DISPLAY_NAMES.getOrDefault(skyblockId, skyblockId);
	}
}
