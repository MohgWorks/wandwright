package com.mohgworks.wandwright.item;

import com.mohgworks.wandwright.WandwrightConfig;
import com.mohgworks.wandwright.mana.Mana;
import com.mohgworks.wandwright.net.CooldownPayload;
import com.mohgworks.wandwright.net.ManaPayload;
import com.mohgworks.wandwright.net.Network;
import com.mohgworks.wandwright.spell.Reactions;
import com.mohgworks.wandwright.spell.Spell;
import com.mohgworks.wandwright.spell.Spells;
import com.mohgworks.wandwright.spell.Tier;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Casts its selected spell on use. Higher tiers hold more spells, allow higher spell tiers and cost less mana. */
public class WandItem extends Item {
    /** NBT key of the spell list (see WandSpells). */
    public static final String TAG_SPELLS = "wandwright_spells";
    public final int slots;
    public final Tier maxTier;
    /** Mana cost multiplier, e.g. 0.8 for 20% off. */
    public final float costMultiplier;

    public WandItem(Properties properties, int slots, Tier maxTier, float costMultiplier) {
        super(properties);
        this.slots = slots;
        this.maxTier = maxTier;
        this.costMultiplier = costMultiplier;
    }

    public static WandSpells spells(ItemStack stack) {
        CompoundTag tag = stack.getTagElement(TAG_SPELLS);
        return tag == null ? WandSpells.EMPTY : WandSpells.load(tag);
    }

    /** Stores the spell list. Cooldowns are per spell and live on the player (see SpellCooldowns). */
    public static void setSpells(ItemStack stack, WandSpells spells) {
        stack.addTagElement(TAG_SPELLS, spells.save());
    }

    public int cost(Spell spell) {
        return Math.max(1, Math.round(spell.mana() * costMultiplier * WandwrightConfig.get().manaCostMultiplier));
    }

    /** Why this spell can't go on this wand, or null if it can. */
    public @Nullable Component cannotHold(ItemStack wand, Spell spell) {
        WandSpells current = spells(wand);
        if (current.contains(spell)) return Component.translatable("wandwright.bind.already");
        if (current.spells().size() >= slots) return Component.translatable("wandwright.bind.full");
        if (spell.tier().level > maxTier.level) return Component.translatable("wandwright.bind.tier", maxTier.displayName());
        return null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Spell spell = spells(stack).selectedSpell();
        if (spell == null) {
            if (!level.isClientSide()) player.displayClientMessage(Component.translatable("wandwright.wand.empty").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }
        int cost = cost(spell);
        if (!Mana.has(player, cost)) {
            if (!level.isClientSide()) player.displayClientMessage(Component.translatable("wandwright.wand.no_mana").withStyle(wwStyle -> wwStyle.withColor(0xB070F0)), true);
            return InteractionResultHolder.fail(stack);
        }
        if (Mana.cooldowns(player).isCoolingDown(spell.id())) {
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer caster) {
            if (Spells.isDisabled(spell)) {
                caster.displayClientMessage(Component.translatable("wandwright.wand.disabled").withStyle(ChatFormatting.GRAY), true);
                return InteractionResultHolder.fail(stack);
            }
            if (!spell.action().cast(serverLevel, caster)) {
                return InteractionResultHolder.fail(stack);
            }
            Mana.spend(caster, cost);
            Mana.cooldowns(caster).set(spell.id(), spell.cooldownTicks());
            Network.toPlayer(caster, new CooldownPayload(spell.id(), spell.cooldownTicks()));
            Reactions.award(caster, "first_spell", "done");
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> builder, TooltipFlag flag) {
        WandSpells spells = spells(stack);
        builder.add(Component.translatable("wandwright.wand.slots", spells.spells().size(), slots).withStyle(ChatFormatting.GRAY));
        List<ResourceLocation> ids = spells.spells();
        for (int i = 0; i < ids.size(); i++) {
            Spell spell = Spells.get(ids.get(i));
            if (spell == null) continue;
            boolean selected = i == spells.selected();
            Component line = Component.literal(selected ? " > " : "   ")
                    .append(spell.displayName().copy().withStyle(wwStyle -> wwStyle.withColor(spell.school().color)))
                    .append(Component.literal("  " + cost(spell) + " ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.translatable("wandwright.mana").withStyle(ChatFormatting.DARK_GRAY));
            builder.add(line);
        }
        builder.add(Component.translatable("wandwright.wand.max_tier", maxTier.displayName()).withStyle(ChatFormatting.GRAY));
        if (costMultiplier < 1.0F) {
            builder.add(Component.translatable("wandwright.wand.discount", Math.round((1.0F - costMultiplier) * 100)).withStyle(ChatFormatting.BLUE));
        }
        if (ids.size() > 1) builder.add(Component.translatable("wandwright.wand.hint_switch").withStyle(ChatFormatting.DARK_GRAY));
        if (ids.isEmpty()) builder.add(Component.translatable("wandwright.wand.hint_bind").withStyle(ChatFormatting.DARK_GRAY));
    }
}
