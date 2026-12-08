package com.citybuilder;

import java.util.ArrayList;
import java.util.List;

/** All buildings. Edit the numbers here to balance the game. */
public final class Buildings {
	public static final List<Building> ALL = new ArrayList<>();

	// add(id, category, name, width, length, cost, elecProduced, waterProduced, elecUsed, waterUsed, residents, incomePerDay)
	static {
		// ---- Electricity ----
		add("solar", Category.ELECTRICITY, "Solar Panels", 10, 10, 8000, 20, 0, 0, 0, 0, 0);
		add("windmill", Category.ELECTRICITY, "Windmill", 8, 8, 12000, 40, 0, 0, 0, 0, 0);
		add("gas_plant", Category.ELECTRICITY, "Gas Power Plant", 30, 30, 60000, 250, 0, 0, 30, 0, 0);
		add("hydro_dam", Category.ELECTRICITY, "Hydro Dam", 40, 20, 90000, 300, 0, 0, 0, 0, 0);

		// ---- Water ----
		add("well", Category.WATER, "Water Well", 5, 5, 3000, 0, 20, 0, 0, 0, 0);
		add("water_tank", Category.WATER, "Water Tank", 8, 8, 9000, 0, 60, 5, 0, 0, 0);
		add("treatment", Category.WATER, "Treatment Plant", 20, 20, 45000, 0, 200, 40, 0, 0, 0);
		add("water_dam", Category.WATER, "Water Dam", 40, 20, 80000, 0, 400, 0, 0, 0, 0);

		// ---- Houses ----
		add("house_small", Category.HOUSES, "Small House", 10, 10, 4000, 0, 0, 2, 2, 1, 0);
		add("house_medium", Category.HOUSES, "Medium House", 14, 14, 9000, 0, 0, 5, 5, 3, 0);
		add("villa", Category.HOUSES, "Villa", 18, 18, 20000, 0, 0, 10, 10, 6, 0);
		add("apartments", Category.HOUSES, "Apartment Building", 20, 20, 35000, 0, 0, 15, 15, 10, 0);
		add("mansion", Category.HOUSES, "Mansion", 30, 30, 120000, 0, 0, 40, 35, 10, 0);
		add("tower", Category.HOUSES, "Residential Tower", 25, 25, 90000, 0, 0, 50, 45, 40, 0);
		add("palace", Category.HOUSES, "Palace", 40, 40, 250000, 0, 0, 80, 70, 25, 0);

		// ---- Shops ----
		add("shop_small", Category.SHOPS, "Small Shop", 8, 8, 5000, 0, 0, 3, 2, 0, 300);
		add("shop_clothes", Category.SHOPS, "Clothes Shop", 10, 10, 10000, 0, 0, 6, 2, 0, 700);
		add("shop_food", Category.SHOPS, "Restaurant", 10, 10, 11000, 0, 0, 6, 8, 0, 750);
		add("shop_medium", Category.SHOPS, "Medium Shop", 12, 12, 12000, 0, 0, 8, 5, 0, 800);
		add("shop_big", Category.SHOPS, "Big Shop", 16, 16, 25000, 0, 0, 15, 10, 0, 1800);
		add("supermarket", Category.SHOPS, "Supermarket", 20, 20, 40000, 0, 0, 25, 15, 0, 3000);
		add("mall", Category.SHOPS, "Mall", 40, 40, 200000, 0, 0, 120, 60, 0, 18000);

		// ---- Transport ----
		add("car_dealer", Category.TRANSPORT, "Car Dealership", 20, 15, 15000, 0, 0, 1, 1, 0, 1000);
		add("bus_station", Category.TRANSPORT, "Bus Station", 15, 10, 20000, 0, 0, 10, 3, 0, 1500);
		add("metro", Category.TRANSPORT, "Metro Station", 20, 20, 80000, 0, 0, 60, 10, 0, 6000);
		add("train", Category.TRANSPORT, "Train Station", 30, 20, 150000, 0, 0, 90, 20, 0, 10000);
		add("airport", Category.TRANSPORT, "Airport", 80, 60, 800000, 0, 0, 400, 100, 0, 60000);

		// ---- Stadiums ----
		add("basketball", Category.STADIUMS, "Basketball Court", 30, 20, 40000, 0, 0, 30, 5, 0, 2500);
		add("football", Category.STADIUMS, "Football Stadium", 70, 50, 300000, 0, 0, 200, 40, 0, 20000);
		add("racing", Category.STADIUMS, "Racing Track", 100, 60, 500000, 0, 0, 250, 30, 0, 35000);
	}

	private Buildings() {
	}

	private static void add(String id, Category cat, String name, int w, int l, int cost,
			int eP, int wP, int eU, int wU, int residents, int income) {
		ALL.add(new Building(id, cat, name, w, l, cost, eP, wP, eU, wU, residents, income));
	}

	public static List<Building> byCategory(Category cat) {
		List<Building> out = new ArrayList<>();
		for (Building b : ALL) {
			if (b.category() == cat) {
				out.add(b);
			}
		}
		return out;
	}

	public static Building byId(String id) {
		for (Building b : ALL) {
			if (b.id().equals(id)) {
				return b;
			}
		}
		return null;
	}
}
