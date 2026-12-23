package com.blebcraft.blebrftw.game.listeners;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.data.ModAttachments;
import com.blebcraft.blebrftw.event.WoolInventoryEvent;
import com.blebcraft.blebrftw.game.wool.WoolHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.EnumSet;

@EventBusSubscriber(modid = BlebRFTW.MODID)
public class WoolInventoryTrackingHandlers {
    @SubscribeEvent
    public static void onPostTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        
        var lastHeldWool = player.getData(ModAttachments.HELD_WOOL);
        var thisHeldWool = WoolHelper.calculateHeldWool(player);
        
        if (lastHeldWool.equals(thisHeldWool)) {
            return;
        }
        
        var newHeldWool = EnumSet.copyOf(thisHeldWool);
        newHeldWool.removeAll(lastHeldWool);
        var newLostWool = EnumSet.copyOf(lastHeldWool);
        newLostWool.removeAll(thisHeldWool);
        
        newHeldWool.forEach(color -> {
            NeoForge.EVENT_BUS.post(new WoolInventoryEvent.Gained(player, color));
        });
        newLostWool.forEach(color -> {
            NeoForge.EVENT_BUS.post(new WoolInventoryEvent.Lost(player, color));
        });
        
        player.setData(ModAttachments.HELD_WOOL, thisHeldWool);
    }
}
