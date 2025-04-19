package com.gabo.tbdemo.entities.cpu;

import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Timer;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class EnemyUnit extends Unit {
    static final String ATLAS = "atlases/knight.atlas";

    public EnemyUnit(float x, float y) {
        setName("Enemy");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);

        isEnemy = true;

        position = new Vector2(x, y);

        animation = new AnimatedSprite(ATLAS);
        animation.setAnimation("idle");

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
            animation.setPlayMode(PlayMode.LOOP);
        } else {
            active = false;
        }
    }

    @Override
    public void act(float delta) {
        super.act(delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
    }

    @Override
    public void endTurn() {
        active = false;
        animation.setPlayMode(PlayMode.NORMAL);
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
