package com.opencode.spaceinvaders.entity;

public class Player {
    private float centerX;
    private float centerY;
    private final float width;
    private final float height;
    private final float speed;

    public Player(float centerX, float centerY, float width, float height, float speed) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.width = width;
        this.height = height;
        this.speed = speed;
    }

    public void move(float axis, float delta, float minX, float maxX) {
        centerX += axis * speed * delta;
        float half = width * 0.5f;
        if (centerX - half < minX) {
            centerX = minX + half;
        }
        if (centerX + half > maxX) {
            centerX = maxX - half;
        }
    }

    public float x() { return centerX; }
    public float y() { return centerY; }
    public float width() { return width; }
    public float height() { return height; }
}
