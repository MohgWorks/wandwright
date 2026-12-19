package com.mohgworks.wandwright.mana;

import com.mohgworks.wandwright.WandwrightConfig;
import com.mohgworks.wandwright.item.ModComponents;
import com.mohgworks.wandwright.item.RobeBonus;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Mana rules. Max mana and regen come from the config plus worn Mage Robes, so the client can work them out too. */
public final class Mana {
    private Mana() {}

    public static float get(Player player) {
        return ((ManaHolder) player).wandwright$getMana();
    }

    public static int max(Player player) {
        int max = WandwrightConfig.get().baseMaxMana;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            RobeBonus bonus = player.getItemBySlot(slot).get(ModComponents.ROBE_BONUS);
            if (bonus != null) max += bonus.mana();
        }
        return max;
    }

    /** Regen multiplier: 1.0 plus 10% per robe piece. */
    public static float regen(Player player) {
        float regen = 1.0F;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            ItemStack stack = player.getItemBySlot(slot);
            RobeBonus bonus = stack.get(ModComponents.ROBE_BONUS);
            if (bonus != null) regen += bonus.regenPercent() / 100.0F;
        }
        return regen;
    }

    public static SpellCooldowns cooldowns(Player player) {
        return ((ManaHolder) player).wandwright$cooldowns();
    }

    public static boolean has(Player player, int cost) {
        return player.hasInfiniteMaterials() || get(player) >= cost;
    }

    public static void spend(Player player, int cost) {
        ManaHolder holder = (ManaHolder) player;
        if (!player.hasInfiniteMaterials()) {
            holder.wandwright$setMana(Math.max(0.0F, holder.wandwright$getMana() - cost));
        }
        holder.wandwright$setRegenDelay(Math.round(WandwrightConfig.get().regenDelaySeconds * 20));
    }

    /** Server tick: regen and clamp to max. */
    public static float tickRegen(Player player, float mana, int regenDelay) {
        int max = max(player);
        if (mana > max) return max;
        if (regenDelay > 0 || mana >= max) return mana;
        return Math.min(max, mana + WandwrightConfig.get().manaPerSecond / 20.0F * regen(player));
    }
}
