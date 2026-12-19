package com.blebcraft.blebrftw.game.wool;

import com.blebcraft.blebrftw.game.GameManager;
import com.blebcraft.blebrftw.game.GameState;
import com.blebcraft.blebrftw.game.RftwGame;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class WoolMonument {
    private final RftwGame game;
    
    private final WoolCarryMode carryMode;
    private final ImmutableList<Wool> wools;
    private final ImmutableMap<DyeColor, Wool> woolsByColor;
    
    private WoolMonument(
            @NotNull RftwGame game,
            @NotNull WoolCarryMode carryMode,
            @NotNull ImmutableList<Wool> wools) {
        this.game = game;
        this.carryMode = carryMode;
        this.wools = ImmutableList.copyOf(wools);
        this.woolsByColor = this.wools.stream().collect(ImmutableMap.toImmutableMap(w -> w.color, w -> w));
    }
    
    // Getters
    
    @NotNull
    @Contract(value = "->new", pure = true)
    public Stream<DyeColor> getColors() {
        return wools.stream().map(w -> w.color);
    }
    
    @Contract(pure = true)
    public boolean hasColor(@NotNull DyeColor color) {
        return this.woolsByColor.containsKey(color);
    }
    
    @Contract(pure = true)
    public boolean isCarrying(@NotNull DyeColor color, @NotNull ServerPlayer player) {
        return getWool(color).carryingPlayerUuids.contains(player.getUUID());
    }
    
    @Contract(pure = true)
    public boolean isCarrying(@NotNull ServerPlayer player) {
        var playerUuid = player.getUUID();
        
        return this.wools.stream().anyMatch(w -> w.carryingPlayerUuids.contains(playerUuid));
    }
    
    @NotNull
    @Contract(pure = true)
    private Wool getWool(@NotNull DyeColor color) {
        var wool = woolsByColor.get(color);
        if (wool == null) {
            throw new IllegalArgumentException("Unknown wool color %s.".formatted(color));
        }
        
        return wool;
    }
    
    // Modifiers
    
    public boolean enable(@NotNull DyeColor color) {
        var wool = getWool(color);
        
        if (wool.state == WoolState.DISABLED) {
            wool.state = WoolState.LOCKED;
            game.setDirty();
            return true;
        }
        
        return false;
    }
    
    public void enableAll() {
        if (wools.stream().noneMatch(w -> w.state == WoolState.DISABLED)) {
            return;
        }
        
        wools.stream().filter(w -> w.state == WoolState.DISABLED).forEach(w -> w.state = WoolState.LOCKED);
        game.setDirty();
    }
    
    public boolean disable(@NotNull DyeColor color) {
        var wool = getWool(color);
        
        if (wool.state == WoolState.DISABLED) {
            return false;
        }
        
        wool.state = WoolState.DISABLED;
        wool.unlockedPlayerUuid = null;
        wool.carryingPlayerUuids.clear();
        wool.submittedPlayerUuid = null;
        game.setDirty();
        
        return true;
    }
    
    public boolean unlock(@NotNull DyeColor color, @NotNull ServerPlayer player) {
        var playerUuid = player.getUUID();
        var wool = getWool(color);
        
        if (wool.state != WoolState.LOCKED) {
            return false;
        }
        
        wool.state = WoolState.AVAILABLE;
        wool.unlockedPlayerUuid = playerUuid;
        game.setDirty();
        return true;
    }
    
    public boolean pickup(@NotNull DyeColor color, @NotNull ServerPlayer player) {
        var playerUuid = player.getUUID();
        var wool = getWool(color);
        
        switch (wool.state) {
            case DISABLED, LOCKED, SUBMITTED -> {
                return false;
            }
            case AVAILABLE, CARRIED, DROPPED -> {
                if (carryMode.singleCarrier) {
                    if (wool.carryingPlayerUuids.contains(playerUuid)) {
                        return true;
                    } else if (!wool.carryingPlayerUuids.isEmpty()) {
                        return false;
                    }
                }
                
                if (!wool.carryingPlayerUuids.add(playerUuid)) {
                    return true;
                }
                
                wool.state = WoolState.CARRIED;
                game.setDirty();
                return true;
            }
            default -> throw new IllegalStateException();
        }
    }
    
    public boolean transfer(@NotNull DyeColor color, @NotNull ServerPlayer fromPlayer, @NotNull ServerPlayer toPlayer) {
        var fromPlayerUuid = fromPlayer.getUUID();
        var toPlayerUuid = toPlayer.getUUID();
        var wool = getWool(color);
        
        if (wool.state != WoolState.CARRIED) {
            return false;
        }
        
        if (fromPlayerUuid.equals(toPlayerUuid)) {
            return wool.carryingPlayerUuids.contains(fromPlayerUuid);
        }
        
        if (!wool.carryingPlayerUuids.remove(fromPlayerUuid)) {
            return false;
        }
        
        wool.carryingPlayerUuids.add(toPlayerUuid);
        game.setDirty();
        return true;
    }
    
    public boolean drop(@NotNull DyeColor color, @NotNull ServerPlayer player) {
        var playerUuid = player.getUUID();
        var wool = getWool(color);
        
        switch (wool.state) {
            case DISABLED, LOCKED, SUBMITTED -> {
                return false;
            }
            case AVAILABLE, CARRIED, DROPPED -> {
                if (!wool.carryingPlayerUuids.remove(playerUuid)) {
                    return false;
                }
                
                if (wool.carryingPlayerUuids.isEmpty()) {
                    wool.state = carryMode.stateOnNoCarriers;
                }
                game.setDirty();
                return true;
            }
            default -> throw new IllegalStateException();
        }
    }
    
    public boolean respawn(@NotNull DyeColor color) {
        var wool = getWool(color);
        
        switch (wool.state) {
            case DISABLED, LOCKED, SUBMITTED -> {
                return false;
            }
            case AVAILABLE -> {
                return true;
            }
            case CARRIED, DROPPED -> {
                wool.carryingPlayerUuids.clear();
                wool.state = WoolState.AVAILABLE;
                game.setDirty();
                return true;
            }
            default -> throw new IllegalStateException();
        }
    }
    
    public boolean submit(@NotNull DyeColor color, @NotNull ServerPlayer player) {
        var playerUuid = player.getUUID();
        var wool = getWool(color);
        
        switch (wool.state) {
            case DISABLED, LOCKED, SUBMITTED -> {
                return false;
            }
            case AVAILABLE, CARRIED, DROPPED -> {
                wool.state = WoolState.SUBMITTED;
                wool.carryingPlayerUuids.clear();
                wool.submittedPlayerUuid = playerUuid;
                game.setDirty();
                return true;
            }
            default -> throw new IllegalStateException();
        }
    }
    
    // NBT
    
    @NotNull
    @Contract("_,_,_->new")
    public static WoolMonument load(CompoundTag tag, HolderLookup.Provider provider, RftwGame game) {
        var carryMode = WoolCarryMode.valueOf(tag.getString("CarryMode"));
        
        var wools = tag.getList("Wools", ListTag.TAG_COMPOUND)
                       .stream().map(t -> Wool.load((CompoundTag) t)).collect(ImmutableList.toImmutableList());
        
        return new WoolMonument(game, carryMode, wools);
    }
    
    @NotNull
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putString("CarryMode", this.carryMode.name());
        
        var woolsTag = new ListTag();
        for (var wool : this.wools) {
            woolsTag.add(wool.save());
        }
        
        tag.put("Wools", woolsTag);
        
        return tag;
    }
    
    private static final class Wool {
        public final DyeColor color;
        public final GlobalPos spawnPos;
        public final GlobalPos monumentPos;
        
        public @NotNull WoolState state = WoolState.DISABLED;
        public @Nullable UUID unlockedPlayerUuid;
        public final @NotNull Set<UUID> carryingPlayerUuids = new HashSet<>();
        public @Nullable UUID submittedPlayerUuid;
        
        public Wool(@NotNull DyeColor color, @NotNull GlobalPos spawnPos, @NotNull GlobalPos monumentPos) {
            this.color = color;
            this.spawnPos = spawnPos;
            this.monumentPos = monumentPos;
        }
        
        @NotNull
        @Contract(value = "_->new", pure = true)
        public static Wool load(@NotNull CompoundTag tag) {
            var color = DyeColor.valueOf(tag.getString("Color"));
            var spawnPos = GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get("SpawnPos")).getOrThrow();
            var monumentPos = GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get("MonumentPos")).getOrThrow();
            
            var wool = new Wool(color, spawnPos, monumentPos);
            wool.state = WoolState.valueOf(tag.getString("State"));
            
            var playersTag = tag.getCompound("Players");
            wool.unlockedPlayerUuid = playersTag.contains("Unlocked") ? playersTag.getUUID("Unlocked") : null;
            if (playersTag.contains("Carrying")) {
                var carryingPlayerUuids = playersTag.getList("Carrying", ListTag.TAG_INT_ARRAY)
                                               .stream()
                                               .map(NbtUtils::loadUUID)
                                               .toList();
                wool.carryingPlayerUuids.addAll(carryingPlayerUuids);
            }
            wool.submittedPlayerUuid = playersTag.contains("Submitted") ? playersTag.getUUID("Submitted") : null;
            
            return wool;
        }
        
        @NotNull
        @Contract(value = "->new", pure = true)
        public CompoundTag save() {
            var tag = new CompoundTag();
            tag.putString("Color", this.color.name());
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, this.spawnPos).ifSuccess(t -> tag.put("SpawnPos", t));
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, this.monumentPos).ifSuccess(t -> tag.put("MonumentPos", t));
            tag.putString("State", this.state.name());
            
            var playersTag = new CompoundTag();
            if (this.unlockedPlayerUuid != null) {
                playersTag.putUUID("Unlocked", this.unlockedPlayerUuid);
            }
            if (!this.carryingPlayerUuids.isEmpty()) {
                var carryingPlayersTag = new ListTag();
                this.carryingPlayerUuids.forEach(u -> carryingPlayersTag.add(NbtUtils.createUUID(u)));
                playersTag.put("Carrying", carryingPlayersTag);
            }
            if (this.submittedPlayerUuid != null) {
                playersTag.putUUID("Submitted", this.submittedPlayerUuid);
            }
            
            tag.put("Players", playersTag);
            return tag;
        }
    }
    
    private enum WoolState {
        // The wool cannot be interacted with
        DISABLED,
        // The wool has not yet been reached
        LOCKED,
        // The wool has been reached and is at its spawn
        AVAILABLE,
        // The wool is being carried by at least one player
        CARRIED,
        // The wool has been dropped and is in the world
        DROPPED,
        // The wool has been submitted to the monument
        SUBMITTED,
    }
    
    public enum WoolCarryMode {
        ONE_WOOL_DROPPED(true, WoolState.DROPPED),
        ONE_WOOL_RESPAWNS(true, WoolState.AVAILABLE),
        MANY_WOOL(false, WoolState.AVAILABLE);
        
        private final boolean singleCarrier;
        private final WoolState stateOnNoCarriers;
        
        WoolCarryMode(boolean singleCarrier, @NotNull WoolState stateOnNoCarriers) {
            this.singleCarrier = singleCarrier;
            this.stateOnNoCarriers = stateOnNoCarriers;
        }
    }
    
    // Builder
    
    public static class Builder {
        private final RftwGame game;
        
        public Builder(RftwGame game) {
            this.game = game;
        }
        
        @NotNull
        @Contract(value = "->new", pure = true)
        public WoolMonument build() {
            // TODO: Implement builder
            var exampleWool = new Wool(
                    DyeColor.RED,
                    new GlobalPos(Level.OVERWORLD, new BlockPos(0, 60, 0)),
                    new GlobalPos(Level.OVERWORLD, new BlockPos(15, 60, 15)));
            
            return new WoolMonument(game, WoolCarryMode.ONE_WOOL_RESPAWNS, ImmutableList.of(exampleWool));
        }
    }
}
