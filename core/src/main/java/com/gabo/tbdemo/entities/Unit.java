package com.gabo.tbdemo.entities;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.Pathfinder;

public abstract class Unit extends Actor implements PhaseListener {
    protected int ATTACK_RADIUS = 16;
    protected int MOVEMENT_RADIUS = 32;
    protected float SPEED = 10f;

    public UnitStates state;
    public boolean active = true;

    protected List<Vector2> path;
    protected Pathfinder pathfinder;
    protected ShapeRenderer shapeRenderer;
    protected GameManager gameManager;

    // This method is a callback fired when the game phase change
    public abstract void onPhaseChange(String phase);

    public abstract void onFocus();

    public abstract void onBlur();

    public abstract void onClick(float x, float y);

    public Vector2 getGridPosition() {
        int myX = (int) getX() / Core.CELL_WIDTH;
        int myY = (int) getY() / Core.CELL_WIDTH;
        return new Vector2(myX, myY);
    }

    protected void drawWalkDistance() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);

        float startX = getX();
        float startY = getY();

        int range = (int) Math.ceil(MOVEMENT_RADIUS / Core.CELL_WIDTH);

        for (int i = -range; i <= range; i++) {
            for (int j = -range; j <= range; j++) {

                int x = (int) startX + i * Core.CELL_WIDTH;
                int y = (int) startY + j * Core.CELL_WIDTH;

                float distance = (float) Math.sqrt(Math.pow(x - getX(), 2) + Math.pow(y - getY(), 2));

                shapeRenderer.setColor(0f, 1f, 0f, .5f);

                int cellX = (int) x / Core.CELL_WIDTH;
                int cellY = (int) y / Core.CELL_WIDTH;

                if (gameManager.occupiedCells.contains(new Vector2(cellX, cellY))) {
                    shapeRenderer.setColor(1f, 0f, 0f, .5f);
                }

                if (distance > MOVEMENT_RADIUS) {
                    continue;
                }

                shapeRenderer.rect(x + 1, y + 1, Core.CELL_WIDTH - 2, Core.CELL_WIDTH - 2);
            }

        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    protected void drawAttackDistance() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);

        float startX = getX();
        float startY = getY();

        int range = (int) Math.ceil(ATTACK_RADIUS / Core.CELL_WIDTH);

        for (int i = -range; i <= range; i++) {
            for (int j = -range; j <= range; j++) {

                int x = (int) startX + i * Core.CELL_WIDTH;
                int y = (int) startY + j * Core.CELL_WIDTH;

                float distance = (float) Math.sqrt(Math.pow(x - getX(), 2) + Math.pow(y - getY(), 2));

                shapeRenderer.setColor(1f, 1f, 0f, .3f);

                if (distance > ATTACK_RADIUS) {
                    continue;
                }

                shapeRenderer.rect(x + 1, y + 1, Core.CELL_WIDTH - 2, Core.CELL_WIDTH - 2);
            }

        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }
}
