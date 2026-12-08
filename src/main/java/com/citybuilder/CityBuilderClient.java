package com.citybuilder;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.LevelResource;

public class CityBuilderClient implements ClientModInitializer {
	public static final String MOD_ID = "citybuilder";
	public static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {
		ServerLifecycleEvents.SERVER_STARTED.register(server ->
				CityState.loadForWorld(server.getWorldPath(LevelResource.ROOT)));
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> CityState.unloadWorld());

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.citybuilder.open_menu",
				InputConstants.Type.KEYSYM,
				InputConstants.KEY_B,
				category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level == null || client.player == null) {
				return;
			}
			if (!(client.gui.screen() instanceof CityMenuScreen)) {
				CityState.get().tick();
			}
			while (openMenuKey.consumeClick()) {
				if (client.gui.screen() == null) {
					client.gui.setScreen(new CityMenuScreen());
				}
			}
		});

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(MOD_ID, "city_hud"),
				CityHud::extract);
	}
}
