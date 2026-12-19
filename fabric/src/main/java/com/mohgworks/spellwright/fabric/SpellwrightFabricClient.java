package com.mohgworks.spellwright.fabric;

import com.mohgworks.spellwright.client.ArcaneTableScreen;
import com.mohgworks.spellwright.client.ClientMana;
import com.mohgworks.spellwright.client.Keys;
import com.mohgworks.spellwright.client.ManaHud;
import com.mohgworks.spellwright.client.ModClient;
import com.mohgworks.spellwright.item.ModItems;
import com.mohgworks.spellwright.menu.ModMenus;
import com.mohgworks.spellwright.net.CooldownPayload;
import com.mohgworks.spellwright.net.ManaPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class SpellwrightFabricClient implements ClientModInitializer {
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void onInitializeClient() {
        ModClient.registerEntityRenderers(new ModClient.Registrar() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                EntityRendererRegistry.register((EntityType) type, (EntityRendererProvider) provider);
            }
        });
        MenuScreens.register(ModMenus.ARCANE_TABLE, ArcaneTableScreen::new);
        for (KeyMapping key : Keys.all()) KeyBindingHelper.registerKeyBinding(key);
        Keys.sender = payload -> {
            if (ClientPlayNetworking.canSend(payload.type())) ClientPlayNetworking.send(payload);
        };
        ClientTickEvents.END_CLIENT_TICK.register(Keys::onClientTick);
        ClientPlayNetworking.registerGlobalReceiver(ManaPayload.TYPE, (payload, context) -> ClientMana.receive(payload));
        ClientPlayNetworking.registerGlobalReceiver(CooldownPayload.TYPE, (payload, context) -> ClientMana.receiveCooldown(payload));
        HudRenderCallback.EVENT.register((graphics, delta) -> ManaHud.render(graphics));
        ColorProviderRegistry.ITEM.register(ModClient::robeColor, ModItems.MAGE_HOOD, ModItems.MAGE_ROBE, ModItems.MAGE_LEGGINGS, ModItems.MAGE_BOOTS);
        ItemProperties.register(ModItems.SPELL_PAGE, ModClient.SCHOOL_PROPERTY, ModClient::pageSchool);
    }
}
