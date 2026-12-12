package com.blebcraft.blebrftw.item;

import com.blebcraft.blebrftw.BlebRFTW;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(BlebRFTW.MODID);
    
    public static final DeferredItem<Item> EXAMPLE_ITEM =
            ITEMS.registerSimpleItem("example_item", new Item.Properties()
                    .food(new FoodProperties.Builder().alwaysEdible().nutrition(1).saturationModifier(2f).build()));
    
    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
