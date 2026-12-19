package com.mohgworks.spellwright.mana;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * Per-spell cooldowns for one player. Ticked on both sides: the server owns them and sends each new
 * cooldown to the client with CooldownPayload, so the HUD can show it.
 */
public final class SpellCooldowns {
    /** spell id to {remaining ticks, total ticks}. */
    private final Map<ResourceLocation, int[]> cooldowns = new HashMap<>();

    public void tick() {
        Iterator<int[]> it = cooldowns.values().iterator();
        while (it.hasNext()) {
            int[] cd = it.next();
            if (--cd[0] <= 0) it.remove();
        }
    }

    public void set(ResourceLocation spell, int ticks) {
        if (ticks <= 0) cooldowns.remove(spell);
        else cooldowns.put(spell, new int[] {ticks, ticks});
    }

    public boolean isCoolingDown(ResourceLocation spell) {
        return cooldowns.containsKey(spell);
    }

    /** 1.0 just after a cast, falling to 0.0 when the spell is ready. */
    public float percent(ResourceLocation spell) {
        int[] cd = cooldowns.get(spell);
        return cd == null ? 0.0F : (float) cd[0] / cd[1];
    }
}
