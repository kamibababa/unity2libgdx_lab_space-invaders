package com.opencode.spaceinvaders.entity;

import com.badlogic.gdx.utils.Array;

public class InvaderFormation {
    private final Array<Invader> invaders;
    private final int rows;
    private final int columns;
    private final float spacing;
    private final float stepDown;
    private float originX;
    private float originY;
    private float direction;
    private final float baseSpeed;

    public InvaderFormation(int rows, int columns, float spacing, float stepDown, float originX, float originY, float baseSpeed) {
        this.rows = rows;
        this.columns = columns;
        this.spacing = spacing;
        this.stepDown = stepDown;
        this.originX = originX;
        this.originY = originY;
        this.baseSpeed = baseSpeed;
        this.direction = 1f;
        this.invaders = new Array<>();
        createGrid();
    }

    private void createGrid() {
        invaders.clear();
        float width = spacing * (columns - 1);
        float height = spacing * (rows - 1);
        float left = -width * 0.5f;
        float bottom = -height * 0.5f;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                float x = left + col * spacing;
                float y = bottom + row * spacing;
                int score = row >= 4 ? 30 : (row >= 2 ? 20 : 10);
                invaders.add(new Invader(x, y, 1.2f, 0.8f, score));
            }
        }
    }

    public void reset(float startX, float startY) {
        originX = startX;
        originY = startY;
        direction = 1f;
        for (Invader invader : invaders) {
            invader.revive();
        }
    }

    public void update(float delta, float minX, float maxX) {
        float speed = speedByKills();
        originX += direction * speed * delta;

        if (reachedEdge(minX, maxX)) {
            direction *= -1f;
            originY -= stepDown;
        }
    }

    private float speedByKills() {
        int total = rows * columns;
        int killed = total - aliveCount();
        float t = killed / (float) total;
        return baseSpeed + 3.5f * t;
    }

    private boolean reachedEdge(float minX, float maxX) {
        for (Invader invader : invaders) {
            if (!invader.alive()) {
                continue;
            }
            float worldX = worldX(invader);
            float half = invader.width() * 0.5f;
            if (direction > 0f && worldX + half >= maxX - 0.5f) {
                return true;
            }
            if (direction < 0f && worldX - half <= minX + 0.5f) {
                return true;
            }
        }
        return false;
    }

    public float worldX(Invader invader) { return originX + invader.localX(); }
    public float worldY(Invader invader) { return originY + invader.localY(); }
    public float lowestAliveY() {
        float lowest = Float.MAX_VALUE;
        for (Invader invader : invaders) {
            if (!invader.alive()) {
                continue;
            }
            float y = worldY(invader) - invader.height() * 0.5f;
            if (y < lowest) {
                lowest = y;
            }
        }
        return lowest == Float.MAX_VALUE ? 999f : lowest;
    }

    public int aliveCount() {
        int count = 0;
        for (Invader invader : invaders) {
            if (invader.alive()) {
                count++;
            }
        }
        return count;
    }

    public Array<Invader> invaders() {
        return invaders;
    }
}
