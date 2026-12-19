package com.mohgworks.spellwright.menu;

import net.minecraft.world.inventory.MenuType;

/** The MenuType constructor is only public on the loaders (access wideners), so each loader creates and registers it. */
public final class ModMenus {
    public static MenuType<ArcaneTableMenu> ARCANE_TABLE;

    private ModMenus() {}
}
