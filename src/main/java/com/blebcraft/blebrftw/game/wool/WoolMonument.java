package com.blebcraft.blebrftw.game.wool;

import com.blebcraft.blebrftw.event.RftwWoolEvent;
import com.blebcraft.blebrftw.game.RftwGame;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;

public final class WoolMonument {
    private final RftwGame game;
    
    private final ImmutableList<Wool> wools;
    private final ImmutableMap<DyeColor, Wool> woolsByColor;
    private final ImmutableMap<GlobalPos, Wool> woolsBySpawnPos;
    private final ImmutableMap<GlobalPos, Wool> woolsByMonumentPos;
    
    private WoolMonument(
            @NotNull RftwGame game,
            @NotNull ImmutableList<Wool> wools) {
        this.game = game;
        this.wools = ImmutableList.copyOf(wools);
        this.woolsByColor = this.wools.stream().collect(ImmutableMap.toImmutableMap(w -> w.color, Function.identity()));
        this.woolsBySpawnPos = this.wools.stream().collect(ImmutableMap.toImmutableMap(w -> w.spawnPos, Function.identity()));
        this.woolsByMonumentPos = this.wools.stream().collect(ImmutableMap.toImmutableMap(w -> w.monumentPos, Function.identity()));
    }
    
    // Getters
    
    @NotNull
    @Contract(pure = true)
    public Stream<DyeColor> getColors() {
        return wools.stream().map(w -> w.color);
    }
    
    @NotNull
    @Contract(pure = true)
    public Stream<DyeColor> getEnabledColors() {
        return wools.stream().filter(w -> w.state != WoolState.DISABLED).map(w -> w.color);
    }
    
    /**
     * @return if color is recognized
     */
    @Contract(pure = true)
    public boolean hasColor(@NotNull DyeColor color) {
        return this.woolsByColor.containsKey(color);
    }
    
    @Contract(pure = true)
    public boolean isEnabled(@NotNull DyeColor color) {
        var wool = this.woolsByColor.get(color);
        return wool != null && wool.state != WoolState.DISABLED;
    }
    
    @Contract(pure = true)
    public boolean isAvailableForPickup(@NotNull DyeColor color, @NotNull ServerPlayer player) {
        var wool = this.woolsByColor.get(color);
        if (wool == null) return false;
        
        return switch (wool.state) {
            case AVAILABLE, DROPPED -> true;
            case CARRIED -> !game.options().woolRule().mode().singleCarrier ||
                    wool.carryingPlayerUuids.contains(player.getUUID());
            default -> false;
        };
    }
    
    @NotNull
    public Component describeState(@NotNull DyeColor color) {
        var wool = getWool(color);
        
        return switch (wool.state) {
            case DISABLED -> Component.literal("Disabled").withStyle(ChatFormatting.DARK_RED);
            case LOCKED -> Component.literal("Locked").withStyle(ChatFormatting.RED);
            case AVAILABLE -> Component.literal("Available").withStyle(ChatFormatting.WHITE);
            case CARRIED -> Component.literal("Carried").withStyle(ChatFormatting.YELLOW);
            case DROPPED -> Component.literal("Dropped").withStyle(ChatFormatting.GRAY);
            case SUBMITTED -> Component.literal("Submitted").withStyle(ChatFormatting.GREEN);
        };
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
    @Contract(pure = true)
    public boolean isCarrying(@NotNull DyeColor color, @NotNull ServerPlayer player) {
        return getWool(color).carryingPlayerUuids.contains(player.getUUID());
    }
    
    @Contract(pure = true)
    public boolean isCarrying(@NotNull ServerPlayer player) {
        var playerUuid = player.getUUID();
        
        return this.wools.stream().anyMatch(w -> w.carryingPlayerUuids.contains(playerUuid));
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
    @NotNull
    @Contract(pure = true)
    public GlobalPos getSpawnPos(@NotNull DyeColor color) {
        return getWool(color).spawnPos;
    }
    
    @Nullable
    @Contract(pure = true)
    public DyeColor getColorAtSpawnPos(@NotNull GlobalPos pos) {
        var wool = this.woolsBySpawnPos.get(pos);
        return wool == null ? null : wool.color;
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
    @NotNull
    @Contract(pure = true)
    public GlobalPos getMonumentPos(@NotNull DyeColor color) {
        return getWool(color).monumentPos;
    }
    
    @Nullable
    @Contract(pure = true)
    public DyeColor getColorAtMonumentPos(@NotNull GlobalPos pos) {
        var wool = this.woolsByMonumentPos.get(pos);
        return wool == null ? null : wool.color;
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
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
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
    public boolean enable(@NotNull DyeColor color) {
        var wool = getWool(color);
        
        if (wool.state == WoolState.DISABLED) {
            wool.state = WoolState.LOCKED;
            
            game.setDirty();
            NeoForge.EVENT_BUS.post(new RftwWoolEvent.Enabled(this.game, this, wool.color));
            return true;
        }
        
        return false;
    }
    
    public void enableAll() {
        if (wools.stream().noneMatch(w -> w.state == WoolState.DISABLED)) {
            return;
        }
        
        var disabledWools = wools.stream().filter(w -> w.state == WoolState.DISABLED).toList();
        disabledWools.forEach(w -> w.state = WoolState.LOCKED);
        
        game.setDirty();
        disabledWools.forEach(w -> NeoForge.EVENT_BUS.post(new RftwWoolEvent.Enabled(this.game, this, w.color)));
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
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
        NeoForge.EVENT_BUS.post(new RftwWoolEvent.Disabled(this.game, this, wool.color));
        return true;
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
    public boolean unlock(@NotNull DyeColor color, @NotNull ServerPlayer player) {
        var playerUuid = player.getUUID();
        var wool = getWool(color);
        
        if (wool.state != WoolState.LOCKED) {
            return false;
        }
        
        wool.state = WoolState.AVAILABLE;
        wool.unlockedPlayerUuid = playerUuid;
        
        game.setDirty();
        NeoForge.EVENT_BUS.post(new RftwWoolEvent.Unlocked(this.game, this, wool.color, player));
        return true;
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
    public boolean pickup(@NotNull DyeColor color, @NotNull ServerPlayer player) {
        var playerUuid = player.getUUID();
        var wool = getWool(color);
        
        switch (wool.state) {
            case DISABLED, LOCKED, SUBMITTED -> {
                return false;
            }
            case AVAILABLE, CARRIED, DROPPED -> {
                if (this.game.options().woolRule().mode().singleCarrier) {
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
                NeoForge.EVENT_BUS.post(new RftwWoolEvent.PickedUp(this.game, this, wool.color, player));
                return true;
            }
            default -> throw new IllegalStateException();
        }
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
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
        NeoForge.EVENT_BUS.post(new RftwWoolEvent.Transferred(this.game, this, wool.color, toPlayer, fromPlayer));
        return true;
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
    public boolean drop(@NotNull DyeColor color, @NotNull ServerPlayer player) {
        var wool = getWool(color);
        
        return drop(wool, player);
    }
    
    public boolean dropAll(@NotNull ServerPlayer player) {
        return wools.stream().map(w -> drop(w, player)).reduce(false, Boolean::logicalOr);
    }
    
    private boolean drop(@NotNull Wool wool, @NotNull ServerPlayer player) {
        var playerUuid = player.getUUID();
        
        switch (wool.state) {
            case DISABLED, LOCKED, SUBMITTED -> {
                return false;
            }
            case AVAILABLE, CARRIED, DROPPED -> {
                if (!wool.carryingPlayerUuids.remove(playerUuid)) {
                    return false;
                }
                
                if (wool.carryingPlayerUuids.isEmpty()) {
                    wool.state = this.game.options().woolRule().mode().hasDroppedState ? WoolState.DROPPED : WoolState.AVAILABLE;
                }
                
                game.setDirty();
                NeoForge.EVENT_BUS.post(new RftwWoolEvent.Dropped(this.game, this, wool.color, player));
                if (wool.state == WoolState.AVAILABLE)
                    NeoForge.EVENT_BUS.post(new RftwWoolEvent.Respawned(this.game, this, wool.color));
                return true;
            }
            default -> throw new IllegalStateException();
        }
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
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
                NeoForge.EVENT_BUS.post(new RftwWoolEvent.Respawned(this.game, this, wool.color));
                return true;
            }
            default -> throw new IllegalStateException();
        }
    }
    
    /**
     * @throws IllegalArgumentException if color is not recognized
     */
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
                NeoForge.EVENT_BUS.post(new RftwWoolEvent.Submitted(this.game, this, wool.color, player));
                return true;
            }
            default -> throw new IllegalStateException();
        }
    }
    
    // NBT
    
    @NotNull
    @Contract("_,_,_->new")
    public static WoolMonument load(CompoundTag tag, HolderLookup.Provider provider, RftwGame game) {
        var ops = RegistryOps.create(NbtOps.INSTANCE, provider);
        
        var wools = Wool.LIST_CODEC.parse(ops, tag.getList("Wools", ListTag.TAG_COMPOUND)).getOrThrow();
        
        return new WoolMonument(game, wools);
    }
    
    @NotNull
    @Contract("_,_->param1")
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        var ops = RegistryOps.create(NbtOps.INSTANCE, provider);
        
        tag.put("Wools", Wool.LIST_CODEC.encodeStart(ops, this.wools).getOrThrow());
        
        return tag;
    }
    
    private static final class Wool {
        public static final Codec<Wool> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                                DyeColor.CODEC.fieldOf("Color").forGetter(w -> w.color),
                                GlobalPos.CODEC.fieldOf("SpawnPos").forGetter(w -> w.spawnPos),
                                GlobalPos.CODEC.fieldOf("MonumentPos").forGetter(w -> w.monumentPos),
                                WoolState.CODEC.fieldOf("State").forGetter(w -> w.state),
                                UUIDUtil.CODEC.optionalFieldOf("Unlocked").forGetter(w -> Optional.ofNullable(w.unlockedPlayerUuid)),
                                UUIDUtil.CODEC_SET.fieldOf("Carrying").forGetter(w -> w.carryingPlayerUuids),
                                UUIDUtil.CODEC.optionalFieldOf("Submitted").forGetter(w -> Optional.ofNullable(w.submittedPlayerUuid)))
                        .apply(instance, Wool::new));
        
        public static final Codec<ImmutableList<Wool>> LIST_CODEC = CODEC.listOf().xmap(ImmutableList::copyOf, Function.identity());
        
        public final @NotNull DyeColor color;
        public final @NotNull GlobalPos spawnPos;
        public final @NotNull GlobalPos monumentPos;
        
        public @NotNull WoolState state;
        public @Nullable UUID unlockedPlayerUuid;
        public final @NotNull Set<UUID> carryingPlayerUuids;
        public @Nullable UUID submittedPlayerUuid;
        
        public Wool(@NotNull DyeColor color, @NotNull GlobalPos spawnPos, @NotNull GlobalPos monumentPos) {
            this.color = color;
            this.spawnPos = spawnPos;
            this.monumentPos = monumentPos;
            
            this.state = WoolState.DISABLED;
            this.carryingPlayerUuids = new HashSet<>();
        }
        
        private Wool(
                @NotNull DyeColor color,
                @NotNull GlobalPos spawnPos,
                @NotNull GlobalPos monumentPos,
                @NotNull WoolState state,
                @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
                @NotNull Optional<UUID> unlockedPlayerUuid,
                @NotNull Set<UUID> carryingPlayerUuids,
                @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
                @NotNull Optional<UUID> submittedPlayerUuid) {
            this.color = color;
            this.spawnPos = spawnPos;
            this.monumentPos = monumentPos;
            this.state = state;
            this.unlockedPlayerUuid = unlockedPlayerUuid.orElse(null);
            this.carryingPlayerUuids = carryingPlayerUuids;
            this.submittedPlayerUuid = submittedPlayerUuid.orElse(null);
        }
    }
    
    /**
     * State machine:
     * <ul>
     *   <li>{@link WoolState#DISABLED} --enable--> {@link WoolState#LOCKED} (fires Enabled)</li>
     *   <li>Any non-{@link WoolState#DISABLED} state --disable--> {@link WoolState#DISABLED} (fires Disabled)</li>
     *   <li>{@link WoolState#LOCKED} --unlock--> {@link WoolState#AVAILABLE} (fires Unlocked)</li>
     *
     *   <li>{@link WoolState#AVAILABLE}/{@link WoolState#DROPPED} --pickup--> {@link WoolState#CARRIED} (fires PickedUp when not already carrier)</li>
     *   <li>{@link WoolState#CARRIED} --pickup (not singleCarrier)--> {@link WoolState#CARRIED} (fires PickedUp when not already carrier)</li>
     *   <li>{@link WoolState#CARRIED} --pickup (singleCarrier, is carrier)--> {@link WoolState#CARRIED}</li>
     *
     *   <li>{@link WoolState#CARRIED} --transfer--> {@link WoolState#CARRIED} (fires Transferred when players are different)</li>
     *
     *   <li>{@link WoolState#CARRIED} --drop (carriers remain)--> {@link WoolState#CARRIED} (fires Dropped)</li>
     *   <li>{@link WoolState#CARRIED} --drop (none remain, not hasDroppedState)--> {@link WoolState#AVAILABLE} (fires Dropped and Respawned)</li>
     *   <li>{@link WoolState#CARRIED} --drop (none remain, hasDroppedState)--> {@link WoolState#DROPPED} (fires Dropped)</li>
     *   <li>{@link WoolState#CARRIED}/{@link WoolState#DROPPED} --respawn--> {@link WoolState#AVAILABLE} (fires Respawned)</li>
     *   <li>{@link WoolState#AVAILABLE} --respawn--> {@link WoolState#AVAILABLE}</li>
     *
     *   <li>{@link WoolState#AVAILABLE}/{@link WoolState#CARRIED}/{@link WoolState#DROPPED} --submit--> {@link WoolState#SUBMITTED} (fires Submitted)</li>
     * </ul>
     *
     * Listed operations (including no-op state changes) return true; unlisted operations return false.
     * Some fired events have conditions even though the transition exists.
     */
    enum WoolState implements StringRepresentable {
        // The wool cannot be interacted with
        DISABLED("disabled"),
        // The wool has not yet been reached
        LOCKED("locked"),
        // The wool has been reached and is at its spawn
        AVAILABLE("available"),
        // The wool is being carried by at least one player
        CARRIED("carried"),
        // The wool has been dropped and is in the world
        DROPPED("dropped"),
        // The wool has been submitted to the monument
        SUBMITTED("submitted");
        
        public static final StringRepresentableCodec<WoolState> CODEC = StringRepresentable.fromEnum(WoolState::values);
        
        private final String name;
        
        WoolState(@NotNull String name) {
            this.name = name;
        }
        
        @NotNull
        @Override
        @Contract(pure = true)
        public String getSerializedName() {
            return this.name;
        }
    }
    
    // Builder
    
    public static class Builder {
        private final RftwGame game;
        
        public Builder(@NotNull RftwGame game) {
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
            
            return new WoolMonument(game, ImmutableList.of(exampleWool));
        }
    }
}
