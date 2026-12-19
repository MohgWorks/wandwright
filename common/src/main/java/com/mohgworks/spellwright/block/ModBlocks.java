package com.mohgworks.spellwright.block;

import com.mohgworks.spellwright.Spellwright;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    public static Block ARCANE_TABLE;
    public static Block CONJURED_ICE;

    private ModBlocks() {}

    public static void register() {
        ARCANE_TABLE = register("arcane_table", ArcaneTableBlock::new, BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE).strength(2.5F).sound(BlockSoundSets.WOOD));
        CONJURED_ICE = register("conjured_ice", ConjuredIceBlock::new, BlockBehaviour.Properties.of()
                .mapColor(MapColor.ICE).strength(0.5F).friction(0.98F).sound(BlockSoundSets.GLASS)
                .noLootTable().pushReaction(PushReaction.POPPED).lightLevel(state -> 4));
    }

    private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Spellwright.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }
}
