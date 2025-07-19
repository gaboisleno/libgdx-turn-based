package com.gabo.tbdemo.entities.ui;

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

            float unitCenterX = unit.getX() + unit.getWidth() / 2;
            float unitTopY = unit.getY() + unit.getHeight() + 4; // más margen
            float totalWidth = unit.MAX_HP * 4 - 1;
            float startX = unitCenterX - totalWidth / 2f;

            Color c1 = unit instanceof EnemyUnit ? Color.RED : Color.GREEN;
            Color c2 = unit instanceof EnemyUnit ? Color.DARK_GRAY : Color.DARK_GRAY;

            for (int i = 0; i < unit.MAX_HP; i++) {
                shapeRenderer.setColor(unit.hp > i ? c1 : c2);
                shapeRenderer.rect(startX + (i * 4), unitTopY, 3, 2); // más visible
            }
        }

        shapeRenderer.end();
        batch.begin();
    }
}
