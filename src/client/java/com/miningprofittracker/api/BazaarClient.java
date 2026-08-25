package com.miningprofittracker.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.miningprofittracker.MiningProfitTracker;

/**
 * Fetches live prices from the public, keyless Hypixel Bazaar API.
 */
public final class BazaarClient {
	private static final URI BAZAAR_URI = URI.create("https://api.hypixel.net/v2/skyblock/bazaar");
	private static final HttpClient HTTP = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(10))
			.build();

	private BazaarClient() {
	}

	public record Price(double instantSell, double sellOrder) {
	}

	/**
	 * Fetches current prices for every Bazaar product. Runs entirely off the client thread.
	 */
	public static CompletableFuture<Map<String, Price>> fetchAsync() {
		HttpRequest request = HttpRequest.newBuilder(BAZAAR_URI)
				.timeout(Duration.ofSeconds(15))
				.GET()
				.build();

		return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString())
				.thenApply(BazaarClient::parse)
				.exceptionally(err -> {
					MiningProfitTracker.LOGGER.warn("Bazaar price fetch failed", err);
					return Map.of();
				});
	}

	private static Map<String, Price> parse(HttpResponse<String> response) {
		if (response.statusCode() != 200) {
			MiningProfitTracker.LOGGER.warn("Bazaar API returned HTTP {}", response.statusCode());
			return Map.of();
		}

		Map<String, Price> out = new ConcurrentHashMap<>();
		try {
			JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
			if (!root.has("products")) return Map.of();
			JsonObject products = root.getAsJsonObject("products");

			for (Map.Entry<String, JsonElement> entry : products.entrySet()) {
				JsonObject product = entry.getValue().getAsJsonObject();

				Double sellTop = firstOrderPrice(product, "sell_summary");
				double instantSell = sellTop != null ? sellTop
						: readQuickStatus(product, "sellPrice");
				double sellOrder = sellTop != null ? Math.max(sellTop - 0.1, 0) : instantSell;

				if (instantSell <= 0 && sellOrder <= 0) continue;
				out.put(entry.getKey(), new Price(instantSell, sellOrder));
			}
		} catch (RuntimeException e) {
			MiningProfitTracker.LOGGER.warn("Failed to parse Bazaar response", e);
			return Map.of();
		}
		return out;
	}

	private static Double firstOrderPrice(JsonObject product, String key) {
		if (!product.has(key)) return null;
		var arr = product.getAsJsonArray(key);
		if (arr.isEmpty()) return null;
		JsonObject first = arr.get(0).getAsJsonObject();
		return first.has("pricePerUnit") ? first.get("pricePerUnit").getAsDouble() : null;
	}

	private static double readQuickStatus(JsonObject product, String field) {
		if (!product.has("quick_status")) return 0;
		JsonObject qs = product.getAsJsonObject("quick_status");
		return qs.has(field) ? qs.get(field).getAsDouble() : 0;
	}
}
