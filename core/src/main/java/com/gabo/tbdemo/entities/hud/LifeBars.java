package com.gabo.tbdemo.entities.hud;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.cpu.EnemyUnit;
import com.gabo.tbdemo.stages.core.GameManager;

/*
 * This class is used to draw the life bars or life points of all the units
 * It's centralized here to always draw on top of everything else
*/

public class LifeBars extends Actor {
    private GameManager gameManager;
    private ShapeRenderer shapeRenderer;

    public LifeBars() {
        super();
        shapeRenderer = new ShapeRenderer();
        gameManager = GameManager.getInstance();
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        drawLives(batch);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        toFront();
    }

    protected void drawLives(Batch batch) {
        batch.end();

        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);

        List<Unit> units = gameManager.getAllUnits();

        for (Unit unit : units) {
            float unitCenterX = unit.getX() + unit.getWidth() / 2f;
            float unitTopY = unit.getY() + unit.getHeight() + 4;

            float startX = unitCenterX - (unit.MAX_HP * 4) / 2f;

            Color activeColor = unit instanceof EnemyUnit ? Color.RED : Color.GREEN;
            Color inactiveColor = Color.DARK_GRAY;

            for (int i = 0; i < unit.MAX_HP; i++) {
                shapeRenderer.setColor(unit.hp > i ? activeColor : inactiveColor);
                shapeRenderer.rect(startX + (i * 4), unitTopY, 3, 3); // cuadraditos
            }
        }

        shapeRenderer.end();
        batch.begin();
    }
}
