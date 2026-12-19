package com.mohgworks.spellwright;

import com.mohgworks.spellwright.block.ModBlocks;
import com.mohgworks.spellwright.effect.ModEffects;
import com.mohgworks.spellwright.entity.ModEntities;
import com.mohgworks.spellwright.item.ModComponents;
import com.mohgworks.spellwright.item.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class Spellwright {
    public static final String MOD_ID = "spellwright";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static boolean registered;

    private Spellwright() {}

    /**
     * Registers everything into the vanilla registries. Fabric calls this from its initializer;
     * NeoForge calls it from the first RegisterEvent, while the registries are open.
     */
    public static void register() {
        if (registered) return;
        registered = true;
        SpellwrightConfig.load();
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
