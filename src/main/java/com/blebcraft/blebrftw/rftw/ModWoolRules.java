package com.blebcraft.blebrftw.rftw;

import com.blebcraft.blebrftw.BlebRFTW;
import com.blebcraft.blebrftw.game.RftwRegistries;
import com.blebcraft.blebrftw.game.wool.WoolCarryMode;
import com.blebcraft.blebrftw.game.wool.WoolRule;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModWoolRules {
    public static final DeferredRegister<WoolRule> WOOL_RULES = DeferredRegister.create(
            RftwRegistries.WOOL_RULE_KEY, BlebRFTW.MODID);
    
    public static final DeferredHolder<WoolRule, WoolRule> STANDARD = WOOL_RULES.register(
            "standard",
            () -> new WoolRule(WoolCarryMode.MANY_WOOL)
    );
    
    public static final DeferredHolder<WoolRule, WoolRule> SINGLE = WOOL_RULES.register(
            "single",
            () -> new WoolRule(WoolCarryMode.ONE_WOOL_RESPAWNS)
    );
    
    public static void register(IEventBus bus) {
        WOOL_RULES.register(bus);
    }
}
