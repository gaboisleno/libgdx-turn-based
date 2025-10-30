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
import com.gabo.tbdemo.entities.units.Unit;
import com.gabo.tbdemo.entities.units.allies.PlayerUnit;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.stages.gui.GuiService;
import com.gabo.tbdemo.utils.MapBuilder;

public class LevelStage extends Stage {
    public MapBuilder mapBuilder;
    private MapRenderer mapRenderer;
    private GameManager gameManager;
    public String mapPath;

    public String objetive;
    public String welcomeMessage;

    Texture lifePoint = new Texture(Gdx.files.internal("hud/life_point.png"));
    Texture hurtPoint = new Texture(Gdx.files.internal("hud/hurt_point.png"));
    Texture emptyPoint = new Texture(Gdx.files.internal("hud/empty_point.png"));

    public LevelStage(String mapPath) {
        setDebugAll(Core.DEBUG);

        this.mapPath = mapPath;

        gameManager = GameManager.getInstance();
        // Since gamemanager is a singleton, make sure to reset the occupied cells
        // before generate the new map
        gameManager.cellManager.clear();

        setViewport(new FitViewport(Core.VWIDTH, Core.VHEIGHT));
        mapBuilder = new MapBuilder(this.mapPath, this);
        mapRenderer = mapBuilder.getMapRenderer();

        getCamera().position.set(
                mapBuilder.getMapWidth() / 2,
                mapBuilder.getMapHeight() / 2,
                0);
        getCamera().update();
    }

    public void setObjetive(String obj) {
        this.objetive = obj;
        switch (obj) {
            case "kill_all":
                gameManager.setObjetive(GameManager.Objetive.KILL_ALL);
                break;
            case "reach_exit":
                gameManager.setObjetive(GameManager.Objetive.REACH_EXIT);
                break;
            default:
                gameManager.setObjetive(null);
                break;
        }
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
                batch.draw(unit.hp > i ? (unit instanceof PlayerUnit ? lifePoint : hurtPoint) : emptyPoint,

                        startX + (i * (lifePoint.getWidth() - 1)),
                        unitTopY,
                        lifePoint.getWidth(),
                        lifePoint.getHeight());
            }
        }
    }

    public void welcomeMessage() {
        if (welcomeMessage != null) {
            GuiService.getInstance().showMessage(welcomeMessage);
        }
    }
}
