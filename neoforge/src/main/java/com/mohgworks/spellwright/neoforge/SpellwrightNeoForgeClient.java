package com.mohgworks.spellwright.neoforge;

import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.client.ArcaneTableScreen;
import com.mohgworks.spellwright.client.Keys;
import com.mohgworks.spellwright.client.ManaHud;
import com.mohgworks.spellwright.client.ModClient;
import com.mohgworks.spellwright.item.ModItems;
import com.mohgworks.spellwright.menu.ModMenus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = Spellwright.MOD_ID, dist = Dist.CLIENT)
public class SpellwrightNeoForgeClient {
    public SpellwrightNeoForgeClient(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> ModClient.registerEntityRenderers(new ModClient.Registrar() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                event.registerEntityRenderer(type, provider);
            }
        }));
        modBus.addListener((RegisterMenuScreensEvent event) -> event.register(ModMenus.ARCANE_TABLE, ArcaneTableScreen::new));
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            for (KeyMapping key : Keys.all()) event.register(key);
        });
        modBus.addListener((RegisterGuiLayersEvent event) ->
                event.registerAbove(VanillaGuiLayers.HOTBAR, Spellwright.id("mana"), (graphics, delta) -> ManaHud.render(graphics)));
        modBus.addListener((RegisterColorHandlersEvent.Item event) -> event.register(ModClient::robeColor,
                ModItems.MAGE_HOOD, ModItems.MAGE_ROBE, ModItems.MAGE_LEGGINGS, ModItems.MAGE_BOOTS));
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() ->
                ItemProperties.register(ModItems.SPELL_PAGE, ModClient.SCHOOL_PROPERTY, ModClient::pageSchool)));
        Keys.sender = payload -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection != null && connection.hasChannel(payload.type())) PacketDistributor.sendToServer(payload);
        };
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> Keys.onClientTick(Minecraft.getInstance()));
    }
}
