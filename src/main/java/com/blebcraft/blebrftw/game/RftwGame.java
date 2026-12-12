package com.blebcraft.blebrftw.game;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public final class RftwGame {
    private final GameManager manager;
    
    RftwGame(GameManager manager) {
        this.manager = manager;
    }
    
    public void setDirty() {
        this.manager.setDirty();
    }
    
    // NBT
    
    @NotNull
    @Contract("_,_,_->new")
    public static RftwGame load(CompoundTag tag, HolderLookup.Provider provider, GameManager manager) {
        return new RftwGame(manager);
    }
    
    @NotNull
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        return tag;
    }
}
