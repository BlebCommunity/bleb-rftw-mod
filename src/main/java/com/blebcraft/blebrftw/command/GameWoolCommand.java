package com.blebcraft.blebrftw.command;

import com.blebcraft.blebrftw.game.RftwGame;
import com.blebcraft.blebrftw.game.wool.WoolMonument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.server.command.EnumArgument;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.blebcraft.blebrftw.command.GameCommand.getGame;
import static com.blebcraft.blebrftw.command.GameCommand.getGameOrFail;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

public class GameWoolCommand {
    private static final SimpleCommandExceptionType ERROR_NO_MONUMENT = new SimpleCommandExceptionType(
            Component.literal("Game does not have active wool"));
    
    private static final SimpleCommandExceptionType ERROR_INVALID_COLOR = new SimpleCommandExceptionType(
            Component.literal("Wool color is not available for this game"));
    
    public static LiteralArgumentBuilder<CommandSourceStack> create() {
        return literal("wool")
                .executes(GameWoolCommand::displayAll)
                .then(literal("*")
                        .then(literal("enable").executes(GameWoolCommand::enableAll)))
                .then(argument("color", EnumArgument.enumArgument(DyeColor.class))
                        .suggests(GameWoolCommand::suggestWoolColors)
                        .then(literal("enable").executes(GameWoolCommand::enable))
                        .then(literal("disable").executes(GameWoolCommand::disable))
                        .then(literal("unlock")
                                .executes(ctx -> unlock(ctx, ctx.getSource().getPlayerOrException()))
                                .then(argument("player", EntityArgument.player())
                                        .executes(ctx -> unlock(ctx, EntityArgument.getPlayer(ctx, "player")))))
                        .then(literal("pickup")
                                .executes(ctx -> pickup(ctx, ctx.getSource().getPlayerOrException()))
                                .then(argument("player", EntityArgument.player())
                                        .executes(ctx -> pickup(ctx, EntityArgument.getPlayer(ctx, "player")))))
                        .then(literal("transfer")
                                .then(argument("fromPlayer", EntityArgument.player())
                                        .then(argument("toPlayer", EntityArgument.player())
                                                .executes(ctx -> transfer(ctx,
                                                        EntityArgument.getPlayer(ctx, "fromPlayer"),
                                                        EntityArgument.getPlayer(ctx, "toPlayer")))))
                                .then(argument("toPlayer", EntityArgument.player())
                                        .executes(ctx -> transfer(ctx, ctx.getSource().getPlayerOrException(),
                                                EntityArgument.getPlayer(ctx, "toPlayer")))))
                        .then(literal("drop")
                                .executes(ctx -> drop(ctx, ctx.getSource().getPlayerOrException()))
                                .then(argument("player", EntityArgument.player())
                                        .executes(ctx -> drop(ctx, EntityArgument.getPlayer(ctx, "player")))))
                        .then(literal("respawn").executes(GameWoolCommand::respawn))
                        .then(literal("submit")
                                .executes(ctx -> submit(ctx, ctx.getSource().getPlayerOrException()))
                                .then(argument("player", EntityArgument.player())
                                        .executes(ctx -> submit(ctx, EntityArgument.getPlayer(ctx, "player"))))));
    }
    
    @NotNull
    static WoolMonument getWoolMonumentOrFail(CommandContext<CommandSourceStack> ctx)
            throws CommandSyntaxException {
        var game = getGameOrFail(ctx);
        
        var monument = game.getWoolMonument();
        if (monument != null) {
            return monument;
        }
        
        throw ERROR_NO_MONUMENT.create();
    }
    
    @NotNull
    static DyeColor getWoolColorOrFail(CommandContext<CommandSourceStack> ctx, @NotNull WoolMonument monument)
            throws CommandSyntaxException {
        var color = ctx.getArgument("color", DyeColor.class);
        if (monument.hasColor(color)) {
            return color;
        }
        
        throw ERROR_INVALID_COLOR.create();
    }
    
    private static CompletableFuture<Suggestions> suggestWoolColors(CommandContext<CommandSourceStack> ctx,
                                                                    SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(
                getGame(ctx).map(RftwGame::getWoolMonument)
                            .stream()
                            .flatMap(WoolMonument::getColors)
                            .map(Enum::name),
                builder);
    }
    
    private static int displayAll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        var source = ctx.getSource();
        var monument = getWoolMonumentOrFail(ctx);
        
        monument.getColors().forEach(color -> {
            source.sendSuccess(() -> Component.literal(color.getName() + ": ").append(monument.describeState(color)),
                    false);
        });
        return 1;
    }
    
    private static int enableAll(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        var source = ctx.getSource();
        var monument = getWoolMonumentOrFail(ctx);
        
        monument.enableAll();
        source.sendSuccess(() -> Component.literal("Enabled all wool"), true);
        return 1;
    }
    
    private static int enable(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        var source = ctx.getSource();
        var monument = getWoolMonumentOrFail(ctx);
        var color = getWoolColorOrFail(ctx, monument);
        
        if (monument.enable(color)) {
            source.sendSuccess(() -> Component.literal("Enabled wool %s".formatted(color.getSerializedName())), true);
            return 1;
        } else {
            source.sendFailure(Component.literal("Failed to enable wool %s".formatted(color.getSerializedName())));
            return 0;
        }
    }
    
    private static int disable(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        var source = ctx.getSource();
        var monument = getWoolMonumentOrFail(ctx);
        var color = getWoolColorOrFail(ctx, monument);
        
        if (monument.disable(color)) {
            source.sendSuccess(() -> Component.literal("Disabled wool %s".formatted(color.getSerializedName())), true);
            return 1;
        } else {
            source.sendFailure(Component.literal("Failed to disable wool %s".formatted(color.getSerializedName())));
            return 0;
        }
    }
    
    private static int unlock(CommandContext<CommandSourceStack> ctx, ServerPlayer player) throws CommandSyntaxException {
        var source = ctx.getSource();
        var monument = getWoolMonumentOrFail(ctx);
        var color = getWoolColorOrFail(ctx, monument);
        
        if (monument.unlock(color, player)) {
            source.sendSuccess(() -> Component.literal("Unlocked wool %s".formatted(color.getSerializedName())), true);
            return 1;
        } else {
            source.sendFailure(Component.literal("Failed to unlock wool %s".formatted(color.getSerializedName())));
            return 0;
        }
    }
    
    private static int pickup(CommandContext<CommandSourceStack> ctx, ServerPlayer player)
            throws CommandSyntaxException {
        var source = ctx.getSource();
        var monument = getWoolMonumentOrFail(ctx);
        var color = getWoolColorOrFail(ctx, monument);
        
        if (monument.pickup(color, player)) {
            source.sendSuccess(() -> Component.literal("Picked up wool %s".formatted(color.getSerializedName())), true);
            return 1;
        } else {
            source.sendFailure(Component.literal("Failed to pick up wool %s".formatted(color.getSerializedName())));
            return 0;
        }
    }
    
    private static int transfer(CommandContext<CommandSourceStack> ctx, ServerPlayer fromPlayer, ServerPlayer toPlayer)
            throws CommandSyntaxException {
        var source = ctx.getSource();
        var monument = getWoolMonumentOrFail(ctx);
        var color = getWoolColorOrFail(ctx, monument);
        
        if (monument.transfer(color, fromPlayer, toPlayer)) {
            source.sendSuccess(() -> Component.literal("Transferred wool %s".formatted(color.getSerializedName())), true);
            return 1;
        } else {
            source.sendFailure(Component.literal("Failed to transfer wool %s".formatted(color.getSerializedName())));
            return 0;
        }
    }
    
    private static int drop(CommandContext<CommandSourceStack> ctx, ServerPlayer player) throws CommandSyntaxException {
        var source = ctx.getSource();
        var monument = getWoolMonumentOrFail(ctx);
        var color = getWoolColorOrFail(ctx, monument);
        
        if (monument.drop(color, player)) {
            source.sendSuccess(() -> Component.literal("Dropped wool %s".formatted(color.getSerializedName())), true);
            return 1;
        } else {
            source.sendFailure(Component.literal("Failed to drop wool %s".formatted(color.getSerializedName())));
            return 0;
        }
    }
    
    private static int respawn(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        var source = ctx.getSource();
        var monument = getWoolMonumentOrFail(ctx);
        var color = getWoolColorOrFail(ctx, monument);
        
        if (monument.respawn(color)) {
            source.sendSuccess(() -> Component.literal("Respawned wool %s".formatted(color.getSerializedName())), true);
            return 1;
        } else {
            source.sendFailure(Component.literal("Failed to respawn wool %s".formatted(color.getSerializedName())));
            return 0;
        }
    }
    
    private static int submit(CommandContext<CommandSourceStack> ctx, ServerPlayer player)
            throws CommandSyntaxException {
        var source = ctx.getSource();
        var monument = getWoolMonumentOrFail(ctx);
        var color = getWoolColorOrFail(ctx, monument);
        
        if (monument.submit(color, player)) {
            source.sendSuccess(() -> Component.literal("Enabled submit %s".formatted(color.getSerializedName())), true);
            return 1;
        } else {
            source.sendFailure(Component.literal("Failed to submit wool %s".formatted(color.getSerializedName())));
            return 0;
        }
    }
}
