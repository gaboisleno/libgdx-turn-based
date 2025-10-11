package com.gabo.tbdemo.stages.worlds;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.interfaces.UnitListener;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.MapBuilder;

public class Level extends Stage implements PhaseListener, UnitListener {
    public MapBuilder mapBuilder;
    private MapRenderer mapRenderer;
    private GameManager gameManager;
    public String mapPath;
    public String objetive;

    Texture lifePoint = new Texture(Gdx.files.internal("hud/life_point.png"));
    Texture hurtPoint = new Texture(Gdx.files.internal("hud/hurt_point.png"));

    public Level(String mapPath) {
        setDebugAll(Core.DEBUG);

        this.mapPath = mapPath;

        gameManager = GameManager.getInstance();

        // Since gamemanager is a singleton, make sure to reset the occupied cells
        // before generate the new map
        gameManager.cellManager.clear();

        gameManager.addPhaseListener(this);
        gameManager.addUnitListener(this);

        setViewport(new FitViewport(Core.VWIDTH, Core.VHEIGHT));
        mapBuilder = new MapBuilder(this.mapPath, this);
        mapRenderer = mapBuilder.getMapRenderer();

        getCamera().position.set(
                mapBuilder.getMapWidth() / 2,
                mapBuilder.getMapHeight() / 2,
                0);
        getCamera().update();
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

        Batch batch = getBatch();
        batch.begin();
        drawLifeBars();
        batch.end();
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        gameManager.notifyUnitClick(screenX, screenY);
        return super.touchDown(screenX, screenY, pointer, button);
    }

    void drawLifeBars() {
        Batch batch = getBatch();

        List<Unit> units = gameManager.getAllUnits();
        for (Unit unit : units) {
            float unitCenterX = unit.getX() + unit.getWidth() / 2f;
            float unitTopY = unit.getY() + unit.getHeight() + 4;
            float startX = unitCenterX - (unit.MAX_HP * 4) / 2f;

            for (int i = 0; i < unit.MAX_HP; i++) {
                batch.draw(unit.hp > i ? lifePoint : hurtPoint,
                        startX + (i * (lifePoint.getWidth() - 1)),
                        unitTopY,
                        lifePoint.getWidth(),
                        lifePoint.getHeight());
            }
        }
    }

    @Override
    public void onUnitChange(Unit unit) {

    }

    @Override
    public void onPhaseChange(String phase) {
        /*
         * if (emptyUnits(MapBuilder.ENEMY_GROUP)) {
         * makeAllUnitsWait(MapBuilder.ALLY_GROUP);
         * setGameState(GameState.GAME_WIN);
         * return;
         * } else if (emptyUnits(MapBuilder.ALLY_GROUP)) {
         * makeAllUnitsWait(MapBuilder.ENEMY_GROUP);
         * setGameState(GameState.GAME_LOSE);
         * return;
         * }
         */
    }
}
