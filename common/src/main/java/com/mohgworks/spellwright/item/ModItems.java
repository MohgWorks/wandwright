package com.mohgworks.spellwright.item;

import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.block.ModBlocks;
import com.mohgworks.spellwright.spell.School;
import com.mohgworks.spellwright.spell.Tier;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class ModItems {
    /** Items shown in the creative tab, in order (spell pages are added after these). */
    public static final List<Item> TAB = new ArrayList<>();

    public static final ResourceKey<EquipmentAsset> MAGE_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Spellwright.id("mage"));
    public static final ArmorMaterial MAGE = new ArmorMaterial(8, defense(1, 2, 3, 1), 25,
            SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, ItemTags.WOOL, MAGE_ASSET);
    /** Undyed robe color: deep violet. */
    public static final int ROBE_COLOR = 0x5B3A9E;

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

    public static void register() {
        APPRENTICE_WAND = tab("apprentice_wand", p -> new WandItem(p, 2, Tier.NOVICE, 1.0F), new Item.Properties().stacksTo(1));
        ADEPT_WAND = tab("adept_wand", p -> new WandItem(p, 3, Tier.ADEPT, 0.9F), new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
        MASTER_WAND = tab("master_wand", p -> new WandItem(p, 4, Tier.MASTER, 0.8F), new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
        ARCHMAGE_WAND = tab("archmage_wand", p -> new WandItem(p, 6, Tier.MASTER, 0.7F),
                new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
        ARCANE_TABLE = tab("arcane_table", p -> new BlockItem(ModBlocks.ARCANE_TABLE, p), new Item.Properties().useBlockDescriptionPrefix());
        MAGE_HOOD = robe("mage_hood", ArmorType.HELMET, 15);
        MAGE_ROBE = robe("mage_robe", ArmorType.CHESTPLATE, 25);
        MAGE_LEGGINGS = robe("mage_leggings", ArmorType.LEGGINGS, 20);
        MAGE_BOOTS = robe("mage_boots", ArmorType.BOOTS, 10);
        SPELL_PAGE = register("spell_page", SpellPageItem::new, new Item.Properties().stacksTo(16));
        for (School school : School.values()) {
            ORBS.put(school, register(school.key() + "_orb", Item::new, new Item.Properties()));
        }
    }

    private static Item robe(String name, ArmorType type, int mana) {
        return tab(name, RobeItem::new, new Item.Properties().humanoidArmor(MAGE, type)
                .component(ModComponents.ROBE_BONUS, new RobeBonus(mana, 10))
                .component(net.minecraft.core.component.DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(ROBE_COLOR)));
    }

    private static Map<ArmorType, Integer> defense(int boots, int legs, int chest, int helmet) {
        Map<ArmorType, Integer> map = new EnumMap<>(ArmorType.class);
        map.put(ArmorType.BOOTS, boots);
        map.put(ArmorType.LEGGINGS, legs);
        map.put(ArmorType.CHESTPLATE, chest);
        map.put(ArmorType.HELMET, helmet);
        map.put(ArmorType.BODY, chest);
        return map;
    }

    private static Item tab(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        Item item = register(name, factory, properties);
        TAB.add(item);
        return item;
    }

    private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Spellwright.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }
}
