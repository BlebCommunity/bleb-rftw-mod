package com.blebcraft.blebrftw.game.wool;

import org.jetbrains.annotations.NotNull;

public enum WoolCarryMode {
    ONE_WOOL_DROPPED(true, WoolMonument.WoolState.DROPPED),
    ONE_WOOL_RESPAWNS(true, WoolMonument.WoolState.AVAILABLE),
    MANY_WOOL(false, WoolMonument.WoolState.AVAILABLE);
    
    final boolean singleCarrier;
    final @NotNull WoolMonument.WoolState stateOnNoCarriers;
    
    WoolCarryMode(boolean singleCarrier, @NotNull WoolMonument.WoolState stateOnNoCarriers) {
        this.singleCarrier = singleCarrier;
        this.stateOnNoCarriers = stateOnNoCarriers;
    }
}
