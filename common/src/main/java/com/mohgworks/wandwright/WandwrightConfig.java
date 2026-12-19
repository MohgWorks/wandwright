package com.mohgworks.wandwright;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** config/wandwright.json. Read once at startup; missing keys keep their defaults. */
public final class WandwrightConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static WandwrightConfig instance = new WandwrightConfig();

    /** Fireball and Thunderstrike break and burn blocks when true. */
    public boolean spellsBreakBlocks = false;
    /** Reactions and damaging spells can hurt other players (still obeys the server's pvp setting). */
    public boolean pvpSpells = true;
    public int baseMaxMana = 100;
    /** Mana regained per second at 100% regen. */
    public float manaPerSecond = 2.0F;
    /** Seconds after casting before mana starts coming back. */
    public float regenDelaySeconds = 2.0F;
    /** Multiplies every spell's mana cost. */
    public float manaCostMultiplier = 1.0F;
    /** Add spell pages to dungeon, temple, trial chamber, ancient city and other chests. */
    public boolean lootPages = true;
    /** Spell ids (like "wandwright:fireball") that can't be cast. */
    public java.util.List<String> disabledSpells = new java.util.ArrayList<>();
    /** HUD: offset of the mana bar from its default place right of the hotbar. */
    public int hudOffsetX = 0;
    public int hudOffsetY = 0;

    public static WandwrightConfig get() {
        return instance;
    }

    public static void load() {
        Path path = Path.of("config", "wandwright.json");
        try {
            if (Files.exists(path)) {
                try (Reader reader = Files.newBufferedReader(path)) {
                    WandwrightConfig read = GSON.fromJson(reader, WandwrightConfig.class);
                    if (read != null) instance = read;
                }
            }
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException | RuntimeException e) {
            Wandwright.LOGGER.warn("[Wandwright] Could not read {}, using defaults: {}", path, e.toString());
        }
    }
}
