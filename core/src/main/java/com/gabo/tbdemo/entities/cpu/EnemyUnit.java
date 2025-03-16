package com.gabo.tbdemo.entities.cpu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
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
        Texture texture = new Texture(Gdx.files.internal("sprites/thief/thief.png"));
        sprite = new Sprite(texture);
        sprite.setPosition(getX(), getY());

        GameManager.getInstance().addPhaseListener(this);

        Vector2 myCell = getGridPosition();
        GameManager.getInstance().occupiedCells.add(new Vector2((myCell.x), (myCell.y)));

    }

    @Override
    public void onPhaseChange(String phase) {
        // Test pourposes
        if (phase.equals(GameManager.GameState.ENEMY_TURN.toString())) {
            active = true; // Refresh the unit to act again
        }
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                active = false;
                GameManager.getInstance().unitTurnEnd();
            }
        }, 3);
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
    }

    @Override
    public void receiveDamage(float damage) {
        // TODO Auto-generated method stub
    }

    @Override
    public void endTurn() {
        // TODO Auto-generated method stub

    }

    @Override
    public void executeAction(String actionName) {
        // TODO Auto-generated method stub

    }

}
