package com.opencode.spaceinvaders.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.opencode.spaceinvaders.state.GameState;

public class HudRenderer {
    private final BitmapFont font;

    public HudRenderer(BitmapFont font) {
        this.font = font;
        this.font.setColor(Color.WHITE);
        this.font.getData().setScale(0.02f);
        this.font.setUseIntegerPositions(false);
    }

    public void render(SpriteBatch batch, GameState gameState, float worldWidth, float worldHeight) {
        font.draw(batch, "SCORE " + gameState.scoreLabel(), 1.0f, worldHeight - 1.0f);
        font.draw(batch, "LIVES " + gameState.lives(), worldWidth - 7.0f, worldHeight - 1.0f);
        if (gameState.gameOver()) {
            font.draw(batch, "GAME OVER - PRESS ENTER", worldWidth * 0.5f - 6.0f, worldHeight * 0.5f);
        }
    }
}
