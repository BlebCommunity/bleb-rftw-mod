package com.blebcraft.blebrftw.game.listeners;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.game.GameManager;
import com.blebcraft.blebrftw.game.LogicalServer;
import com.blebcraft.blebrftw.payloads.GameStateMessage;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = BlebRFTW.MODID)
public class PlayerLoggedInHandlers {
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        var logicalServer = LogicalServer.getInstance();

        GameStateMessage.sendToClient(player, logicalServer.getGameManager().getGame().orElse(null));
    }
}
