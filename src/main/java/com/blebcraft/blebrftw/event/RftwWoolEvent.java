package com.blebcraft.blebrftw.event;

import com.blebcraft.blebrftw.game.RftwGame;
import com.blebcraft.blebrftw.game.RftwRegistries;
import com.blebcraft.blebrftw.game.wool.WoolMonument;
import com.blebcraft.blebrftw.game.wool.WoolRule;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public abstract class RftwWoolEvent extends RftwGameEvent {
    private final @NotNull WoolMonument woolMonument;
    private final @NotNull DyeColor color;
    
    protected RftwWoolEvent(@NotNull RftwGame game, @NotNull WoolMonument woolMonument, @NotNull DyeColor color) {
        super(game);
        this.woolMonument = woolMonument;
        this.color = color;
    }
    
    @NotNull
    @Contract(pure = true)
    public WoolMonument getWoolMonument() {
        return this.woolMonument;
    }
    
    @NotNull
    @Contract(pure = true)
    public DyeColor getColor() {
        return this.color;
    }
    
    @NotNull
    @Contract(pure = true)
    public WoolRule getWoolRule() {
        return this.getGame().options().woolRule();
    }
    
    @Contract(pure = true)
    public boolean isFor(@NotNull DeferredHolder<WoolRule, WoolRule> rule) {
        return rule.getId().equals(RftwRegistries.WOOL_RULE_REGISTRY.getKeyOrNull(getWoolRule()));
    }
    
    public static class Enabled extends RftwWoolEvent {
        public Enabled(@NotNull RftwGame game, @NotNull WoolMonument woolMonument, @NotNull DyeColor color) {
            super(game, woolMonument, color);
        }
    }
    
    public static class Disabled extends RftwWoolEvent {
        public Disabled(@NotNull RftwGame game, @NotNull WoolMonument woolMonument, @NotNull DyeColor color) {
            super(game, woolMonument, color);
        }
    }
    
    public static class Unlocked extends RftwWoolEvent {
        private final @NotNull ServerPlayer player;
        
        public Unlocked(@NotNull RftwGame game, @NotNull WoolMonument woolMonument, @NotNull DyeColor color,
                           @NotNull ServerPlayer player) {
            super(game, woolMonument, color);
            this.player = player;
        }
        
        @NotNull
        @Contract(pure = true)
        public ServerPlayer getPlayer() {
            return player;
        }
    }
    
    public static class PickedUp extends RftwWoolEvent {
        private final @NotNull ServerPlayer player;
        
        public PickedUp(@NotNull RftwGame game, @NotNull WoolMonument woolMonument, @NotNull DyeColor color,
                           @NotNull ServerPlayer player) {
            super(game, woolMonument, color);
            this.player = player;
        }
        
        @NotNull
        @Contract(pure = true)
        public ServerPlayer getPlayer() {
            return player;
        }
    }
    
    public static class Transferred extends RftwWoolEvent {
        private final @NotNull ServerPlayer player;
        private final @NotNull ServerPlayer originalPlayer;
        
        public Transferred(@NotNull RftwGame game, @NotNull WoolMonument woolMonument, @NotNull DyeColor color,
                              @NotNull ServerPlayer player, @NotNull ServerPlayer originalPlayer) {
            super(game, woolMonument, color);
            this.player = player;
            this.originalPlayer = originalPlayer;
        }
        
        @NotNull
        @Contract(pure = true)
        public ServerPlayer getPlayer() {
            return player;
        }
        
        @NotNull
        @Contract(pure = true)
        public ServerPlayer getOriginalPlayer() {
            return originalPlayer;
        }
    }
    
    public static class Dropped extends RftwWoolEvent {
        private final @NotNull ServerPlayer player;
        
        public Dropped(@NotNull RftwGame game, @NotNull WoolMonument woolMonument, @NotNull DyeColor color,
                          @NotNull ServerPlayer player) {
            super(game, woolMonument, color);
            this.player = player;
        }
        
        @NotNull
        @Contract(pure = true)
        public ServerPlayer getPlayer() {
            return player;
        }
    }
    
    public static class Respawned extends RftwWoolEvent {
        public Respawned(@NotNull RftwGame game, @NotNull WoolMonument woolMonument, @NotNull DyeColor color) {
            super(game, woolMonument, color);
        }
    }
    
    public static class Submitted extends RftwWoolEvent {
        private final @NotNull ServerPlayer player;
        
        public Submitted(@NotNull RftwGame game, @NotNull WoolMonument woolMonument, @NotNull DyeColor color,
                            @NotNull ServerPlayer player) {
            super(game, woolMonument, color);
            this.player = player;
        }
        
        @NotNull
        @Contract(pure = true)
        public ServerPlayer getPlayer() {
            return player;
        }
    }
}
