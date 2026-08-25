package com.miningprofittracker.session;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.miningprofittracker.api.BazaarClient;
import com.miningprofittracker.api.HypixelProfileClient.ProfileSnapshot;
import com.miningprofittracker.data.MiningItems;

/**
 * Tracks sack and coin-purse deltas since the session started, pricing each
 * sack gain against the last known Bazaar price to answer "what am I making".
 */
public class ProfitSession {
	public record ItemGain(String skyblockId, long count, double coins) {
	}

	private boolean active = false;
	private long startMillis;

	private Map<String, Long> baselineSacks = Map.of();
	private Map<String, Long> lastSacks = Map.of();
	private double baselinePurse = 0;
	private double lastPurse = 0;

	private final Map<String, Long> gainedCounts = new LinkedHashMap<>();
	private final Map<String, Double> gainedCoins = new LinkedHashMap<>();
	private double purseDelta = 0;

	private String lastError = null;
	private String lastWarning = null;
	private long lastUpdateMillis = 0;

	public void start() {
		active = true;
		startMillis = System.currentTimeMillis();
		baselineSacks = Map.of();
		lastSacks = Map.of();
		baselinePurse = 0;
		lastPurse = 0;
		gainedCounts.clear();
		gainedCoins.clear();
		purseDelta = 0;
		lastError = null;
		lastWarning = null;
	}

	public void stop() {
		active = false;
	}

	public void reset() {
		if (active) {
			start();
		}
	}

	public boolean isActive() {
		return active;
	}

	public String lastError() {
		return lastError;
	}

	public String lastWarning() {
		return lastWarning;
	}

	public long lastUpdateMillis() {
		return lastUpdateMillis;
	}

	public boolean hasReceivedFirstSnapshot() {
		return lastUpdateMillis != 0;
	}

	/** Applies a fresh sacks/purse reading. The first reading after start() just sets the baseline. */
	public void applySnapshot(ProfileSnapshot snap, Map<String, BazaarClient.Price> prices, String sellMethod) {
		if (!active) return;

		if (!snap.success()) {
			lastError = snap.error();
			return;
		}
		lastError = null;
		lastWarning = snap.warning();
		boolean firstSnapshot = lastUpdateMillis == 0;
		lastUpdateMillis = System.currentTimeMillis();

		if (firstSnapshot) {
			baselineSacks = snap.sacks();
			lastSacks = snap.sacks();
			baselinePurse = snap.coinPurse();
			lastPurse = snap.coinPurse();
			return;
		}

		for (Map.Entry<String, String> entry : MiningItems.DISPLAY_NAMES.entrySet()) {
			String id = entry.getKey();
			long previous = lastSacks.getOrDefault(id, 0L);
			long current = snap.sacks().getOrDefault(id, previous);
			long delta = current - previous;
			if (delta <= 0) continue;

			gainedCounts.merge(id, delta, Long::sum);

			BazaarClient.Price price = prices.get(id);
			if (price != null) {
				double unitPrice = "order".equals(sellMethod) ? price.sellOrder() : price.instantSell();
				gainedCoins.merge(id, delta * unitPrice, Double::sum);
			}
		}

		purseDelta += snap.coinPurse() - lastPurse;
		lastSacks = snap.sacks();
		lastPurse = snap.coinPurse();
	}

	public long elapsedMillis() {
		return active ? System.currentTimeMillis() - startMillis : 0;
	}

	public double totalSackValue() {
		return gainedCoins.values().stream().mapToDouble(Double::doubleValue).sum();
	}

	public double purseDelta() {
		return purseDelta;
	}

	public double coinsPerHour() {
		long elapsed = elapsedMillis();
		if (elapsed < 5_000) return 0;
		double hours = elapsed / 3_600_000.0;
		return totalSackValue() / hours;
	}

	public List<ItemGain> topGains(int limit) {
		List<ItemGain> list = new ArrayList<>();
		for (Map.Entry<String, Long> e : gainedCounts.entrySet()) {
			double coins = gainedCoins.getOrDefault(e.getKey(), 0.0);
			list.add(new ItemGain(e.getKey(), e.getValue(), coins));
		}
		list.sort((a, b) -> Double.compare(b.coins(), a.coins()));
		return list.size() > limit ? list.subList(0, limit) : list;
	}
}
