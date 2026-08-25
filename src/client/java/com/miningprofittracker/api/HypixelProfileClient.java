package com.miningprofittracker.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.miningprofittracker.MiningProfitTracker;

/**
 * Fetches the player's active SkyBlock profile from the authenticated Hypixel API
 * (needs a personal API key from https://developer.hypixel.net) and reads out the
 * coin purse and sack item counts.
 *
 * <p>Hypixel does not publish a formal schema for this endpoint's SkyBlock payload,
 * so field lookups here try the field names that have been stable for years
 * ({@code members.<uuid>.currencies.coin_purse} and {@code members.<uuid>.sacks_counts})
 * with a couple of older fallbacks. If Hypixel changes the shape of this response,
 * {@link ProfileSnapshot#success()} will be false and the error is logged.
 */
public final class HypixelProfileClient {
	private static final HttpClient HTTP = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(10))
			.build();

	private HypixelProfileClient() {
	}

	public record ProfileSnapshot(boolean success, String error, String warning, double coinPurse, Map<String, Long> sacks) {
		public static ProfileSnapshot failure(String error) {
			return new ProfileSnapshot(false, error, null, 0, Map.of());
		}
	}

	public static CompletableFuture<ProfileSnapshot> fetchAsync(String apiKey, UUID playerUuid) {
		if (apiKey == null || apiKey.isBlank()) {
			return CompletableFuture.completedFuture(ProfileSnapshot.failure("No API key set. Run /miningprofit apikey <key>."));
		}

		URI uri = URI.create("https://api.hypixel.net/v2/skyblock/profiles?uuid=" + playerUuid.toString().replace("-", ""));
		HttpRequest request = HttpRequest.newBuilder(uri)
				.timeout(Duration.ofSeconds(15))
				.header("API-Key", apiKey)
				.GET()
				.build();

		return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
				.thenApply(response -> parse(response, playerUuid))
				.exceptionally(err -> {
					MiningProfitTracker.LOGGER.warn("Hypixel profile fetch failed", err);
					return ProfileSnapshot.failure("Request failed: " + err.getMessage());
				});
	}

	private static ProfileSnapshot parse(HttpResponse<String> response, UUID playerUuid) {
		if (response.statusCode() == 403) {
			return ProfileSnapshot.failure("API key rejected (HTTP 403). Check /miningprofit apikey <key>.");
		}
		if (response.statusCode() == 429) {
			return ProfileSnapshot.failure("Rate limited by Hypixel (HTTP 429), will retry.");
		}
		if (response.statusCode() != 200) {
			return ProfileSnapshot.failure("Hypixel API returned HTTP " + response.statusCode());
		}

		try {
			JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
			if (!root.has("success") || !root.get("success").getAsBoolean()) {
				String cause = root.has("cause") ? root.get("cause").getAsString() : "unknown error";
				return ProfileSnapshot.failure("Hypixel API error: " + cause);
			}
			if (!root.has("profiles") || root.get("profiles").isJsonNull()) {
				return ProfileSnapshot.failure("No SkyBlock profiles found for this account.");
			}

			JsonArray profiles = root.getAsJsonArray("profiles");
			JsonObject active = pickActiveProfile(profiles);
			if (active == null) {
				return ProfileSnapshot.failure("Could not find an active/selected SkyBlock profile.");
			}

			String rawUuid = playerUuid.toString().replace("-", "");
			JsonObject members = active.getAsJsonObject("members");
			JsonObject member = members != null && members.has(rawUuid) ? members.getAsJsonObject(rawUuid) : null;
			if (member == null) {
				return ProfileSnapshot.failure("Player data missing from selected profile (is API access enabled in-game?).");
			}

			MiningProfitTracker.LOGGER.info("Hypixel profile member fields: {}", member.keySet());

			double coinPurse = readCoinPurse(member);
			boolean sacksFieldPresent = member.has("sacks_counts") || member.has("sacks");
			Map<String, Long> sacks = readSacks(member);

			String warning = null;
			if (!sacksFieldPresent) {
				warning = "Hypixel sent no sack data. Enable API Settings > Sacks/Inventory for this profile in-game.";
			} else if (sacks.isEmpty()) {
				warning = "Sacks data came back empty from Hypixel (empty sacks, or a field name changed).";
			}

			return new ProfileSnapshot(true, null, warning, coinPurse, sacks);
		} catch (RuntimeException e) {
			MiningProfitTracker.LOGGER.warn("Failed to parse Hypixel profile response", e);
			return ProfileSnapshot.failure("Failed to parse Hypixel response: " + e.getMessage());
		}
	}

	private static JsonObject pickActiveProfile(JsonArray profiles) {
		for (JsonElement el : profiles) {
			JsonObject profile = el.getAsJsonObject();
			if (profile.has("selected") && profile.get("selected").getAsBoolean()) {
				return profile;
			}
		}
		return profiles.isEmpty() ? null : profiles.get(0).getAsJsonObject();
	}

	private static double readCoinPurse(JsonObject member) {
		if (member.has("currencies") && member.get("currencies").isJsonObject()) {
			JsonObject currencies = member.getAsJsonObject("currencies");
			if (currencies.has("coin_purse")) return currencies.get("coin_purse").getAsDouble();
		}
		// Older profile schema kept this at the top level of the member object.
		if (member.has("coin_purse")) return member.get("coin_purse").getAsDouble();
		return 0;
	}

	private static Map<String, Long> readSacks(JsonObject member) {
		JsonObject sacksObj = null;
		if (member.has("sacks_counts") && member.get("sacks_counts").isJsonObject()) {
			sacksObj = member.getAsJsonObject("sacks_counts");
		} else if (member.has("sacks") && member.get("sacks").isJsonObject()) {
			JsonObject sacks = member.getAsJsonObject("sacks");
			if (sacks.has("counts") && sacks.get("counts").isJsonObject()) {
				sacksObj = sacks.getAsJsonObject("counts");
			}
		}
		if (sacksObj == null) return Map.of();

		Map<String, Long> out = new LinkedHashMap<>();
		for (Map.Entry<String, JsonElement> e : sacksObj.entrySet()) {
			if (e.getValue().isJsonPrimitive()) {
				out.put(e.getKey(), e.getValue().getAsLong());
			}
		}
		return out;
	}
}
