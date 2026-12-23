package com.blebcraft.blebrftw.game.wool;

public enum WoolCarryMode {
    ONE_WOOL_DROPPED(true, true),
    ONE_WOOL_RESPAWNS(true, false),
    MANY_WOOL(false, false);
    
    public final boolean singleCarrier;
    public final boolean hasDroppedState;
    
    WoolCarryMode(boolean singleCarrier, boolean hasDroppedState) {
        this.singleCarrier = singleCarrier;
        this.hasDroppedState = hasDroppedState;
    }
}
