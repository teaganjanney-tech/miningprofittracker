package com.miningprofittracker;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import com.miningprofittracker.api.BazaarClient;
import com.miningprofittracker.api.HypixelProfileClient;
import com.miningprofittracker.command.ModCommands;
import com.miningprofittracker.config.ModConfig;
import com.miningprofittracker.hud.ProfitHud;
import com.miningprofittracker.session.ProfitSession;

public class MiningProfitTracker implements ClientModInitializer {
	public static final String MOD_ID = "miningprofittracker";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ModConfig CONFIG = ModConfig.load();
	public static final ProfitSession SESSION = new ProfitSession();

	private static final long BAZAAR_INTERVAL_MS = 5 * 60_000; // Bazaar updates roughly this often server-side.
	private static final long PROFILE_INTERVAL_MS = 60_000; // Sack/purse snapshots lag a little on Hypixel's end anyway.

	private static volatile Map<String, BazaarClient.Price> latestPrices = Map.of();
	private final ConcurrentLinkedQueue<Runnable> mainThreadQueue = new ConcurrentLinkedQueue<>();

	private long lastBazaarFetch = 0;
	private long lastProfileFetch = 0;
	private boolean bazaarInFlight = false;
	private boolean profileInFlight = false;

	private KeyMapping toggleHudKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		toggleHudKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.miningprofittracker.toggle_hud",
				InputConstants.Type.KEYSYM,
				InputConstants.UNKNOWN.getValue(),
				category
		));

		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(MOD_ID, "profit_hud"), ProfitHud::render);

		ModCommands.register();

		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);

		LOGGER.info("Mining Profit Tracker ready. Use /miningprofit start to begin tracking.");
	}

	private void onTick(Minecraft client) {
		Runnable job;
		while ((job = mainThreadQueue.poll()) != null) {
			job.run();
		}

		if (toggleHudKey != null) {
			while (toggleHudKey.consumeClick()) {
				CONFIG.hudEnabled = !CONFIG.hudEnabled;
				CONFIG.save();
			}
		}

		if (client.player == null) return;

		long now = System.currentTimeMillis();

		if (!bazaarInFlight && now - lastBazaarFetch >= BAZAAR_INTERVAL_MS) {
			bazaarInFlight = true;
			lastBazaarFetch = now;
			BazaarClient.fetchAsync().thenAccept(prices -> mainThreadQueue.add(() -> {
				bazaarInFlight = false;
				if (!prices.isEmpty()) {
					latestPrices = prices;
				}
			}));
		}

		if (SESSION.isActive() && !profileInFlight && now - lastProfileFetch >= PROFILE_INTERVAL_MS) {
			profileInFlight = true;
			lastProfileFetch = now;
			UUID uuid = client.player.getUUID();
			HypixelProfileClient.fetchAsync(CONFIG.apiKey, uuid).thenAccept(snapshot -> mainThreadQueue.add(() -> {
				profileInFlight = false;
				SESSION.applySnapshot(snapshot, latestPrices, CONFIG.sellMethod);
			}));
		}
	}

	public static Map<String, BazaarClient.Price> latestPrices() {
		return latestPrices;
	}
}
