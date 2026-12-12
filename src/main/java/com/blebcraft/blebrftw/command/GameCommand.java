package com.blebcraft.blebrftw.command;

import com.blebcraft.blebrftw.game.GameManager;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import static net.minecraft.commands.Commands.LEVEL_GAMEMASTERS;
import static net.minecraft.commands.Commands.literal;

public class GameCommand {
    // TODO: These could have requires(game does (not) exist) but would involve resyncing tab completion
    public static LiteralArgumentBuilder<CommandSourceStack> create() {
        return literal("game")
                .requires(s -> s.hasPermission(LEVEL_GAMEMASTERS))
                .then(literal("create").executes(GameCommand::createGame))
                .then(literal("destroy").executes(GameCommand::destroyGame));
    }
    
    private static int createGame(CommandContext<CommandSourceStack> ctx) {
        var source = ctx.getSource();
        var server = source.getServer();
        
        var manager = GameManager.get(server);
        
        try {
            manager.createGame(server);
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
}
