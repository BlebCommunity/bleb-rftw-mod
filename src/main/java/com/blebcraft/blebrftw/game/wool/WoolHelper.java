package com.blebcraft.blebrftw.game.wool;

import com.google.common.collect.ImmutableBiMap;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WoolHelper {
    
    // TODO: Consider if we use real wool blocks, or something else
    private static final ImmutableBiMap<DyeColor, Block> colorToWool = ImmutableBiMap
            .<DyeColor, Block>builder()
            .put(DyeColor.WHITE, Blocks.WHITE_WOOL)
            .put(DyeColor.ORANGE, Blocks.ORANGE_WOOL)
            .put(DyeColor.MAGENTA, Blocks.MAGENTA_WOOL)
            .put(DyeColor.LIGHT_BLUE, Blocks.LIGHT_BLUE_WOOL)
            .put(DyeColor.YELLOW, Blocks.YELLOW_WOOL)
            .put(DyeColor.LIME, Blocks.LIME_WOOL)
            .put(DyeColor.PINK, Blocks.PINK_WOOL)
            .put(DyeColor.GRAY, Blocks.GRAY_WOOL)
            .put(DyeColor.LIGHT_GRAY, Blocks.LIGHT_GRAY_WOOL)
            .put(DyeColor.CYAN, Blocks.CYAN_WOOL)
            .put(DyeColor.PURPLE, Blocks.PURPLE_WOOL)
            .put(DyeColor.BLUE, Blocks.BLUE_WOOL)
            .put(DyeColor.BROWN, Blocks.BROWN_WOOL)
            .put(DyeColor.GREEN, Blocks.GREEN_WOOL)
            .put(DyeColor.RED, Blocks.RED_WOOL)
            .put(DyeColor.BLACK, Blocks.BLACK_WOOL)
            .build();
    
    @NotNull
    @Contract(pure = true)
    public static Block getWoolBlock(@NotNull DyeColor color) {
        var result = colorToWool.get(color);
        if (result == null) throw new IllegalArgumentException("Unexpected dye color " + color);
        return result;
    }
    
    @Nullable
    @Contract(pure = true)
    public static DyeColor getWoolColor(@NotNull Block block) {
        return colorToWool.inverse().get(block);
    }
    
    @Nullable
    @Contract(pure = true)
    public static DyeColor getWoolColor(@NotNull BlockState state) {
        return getWoolColor(state.getBlock());
    }
}
