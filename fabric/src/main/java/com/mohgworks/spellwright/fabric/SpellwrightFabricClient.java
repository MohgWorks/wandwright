package com.mohgworks.spellwright.fabric;

import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.client.ArcaneTableScreen;
import com.mohgworks.spellwright.client.ClientMana;
import com.mohgworks.spellwright.net.ManaPayload;
import com.mohgworks.spellwright.client.Keys;
import com.mohgworks.spellwright.client.ManaHud;
import com.mohgworks.spellwright.client.ModClient;
import com.mohgworks.spellwright.menu.ModMenus;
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

public class SpellwrightFabricClient implements ClientModInitializer {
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
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Spellwright.id("mana"), ManaHud::extract);
    }
}
