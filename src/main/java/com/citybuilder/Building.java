package com.citybuilder;

/**
 * One building type. Electricity/water are one-time amounts (added or deducted when you build).
 * Only money income is paid every in-game day.
 */
public record Building(
		String id,
		Category category,
		String name,
		int width,
		int length,
		int cost,
		int electricityProduced,
		int waterProduced,
		int electricityUsed,
		int waterUsed,
		int residents,
		int incomePerDay) {

	public String size() {
		return width + "x" + length;
	}
}
