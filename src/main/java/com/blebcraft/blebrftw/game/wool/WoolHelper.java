package com.blebcraft.blebrftw.game.wool;

import com.google.common.collect.ImmutableBiMap;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class WoolHelper {
    public static final Codec<EnumSet<DyeColor>> DYE_COLOR_SET_CODEC = Codec.INT.xmap(
            mask -> {
                var set = EnumSet.noneOf(DyeColor.class);
                
                for (var color : DyeColor.values()) {
                    if ((mask & (1 << color.getId())) != 0) {
                        set.add(color);
                    }
                }
                
                return set;
            },
            set -> {
                var mask = 0;
                
                for (DyeColor dyeColor : set) {
                    mask |= (1 << dyeColor.getId());
                }
                
                return mask;
            }
    );
    
    // TODO: Consider if we use real wool blocks, or something else
    private static final ImmutableBiMap<DyeColor, Block> colorToWoolBlock = ImmutableBiMap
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
    
    private static final ImmutableBiMap<DyeColor, Item> colorToWoolItem = ImmutableBiMap
            .<DyeColor, Item>builder()
            .put(DyeColor.WHITE, Items.WHITE_WOOL)
            .put(DyeColor.ORANGE, Items.ORANGE_WOOL)
            .put(DyeColor.MAGENTA, Items.MAGENTA_WOOL)
            .put(DyeColor.LIGHT_BLUE, Items.LIGHT_BLUE_WOOL)
            .put(DyeColor.YELLOW, Items.YELLOW_WOOL)
            .put(DyeColor.LIME, Items.LIME_WOOL)
            .put(DyeColor.PINK, Items.PINK_WOOL)
            .put(DyeColor.GRAY, Items.GRAY_WOOL)
            .put(DyeColor.LIGHT_GRAY, Items.LIGHT_GRAY_WOOL)
            .put(DyeColor.CYAN, Items.CYAN_WOOL)
            .put(DyeColor.PURPLE, Items.PURPLE_WOOL)
            .put(DyeColor.BLUE, Items.BLUE_WOOL)
            .put(DyeColor.BROWN, Items.BROWN_WOOL)
            .put(DyeColor.GREEN, Items.GREEN_WOOL)
            .put(DyeColor.RED, Items.RED_WOOL)
            .put(DyeColor.BLACK, Items.BLACK_WOOL)
            .build();
    
    @NotNull
    @Contract(pure = true)
    public static Block getWoolBlock(@NotNull DyeColor color) {
        var result = colorToWoolBlock.get(color);
        if (result == null) throw new IllegalArgumentException("Unexpected dye color " + color);
        return result;
    }
    
    @NotNull
    @Contract(pure = true)
    public static Item getWoolItem(@NotNull DyeColor color) {
        var result = colorToWoolItem.get(color);
        if (result == null) throw new IllegalArgumentException("Unexpected dye color " + color);
        return result;
    }
    
    @Nullable
    @Contract(pure = true)
    public static DyeColor getWoolColor(@NotNull Block block) {
        return colorToWoolBlock.inverse().get(block);
    }
    
    @Nullable
    @Contract(pure = true)
    public static DyeColor getWoolColor(@NotNull BlockState state) {
        return colorToWoolBlock.inverse().get(state.getBlock());
    }
    
    @Nullable
    @Contract(pure = true)
    public static DyeColor getWoolColor(@NotNull Item item) {
        return colorToWoolItem.inverse().get(item);
    }
    
    @Nullable
    @Contract(pure = true)
    public static DyeColor getWoolColor(@NotNull ItemStack stack) {
        return colorToWoolItem.inverse().get(stack.getItem());
    }
    
    @Nullable
    @Contract(pure = true)
    public static DyeColor getWoolColor(@NotNull ItemEntity entity) {
        return colorToWoolItem.inverse().get(entity.getItem().getItem());
    }
    
    @Contract(pure = true)
    public static boolean isWool(@NotNull Block block) {
        return colorToWoolBlock.containsValue(block);
    }
    
    @Contract(pure = true)
    public static boolean isWool(@NotNull BlockState state) {
        return colorToWoolBlock.containsValue(state.getBlock());
    }
    
    @Contract(pure = true)
    public static boolean isWool(@NotNull Item item) {
        return colorToWoolItem.containsValue(item);
    }
    
    @Contract(pure = true)
    public static boolean isWool(@NotNull ItemStack stack) {
        return colorToWoolItem.containsValue(stack.getItem());
    }
    
    @Contract(pure = true)
    public static boolean isWool(@NotNull ItemEntity entity) {
        return colorToWoolItem.containsValue(entity.getItem().getItem());
    }
    
    @NotNull
    @Contract(pure = true)
    public static EnumSet<DyeColor> calculateHeldWool(@NotNull Player player) {
        var inv = player.getInventory();
        
        var result = EnumSet.noneOf(DyeColor.class);
        
        for (var i = 0; i < inv.getContainerSize(); i++) {
            var color = getWoolColor(inv.getItem(i));
            
            if (color != null) {
                result.add(color);
            }
        }
        
        return result;
    }
}
