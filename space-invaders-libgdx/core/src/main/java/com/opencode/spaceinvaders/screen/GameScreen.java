package com.opencode.spaceinvaders.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.opencode.spaceinvaders.asset.AssetRegistry;
import com.opencode.spaceinvaders.game.GameConfig;
import com.opencode.spaceinvaders.state.GameState;
import com.opencode.spaceinvaders.state.PlayWorld;
import com.opencode.spaceinvaders.ui.HudRenderer;

public class GameScreen extends ScreenAdapter {
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final SpriteBatch batch;
    private final AssetRegistry assets;
    private final GameState gameState;
    private final PlayWorld playWorld;
    private final HudRenderer hudRenderer;

    public GameScreen() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera);
        batch = new SpriteBatch();

        assets = new AssetRegistry();
        assets.load();

        gameState = new GameState();
        playWorld = new PlayWorld(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, gameState, assets);
        hudRenderer = new HudRenderer(assets.hudFont());
    }

    @Override
    public void show() {
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    @Override
    public void render(float delta) {
        playWorld.update(Math.min(delta, 1f / 30f));

        Gdx.gl.glClearColor(0.04f, 0.04f, 0.08f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply(true);
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();
        playWorld.render(batch, assets.pixelTexture());
        hudRenderer.render(batch, gameState, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        playWorld.dispose();
        batch.dispose();
        assets.dispose();
    }
}
