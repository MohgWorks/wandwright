package com.mohgworks.spellwright.neoforge;

import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.client.ArcaneTableScreen;
import com.mohgworks.spellwright.client.ClientMana;
import com.mohgworks.spellwright.net.ManaPayload;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import com.mohgworks.spellwright.client.Keys;
import com.mohgworks.spellwright.client.ManaHud;
import com.mohgworks.spellwright.client.ModClient;
import com.mohgworks.spellwright.menu.ArcaneTableMenu;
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

@Mod(value = Spellwright.MOD_ID, dist = Dist.CLIENT)
public class SpellwrightNeoForgeClient {
    private static final DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> SCREENS = DeferredRegister.create(ClientRegistries.MENU_SCREEN, Spellwright.MOD_ID);

    public SpellwrightNeoForgeClient(IEventBus modBus) {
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
        modBus.addListener((RegisterHudLayersEvent event) -> event.registerAbove(VanillaHudLayers.HOTBAR, Spellwright.id("mana"), ManaHud::extract));
        Keys.sender = payload -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection != null && connection.hasChannel(payload.type())) ClientPacketDistributor.sendToServer(payload);
        };
        modBus.addListener((RegisterClientPayloadHandlersEvent event) ->
                event.register(ManaPayload.TYPE, (payload, context) -> ClientMana.receive(payload)));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> Keys.onClientTick(Minecraft.getInstance()));
    }
}
