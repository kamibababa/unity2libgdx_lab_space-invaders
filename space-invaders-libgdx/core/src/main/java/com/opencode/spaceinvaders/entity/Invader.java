package com.opencode.spaceinvaders.entity;

public class Invader {
    private float localX;
    private float localY;
    private final float width;
    private final float height;
    private final int score;
    private boolean alive;

    public Invader(float localX, float localY, float width, float height, int score) {
        this.localX = localX;
        this.localY = localY;
        this.width = width;
        this.height = height;
        this.score = score;
        this.alive = true;
    }

    public void revive() {
        alive = true;
    }

    public void kill() {
        alive = false;
    }

    public boolean alive() { return alive; }
    public float localX() { return localX; }
    public float localY() { return localY; }
    public float width() { return width; }
    public float height() { return height; }
    public int score() { return score; }
}
