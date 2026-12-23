package com.blebcraft.blebrftw.event;

import com.blebcraft.blebrftw.game.RftwGame;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public abstract class RftwGameEvent extends Event {
    private final RftwGame game;
    
    protected RftwGameEvent(@NotNull RftwGame game) {
        this.game = game;
    }
    
    @NotNull
    @Contract(pure = true)
    public RftwGame getGame() {
        return this.game;
    }
}
