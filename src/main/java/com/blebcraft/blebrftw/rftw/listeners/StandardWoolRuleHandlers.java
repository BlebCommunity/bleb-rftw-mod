package com.blebcraft.blebrftw.rftw.listeners;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.event.RftwWoolEvent;
import com.blebcraft.blebrftw.event.WoolInventoryEvent;
import com.blebcraft.blebrftw.game.GameManager;
import com.blebcraft.blebrftw.game.RftwGame;
import com.blebcraft.blebrftw.game.wool.WoolHelper;
import com.blebcraft.blebrftw.rftw.ModWoolRules;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

// TODO: Actually implement stuff around items appearing in inventory correctly etc
// TODO: Instead of purely server, have client also know some of this and not suggest breaking/placing when you shouldn't
// TODO: Consider how tracking and blocks in world are affected when game starts/ends or player joins/leaves,
//  or wool is disabled, as right now those are not handled
@EventBusSubscriber(modid = BlebRFTW.MODID)
public class StandardWoolRuleHandlers {
    @SubscribeEvent
    public static void onWoolSpawnApproachMarkUnlocked(PlayerTickEvent.Post event) {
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
    public static void onWoolBreakGiveItem(BlockEvent.BreakEvent event) {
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
                       if (monument.isAvailableForPickup(color, player)) {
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
    public static void onDeathDestroyCarriedWool(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        
        GameManager.getGameFor(player, ModWoolRules.STANDARD)
                   .map(RftwGame::getWoolMonument)
                   .ifPresent(monument -> {
                       event.getDrops().removeIf(WoolHelper::isWool);
                   });
    }
    
    // TODO: This handles keepInventory, but fires on respawn not death, meaning the drop invocation is a bit late,
    //  consider better ways as LivingDeathEvent doesnt account for e.g. totem and I'd rather be late than wrong for now
    @SubscribeEvent
    public static void onDeathDestroyCarriedWool(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !event.isWasDeath()) {
            return;
        }
        
        GameManager.getGameFor(player, ModWoolRules.STANDARD)
                   .map(RftwGame::getWoolMonument)
                   .ifPresent(monument -> {
                       player.getInventory()
                             .clearOrCountMatchingItems(WoolHelper::isWool, -1, player.inventoryMenu.getCraftSlots());
                   });
    }
    
    @SubscribeEvent
    public static void onInventoryGainedPickupWool(WoolInventoryEvent.Gained event) {
        GameManager.getGameFor(event.getPlayer(), ModWoolRules.STANDARD)
                   .map(RftwGame::getWoolMonument)
                   .filter(monument -> monument.hasColor(event.getColor()))
                   .ifPresent(monument -> {
                       monument.pickup(event.getColor(), event.getPlayer());
                   });
    }
    
    @SubscribeEvent
    public static void onInventoryLostDropWool(WoolInventoryEvent.Lost event) {
        GameManager.getGameFor(event.getPlayer(), ModWoolRules.STANDARD)
                   .map(RftwGame::getWoolMonument)
                   .filter(monument -> monument.hasColor(event.getColor()))
                   .ifPresent(monument -> {
                       monument.drop(event.getColor(), event.getPlayer());
                   });
    }
    
    @SubscribeEvent
    public static void onWoolEnableSetBlocks(RftwWoolEvent.Enabled event) {
        if (!event.isFor(ModWoolRules.STANDARD)) {
            return;
        }
        
        // TODO: Instead of this, should either have server reference in GameManager, or pass it into all mutate
        //  methods somehow; undecided so doing this for now as this is definitely not great
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        
        setBlock(server, event.getWoolMonument().getSpawnPos(event.getColor()), WoolHelper.getWoolBlock(event.getColor()));
        setBlock(server, event.getWoolMonument().getMonumentPos(event.getColor()), Blocks.AIR);
    }
    
    @SubscribeEvent
    public static void onWoolUnlockSetBlocks(RftwWoolEvent.Unlocked event) {
        if (!event.isFor(ModWoolRules.STANDARD)) {
            return;
        }
        
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        
        setBlock(server, event.getWoolMonument().getSpawnPos(event.getColor()), WoolHelper.getWoolBlock(event.getColor()));
        setBlock(server, event.getWoolMonument().getMonumentPos(event.getColor()), Blocks.AIR);
    }
    
    @SubscribeEvent
    public static void onWoolSubmitSetBlocks(RftwWoolEvent.Submitted event) {
        if (!event.isFor(ModWoolRules.STANDARD)) {
            return;
        }
        
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        
        setBlock(server, event.getWoolMonument().getSpawnPos(event.getColor()), Blocks.AIR);
        setBlock(server, event.getWoolMonument().getMonumentPos(event.getColor()), WoolHelper.getWoolBlock(event.getColor()));
    }
    
    private static void setBlock(MinecraftServer server, GlobalPos pos, Block block) {
        var level = server.getLevel(pos.dimension());
        if (level != null)
            level.setBlockAndUpdate(pos.pos(), block.defaultBlockState());
    }
}
