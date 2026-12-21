package com.blebcraft.blebrftw.game;

import com.blebcraft.blebrftw.BlebRFTW;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class GameManager extends SavedData {
    private static final String DATA_ID = BlebRFTW.MODID + "_games";
    
    // TODO: This could be a map of UUIDs to Game, instead of a single one
    private RftwGame game;
    
    private GameManager() {
        this.game = null;
    }
    
    public static GameManager get(MinecraftServer server) {
        return server.overworld()
                     .getDataStorage()
                     .computeIfAbsent(new Factory<>(GameManager::create, GameManager::load), DATA_ID);
    }
    
    @NotNull
    public synchronized RftwGame createGame(MinecraftServer server, @Nullable GameOptions options) {
        if (this.game != null) {
            throw new IllegalStateException("Game already exists.");
        }
        
        this.game = new RftwGame(this, options);
        this.setDirty();
        
        return this.game;
    }
    
    public synchronized void destroyGame(MinecraftServer server) {
        if (this.game == null) {
            throw new IllegalStateException("Game does not already exist.");
        }
        
        this.game = null;
        this.setDirty();
    }
    
    @NotNull
    public synchronized Optional<RftwGame> getGame() {
        return Optional.ofNullable(this.game);
    }
    
    public synchronized boolean gameExists() {
        return this.game != null;
    }
    
    // NBT
    
    @NotNull
    @Contract(value = "->new", pure = true)
    private static GameManager create() {
        return new GameManager();
    }
    
    private static GameManager load(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        if (!tag.contains("Game")) {
            return new GameManager();
        }
        
        var manager = new GameManager();
        
        var gameTag = tag.getCompound("Game");
        
        manager.game = RftwGame.load(gameTag, provider, manager);
        
        return manager;
    }
    
    @Override
    public synchronized CompoundTag save(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        var game = this.game;
        
        if (game != null) {
            tag.put("Game", game.save(new CompoundTag(), provider));
        }
        
        return tag;
    }
}
