package com.miningprofittracker.hud;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import com.miningprofittracker.MiningProfitTracker;
import com.miningprofittracker.config.ModConfig;
import com.miningprofittracker.data.MiningItems;
import com.miningprofittracker.session.ProfitSession;

/**
 * Draws the "Session: 12m34s | Profit: +1.23M (+456.7k/hr)" panel plus a
 * short breakdown of the top-earning items, right before the chat HUD layer.
 */
public final class ProfitHud {
	private static final int BG = 0xA0101018;
	private static final int BORDER = 0xFF3A3A46;
	private static final int GOLD = 0xFFF0A824;
	private static final int WHITE = 0xFFE9E9F0;
	private static final int DIM = 0xFF9797A8;
	private static final int RED = 0xFFE8596B;
	private static final int WARN = 0xFFE8B84A;

	private ProfitHud() {
	}

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
		ModConfig config = MiningProfitTracker.CONFIG;
		if (!config.hudEnabled) return;

		ProfitSession session = MiningProfitTracker.SESSION;
		Minecraft mc = Minecraft.getInstance();
		Font font = mc.font;

		int x = config.hudX;
		int y = config.hudY;
		int width = 210;
		int lineHeight = 10;

		List<ProfitSession.ItemGain> top = session.topGains(4);
		boolean showWaiting = session.isActive() && !session.hasReceivedFirstSnapshot() && session.lastError() == null;
		int extraLines = (session.lastError() != null ? 1 : 0) + (session.lastWarning() != null ? 1 : 0) + (showWaiting ? 1 : 0);
		int lines = 2 + extraLines + top.size();
		int height = 6 + lines * lineHeight;

		graphics.fill(x, y, x + width, y + height, BG);
		graphics.fill(x, y, x + width, y + 1, BORDER);
		graphics.fill(x, y + height - 1, x + width, y + height, BORDER);
		graphics.fill(x, y, x + 1, y + height, BORDER);
		graphics.fill(x + width - 1, y, x + width, y + height, BORDER);

		int textX = x + 6;
		int textY = y + 5;

		String title = session.isActive()
				? "Mining Profit — tracking (" + formatDuration(session.elapsedMillis()) + ")"
				: "Mining Profit — stopped (/miningprofit start)";
		graphics.text(font, title, textX, textY, session.isActive() ? GOLD : DIM, false);
		textY += lineHeight;

		double sackValue = session.totalSackValue();
		double perHour = session.coinsPerHour();
		String profitLine = "Profit: " + formatSigned(sackValue) + "  (" + formatSigned(perHour) + "/hr)";
		graphics.text(font, profitLine, textX, textY, WHITE, false);
		textY += lineHeight;

		if (session.lastError() != null) {
			graphics.text(font, trim(font, session.lastError(), width - 12), textX, textY, RED, false);
			textY += lineHeight;
		}

		if (session.lastWarning() != null) {
			graphics.text(font, trim(font, session.lastWarning(), width - 12), textX, textY, WARN, false);
			textY += lineHeight;
		}

		if (showWaiting) {
			graphics.text(font, "Waiting for first Hypixel API reading...", textX, textY, DIM, false);
			textY += lineHeight;
		}

		for (ProfitSession.ItemGain gain : top) {
			String name = MiningItems.displayName(gain.skyblockId());
			String line = name + " x" + gain.count() + "  " + formatSigned(gain.coins());
			graphics.text(font, trim(font, line, width - 12), textX, textY, DIM, false);
			textY += lineHeight;
		}
	}

	private static String trim(Font font, String text, int maxWidth) {
		if (font.width(text) <= maxWidth) return text;
		String ellipsis = "...";
		StringBuilder sb = new StringBuilder();
		for (char c : text.toCharArray()) {
			if (font.width(sb.toString() + c + ellipsis) > maxWidth) break;
			sb.append(c);
		}
		return sb + ellipsis;
	}

	private static String formatDuration(long millis) {
		long totalSeconds = millis / 1000;
		long minutes = totalSeconds / 60;
		long seconds = totalSeconds % 60;
		return minutes + "m" + (seconds < 10 ? "0" : "") + seconds + "s";
	}

	private static String formatSigned(double value) {
		String sign = value < 0 ? "-" : "+";
		return sign + formatCompact(Math.abs(value));
	}

	private static String formatCompact(double value) {
		if (value >= 1_000_000_000) return String.format(Locale.US, "%.2fB", value / 1_000_000_000);
		if (value >= 1_000_000) return String.format(Locale.US, "%.2fM", value / 1_000_000);
		if (value >= 1_000) return String.format(Locale.US, "%.1fk", value / 1_000);
		return String.format(Locale.US, "%.0f", value);
	}
}
