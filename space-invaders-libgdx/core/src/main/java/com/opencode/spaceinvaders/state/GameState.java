package com.opencode.spaceinvaders.state;

public class GameState {
    private int score;
    private int lives;
    private boolean gameOver;

    public GameState() {
        reset();
    }

    public void reset() {
        score = 0;
        lives = 3;
        gameOver = false;
    }

    public void addScore(int amount) {
        score += Math.max(0, amount);
    }

    public void loseLife() {
        lives = Math.max(0, lives - 1);
        if (lives == 0) {
            gameOver = true;
        }
    }

    public String scoreLabel() {
        return String.format("%04d", score);
    }

    public int lives() {
        return lives;
    }

    public boolean gameOver() {
        return gameOver;
    }
}
