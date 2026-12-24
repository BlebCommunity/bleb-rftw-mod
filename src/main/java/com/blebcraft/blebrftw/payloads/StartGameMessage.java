package com.blebcraft.blebrftw.payloads;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.client.LogicalClient;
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

public record StartGameMessage(String woolCarryMode) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<StartGameMessage> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(BlebRFTW.MODID, "start_game"));


    public static final StreamCodec<ByteBuf, StartGameMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            StartGameMessage::woolCarryMode,
            StartGameMessage::new
    );

    @Override
    public CustomPacketPayload.@NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleServer(StartGameMessage message, IPayloadContext context){
        WoolCarryMode woolCarryMode = null;
        
        for (WoolCarryMode mode : WoolCarryMode.values()) {
            if (Objects.equals(mode.toString(), message.woolCarryMode())) {
                woolCarryMode = mode;
            }
        }
        
        if (woolCarryMode == null)
            return;

        LogicalServer.getInstance().getGameManager().createGame(LogicalServer.getInstance().getServer(), new GameOptions(new WoolRule(woolCarryMode)));
    }

    public static void sendToServer(){
        PacketDistributor.sendToServer(new StartGameMessage(WoolCarryMode.ONE_WOOL_DROPPED.toString()));
    }
}
