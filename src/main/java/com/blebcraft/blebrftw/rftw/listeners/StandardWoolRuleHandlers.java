package com.blebcraft.blebrftw.rftw.listeners;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.game.GameManager;
import com.blebcraft.blebrftw.game.RftwGame;
import com.blebcraft.blebrftw.game.wool.WoolHelper;
import com.blebcraft.blebrftw.rftw.ModWoolRules;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// TODO: Actually implement stuff around items appearing in inventory correctly etc
// TODO: Instead of purely server, have client also know some of this and not suggest breaking/placing when you shouldn't
@EventBusSubscriber(modid = BlebRFTW.MODID)
public class StandardWoolRuleHandlers {
    @SubscribeEvent
    public static void onWoolSpawnApproach(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        
        GameManager.getGameFor(player, ModWoolRules.STANDARD)
                   .map(RftwGame::getWoolMonument)
                   .ifPresent(monument -> {
                       monument.getEnabledColors()
                               .filter(color -> {
                                   var spawnPos = monument.getSpawnPos(color);
                                   return player.level().dimension().equals(spawnPos.dimension()) &&
                                           AABB.ofSize(spawnPos.pos().getCenter(), 5, 5, 5)
                                               .intersects(player.getBoundingBox());
                               })
                               .forEach(color -> monument.unlock(color, player));
                   });
    }
    
    @SubscribeEvent
    public static void onWoolBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        
        var color = WoolHelper.getWoolColor(event.getState());
        if (color == null) {
            return;
        }
        
        GameManager.getGameFor(level, ModWoolRules.STANDARD)
                   .map(RftwGame::getWoolMonument)
                   .filter(monument -> monument.hasColor(color))
                   .ifPresent(monument -> {
                       var spawnPos = monument.getSpawnPos(color);
                       
                       if (!spawnPos.dimension().equals(level.dimension()) || !spawnPos.pos().equals(event.getPos())) {
                           return;
                       }
                       
                       event.setCanceled(true);
                       if (monument.pickup(color, player)) {
                           player.addItem(new ItemStack(event.getState().getBlock()));
                       }
                   });
    }
    
    @SubscribeEvent
    public static void onWoolPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        
        var monument = GameManager.getGameFor(level, ModWoolRules.STANDARD)
                                  .map(RftwGame::getWoolMonument)
                                  .orElse(null);
        
        if (monument == null) {
            return;
        }
        
        var placedColor = WoolHelper.getWoolColor(event.getPlacedBlock());
        var monumentColor = monument.getColorAtMonumentPos(GlobalPos.of(level.dimension(), event.getPos()));
        
        if (placedColor == null && monumentColor == null) {
            return;
        }
        
        if (monumentColor == null) {
            // prevent placing the wool on non-monument when that wool is enabled
            if (monument.isEnabled(placedColor)) event.setCanceled(true);
        } else if (placedColor == null || monumentColor != placedColor) {
            // always prevent placing non-wool or wrong wool on monument
            event.setCanceled(true);
        } else if (!monument.submit(placedColor, player)) {
            // prevent place if submit failed
            event.setCanceled(true);
        }
    }
    
    @SubscribeEvent
    public static void onDeathDropWool(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        
        var monument = GameManager.getGameFor(player, ModWoolRules.STANDARD)
                                  .map(RftwGame::getWoolMonument)
                                  .orElse(null);
        
        if (monument == null) {
            return;
        }
        
        monument.dropAll(player);
    }
}
