package com.blebcraft.blebrftw;

import com.blebcraft.blebrftw.block.ModBlocks;
import com.blebcraft.blebrftw.data.ModAttachments;
import com.blebcraft.blebrftw.game.LogicalServer;
import com.blebcraft.blebrftw.rftw.ModWoolRules;
import com.blebcraft.blebrftw.item.ModCreativeTabs;
import com.blebcraft.blebrftw.item.ModItems;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

@Mod(BlebRFTW.MODID)
public class BlebRFTW {
    public static final String MODID = "blebrftw";
    
    public static final Logger LOGGER = LogUtils.getLogger();
    
    public BlebRFTW(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Initializing Bleb RFTW!");

        NeoForge.EVENT_BUS.addListener(this::onServerStarted);
        
        modEventBus.addListener(this::commonSetup);
        
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModAttachments.register(modEventBus);
        
        ModWoolRules.register(modEventBus);
        
        Config.register(modContainer);
    }
    
    private void commonSetup(final FMLCommonSetupEvent event) {
    }

    private void onServerStarted(ServerStartedEvent event) {
        LogicalServer.create(event.getServer());
    }
}
