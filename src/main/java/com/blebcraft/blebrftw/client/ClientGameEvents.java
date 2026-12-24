package com.blebcraft.blebrftw.client;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.client.gui.AdminScreen;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

@EventBusSubscriber(
        modid = BlebRFTW.MODID,
        value = Dist.CLIENT
)
public class ClientGameEvents {

    public static void register() {
        NeoForge.EVENT_BUS.register(ClientGameEvents.class);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (ModKeyMappings.OPEN_ADMIN_GUI.consumeClick()) {
            Minecraft.getInstance().setScreen(new AdminScreen());
        }
    }
}
