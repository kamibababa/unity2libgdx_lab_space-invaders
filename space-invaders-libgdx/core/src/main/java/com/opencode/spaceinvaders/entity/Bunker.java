package com.opencode.spaceinvaders.entity;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;

public class Bunker {
    private final float x;
    private final float y;
    private final float width;
    private final float height;
    private final Pixmap sourcePixmap;
    private final Pixmap splatPixmap;
    private Pixmap workPixmap;
    private Texture texture;
    private boolean active;

    public Bunker(float x, float y, float width, float height, Pixmap sourcePixmap, Pixmap splatPixmap) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.sourcePixmap = sourcePixmap;
        this.splatPixmap = splatPixmap;
        reset();
    }

    public void reset() {
        if (workPixmap != null) {
            workPixmap.dispose();
        }
        workPixmap = new Pixmap(sourcePixmap.getWidth(), sourcePixmap.getHeight(), sourcePixmap.getFormat());
        workPixmap.drawPixmap(sourcePixmap, 0, 0);
        refreshTexture();
        active = true;
    }

    public boolean applySplat(float worldX, float worldY) {
        if (!active) {
            return false;
        }
        destroyFully();
        return true;
    }

    private int solidPixelCount() {
        int count = 0;
        for (int y = 0; y < workPixmap.getHeight(); y++) {
            for (int x = 0; x < workPixmap.getWidth(); x++) {
                if ((workPixmap.getPixel(x, y) & 0xff) > 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private void refreshTexture() {
        if (texture != null) {
            texture.dispose();
        }
        texture = new Texture(workPixmap);
        texture.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
    }

    private int worldToPixelX(float worldX) {
        float local = (worldX - (x - width * 0.5f)) / width;
        return (int) (local * workPixmap.getWidth());
    }

    private int worldToPixelY(float worldY) {
        float local = (worldY - (y - height * 0.5f)) / height;
        return (int) (local * workPixmap.getHeight());
    }

    private boolean inBounds(int px, int py) {
        return px >= 0 && py >= 0 && px < workPixmap.getWidth() && py < workPixmap.getHeight();
    }

    public void destroyFully() {
        active = false;
    }

    public boolean active() { return active; }
    public float x() { return x; }
    public float y() { return y; }
    public float width() { return width; }
    public float height() { return height; }
    public Texture texture() { return texture; }

    public void dispose() {
        if (workPixmap != null) {
            workPixmap.dispose();
        }
        if (texture != null) {
            texture.dispose();
        }
    }
}
