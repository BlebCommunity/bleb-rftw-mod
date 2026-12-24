package com.blebcraft.blebrftw.game;

import com.blebcraft.blebrftw.game.wool.WoolMonument;
import com.blebcraft.blebrftw.payloads.GameStateMessage;
import com.google.common.base.Preconditions;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.RegistryOps;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RftwGame {
    private final @NotNull GameManager manager;
    private final @NotNull GameOptions options;
    
    RftwGame(@NotNull GameManager manager, @Nullable GameOptions options) {
        this.manager = manager;
        this.options = options == null ? GameOptions.createDefault() : options;
    }
    
    public void setDirty() {
        this.manager.setDirty();
    }
    
    // Properties
    
    private @NotNull GameState state = GameState.PREPARING;
    private @Nullable WoolMonument woolMonument;
    
    @NotNull
    @Contract(pure = true)
    public GameOptions options() {
        return options;
    }
    
    @NotNull
    @Contract(pure = true)
    public GameState getState() {
        return this.state;
    }
    
    // TODO: There should be 1 per team
    @Nullable
    @Contract(pure = true)
    public WoolMonument getWoolMonument() {
        return this.woolMonument;
    }
    
    // TODO: Consider if skipping states is valid, probably not
    public boolean advanceState(@NotNull GameState nextState) {
        Preconditions.checkNotNull(nextState);
        
        if (this.state == nextState) {
            return false;
        } else if (this.state.after(nextState)) {
            throw new IllegalArgumentException("Cannot transition to state %s from %s.".formatted(nextState, this.state));
        }
        
        if (nextState == GameState.ACTIVE) {
            this.woolMonument = new WoolMonument.Builder(this).build();
        } else {
            this.woolMonument = null;
        }
        
        this.state = nextState;

        GameStateMessage.broadcast(LogicalServer.getInstance().getServer(), this);

        this.setDirty();
        return true;
    }
    
    // NBT
    
    @NotNull
    @Contract("_,_,_->new")
    public static RftwGame load(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider, @NotNull GameManager manager) {
        var ops = RegistryOps.create(NbtOps.INSTANCE, provider);
        
        var options = GameOptions.CODEC.parse(ops, tag.get("Options")).getOrThrow();
        
        var game = new RftwGame(manager, options);
        
        game.state = GameState.valueOf(tag.getString("State"));
        if (tag.contains("Monument", CompoundTag.TAG_COMPOUND)) {
            game.woolMonument = WoolMonument.load(tag.getCompound("Monument"), provider, game);
        }
        
        return game;
    }
    
    @NotNull
    @Contract("_,_->param1")
    public CompoundTag save(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        var ops = RegistryOps.create(NbtOps.INSTANCE, provider);
        
        tag.put("Options", GameOptions.CODEC.encodeStart(ops, this.options).getOrThrow());
        tag.putString("State", this.state.name());
        
        if (this.woolMonument != null) {
            tag.put("Monument", this.woolMonument.save(new CompoundTag(), provider));
        }
        
        return tag;
    }
}
