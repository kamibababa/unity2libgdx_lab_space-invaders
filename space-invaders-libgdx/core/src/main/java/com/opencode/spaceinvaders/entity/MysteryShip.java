package com.opencode.spaceinvaders.entity;

public class MysteryShip {
    private float x;
    private final float y;
    private final float width;
    private final float height;
    private final float speed;
    private final int score;
    private int direction = -1;
    private boolean active;
    private float cooldown;

    public MysteryShip(float y, float width, float height, float speed, int score, float initialCooldown) {
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.score = score;
        this.cooldown = initialCooldown;
    }

    public void update(float delta, float minX, float maxX) {
        if (!active) {
            cooldown -= delta;
            if (cooldown <= 0f) {
                spawn(minX, maxX);
            }
            return;
        }

        x += direction * speed * delta;
        if (x < minX - width || x > maxX + width) {
            despawn(15f);
        }
    }

    private void spawn(float minX, float maxX) {
        direction *= -1;
        x = direction > 0 ? minX - width : maxX + width;
        active = true;
    }

    public void despawn(float nextCooldown) {
        active = false;
        cooldown = nextCooldown;
    }

    public boolean active() { return active; }
    public float x() { return x; }
    public float y() { return y; }
    public float width() { return width; }
    public float height() { return height; }
    public int score() { return score; }
}
