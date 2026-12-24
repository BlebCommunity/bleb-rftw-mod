package com.blebcraft.blebrftw.game;

import net.minecraft.server.MinecraftServer;

public class LogicalServer {
    private static LogicalServer instance;

    public static LogicalServer getInstance() {
        return instance;
    }

    private final MinecraftServer server;
    private final GameManager gameManager;

    private LogicalServer(MinecraftServer server){
        this.server = server;
        gameManager = GameManager.get(server);
    }

    public static void create(MinecraftServer server){
        instance = new LogicalServer(server);
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public MinecraftServer getServer() {
        return server;
    }
}
