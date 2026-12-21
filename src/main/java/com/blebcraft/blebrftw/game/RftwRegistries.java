package com.blebcraft.blebrftw.game;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.game.wool.WoolRule;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

@EventBusSubscriber(modid = BlebRFTW.MODID)
public final class RftwRegistries {
    public static final ResourceKey<Registry<WoolRule>> WOOL_RULE_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(BlebRFTW.MODID, "wool_rule"));
    
    public static final DefaultedRegistry<WoolRule> WOOL_RULE_REGISTRY =
            (DefaultedRegistry<WoolRule>) new RegistryBuilder<>(WOOL_RULE_KEY)
                    .sync(true)
                    .defaultKey(ResourceLocation.fromNamespaceAndPath(BlebRFTW.MODID, "standard"))
                    .create();
    
    @SubscribeEvent
    public static void registerRegistries(NewRegistryEvent event) {
        event.register(WOOL_RULE_REGISTRY);
    }
}
