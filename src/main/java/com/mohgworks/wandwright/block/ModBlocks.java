package com.mohgworks.wandwright.block;

import com.mohgworks.wandwright.Wandwright;
import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.RegisterEvent;

public final class ModBlocks {
    public static Block ARCANE_TABLE;
    public static Block CONJURED_ICE;

    private ModBlocks() {}

    public static void register(RegisterEvent.RegisterHelper<Block> helper) {
        ARCANE_TABLE = register(helper, "arcane_table", ArcaneTableBlock::new, BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE).strength(2.5F).sound(SoundType.WOOD));
        CONJURED_ICE = register(helper, "conjured_ice", ConjuredIceBlock::new, BlockBehaviour.Properties.of()
                .mapColor(MapColor.ICE).strength(0.5F).friction(0.98F).sound(SoundType.GLASS)
                .noLootTable().pushReaction(PushReaction.DESTROY).lightLevel(state -> 4));
    }

    private static Block register(RegisterEvent.RegisterHelper<Block> helper, String name,
                                  Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        Block block = factory.apply(properties);
        helper.register(Wandwright.id(name), block);
        return block;
    }
}
