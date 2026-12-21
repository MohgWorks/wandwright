package com.mohgworks.wandwright;

import com.mohgworks.wandwright.block.ModBlocks;
import com.mohgworks.wandwright.client.ModClient;
import com.mohgworks.wandwright.effect.ModEffects;
import com.mohgworks.wandwright.entity.ModEntities;
import com.mohgworks.wandwright.item.ModItems;
import com.mohgworks.wandwright.menu.ArcaneTableMenu;
import com.mohgworks.wandwright.menu.ModMenus;
import com.mohgworks.wandwright.net.Network;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

@Mod(Wandwright.MOD_ID)
public final class Wandwright {
    public static final String MOD_ID = "wandwright";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Wandwright() {
        WandwrightConfig.load();
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(EventPriority.HIGHEST, Wandwright::register);
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(Network::register));
        MinecraftForge.EVENT_BUS.addListener((LootTableLoadEvent event) ->
                Loot.extraPool(event.getName()).ifPresent(pool -> event.getTable().addPool(pool)));
        // Rooted and Stunned: no jumping (1.20.1 has no jump strength attribute for players and mobs).
        MinecraftForge.EVENT_BUS.addListener((LivingEvent.LivingJumpEvent event) -> {
            var entity = event.getEntity();
            if (entity.hasEffect(ModEffects.ROOTED) || entity.hasEffect(ModEffects.STUNNED)) {
                entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0, 0.0, 1.0));
            }
        });
        if (FMLEnvironment.dist == Dist.CLIENT) ModClient.init(modBus);
    }

    /** Forge registers items before entity types, so nothing here looks another registry up while constructing. */
    private static void register(RegisterEvent event) {
        event.register(Registries.MOB_EFFECT, ModEffects::register);
        event.register(Registries.ENTITY_TYPE, ModEntities::register);
        event.register(Registries.BLOCK, ModBlocks::register);
        event.register(Registries.ITEM, ModItems::register);
        event.register(Registries.MENU, helper -> {
            ModMenus.ARCANE_TABLE = new MenuType<>(ArcaneTableMenu::new, FeatureFlags.VANILLA_SET);
            helper.register(id("arcane_table"), ModMenus.ARCANE_TABLE);
        });
        event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(id("wandwright"), CreativeModeTab.builder()
                .title(Common.TAB_TITLE)
                .icon(Common::tabIcon)
                .displayItems((parameters, output) -> Common.fillTab(output::accept))
                .build()));
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
