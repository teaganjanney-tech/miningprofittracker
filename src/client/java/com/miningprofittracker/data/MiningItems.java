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

		// Crystal Hollows gemstones (rough tier)
		m.put("ROUGH_RUBY_GEM", "Rough Ruby Gemstone");
		m.put("ROUGH_AMBER_GEM", "Rough Amber Gemstone");
		m.put("ROUGH_SAPPHIRE_GEM", "Rough Sapphire Gemstone");
		m.put("ROUGH_AMETHYST_GEM", "Rough Amethyst Gemstone");
		m.put("ROUGH_JADE_GEM", "Rough Jade Gemstone");
		m.put("ROUGH_TOPAZ_GEM", "Rough Topaz Gemstone");
		m.put("ROUGH_AQUAMARINE_GEM", "Rough Aquamarine Gemstone");
		m.put("ROUGH_CITRINE_GEM", "Rough Citrine Gemstone");
		m.put("ROUGH_ONYX_GEM", "Rough Onyx Gemstone");
		m.put("ROUGH_PERIDOT_GEM", "Rough Peridot Gemstone");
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
