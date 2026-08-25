package com.miningprofittracker.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

import com.miningprofittracker.MiningProfitTracker;

/**
 * Simple JSON-backed settings file stored at {@code config/miningprofittracker.json}.
 */
public class ModConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("miningprofittracker.json");

	public String apiKey = "";
	public String sellMethod = "instant"; // "instant" or "order"
	public boolean hudEnabled = true;
	public int hudX = 4;
	public int hudY = 4;

	public static ModConfig load() {
		if (!Files.exists(PATH)) {
			ModConfig fresh = new ModConfig();
			fresh.save();
			return fresh;
		}
		try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
			ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
			return loaded != null ? loaded : new ModConfig();
		} catch (IOException | RuntimeException e) {
			MiningProfitTracker.LOGGER.warn("Failed to read {}, using defaults", PATH, e);
			return new ModConfig();
		}
	}

	public void save() {
		try {
			Files.createDirectories(PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(PATH, StandardCharsets.UTF_8)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException e) {
			MiningProfitTracker.LOGGER.warn("Failed to save {}", PATH, e);
		}
	}
}
