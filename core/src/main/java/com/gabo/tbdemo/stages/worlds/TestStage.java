package com.gabo.tbdemo.stages.worlds;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.MapBuilder;

public class TestStage extends Stage {
    private MapBuilder mapBuilder;
    private MapRenderer mapRenderer;
    private GameManager gameManager;

    public TestStage() {
        setViewport(new FitViewport(Core.VWIDTH, Core.VHEIGHT));
        mapBuilder = new MapBuilder("maps/testmap.tmx", this);
        mapRenderer = mapBuilder.getMapRenderer();

        getCamera().position.set(
                mapBuilder.getMapWidth() / 2,
                mapBuilder.getMapHeight() / 2,
                0);
        getCamera().update();
        gameManager = GameManager.getInstance();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
    }

    @Override
    public void draw() {
        mapRenderer.setView((OrthographicCamera) getCamera());
        mapRenderer.render();
        super.draw();
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        gameManager.notifyUnitClick(screenX, screenY);
        return super.touchDown(screenX, screenY, pointer, button);
    }
}
