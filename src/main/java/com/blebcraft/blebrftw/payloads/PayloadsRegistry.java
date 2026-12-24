package com.blebcraft.blebrftw.payloads;

import com.blebcraft.blebrftw.BlebRFTW;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(
        modid = BlebRFTW.MODID
)
public class PayloadsRegistry {

    @SubscribeEvent
    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");

        registrar.playToClient(
                GameStateMessage.TYPE,
                GameStateMessage.STREAM_CODEC,
                GameStateMessage::handleClient
        );

        registrar.playToServer(
                StartGameMessage.TYPE,
                StartGameMessage.STREAM_CODEC,
                StartGameMessage::handleServer
        );

        registrar.playToServer(
                StopGameMessage.TYPE,
                StopGameMessage.STREAM_CODEC,
                StopGameMessage::handleServer
        );
    }
}
