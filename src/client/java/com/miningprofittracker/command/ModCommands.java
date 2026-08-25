package com.miningprofittracker.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.network.chat.Component;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import com.miningprofittracker.MiningProfitTracker;
import com.miningprofittracker.config.ModConfig;
import com.miningprofittracker.session.ProfitSession;

public final class ModCommands {
	private ModCommands() {
	}

	public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			dispatcher.register(ClientCommands.literal("miningprofit")
					.then(ClientCommands.literal("start").executes(ctx -> {
						MiningProfitTracker.SESSION.start();
						feedback(ctx, "Started tracking. Prices refresh every few minutes, sacks every 60s.");
						return 1;
					}))
					.then(ClientCommands.literal("stop").executes(ctx -> {
						MiningProfitTracker.SESSION.stop();
						feedback(ctx, "Stopped tracking.");
						return 1;
					}))
					.then(ClientCommands.literal("reset").executes(ctx -> {
						MiningProfitTracker.SESSION.reset();
						feedback(ctx, "Session reset.");
						return 1;
					}))
					.then(ClientCommands.literal("status").executes(ctx -> {
						ProfitSession session = MiningProfitTracker.SESSION;
						String state = session.isActive() ? "active" : "stopped";
						feedback(ctx, "Session " + state + ". Profit so far: " + Math.round(session.totalSackValue()) + " coins.");
						return 1;
					}))
					.then(ClientCommands.literal("hud")
							.then(ClientCommands.literal("on").executes(ctx -> setHud(ctx, true)))
							.then(ClientCommands.literal("off").executes(ctx -> setHud(ctx, false))))
					.then(ClientCommands.literal("sell")
							.then(ClientCommands.literal("instant").executes(ctx -> setSellMethod(ctx, "instant")))
							.then(ClientCommands.literal("order").executes(ctx -> setSellMethod(ctx, "order"))))
					.then(ClientCommands.literal("apikey")
							.then(ClientCommands.argument("key", StringArgumentType.word())
									.executes(ctx -> {
										String key = StringArgumentType.getString(ctx, "key");
										MiningProfitTracker.CONFIG.apiKey = key;
										MiningProfitTracker.CONFIG.save();
										feedback(ctx, "API key saved. Get one at https://developer.hypixel.net if you need it.");
										return 1;
									})))
					.executes(ctx -> {
						feedback(ctx, "/miningprofit start|stop|reset|status|hud <on|off>|sell <instant|order>|apikey <key>");
						return 1;
					}));
		});
	}

	private static int setHud(CommandContext<FabricClientCommandSource> ctx, boolean enabled) {
		ModConfig config = MiningProfitTracker.CONFIG;
		config.hudEnabled = enabled;
		config.save();
		feedback(ctx, "HUD " + (enabled ? "enabled" : "disabled") + ".");
		return 1;
	}

	private static int setSellMethod(CommandContext<FabricClientCommandSource> ctx, String method) {
		ModConfig config = MiningProfitTracker.CONFIG;
		config.sellMethod = method;
		config.save();
		feedback(ctx, "Now pricing gains using " + method + " sell prices.");
		return 1;
	}

	private static void feedback(CommandContext<FabricClientCommandSource> ctx, String message) {
		ctx.getSource().sendFeedback(Component.literal("[Mining Profit] " + message));
	}
}
