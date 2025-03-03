package com.gabo.tbdemo.stages.worlds;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.hero.Hero;
import com.gabo.tbdemo.utils.MapBuilder;

public class TestStage extends Stage {
    MapBuilder mapBuilder;
    MapRenderer mapRenderer;

    public TestStage() {
        setViewport(new FitViewport(Core.VWIDTH, Core.VHEIGHT));
        mapBuilder = new MapBuilder("maps/testmap.tmx", this);
        mapRenderer = mapBuilder.getMapRenderer();

        getCamera().position.set(
                mapBuilder.getMapWidth() / 2,
                mapBuilder.getMapHeight() / 2,
                0);
        getCamera().update();

        if (Core.DEBUG) {
        }
        setDebugAll(true);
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
        Actor hero = getRoot().findActor("Hero");
        if (hero != null) {
            ((Hero) hero).onClick(screenX, screenY);
        }

        return super.touchDown(screenX, screenY, pointer, button);
    }
}
