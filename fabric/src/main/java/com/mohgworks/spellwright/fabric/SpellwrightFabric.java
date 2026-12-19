package com.mohgworks.spellwright.fabric;

import com.mohgworks.spellwright.Common;
import com.mohgworks.spellwright.Loot;
import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.menu.ArcaneTableMenu;
import com.mohgworks.spellwright.menu.ModMenus;
import com.mohgworks.spellwright.net.CooldownPayload;
import com.mohgworks.spellwright.net.CycleSpellPayload;
import com.mohgworks.spellwright.net.ManaPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class SpellwrightFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Spellwright.register();
        ModMenus.ARCANE_TABLE = Registry.register(BuiltInRegistries.MENU, Spellwright.id("arcane_table"),
                new MenuType<>(ArcaneTableMenu::new, FeatureFlags.VANILLA_SET));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Common.TAB_KEY, FabricItemGroup.builder()
                .title(Common.TAB_TITLE)
                .icon(Common::tabIcon)
                .displayItems((parameters, output) -> Common.fillTab(output::accept))
                .build());
        PayloadTypeRegistry.playC2S().register(CycleSpellPayload.TYPE, CycleSpellPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ManaPayload.TYPE, ManaPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(CooldownPayload.TYPE, CooldownPayload.CODEC);
        ManaPayload.sender = (player, payload) -> {
            if (ServerPlayNetworking.canSend(player, payload.type())) ServerPlayNetworking.send(player, payload);
        };
        ServerPlayNetworking.registerGlobalReceiver(CycleSpellPayload.TYPE, (payload, context) -> CycleSpellPayload.handle(context.player(), payload));
        LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
            if (source.isBuiltin()) Loot.extraPool(key, registries).ifPresent(builder::pool);
        });
    }
}
