package com.mohgworks.wandwright.item;

import com.mohgworks.wandwright.Wandwright;
import com.mohgworks.wandwright.block.ModBlocks;
import com.mohgworks.wandwright.spell.School;
import com.mohgworks.wandwright.spell.Tier;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.RegisterEvent;

public final class ModItems {
    /** Items shown in the creative tab, in order (spell pages are added after these). */
    public static final List<Item> TAB = new ArrayList<>();

    /** Undyed robe color: deep violet. */
    public static final int ROBE_COLOR = 0x5B3A9E;

    /**
     * Dyeable base layer plus an undyed overlay (gold trim), like leather armor:
     * textures/models/armor/mage_layer_1.png and mage_layer_1_overlay.png.
     */
    public static final ArmorMaterial MAGE = new ArmorMaterial() {
        private static final int[] DEFENSE = {1, 2, 3, 1}; // boots, leggings, chestplate, helmet
        private static final int[] BASE_DURABILITY = {13, 15, 16, 11};

        @Override public int getDurabilityForType(ArmorItem.Type type) { return BASE_DURABILITY[type.getSlot().getIndex()] * 8; }
        @Override public int getDefenseForType(ArmorItem.Type type) { return DEFENSE[type.getSlot().getIndex()]; }
        @Override public int getEnchantmentValue() { return 25; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(ItemTags.WOOL); }
        @Override public String getName() { return Wandwright.MOD_ID + ":mage"; }
        @Override public float getToughness() { return 0.0F; }
        @Override public float getKnockbackResistance() { return 0.0F; }
    };

    public static Item APPRENTICE_WAND;
    public static Item ADEPT_WAND;
    public static Item MASTER_WAND;
    public static Item ARCHMAGE_WAND;
    public static Item SPELL_PAGE;
    public static Item ARCANE_TABLE;
    public static Item MAGE_HOOD;
    public static Item MAGE_ROBE;
    public static Item MAGE_LEGGINGS;
    public static Item MAGE_BOOTS;
    /** Projectile looks, one per school. Not in the creative tab. */
    public static final Map<School, Item> ORBS = new EnumMap<>(School.class);

    private ModItems() {}

    public static void register(RegisterEvent.RegisterHelper<Item> helper) {
        APPRENTICE_WAND = tab(helper, "apprentice_wand", new WandItem(new Item.Properties().stacksTo(1), 2, Tier.NOVICE, 1.0F));
        ADEPT_WAND = tab(helper, "adept_wand", new WandItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON), 3, Tier.ADEPT, 0.9F));
        MASTER_WAND = tab(helper, "master_wand", new WandItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 4, Tier.MASTER, 0.8F));
        ARCHMAGE_WAND = tab(helper, "archmage_wand",
                new WandItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant(), 6, Tier.MASTER, 0.7F));
        ARCANE_TABLE = tab(helper, "arcane_table", new BlockItem(ModBlocks.ARCANE_TABLE, new Item.Properties()));
        MAGE_HOOD = tab(helper, "mage_hood", robe(ArmorItem.Type.HELMET, 15));
        MAGE_ROBE = tab(helper, "mage_robe", robe(ArmorItem.Type.CHESTPLATE, 25));
        MAGE_LEGGINGS = tab(helper, "mage_leggings", robe(ArmorItem.Type.LEGGINGS, 20));
        MAGE_BOOTS = tab(helper, "mage_boots", robe(ArmorItem.Type.BOOTS, 10));
        SPELL_PAGE = register(helper, "spell_page", new SpellPageItem(new Item.Properties().stacksTo(16)));
        for (School school : School.values()) {
            ORBS.put(school, register(helper, school.key() + "_orb", new Item(new Item.Properties())));
        }
    }

    private static Item robe(ArmorItem.Type type, int mana) {
        return new RobeItem(MAGE, type, new Item.Properties(), new RobeBonus(mana, 10));
    }

    private static Item tab(RegisterEvent.RegisterHelper<Item> helper, String name, Item item) {
        register(helper, name, item);
        TAB.add(item);
        return item;
    }

    private static Item register(RegisterEvent.RegisterHelper<Item> helper, String name, Item item) {
        helper.register(Wandwright.id(name), item);
        return item;
    }
}
