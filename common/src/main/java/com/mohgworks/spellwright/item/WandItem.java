package com.mohgworks.spellwright.item;

import com.mohgworks.spellwright.SpellwrightConfig;
import com.mohgworks.spellwright.mana.Mana;
import com.mohgworks.spellwright.spell.Reactions;
import com.mohgworks.spellwright.spell.Spell;
import com.mohgworks.spellwright.spell.Spells;
import com.mohgworks.spellwright.spell.Tier;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Casts its selected spell on use. Higher tiers hold more spells, allow higher spell tiers and cost less mana. */
public class WandItem extends Item {
    public final int slots;
    public final Tier maxTier;
    /** Mana cost multiplier, e.g. 0.8 for 20% off. */
    public final float costMultiplier;

    public WandItem(Properties properties, int slots, Tier maxTier, float costMultiplier) {
        super(properties.component(ModComponents.WAND_SPELLS, WandSpells.EMPTY));
        this.slots = slots;
        this.maxTier = maxTier;
        this.costMultiplier = costMultiplier;
    }

    public static WandSpells spells(ItemStack stack) {
        return stack.getOrDefault(ModComponents.WAND_SPELLS, WandSpells.EMPTY);
    }

    /** Stores the spell list and points the vanilla cooldown group at the selected spell, so each spell has its own cooldown. */
    public static void setSpells(ItemStack stack, WandSpells spells) {
        stack.set(ModComponents.WAND_SPELLS, spells);
        Spell spell = spells.selectedSpell();
        if (spell == null) {
            stack.remove(DataComponents.USE_COOLDOWN);
        } else {
            stack.set(DataComponents.USE_COOLDOWN, new UseCooldown(spell.cooldownTicks() / 20.0F, Optional.of(spell.id())));
        }
    }

    public int cost(Spell spell) {
        return Math.max(1, Math.round(spell.mana() * costMultiplier * SpellwrightConfig.get().manaCostMultiplier));
    }

    /** Why this spell can't go on this wand, or null if it can. */
    public @Nullable Component cannotHold(ItemStack wand, Spell spell) {
        WandSpells current = spells(wand);
        if (current.contains(spell)) return Component.translatable("spellwright.bind.already");
        if (current.spells().size() >= slots) return Component.translatable("spellwright.bind.full");
        if (spell.tier().level > maxTier.level) return Component.translatable("spellwright.bind.tier", maxTier.displayName());
        return null;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Spell spell = spells(stack).selectedSpell();
        if (spell == null) {
            if (!level.isClientSide()) player.sendOverlayMessage(Component.translatable("spellwright.wand.empty").withStyle(ChatFormatting.GRAY));
            return InteractionResult.FAIL;
        }
        int cost = cost(spell);
        if (!Mana.has(player, cost)) {
            if (!level.isClientSide()) player.sendOverlayMessage(Component.translatable("spellwright.wand.no_mana").withColor(0xB070F0));
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer caster) {
            if (Spells.isDisabled(spell)) {
                caster.sendOverlayMessage(Component.translatable("spellwright.wand.disabled").withStyle(ChatFormatting.GRAY));
                return InteractionResult.FAIL;
            }
            if (!spell.action().cast(serverLevel, caster)) {
                return InteractionResult.FAIL;
            }
            Mana.spend(caster, cost);
            Reactions.award(caster, "first_spell", "done");
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        WandSpells spells = spells(stack);
        builder.accept(Component.translatable("spellwright.wand.slots", spells.spells().size(), slots).withStyle(ChatFormatting.GRAY));
        List<Identifier> ids = spells.spells();
        for (int i = 0; i < ids.size(); i++) {
            Spell spell = Spells.get(ids.get(i));
            if (spell == null) continue;
            boolean selected = i == spells.selected();
            Component line = Component.literal(selected ? " > " : "   ")
                    .append(spell.displayName().copy().withColor(spell.school().color))
                    .append(Component.literal("  " + cost(spell) + " ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(Component.translatable("spellwright.mana").withStyle(ChatFormatting.DARK_GRAY));
            builder.accept(line);
        }
        builder.accept(Component.translatable("spellwright.wand.max_tier", maxTier.displayName()).withStyle(ChatFormatting.GRAY));
        if (costMultiplier < 1.0F) {
            builder.accept(Component.translatable("spellwright.wand.discount", Math.round((1.0F - costMultiplier) * 100)).withStyle(ChatFormatting.BLUE));
        }
        if (ids.size() > 1) builder.accept(Component.translatable("spellwright.wand.hint_switch").withStyle(ChatFormatting.DARK_GRAY));
        if (ids.isEmpty()) builder.accept(Component.translatable("spellwright.wand.hint_bind").withStyle(ChatFormatting.DARK_GRAY));
    }
}
