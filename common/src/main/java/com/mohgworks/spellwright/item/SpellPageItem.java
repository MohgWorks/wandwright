package com.mohgworks.spellwright.item;

import com.mohgworks.spellwright.spell.Reactions;
import com.mohgworks.spellwright.spell.Spell;
import com.mohgworks.spellwright.spell.Spells;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** A page with one spell. Bind it to a wand at the Arcane Table, or sneak + use to read it once (no wand or mana needed). */
public class SpellPageItem extends Item {
    public SpellPageItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(Spell spell) {
        ItemStack stack = new ItemStack(ModItems.SPELL_PAGE);
        stack.set(ModComponents.SPELL, spell.id());
        return stack;
    }

    public static @Nullable Spell spell(ItemStack stack) {
        return Spells.get(stack.get(ModComponents.SPELL));
    }

    @Override
    public Component getName(ItemStack stack) {
        Spell spell = spell(stack);
        if (spell == null) return super.getName(stack);
        return Component.translatable("item.spellwright.spell_page.named", spell.displayName()).withStyle(spell.tier().format);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Spell spell = spell(stack);
        if (spell == null || !player.isShiftKeyDown()) return InteractionResult.PASS;
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer caster) {
            if (Spells.isDisabled(spell) || !spell.action().cast(serverLevel, caster)) return InteractionResult.FAIL;
            stack.consume(1, caster);
            Reactions.award(caster, "first_spell", "done");
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        Spell spell = spell(stack);
        if (spell == null) return;
        builder.accept(spell.school().displayName().copy().append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY)).append(spell.tier().displayName()));
        builder.accept(spell.description().copy().withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("spellwright.page.cost", spell.mana(), spell.cooldownTicks() / 20.0F).withStyle(ChatFormatting.DARK_GRAY));
        builder.accept(Component.translatable("spellwright.page.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}
