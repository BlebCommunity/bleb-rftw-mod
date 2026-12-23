package com.blebcraft.blebrftw.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public abstract class WoolInventoryEvent extends Event {
    private final @NotNull ServerPlayer player;
    private final @NotNull DyeColor color;
    
    protected WoolInventoryEvent(@NotNull ServerPlayer player, @NotNull DyeColor color) {
        this.player = player;
        this.color = color;
    }
    
    @NotNull
    @Contract(pure = true)
    public ServerPlayer getPlayer() {
        return player;
    }
    
    @NotNull
    @Contract(pure = true)
    public DyeColor getColor() {
        return color;
    }
    
    public static class Gained extends WoolInventoryEvent {
        public Gained(@NotNull ServerPlayer player, @NotNull DyeColor color) {
            super(player, color);
        }
    }
    
    public static class Lost extends WoolInventoryEvent {
        public Lost(@NotNull ServerPlayer player, @NotNull DyeColor color) {
            super(player, color);
        }
    }
}
