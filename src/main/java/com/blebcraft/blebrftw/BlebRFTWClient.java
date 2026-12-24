package com.blebcraft.blebrftw;

import com.blebcraft.blebrftw.client.ClientGameEvents;
import com.blebcraft.blebrftw.client.ClientModEvents;
import com.blebcraft.blebrftw.client.LogicalClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = BlebRFTW.MODID, dist = Dist.CLIENT)
public class BlebRFTWClient {


    public BlebRFTWClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modEventBus.register(ClientModEvents.class);

        LogicalClient.create();

        ClientGameEvents.register();
    }
}
