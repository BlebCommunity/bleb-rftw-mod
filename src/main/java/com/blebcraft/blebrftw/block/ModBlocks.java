package com.blebcraft.blebrftw.block;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.item.ModItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BlebRFTW.MODID);
    
    public static final DeferredBlock<Block> EXAMPLE_BLOCK =
            registerSimpleBlockWithItem("example_block", BlockBehaviour.Properties.of().mapColor(MapColor.STONE));
    
    private static DeferredBlock<Block> registerSimpleBlockWithItem(@NotNull String name, @NotNull BlockBehaviour.Properties properties) {
        var block = BLOCKS.registerSimpleBlock(name, properties);
        ModItems.ITEMS.registerSimpleBlockItem(block);
        return block;
    }
    
    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
