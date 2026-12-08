package com.citybuilder;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** The build menu (press B). Pick a category, pick a building, press BUILD. You then build it by hand. */
public class CityMenuScreen extends Screen {
	private static Category category = Category.ELECTRICITY;
	private static Building selected = null;

	private Button buildButton;
	private String message = "";
	private int messageColor = 0xFFFFFFFF;

	private int left;
	private int top;
	private int panelW;
	private int panelH;

	public CityMenuScreen() {
		super(Component.literal("City Builder"));
	}

	@Override
	protected void init() {
		CityState s = CityState.get();
		panelW = Math.min(this.width - 20, 440);
		panelH = Math.min(this.height - 20, 250);
		left = (this.width - panelW) / 2;
		top = (this.height - panelH) / 2;

		// Category tabs
		Category[] cats = Category.values();
		int tabW = (panelW - 10) / cats.length;
		for (int i = 0; i < cats.length; i++) {
			final Category c = cats[i];
			String label = (c == category ? "> " : "") + c.label;
			this.addRenderableWidget(Button.builder(Component.literal(label), b -> {
				category = c;
				selected = null;
				message = "";
				this.rebuildWidgets();
			}).bounds(left + 5 + i * tabW, top + 20, tabW - 2, 20).build());
		}

		// Building list
		List<Building> list = Buildings.byCategory(category);
		int listW = 210;
		for (int i = 0; i < list.size(); i++) {
			final Building b = list.get(i);
			String label = (b == selected ? "> " : "") + b.name() + " - " + s.fmt(b.cost());
			this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
				selected = b;
				message = "";
				this.rebuildWidgets();
			}).bounds(left + 5, top + 46 + i * 22, listW, 20).build());
		}

		// BUILD button
		int detailX = left + 5 + listW + 10;
		int detailW = panelW - (detailX - left) - 5;
		buildButton = this.addRenderableWidget(Button.builder(Component.literal("BUILD (pay now)"), btn -> {
			if (selected == null) {
				return;
			}
			String err = CityState.get().build(selected);
			if (err != null) {
				message = err;
				messageColor = 0xFFFF5555;
			} else {
				this.onClose();
			}
		}).bounds(detailX, top + panelH - 52, detailW, 20).build());

		// Bottom row
		int bw = (panelW - 10 - 2 * 4) / 3;
		int by = top + panelH - 26;
		this.addRenderableWidget(Button.builder(Component.literal("Undo last"), btn -> {
			String err = CityState.get().undoLast();
			message = err == null ? "Last purchase refunded" : err;
			messageColor = err == null ? 0xFF66FF66 : 0xFFFF5555;
		}).bounds(left + 5, by, bw, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Currency $/EGP"), btn -> {
			CityState.get().useDollar = !CityState.get().useDollar;
			CityState.save();
			this.rebuildWidgets();
		}).bounds(left + 5 + (bw + 4), by, bw, 20).build());
		this.addRenderableWidget(Button.builder(Component.literal("Close"), btn -> this.onClose())
				.bounds(left + 5 + 2 * (bw + 4), by, bw, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		super.extractRenderState(g, mouseX, mouseY, delta);
		CityState s = CityState.get();

		// Title + money line
		g.text(this.font, "City Builder", left + 5, top + 6, 0xFFFFFFFF, true);
		String top2 = s.fmt(s.money) + "   Elec " + s.electricity + "   Water " + s.water + "   Pop " + s.population;
		g.text(this.font, top2, left + panelW - 5 - this.font.width(top2), top + 6, 0xFFFFD54F, true);

		// Detail panel
		int detailX = left + 5 + 210 + 10;
		int detailW = panelW - (detailX - left) - 5;
		int detailY = top + 46;
		int detailH = panelH - 46 - 58;
		g.fill(detailX, detailY, detailX + detailW, detailY + detailH, 0x88000000);

		int x = detailX + 5;
		int y = detailY + 5;
		if (selected == null) {
			g.text(this.font, "Pick a building", x, y, 0xFFAAAAAA, false);
		} else {
			Building b = selected;
			g.text(this.font, b.name(), x, y, 0xFFFFFFFF, true);
			y += 12;
			g.text(this.font, "Size: " + b.size() + " blocks", x, y, 0xFFCCCCCC, false);
			y += 11;
			g.text(this.font, "Price: " + s.fmt(b.cost()), x, y, 0xFFFFD54F, false);
			y += 11;
			if (b.electricityProduced() > 0) {
				g.text(this.font, "Gives electricity: +" + b.electricityProduced(), x, y, 0xFFFFF176, false);
				y += 11;
			}
			if (b.waterProduced() > 0) {
				g.text(this.font, "Gives water: +" + b.waterProduced(), x, y, 0xFF4FC3F7, false);
				y += 11;
			}
			if (b.residents() > 0) {
				g.text(this.font, "Residents: +" + b.residents(), x, y, 0xFF81C784, false);
				y += 11;
			}
			if (b.incomePerDay() > 0) {
				g.text(this.font, "Income: +" + s.fmt(b.incomePerDay()) + "/day", x, y, 0xFFFFD54F, false);
				y += 11;
			}
			if (b.electricityUsed() > 0) {
				g.text(this.font, "Uses electricity: " + b.electricityUsed(), x, y, 0xFFFF8A65, false);
				y += 11;
			}
			if (b.waterUsed() > 0) {
				g.text(this.font, "Uses water: " + b.waterUsed(), x, y, 0xFFFF8A65, false);
				y += 11;
			}
			String err = s.canBuild(b);
			if (err != null) {
				g.text(this.font, err, x, detailY + detailH - 14, 0xFFFF5555, false);
			}
		}

		if (!message.isEmpty()) {
			g.text(this.font, message, left + 5, top + panelH - 40 + 0, messageColor, true);
		}

		if (buildButton != null) {
			buildButton.active = selected != null && s.canBuild(selected) == null;
		}
	}
}
