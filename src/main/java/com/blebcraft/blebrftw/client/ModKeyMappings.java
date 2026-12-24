package com.blebcraft.blebrftw.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class ModKeyMappings {
    public static final KeyMapping OPEN_ADMIN_GUI = new KeyMapping(
            "key.mymod.open_gui",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            "key.categories.mymod"
    );

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_ADMIN_GUI);
    }
}
