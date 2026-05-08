package com.opencode.spaceinvaders.entity;

public class Missile {
    private float x;
    private float y;
    private final float width;
    private final float height;
    private final float speed;
    private boolean active;

    public Missile(float width, float height, float speed) {
        this.width = width;
        this.height = height;
        this.speed = speed;
    }

    public void spawn(float x, float y) {
        this.x = x;
        this.y = y;
        this.active = true;
    }

    public void update(float delta) {
        if (!active) return;
        y -= speed * delta;
    }

    public void deactivate() { active = false; }
    public boolean active() { return active; }
    public float x() { return x; }
    public float y() { return y; }
    public float width() { return width; }
    public float height() { return height; }
}
