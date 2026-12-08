package com.citybuilder;

public enum Category {
	ELECTRICITY("Electricity"),
	WATER("Water"),
	HOUSES("Houses"),
	SHOPS("Shops"),
	TRANSPORT("Transport"),
	STADIUMS("Stadiums");

	public final String label;

	Category(String label) {
		this.label = label;
	}
}
