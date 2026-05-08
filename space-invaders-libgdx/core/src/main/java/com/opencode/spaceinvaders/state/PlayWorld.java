package com.opencode.spaceinvaders.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import com.opencode.spaceinvaders.asset.AssetRegistry;
import com.opencode.spaceinvaders.entity.Bunker;
import com.opencode.spaceinvaders.entity.Invader;
import com.opencode.spaceinvaders.entity.InvaderFormation;
import com.opencode.spaceinvaders.entity.Laser;
import com.opencode.spaceinvaders.entity.Missile;
import com.opencode.spaceinvaders.entity.MysteryShip;
import com.opencode.spaceinvaders.entity.Player;

public class PlayWorld {
    private final float worldWidth;
    private final float worldHeight;
    private final GameState gameState;
    private final AssetRegistry assets;
    private final Player player;
    private final Laser laser;
    private final InvaderFormation formation;
    private final MysteryShip mysteryShip;
    private final Array<Bunker> bunkers;
    private final Array<Missile> missiles;
    private final Pool<Missile> missilePool;
    private float missileCooldown;
    private float respawnTimer;
    private float invaderAnimTimer;
    private int invaderAnimFrame;

    public PlayWorld(float worldWidth, float worldHeight, GameState gameState, AssetRegistry assets) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.gameState = gameState;
        this.assets = assets;
        this.player = new Player(worldWidth * 0.5f, 2.0f, 1.8f, 1.0f, 14f);
        this.laser = new Laser(0.2f, 0.8f, 24f);
        this.formation = new InvaderFormation(5, 11, 1.5f, 0.8f, worldWidth * 0.5f, worldHeight - 4f, 2.2f);
        this.mysteryShip = new MysteryShip(worldHeight - 1.8f, 2.0f, 0.8f, 7f, 300, 8f);
        this.bunkers = createBunkers();
        this.missiles = new Array<>();
        this.missilePool = new Pool<Missile>() {
            @Override
            protected Missile newObject() {
                return new Missile(0.25f, 0.8f, 14f);
            }
        };
        this.missileCooldown = 1.1f;
    }

    public void update(float delta) {
        invaderAnimTimer += delta;
        if (invaderAnimTimer >= 0.45f) {
            invaderAnimTimer = 0f;
            invaderAnimFrame = (invaderAnimFrame + 1) % 2;
        }

        if (gameState.gameOver()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                gameState.reset();
                newRound();
            }
            return;
        }

        if (respawnTimer > 0f) {
            respawnTimer -= delta;
            if (respawnTimer <= 0f) {
                newRound();
            }
            return;
        }

        mysteryShip.update(delta, 0f, worldWidth);
        float axis = inputAxis();
        player.move(axis, delta, 0f, worldWidth);
        if (!laser.active() && Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            laser.spawn(player.x(), player.y() + player.height() * 0.7f);
        }
        laser.update(delta);
        if (laser.active() && laser.y() - laser.height() * 0.5f > worldHeight) {
            laser.deactivate();
        }

        formation.update(delta, 0f, worldWidth);
        updateMissiles(delta);
        trySpawnMissile(delta);
        checkLaserVsInvaders();
        checkLaserVsMysteryShip();
        checkLaserVsBunkers();
        checkMissileVsBunkers();
        checkMissileVsPlayer();
        checkInvaderVsBunkers();

        if (formation.aliveCount() == 0) {
            newRound();
            return;
        }

        if (formation.lowestAliveY() <= player.y() + 1.0f) {
            killPlayer();
        }
    }

    private Array<Bunker> createBunkers() {
        Array<Bunker> result = new Array<>();
        Pixmap base = assets.bunkerPixmap();
        Pixmap splat = assets.splatPixmap();
        float y = 4.8f;
        result.add(new Bunker(worldWidth * 0.2f, y, 2.6f, 1.2f, base, splat));
        result.add(new Bunker(worldWidth * 0.4f, y, 2.6f, 1.2f, base, splat));
        result.add(new Bunker(worldWidth * 0.6f, y, 2.6f, 1.2f, base, splat));
        result.add(new Bunker(worldWidth * 0.8f, y, 2.6f, 1.2f, base, splat));
        base.dispose();
        splat.dispose();
        return result;
    }

    private void updateMissiles(float delta) {
        for (int i = missiles.size - 1; i >= 0; i--) {
            Missile missile = missiles.get(i);
            missile.update(delta);
            if (missile.y() + missile.height() * 0.5f < 0f) {
                missile.deactivate();
                missiles.removeIndex(i);
                missilePool.free(missile);
            }
        }
    }

    private void trySpawnMissile(float delta) {
        missileCooldown -= delta;
        if (missileCooldown > 0f || formation.aliveCount() == 0) {
            return;
        }
        missileCooldown = 0.9f;
        int alive = formation.aliveCount();
        for (Invader invader : formation.invaders()) {
            if (!invader.alive()) continue;
            if (MathUtils.random() < (1f / alive)) {
                Missile missile = missilePool.obtain();
                missile.spawn(formation.worldX(invader), formation.worldY(invader) - 0.5f);
                missiles.add(missile);
                return;
            }
        }
    }

    private void checkLaserVsInvaders() {
        if (!laser.active()) return;
        for (Invader invader : formation.invaders()) {
            if (!invader.alive()) continue;
            if (overlap(laser.x(), laser.y(), laser.width(), laser.height(), formation.worldX(invader), formation.worldY(invader), invader.width(), invader.height())) {
                invader.kill();
                laser.deactivate();
                gameState.addScore(invader.score());
                return;
            }
        }
    }

    private void checkLaserVsMysteryShip() {
        if (!laser.active() || !mysteryShip.active()) return;
        if (overlap(laser.x(), laser.y(), laser.width(), laser.height(), mysteryShip.x(), mysteryShip.y(), mysteryShip.width(), mysteryShip.height())) {
            laser.deactivate();
            mysteryShip.despawn(15f);
            gameState.addScore(mysteryShip.score());
        }
    }

    private void checkLaserVsBunkers() {
        if (!laser.active()) return;
        for (Bunker bunker : bunkers) {
            if (!bunker.active()) continue;
            if (overlap(laser.x(), laser.y(), laser.width(), laser.height(), bunker.x(), bunker.y(), bunker.width(), bunker.height())) {
                laser.deactivate();
                bunker.applySplat(laser.x(), laser.y());
                return;
            }
        }
    }

    private void checkMissileVsBunkers() {
        for (int i = missiles.size - 1; i >= 0; i--) {
            Missile missile = missiles.get(i);
            if (!missile.active()) continue;
            for (Bunker bunker : bunkers) {
                if (!bunker.active()) continue;
                if (overlap(missile.x(), missile.y(), missile.width(), missile.height(), bunker.x(), bunker.y(), bunker.width(), bunker.height())) {
                    bunker.applySplat(missile.x(), missile.y());
                    missile.deactivate();
                    missiles.removeIndex(i);
                    missilePool.free(missile);
                    break;
                }
            }
        }
    }

    private void checkMissileVsPlayer() {
        for (int i = missiles.size - 1; i >= 0; i--) {
            Missile missile = missiles.get(i);
            if (!missile.active()) continue;
            if (overlap(missile.x(), missile.y(), missile.width(), missile.height(), player.x(), player.y(), player.width(), player.height())) {
                missile.deactivate();
                missiles.removeIndex(i);
                missilePool.free(missile);
                killPlayer();
                return;
            }
        }
    }

    private void checkInvaderVsBunkers() {
        for (Invader invader : formation.invaders()) {
            if (!invader.alive()) continue;
            float ix = formation.worldX(invader);
            float iy = formation.worldY(invader);
            for (Bunker bunker : bunkers) {
                if (!bunker.active()) continue;
                if (overlap(ix, iy, invader.width(), invader.height(), bunker.x(), bunker.y(), bunker.width(), bunker.height())) {
                    bunker.destroyFully();
                }
            }
        }
    }

    private void killPlayer() {
        gameState.loseLife();
        laser.deactivate();
        clearMissiles();
        if (!gameState.gameOver()) {
            respawnTimer = 1f;
        }
    }

    private void newRound() {
        laser.deactivate();
        clearMissiles();
        formation.reset(worldWidth * 0.5f, worldHeight - 4f);
        for (Bunker bunker : bunkers) {
            bunker.reset();
        }
        mysteryShip.despawn(6f);
    }

    private void clearMissiles() {
        for (Missile missile : missiles) {
            missile.deactivate();
            missilePool.free(missile);
        }
        missiles.clear();
    }

    private float inputAxis() {
        float axis = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) axis -= 1f;
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) axis += 1f;
        return axis;
    }

    public void render(SpriteBatch batch, Texture pixel) {
        drawRect(batch, pixel, worldWidth * 0.5f, worldHeight * 0.5f, worldWidth, worldHeight, new Color(0.07f, 0.07f, 0.12f, 1f));
        drawTexture(batch, assets.playerTexture(), player.x(), player.y(), player.width(), player.height());

        if (laser.active()) {
            drawTexture(batch, assets.laserTexture(), laser.x(), laser.y(), laser.width(), laser.height());
        }

        for (Invader invader : formation.invaders()) {
            if (!invader.alive()) continue;
            Texture frame = invaderTexture(invader.score());
            drawTexture(batch, frame, formation.worldX(invader), formation.worldY(invader), invader.width(), invader.height());
        }

        if (mysteryShip.active()) {
            drawTexture(batch, assets.mysteryShipTexture(), mysteryShip.x(), mysteryShip.y(), mysteryShip.width(), mysteryShip.height());
        }

        for (Bunker bunker : bunkers) {
            if (!bunker.active()) continue;
            drawTexture(batch, bunker.texture(), bunker.x(), bunker.y(), bunker.width(), bunker.height());
        }

        for (Missile missile : missiles) {
            if (!missile.active()) continue;
            drawTexture(batch, assets.missileTexture(), missile.x(), missile.y(), missile.width(), missile.height());
        }
    }

    private Texture invaderTexture(int score) {
        int baseIndex;
        if (score >= 30) {
            baseIndex = 4;
        } else if (score >= 20) {
            baseIndex = 2;
        } else {
            baseIndex = 0;
        }
        return assets.invaderFrame(baseIndex + invaderAnimFrame);
    }

    private boolean overlap(float ax, float ay, float aw, float ah, float bx, float by, float bw, float bh) {
        return Math.abs(ax - bx) <= (aw * 0.5f + bw * 0.5f) && Math.abs(ay - by) <= (ah * 0.5f + bh * 0.5f);
    }

    private void drawRect(SpriteBatch batch, Texture pixel, float centerX, float centerY, float width, float height, Color color) {
        float prevR = batch.getColor().r;
        float prevG = batch.getColor().g;
        float prevB = batch.getColor().b;
        float prevA = batch.getColor().a;
        batch.setColor(color);
        batch.draw(pixel, centerX - width * 0.5f, centerY - height * 0.5f, width, height);
        batch.setColor(prevR, prevG, prevB, prevA);
    }

    private void drawTexture(SpriteBatch batch, Texture texture, float centerX, float centerY, float width, float height) {
        batch.draw(texture, centerX - width * 0.5f, centerY - height * 0.5f, width, height);
    }

    public void dispose() {
        for (Bunker bunker : bunkers) {
            bunker.dispose();
        }
    }
}
