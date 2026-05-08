package com.opencode.spaceinvaders.entity;

public class Laser {
    private float centerX;
    private float centerY;
    private final float width;
    private final float height;
    private final float speed;
    private boolean active;

    public Laser(float width, float height, float speed) {
        this.width = width;
        this.height = height;
        this.speed = speed;
    }

    public boolean active() {
        return active;
    }

    public void spawn(float x, float y) {
        this.centerX = x;
        this.centerY = y;
        this.active = true;
    }

    public void update(float delta) {
        if (!active) {
            return;
        }
        centerY += speed * delta;
    }

    public void deactivate() {
        active = false;
    }

    public float x() { return centerX; }
    public float y() { return centerY; }
    public float width() { return width; }
    public float height() { return height; }
}
