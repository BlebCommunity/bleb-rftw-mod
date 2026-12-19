package com.blebcraft.blebrftw.game;

import com.blebcraft.blebrftw.game.wool.WoolMonument;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public final class RftwGame {
    private final GameManager manager;
    private WoolMonument woolMonument;
    
    RftwGame(GameManager manager) {
        this.manager = manager;
    }
    
    public void setDirty() {
        this.manager.setDirty();
    }
    
    // Properties
    
    private GameState state = GameState.PREPARING;
    
    public GameState getState() {
        return this.state;
    }
    
    public boolean advanceState(GameState nextState) {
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
        this.setDirty();
        return true;
    }
    
    // NBT
    
    @NotNull
    @Contract("_,_,_->new")
    public static RftwGame load(CompoundTag tag, HolderLookup.Provider provider, GameManager manager) {
        var game = new RftwGame(manager);
        
        game.state = GameState.valueOf(tag.getString("State"));
        if (tag.contains("Monument", CompoundTag.TAG_COMPOUND)) {
            game.woolMonument = WoolMonument.load(tag.getCompound("Monument"), provider, game);
        }
        
        return game;
    }
    
    @NotNull
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        tag.putString("State", this.state.name());
        
        if (this.woolMonument != null) {
            tag.put("Monument", this.woolMonument.save(new CompoundTag(), provider));
        }
        
        return tag;
    }
}
