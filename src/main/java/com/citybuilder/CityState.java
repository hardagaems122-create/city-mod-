package com.citybuilder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** All city numbers. Saved as citybuilder.json inside each world folder. */
public final class CityState {
	/** One in-game day = 24000 ticks = 20 real minutes. Make it smaller for faster income. */
	public static final int DAY_TICKS = 24000;
	public static final long START_MONEY = 100000;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static CityState instance = new CityState();
	/** Save file inside the current world folder (null when not in a single-player world). */
	private static Path savePath = null;

	public long money = START_MONEY;
	public int electricity = 0;
	public int water = 0;
	public int population = 0;
	public long income = 0;
	public int day = 1;
	public int dayTicks = 0;
	public boolean useDollar = true;
	public List<String> history = new ArrayList<>();
	public String lastPurchase = "";

	public transient long lastPurchaseTime = 0;

	public static CityState get() {
		return instance;
	}

	/** Called when a world starts: load that world's city (or start a new one). */
	public static void loadForWorld(Path worldFolder) {
		savePath = worldFolder.resolve("citybuilder.json");
		instance = new CityState();
		try {
			Path p = savePath;
			if (Files.exists(p)) {
				CityState s = GSON.fromJson(Files.readString(p), CityState.class);
				if (s != null) {
					if (s.history == null) {
						s.history = new ArrayList<>();
					}
					instance = s;
				}
			}
		} catch (Exception e) {
			System.err.println("[CityBuilder] Could not load save: " + e);
		}
	}

	/** Called when the world closes: save and reset. */
	public static void unloadWorld() {
		save();
		savePath = null;
		instance = new CityState();
	}

	public static void save() {
		if (savePath == null) {
			return;
		}
		try {
			Files.writeString(savePath, GSON.toJson(instance));
		} catch (Exception e) {
			System.err.println("[CityBuilder] Could not save: " + e);
		}
	}

	/** Called every client tick while playing. Only money is added each day. */
	public void tick() {
		dayTicks++;
		if (dayTicks >= DAY_TICKS) {
			dayTicks = 0;
			day++;
			money += income;
			save();
		}
	}

	public String fmt(long v) {
		String n = String.format(Locale.US, "%,d", v);
		return useDollar ? "$" + n : n + " EGP";
	}

	/** Returns null if you can build it, otherwise the reason you can't. */
	public String canBuild(Building b) {
		if (money < b.cost()) {
			return "Not enough money (need " + fmt(b.cost()) + ")";
		}
		if (electricity < b.electricityUsed()) {
			return "Not enough electricity (need " + b.electricityUsed() + ")";
		}
		if (water < b.waterUsed()) {
			return "Not enough water (need " + b.waterUsed() + ")";
		}
		return null;
	}

	/** Deducts the price and applies the one-time electricity/water change. Returns an error text or null. */
	public String build(Building b) {
		String err = canBuild(b);
		if (err != null) {
			return err;
		}
		money -= b.cost();
		electricity += b.electricityProduced() - b.electricityUsed();
		water += b.waterProduced() - b.waterUsed();
		population += b.residents();
		income += b.incomePerDay();
		history.add(b.id());
		lastPurchase = b.name() + " (" + b.size() + ")";
		lastPurchaseTime = System.currentTimeMillis();
		save();
		return null;
	}

	/** Refunds the last purchase. Returns an error text or null. */
	public String undoLast() {
		if (history.isEmpty()) {
			return "Nothing to undo";
		}
		Building b = Buildings.byId(history.get(history.size() - 1));
		if (b == null) {
			history.remove(history.size() - 1);
			return "Unknown building removed from history";
		}
		int newElec = electricity - b.electricityProduced() + b.electricityUsed();
		int newWater = water - b.waterProduced() + b.waterUsed();
		if (newElec < 0 || newWater < 0) {
			return "Can't undo: other buildings depend on its power/water";
		}
		history.remove(history.size() - 1);
		money += b.cost();
		electricity = newElec;
		water = newWater;
		population -= b.residents();
		income -= b.incomePerDay();
		save();
		return null;
	}
}
