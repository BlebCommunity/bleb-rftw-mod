package com.blebcraft.blebrftw.game;

import org.jetbrains.annotations.NotNull;

public enum GameState {
    PREPARING,
    STARTING,
    ACTIVE,
    ENDING;
    
    public boolean after(@NotNull GameState state) {
        return this.ordinal() > state.ordinal();
    }
}
