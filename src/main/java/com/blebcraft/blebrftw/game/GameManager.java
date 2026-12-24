package com.blebcraft.blebrftw.game;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.game.wool.WoolRule;
import com.blebcraft.blebrftw.payloads.GameStateMessage;
import com.google.common.base.Preconditions;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

// TODO: Consider guards on some methods that check we're on the main server thread; not needed currently
public final class GameManager extends SavedData {
    private static final String DATA_ID = BlebRFTW.MODID + "_games";
    
    // TODO: This could be a map of UUIDs to Game, instead of a single one
    private @Nullable RftwGame game;
    
    private GameManager() {
        this.game = null;
    }
    
    @NotNull
    public static GameManager get(@NotNull MinecraftServer server) {
        return server.overworld()
                     .getDataStorage()
                     .computeIfAbsent(new Factory<>(GameManager::create, GameManager::load), DATA_ID);
    }
    
    @NotNull
    public static Optional<RftwGame> getGame(@NotNull ServerLevel level) {
        return get(level.getServer()).getGame();
    }
    
    @NotNull
    public static Optional<RftwGame> getGame(@NotNull ServerPlayer player) {
        return Optional.ofNullable(player.getServer()).map(GameManager::get).flatMap(GameManager::getGame);
    }
    
    @NotNull
    public static Optional<RftwGame> getGameFor(@NotNull ServerLevel level, @NotNull DeferredHolder<WoolRule, WoolRule> rule) {
        return getGame(level).filter(game -> rule.getId().equals(RftwRegistries.WOOL_RULE_REGISTRY.getKeyOrNull(game.options().woolRule())));
    }
    
    @NotNull
    public static Optional<RftwGame> getGameFor(@NotNull ServerPlayer player, @NotNull DeferredHolder<WoolRule, WoolRule> rule) {
        return getGame(player).filter(game -> rule.getId().equals(RftwRegistries.WOOL_RULE_REGISTRY.getKeyOrNull(game.options().woolRule())));
    }
    
    // TODO: Load the required new world with the map on create
    @NotNull
    public RftwGame createGame(MinecraftServer server, @Nullable GameOptions options) {
        Preconditions.checkNotNull(server);
        
        if (this.game != null) {
            throw new IllegalStateException("Game already exists.");
        }
        
        this.game = new RftwGame(this, options);
        GameStateMessage.broadcast(LogicalServer.getInstance().getServer(), this.game);

        this.setDirty();
        
        return this.game;
    }
    
    // TODO: Destroy the world with the map
    public void destroyGame(@NotNull MinecraftServer server) {
        Preconditions.checkNotNull(server);
        
        if (this.game == null) {
            throw new IllegalStateException("Game does not already exist.");
        }
        
        this.game = null;

        GameStateMessage.broadcast(LogicalServer.getInstance().getServer(), null);

        this.setDirty();
    }
    
    @NotNull
    public Optional<RftwGame> getGame() {
        return Optional.ofNullable(this.game);
    }
    
    public boolean gameExists() {
        return this.game != null;
    }

    public void handleSetGameState(){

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
    
    @NotNull
    @Override
    @Contract("_,_->param1")
    public CompoundTag save(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        var game = this.game;
        
        if (game != null) {
            tag.put("Game", game.save(new CompoundTag(), provider));
        }
        
        return tag;
    }
}
