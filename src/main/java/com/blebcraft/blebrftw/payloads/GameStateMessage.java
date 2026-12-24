package com.blebcraft.blebrftw.payloads;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.client.LogicalClient;
import com.blebcraft.blebrftw.game.GameState;
import com.blebcraft.blebrftw.game.RftwGame;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public record GameStateMessage(boolean gameExists, String state) implements CustomPacketPayload{
    public static final CustomPacketPayload.Type<GameStateMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BlebRFTW.MODID, "game_state"));

    public static final StreamCodec<ByteBuf, GameStateMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            GameStateMessage::gameExists,
            ByteBufCodecs.STRING_UTF8,
            GameStateMessage::state,
            GameStateMessage::new
    );

    @Override
    public CustomPacketPayload.@NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleClient(GameStateMessage message, IPayloadContext context){
        LogicalClient.getInstance().handleGameStateMessage(message, context);
    }

    public static void sendToClient(ServerPlayer player, RftwGame game){
        GameStateMessage message;

        if (game == null){
            message = new GameStateMessage(false, "");
        }
        else {
            message = new GameStateMessage(true, game.getState().toString());
        }

        PacketDistributor.sendToPlayer(player, message);
    }

    public static void broadcast(MinecraftServer server, RftwGame game){
        GameStateMessage message;

        if (game == null){
            message = new GameStateMessage(false, "");
        }
        else {
            message = new GameStateMessage(true, game.getState().toString());
        }

        PacketDistributor.sendToAllPlayers(message);
    }
}