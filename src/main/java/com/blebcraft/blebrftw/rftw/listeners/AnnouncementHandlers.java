package com.blebcraft.blebrftw.rftw.listeners;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.event.RftwWoolEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import static net.minecraft.network.chat.Component.empty;
import static net.minecraft.network.chat.Component.literal;

@EventBusSubscriber(modid = BlebRFTW.MODID)
public class AnnouncementHandlers {
    @SubscribeEvent
    public static void onWoolUnlocked(RftwWoolEvent.Unlocked event) {
        // TODO: Instead of this, should either have server reference in GameManager, or pass it into all mutate
        //  methods somehow; undecided so doing this for now as this is definitely not great
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        
        server.getPlayerList().broadcastSystemMessage(empty()
                        .append(literal("%s wool unlocked by ".formatted(event.getColor().getSerializedName())))
                        .append(event.getPlayer().getDisplayName())
                        .append("!"),
                true);
    }
    
    @SubscribeEvent
    public static void onWoolPickup(RftwWoolEvent.PickedUp event) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        
        server.getPlayerList().broadcastSystemMessage(empty()
                        .append(literal("%s wool picked up by ".formatted(event.getColor().getSerializedName())))
                        .append(event.getPlayer().getDisplayName())
                        .append("!"),
                true);
    }
    
    @SubscribeEvent
    public static void onWoolTransferred(RftwWoolEvent.Transferred event) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        
        server.getPlayerList().broadcastSystemMessage(empty()
                        .append(literal("%s wool given from ".formatted(event.getColor().getSerializedName())))
                        .append(event.getOriginalPlayer().getDisplayName())
                        .append(literal(" to "))
                        .append(event.getPlayer().getDisplayName())
                        .append("!"),
                true);
    }
    
    @SubscribeEvent
    public static void onWoolDropped(RftwWoolEvent.Dropped event) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        
        server.getPlayerList().broadcastSystemMessage(empty()
                        .append(literal("%s wool dropped by ".formatted(event.getColor().getSerializedName())))
                        .append(event.getPlayer().getDisplayName())
                        .append("!"),
                true);
    }
    
    @SubscribeEvent
    public static void onWoolRespawned(RftwWoolEvent.Respawned event) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        
        // Only announce respawn if there was a separate dropped state
        if (event.getWoolRule().mode().hasDroppedState) {
            server.getPlayerList().broadcastSystemMessage(empty()
                            .append(literal("%s wool respawned.".formatted(event.getColor().getSerializedName()))),
                    true);
        }
    }
    
    @SubscribeEvent
    public static void onWoolSubmitted(RftwWoolEvent.Submitted event) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        
        server.getPlayerList().broadcastSystemMessage(empty()
                        .append(literal("%s wool submitted by ".formatted(event.getColor().getSerializedName())))
                        .append(event.getPlayer().getDisplayName())
                        .append("!"),
                true);
    }
}
