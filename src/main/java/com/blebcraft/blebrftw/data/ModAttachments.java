package com.blebcraft.blebrftw.data;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.game.wool.WoolHelper;
import net.minecraft.world.item.DyeColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.EnumSet;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, BlebRFTW.MODID);
    
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<EnumSet<DyeColor>>> HELD_WOOL =
            ATTACHMENT_TYPES.register("held_wool", () ->
                    AttachmentType.builder(() -> EnumSet.noneOf(DyeColor.class))
                                  .serialize(WoolHelper.DYE_COLOR_SET_CODEC)
                                  .copyOnDeath()
                                  .build());
    
    public static void register(IEventBus bus) {
        ATTACHMENT_TYPES.register(bus);
    }
}
