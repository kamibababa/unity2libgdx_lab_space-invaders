package com.opencode.spaceinvaders.asset;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.Array;

import java.io.File;

public class AssetRegistry {
    private Texture pixelTexture;
    private BitmapFont hudFont;
    private Texture playerTexture;
    private Texture laserTexture;
    private Texture missileTexture;
    private Texture mysteryShipTexture;
    private Texture bunkerTexture;
    private Texture splatTexture;
    private final Array<Texture> invaderFrames = new Array<>();

    public void load() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        pixelTexture = new Texture(pixmap);
        pixmap.dispose();

        hudFont = new BitmapFont();

        playerTexture = loadSprite("Player.png");
        laserTexture = loadSprite("Laser.png");
        missileTexture = loadSprite("Missile.png");
        mysteryShipTexture = loadSprite("MysteryShip.png");
        bunkerTexture = loadSprite("Bunker.png");
        splatTexture = loadSprite("Splat.png");

        invaderFrames.add(loadSprite("Invader_01-1.png"));
        invaderFrames.add(loadSprite("Invader_01-2.png"));
        invaderFrames.add(loadSprite("Invader_02-1.png"));
        invaderFrames.add(loadSprite("Invader_02-2.png"));
        invaderFrames.add(loadSprite("Invader_03-1.png"));
        invaderFrames.add(loadSprite("Invader_03-2.png"));
    }

    private Texture loadSprite(String fileName) {
        String userDir = System.getProperty("user.dir");
        File root = new File(userDir).getParentFile();
        File spriteFile = new File(root, "Assets" + File.separator + "Sprites" + File.separator + fileName);
        if (!spriteFile.exists()) {
            return pixelTexture;
        }
        return new Texture(spriteFile.getAbsolutePath());
    }

    public Texture pixelTexture() {
        return pixelTexture;
    }

    public BitmapFont hudFont() {
        return hudFont;
    }

    public Texture playerTexture() { return playerTexture; }
    public Texture laserTexture() { return laserTexture; }
    public Texture missileTexture() { return missileTexture; }
    public Texture mysteryShipTexture() { return mysteryShipTexture; }
    public Texture bunkerTexture() { return bunkerTexture; }
    public Texture splatTexture() { return splatTexture; }
    public Texture invaderFrame(int index) { return invaderFrames.get(index); }
    public Pixmap bunkerPixmap() {
        String path = new File(System.getProperty("user.dir")).getParent() + File.separator + "Assets" + File.separator + "Sprites" + File.separator + "Bunker.png";
        return new Pixmap(Gdx.files.absolute(path));
    }

    public Pixmap splatPixmap() {
        String path = new File(System.getProperty("user.dir")).getParent() + File.separator + "Assets" + File.separator + "Sprites" + File.separator + "Splat.png";
        return new Pixmap(Gdx.files.absolute(path));
    }

    public void dispose() {
        if (pixelTexture != null) {
            pixelTexture.dispose();
        }
        if (hudFont != null) {
            hudFont.dispose();
        }
        disposeTexture(playerTexture);
        disposeTexture(laserTexture);
        disposeTexture(missileTexture);
        disposeTexture(mysteryShipTexture);
        disposeTexture(bunkerTexture);
        disposeTexture(splatTexture);
        for (Texture invaderFrame : invaderFrames) {
            disposeTexture(invaderFrame);
        }
    }

    private void disposeTexture(Texture texture) {
        if (texture != null && texture != pixelTexture) {
            texture.dispose();
        }
    }
}
