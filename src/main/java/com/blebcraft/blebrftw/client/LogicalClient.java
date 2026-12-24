package com.blebcraft.blebrftw.client;

import com.blebcraft.blebrftw.payloads.GameStateMessage;
import com.blebcraft.blebrftw.utils.UpdateableData;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.function.Consumer;

public class LogicalClient {

    private static LogicalClient instance;

    private final UpdateableData<GameStateMessage> gameState = new UpdateableData<>();

    public static LogicalClient getInstance() {
        return instance;
    }

    public static void create(){
        instance = new LogicalClient();
    }

    public void handleGameStateMessage(GameStateMessage message, IPayloadContext context){
        gameState.update(message);
    }

    public void subscribeOnGameState(Consumer<GameStateMessage> handler) {
        gameState.addListener(handler);
    }
}
