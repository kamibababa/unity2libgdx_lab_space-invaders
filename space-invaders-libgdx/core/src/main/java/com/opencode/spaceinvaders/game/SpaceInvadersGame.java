package com.opencode.spaceinvaders.game;

import com.badlogic.gdx.Game;
import com.opencode.spaceinvaders.screen.GameScreen;

public class SpaceInvadersGame extends Game {
    @Override
    public void create() {
        setScreen(new GameScreen());
    }
}
