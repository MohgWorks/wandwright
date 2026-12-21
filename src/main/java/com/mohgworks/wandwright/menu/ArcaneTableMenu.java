package com.mohgworks.wandwright.menu;

import com.mohgworks.wandwright.block.ModBlocks;
import com.mohgworks.wandwright.item.ModItems;
import com.mohgworks.wandwright.item.SpellPageItem;
import com.mohgworks.wandwright.item.WandItem;
import com.mohgworks.wandwright.item.WandSpells;
import com.mohgworks.wandwright.spell.Spell;
import com.mohgworks.wandwright.spell.Spells;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Three inputs and a result, like the smithing table.
 * <ul>
 *   <li>Write: paper + lapis + reagent = spell page (costs XP levels by tier)</li>
 *   <li>Bind: wand + spell page = wand with the spell added</li>
 *   <li>Wipe: wand + paper = wand without its selected spell</li>
 *   <li>Upgrade: wand + metal + gem = next wand tier, spells kept</li>
 * </ul>
 */
public class ArcaneTableMenu extends ItemCombinerMenu {
    public static final int NONE = 0, WRITE = 1, BIND = 2, WIPE = 3, UPGRADE = 4;
    /** Why there is no result (shown in the screen). */
    public static final int ERR_NONE = 0, ERR_FULL = 1, ERR_TIER = 2, ERR_ALREADY = 3, ERR_EMPTY = 4;

    private final DataSlot cost = DataSlot.standalone();
    private final DataSlot mode = DataSlot.standalone();
    private final DataSlot error = DataSlot.standalone();
    /** How many of the slot 1 item the current result uses up. */
    private int secondCount = 1;

    public ArcaneTableMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public ArcaneTableMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.ARCANE_TABLE, id, inventory, access);
        this.addDataSlot(cost);
        this.addDataSlot(mode);
        this.addDataSlot(error);
    }

    public int getCost() {
        return cost.get();
    }

    public int getMode() {
        return mode.get();
    }

    public int getError() {
        return error.get();
    }

    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(0, 27, 47, stack -> stack.getItem() instanceof WandItem || stack.is(Items.PAPER))
                .withSlot(1, 76, 47, stack -> true)
                .withSlot(2, 100, 47, stack -> true)
                .withResultSlot(3, 145, 47)
                .build();
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(ModBlocks.ARCANE_TABLE);
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasItem) {
        return hasItem && (player.getAbilities().instabuild || player.experienceLevel >= cost.get());
    }

    @Override
    protected void onTake(Player player, ItemStack carried) {
        if (!player.getAbilities().instabuild) player.giveExperienceLevels(-cost.get());
        int used = secondCount;
        int m = mode.get();
        shrink(0, 1);
        shrink(1, used);
        if (m == WRITE || m == UPGRADE) shrink(2, 1);
        cost.set(0);
        access.execute((level, pos) -> level.playSound(null, pos,
                m == UPGRADE ? SoundEvents.SMITHING_TABLE_USE : SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F));
        createResult();
    }

    private void shrink(int slot, int count) {
        ItemStack stack = inputSlots.getItem(slot);
        if (!stack.isEmpty()) {
            stack.shrink(count);
            inputSlots.setItem(slot, stack);
        }
    }

    @Override
    public void createResult() {
        ItemStack a = inputSlots.getItem(0);
        ItemStack b = inputSlots.getItem(1);
        ItemStack c = inputSlots.getItem(2);
        ItemStack result = ItemStack.EMPTY;
        int newCost = 0;
        int newMode = NONE;
        int newError = ERR_NONE;
        secondCount = 1;

        if (a.is(Items.PAPER) && b.is(Items.LAPIS_LAZULI) && !c.isEmpty()) {
            Spell spell = Spells.forReagent(c);
            if (spell != null) {
                result = SpellPageItem.of(spell);
                newCost = spell.tier().writeCost;
                newMode = WRITE;
            }
        } else if (a.getItem() instanceof WandItem wand && b.is(ModItems.SPELL_PAGE) && c.isEmpty()) {
            Spell spell = SpellPageItem.spell(b);
            if (spell != null) {
                var reason = wand.cannotHold(a, spell);
                if (reason == null) {
                    result = a.copyWithCount(1);
                    WandItem.setSpells(result, WandItem.spells(a).add(spell));
                    newMode = BIND;
                } else {
                    WandSpells current = WandItem.spells(a);
                    newError = current.contains(spell) ? ERR_ALREADY : current.spells().size() >= wand.slots ? ERR_FULL : ERR_TIER;
                }
            }
        } else if (a.getItem() instanceof WandItem && b.is(Items.PAPER) && c.isEmpty()) {
            WandSpells current = WandItem.spells(a);
            if (current.spells().isEmpty()) {
                newError = ERR_EMPTY;
            } else {
                result = a.copyWithCount(1);
                WandItem.setSpells(result, current.removeSelected());
                newMode = WIPE;
            }
        } else if (a.getItem() instanceof WandItem) {
            Item next = null;
            int need = 1;
            if (a.is(ModItems.APPRENTICE_WAND) && b.is(Items.COPPER_INGOT) && c.is(Items.AMETHYST_BLOCK)) {
                next = ModItems.ADEPT_WAND;
                need = 2;
                newCost = 5;
            } else if (a.is(ModItems.ADEPT_WAND) && b.is(Items.GOLD_INGOT) && c.is(Items.DIAMOND)) {
                next = ModItems.MASTER_WAND;
                need = 2;
                newCost = 10;
            } else if (a.is(ModItems.MASTER_WAND) && b.is(Items.NETHERITE_INGOT) && c.is(Items.ECHO_SHARD)) {
                next = ModItems.ARCHMAGE_WAND;
                newCost = 20;
            }
            if (next != null && b.getCount() >= need) {
                result = new ItemStack(next);
                if (a.getTag() != null) result.setTag(a.getTag().copy());
                WandItem.setSpells(result, WandItem.spells(a));
                secondCount = need;
                newMode = UPGRADE;
            } else {
                newCost = 0;
            }
        }

        resultSlots.setItem(0, result);
        cost.set(newCost);
        mode.set(newMode);
        error.set(newError);
        broadcastChanges();
    }
}
