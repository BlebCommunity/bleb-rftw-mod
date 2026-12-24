package com.blebcraft.blebrftw.payloads;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.game.GameOptions;
import com.blebcraft.blebrftw.game.LogicalServer;
import com.blebcraft.blebrftw.game.wool.WoolCarryMode;
import com.blebcraft.blebrftw.game.wool.WoolRule;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record StopGameMessage() implements CustomPacketPayload {
    public static final Type<StopGameMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BlebRFTW.MODID, "stop_game"));


    public static final StreamCodec<ByteBuf, StopGameMessage> STREAM_CODEC = StreamCodec.unit(
            new StopGameMessage()
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleServer(StopGameMessage message, IPayloadContext context){
        LogicalServer.getInstance().getGameManager().destroyGame(LogicalServer.getInstance().getServer());
    }

    public static void sendToServer(){
        PacketDistributor.sendToServer(new StopGameMessage());
    }
}
