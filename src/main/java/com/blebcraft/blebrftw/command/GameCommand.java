package com.blebcraft.blebrftw.command;

import com.blebcraft.blebrftw.game.GameManager;
import com.blebcraft.blebrftw.game.GameState;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.server.command.EnumArgument;

import static net.minecraft.commands.Commands.LEVEL_GAMEMASTERS;
import static net.minecraft.commands.Commands.literal;

public class GameCommand {
    // TODO: These could have requires(game does (not) exist) but would involve resyncing tab completion
    public static LiteralArgumentBuilder<CommandSourceStack> create() {
        return literal("game")
                .requires(s -> s.hasPermission(LEVEL_GAMEMASTERS))
                .then(literal("create").executes(GameCommand::createGame))
                .then(literal("destroy").executes(GameCommand::destroyGame))
                .then(literal("state")
                        .executes(GameCommand::getState)
                        .then(Commands.argument("state", EnumArgument.enumArgument(GameState.class))
                                      .executes(GameCommand::advanceState)));
    }
    
    private static int createGame(CommandContext<CommandSourceStack> ctx) {
        var source = ctx.getSource();
        var server = source.getServer();
        
        var manager = GameManager.get(server);
        
        try {
            manager.createGame(server, null);
        } catch (IllegalStateException e) {
            source.sendFailure(Component.literal("Failed to create RFTW game: " + e.getMessage()));
            return 0;
        }
        
        source.sendSuccess(() -> Component.literal("Created new RFTW game"), true);
        return 1;
    }
    
    private static int destroyGame(CommandContext<CommandSourceStack> ctx) {
        var source = ctx.getSource();
        var server = source.getServer();
        
        var manager = GameManager.get(server);
        
        try {
            manager.destroyGame(server);
        } catch (IllegalStateException e) {
            source.sendFailure(Component.literal("Failed to destroy RFTW game: " + e.getMessage()));
            return 0;
        }
        
        source.sendSuccess(() -> Component.literal("Destroyed RFTW game"), true);
        return 1;
    }
    
    private static int getState(CommandContext<CommandSourceStack> ctx) {
        var source = ctx.getSource();
        var server = source.getServer();
        
        var manager = GameManager.get(server);
        var game = manager.getGame();
        
        if (game.isEmpty()) {
            source.sendFailure(Component.literal("Game is currently not running"));
            return 0;
        }
        
        source.sendSuccess(() -> Component.literal("Current game state: " + game.get().getState().name()), false);
        return 1;
    }
    
    private static int advanceState(CommandContext<CommandSourceStack> ctx) {
        var source = ctx.getSource();
        var server = source.getServer();
        
        var manager = GameManager.get(server);
        var game = manager.getGame();
        
        if (game.isEmpty()) {
            source.sendFailure(Component.literal("Game is currently not running"));
            return 0;
        };
        
        try {
            var nextState = ctx.getArgument("state", GameState.class);
            
            game.get().advanceState(nextState);
            
            source.sendSuccess(() -> Component.literal("Advanced game state to " + nextState.name()), true);
            
            return 1;
        } catch (IllegalArgumentException e) {
            source.sendFailure(Component.literal("Failed to advance game state: " + e.getMessage()));
            return 0;
        }
    }
}
