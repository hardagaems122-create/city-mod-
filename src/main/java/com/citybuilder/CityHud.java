package com.citybuilder;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

/** The top-right box: money, electricity, water, population. */
public final class CityHud {
	private CityHud() {
	}

	public static void extract(GuiGraphicsExtractor g, DeltaTracker tracker) {
		Minecraft mc = Minecraft.getInstance();
		Font font = mc.font;
		CityState s = CityState.get();

		List<String> lines = new ArrayList<>();
		List<Integer> colors = new ArrayList<>();
		lines.add("Money: " + s.fmt(s.money));
		colors.add(0xFFFFD54F);
		lines.add("Electricity: " + s.electricity);
		colors.add(0xFFFFF176);
		lines.add("Water: " + s.water);
		colors.add(0xFF4FC3F7);
		lines.add("Population: " + s.population);
		colors.add(0xFF81C784);
		lines.add("Day " + s.day + "  (" + s.fmt(s.income) + "/day)");
		colors.add(0xFFFFFFFF);
		if (!s.lastPurchase.isEmpty() && System.currentTimeMillis() - s.lastPurchaseTime < 20000) {
			lines.add("Build now: " + s.lastPurchase);
			colors.add(0xFF66FF66);
		}

		int pad = 4;
		int lineH = 11;
		int textW = 0;
		for (String l : lines) {
			textW = Math.max(textW, font.width(l));
		}
		int panelW = textW + pad * 2;
		int panelH = lines.size() * lineH + pad * 2;
		int x = mc.getWindow().getGuiScaledWidth() - panelW - 4;
		int y = 4;

		g.fill(x, y, x + panelW, y + panelH, 0x99000000);
		for (int i = 0; i < lines.size(); i++) {
			g.text(font, lines.get(i), x + pad, y + pad + i * lineH, colors.get(i), true);
		}
	}
}
