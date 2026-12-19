package com.mohgworks.wandwright;

import com.mohgworks.wandwright.block.ModBlocks;
import com.mohgworks.wandwright.effect.ModEffects;
import com.mohgworks.wandwright.entity.ModEntities;
import com.mohgworks.wandwright.item.ModComponents;
import com.mohgworks.wandwright.item.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class Wandwright {
    public static final String MOD_ID = "wandwright";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static boolean registered;

    private Wandwright() {}

    /**
     * Registers everything into the vanilla registries. Fabric calls this from its initializer;
     * NeoForge calls it from the first RegisterEvent, while the registries are open.
     */
    public static void register() {
        if (registered) return;
        registered = true;
        WandwrightConfig.load();
        ModComponents.register();
        ModEffects.register();
        ModEntities.register();
        ModBlocks.register();
        ModItems.register();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
