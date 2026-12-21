package com.mohgworks.wandwright.item;

import java.util.List;

import com.mohgworks.wandwright.spell.Reactions;
import com.mohgworks.wandwright.spell.Spell;
import com.mohgworks.wandwright.spell.Spells;
import net.minecraft.ChatFormatting;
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

/** A page with one spell. Bind it to a wand at the Arcane Table, or sneak + use to read it once (no wand or mana needed). */
public class SpellPageItem extends Item {
    /** NBT key of the spell id on a written page. */
    public static final String TAG_SPELL = "wandwright_spell";

    public SpellPageItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(Spell spell) {
        ItemStack stack = new ItemStack(ModItems.SPELL_PAGE);
        stack.getOrCreateTag().putString(TAG_SPELL, spell.id().toString());
        return stack;
    }

    public static @Nullable Spell spell(ItemStack stack) {
        return stack.getTag() == null ? null : Spells.get(ResourceLocation.tryParse(stack.getTag().getString(TAG_SPELL)));
    }

    @Override
    public Component getName(ItemStack stack) {
        Spell spell = spell(stack);
        if (spell == null) return super.getName(stack);
        return Component.translatable("item.wandwright.spell_page.named", spell.displayName()).withStyle(spell.tier().format);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Spell spell = spell(stack);
        if (spell == null || !player.isShiftKeyDown()) return InteractionResultHolder.pass(stack);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer caster) {
            if (Spells.isDisabled(spell) || !spell.action().cast(serverLevel, caster)) return InteractionResultHolder.fail(stack);
            if (!caster.getAbilities().instabuild) stack.shrink(1);
            Reactions.award(caster, "first_spell", "done");
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> builder, TooltipFlag flag) {
        Spell spell = spell(stack);
        if (spell == null) return;
        builder.add(spell.school().displayName().copy().append(Component.literal(" · ").withStyle(ChatFormatting.DARK_GRAY)).append(spell.tier().displayName()));
        builder.add(spell.description().copy().withStyle(ChatFormatting.GRAY));
        builder.add(Component.translatable("wandwright.page.cost", spell.mana(), spell.cooldownTicks() / 20.0F).withStyle(ChatFormatting.DARK_GRAY));
        builder.add(Component.translatable("wandwright.page.hint").withStyle(ChatFormatting.DARK_GRAY));
    }
}
