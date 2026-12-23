package com.blebcraft.blebrftw;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

// TODO: Set default GameOptions here
public class Config {
    private static final ModConfigSpec commonSpec;
    
    private static final ModConfigSpec.IntValue magicNumber;
    
    static {
        var commonBuilder = new ModConfigSpec.Builder();
        
        magicNumber = commonBuilder
                .comment("A magic number")
                .defineInRange("magicNumber", 15, 0, Integer.MAX_VALUE);
        
        commonSpec = commonBuilder.build();
    }
    
    public int getMagicNumber() {
        return magicNumber.getAsInt();
    }
    
    public static void register(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, commonSpec);
    }
}
