package com.gabo.tbdemo.entities.cpu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Timer;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.stages.core.GameManager;

public class EnemyUnit extends Unit {
    Sprite sprite;

    public EnemyUnit(float x, float y) {
        setName("Enemy");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);
        Texture texture = new Texture(Gdx.files.internal("sprites/knight/knight.png"));
        sprite = new Sprite(texture);
        sprite.setPosition(getX(), getY());

        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);

        Vector2 myCell = getGridPosition();
        gameManager.occupiedCells.add(new Vector2((myCell.x), (myCell.y)));
        shapeRenderer = new ShapeRenderer();
        MAX_HP = 3;
    }

    @Override
    public void onPhaseChange(String phase) {
        if (phase.equals(GameManager.GameState.ENEMY_TURN.toString())) {
            active = true; // Refresh the unit to act again
        }
    }

    @Override
    public void act(float delta) {
        super.act(delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (!active) {
            sprite.setColor(0.5f, 0.5f, 0.5f, 1f);
        } else {
            sprite.setColor(1f, 1f, 1f, 1f);
        }
        sprite.draw(batch);
        super.draw(batch, parentAlpha);

        drawLives(batch, true);
    }

    @Override
    public void endTurn() {
        active = false;
        gameManager.unitTurnEnd();
    }

    @Override
    public void attack(Unit target) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'attack'");
    }

    @Override
    public void aim() {
        // TODO Auto-generated method stub
    }

    @Override
    public void move() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'move'");
    }

    public void doSomething() {
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                endTurn();
            }
        }, 3);
    }
}
