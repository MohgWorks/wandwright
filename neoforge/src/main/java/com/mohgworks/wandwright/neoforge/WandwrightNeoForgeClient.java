package com.mohgworks.wandwright.neoforge;

import com.mohgworks.wandwright.Wandwright;
import com.mohgworks.wandwright.client.ArcaneTableScreen;
import com.mohgworks.wandwright.client.ClientMana;
import com.mohgworks.wandwright.net.ManaPayload;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import com.mohgworks.wandwright.client.Keys;
import com.mohgworks.wandwright.client.ManaHud;
import com.mohgworks.wandwright.client.ModClient;
import com.mohgworks.wandwright.menu.ArcaneTableMenu;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = Wandwright.MOD_ID, dist = Dist.CLIENT)
public class WandwrightNeoForgeClient {
    private static final DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> SCREENS = DeferredRegister.create(ClientRegistries.MENU_SCREEN, Wandwright.MOD_ID);

    public WandwrightNeoForgeClient(IEventBus modBus) {
        modBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(ClientRegistries.ENTITY_RENDERER)) {
                ModClient.registerEntityRenderers((id, provider) -> event.register(ClientRegistries.ENTITY_RENDERER, id, () -> provider));
            }
        });
        // Screen ids match the menu type id, which is how vanilla looks them up.
        SCREENS.register("arcane_table", () -> (MenuScreens.ScreenConstructor<ArcaneTableMenu, ArcaneTableScreen>) ArcaneTableScreen::new);
        SCREENS.register(modBus);
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.registerCategory(Keys.CATEGORY);
            for (KeyMapping key : Keys.all()) event.register(key);
        });
        modBus.addListener((RegisterHudLayersEvent event) -> event.registerAbove(VanillaHudLayers.HOTBAR, Wandwright.id("mana"), ManaHud::extract));
        Keys.sender = payload -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection != null && connection.hasChannel(payload.type())) ClientPacketDistributor.sendToServer(payload);
        };
        modBus.addListener((RegisterClientPayloadHandlersEvent event) ->
                event.register(ManaPayload.TYPE, (payload, context) -> ClientMana.receive(payload)));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> Keys.onClientTick(Minecraft.getInstance()));
    }
}
