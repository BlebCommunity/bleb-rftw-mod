package com.blebcraft.blebrftw.client.gui;

import com.blebcraft.blebrftw.client.LogicalClient;
import com.blebcraft.blebrftw.payloads.GameStateMessage;
import com.blebcraft.blebrftw.payloads.StartGameMessage;
import com.blebcraft.blebrftw.payloads.StopGameMessage;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AdminScreen extends Screen {
    public AdminScreen() {
        super(Component.literal("RFTW Admin"));
    }

    private String stateMessage;
    private Button startGameButton;
    private Button stopGameButton;

    @Override
    protected void init() {
        super.init();

        var client = LogicalClient.getInstance();


        startGameButton =  Button.builder(
                        Component.literal("Start game"),
                        this::startGame
                )
                .bounds(
                        this.width / 2 - 50,
                        this.height / 2 - 10,
                        100,
                        20
                )
                .build();

        stopGameButton =  Button.builder(
                        Component.literal("Stop game"),
                        this::stopGame
                )
                .bounds(
                        this.width / 2 - 50,
                        this.height / 2 - 10,
                        100,
                        20
                )
                .build();

        this.addRenderableWidget(startGameButton);
        this.addRenderableWidget(stopGameButton);

        client.subscribeOnGameState(this::onGameState);
    }

    private void startGame(Button button){
        StartGameMessage.sendToServer();
    }

    private void stopGame(Button button){
        StopGameMessage.sendToServer();
    }

    private void onGameState(GameStateMessage state){
        if (state == null) {
            stateMessage = "No state received";
            return;
        }

        if (!state.gameExists()) {
            stateMessage = "Not started";
            startGameButton.visible = true;
            stopGameButton.visible = false;
        }
        else {
            stateMessage = "State: " + state.state();
            startGameButton.visible = false;
            stopGameButton.visible = true;
        }


    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        if (stateMessage == null)
            return;

        graphics.drawString(
                this.font,
                stateMessage,
                10,
                10,
                0xFFFFFF
        );
    }
}
