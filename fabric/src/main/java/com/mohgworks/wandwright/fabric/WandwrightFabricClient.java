package com.mohgworks.wandwright.fabric;

import com.mohgworks.wandwright.Wandwright;
import com.mohgworks.wandwright.client.ArcaneTableScreen;
import com.mohgworks.wandwright.client.ClientMana;
import com.mohgworks.wandwright.net.ManaPayload;
import com.mohgworks.wandwright.client.Keys;
import com.mohgworks.wandwright.client.ManaHud;
import com.mohgworks.wandwright.client.ModClient;
import com.mohgworks.wandwright.menu.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;

public class WandwrightFabricClient implements ClientModInitializer {
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void onInitializeClient() {
        ModClient.registerEntityRenderers((id, provider) -> Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, id, provider));
        MenuScreens.register((WritableRegistry) BuiltInClientRegistries.MENU_SCREEN, ModMenus.ARCANE_TABLE, ArcaneTableScreen::new);
        KeyMapping.Category.register(Keys.CATEGORY.id());
        for (KeyMapping key : Keys.all()) KeyMappingHelper.registerKeyMapping(key);
        Keys.sender = payload -> {
            if (ClientPlayNetworking.canSend(payload.type())) ClientPlayNetworking.send(payload);
        };
        ClientTickEvents.END_CLIENT_TICK.register(Keys::onClientTick);
        ClientPlayNetworking.registerGlobalReceiver(ManaPayload.TYPE, (payload, context) -> ClientMana.receive(payload));
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Wandwright.id("mana"), ManaHud::extract);
    }
}
