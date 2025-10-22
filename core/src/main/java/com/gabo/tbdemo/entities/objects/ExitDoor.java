package com.gabo.tbdemo.entities.objects;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.units.allies.PlayerUnit;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.stages.core.interfaces.PhaseListener;
import com.gabo.tbdemo.stages.worlds.events.LevelCompleteEvent;

public class ExitDoor extends Actor implements PhaseListener {
    int cellX, cellY;
    GameManager gameManager;
    ShapeRenderer shape;
    Sprite sprite;

    float blinkInterval = 0.4f;
    float blinkTimer = 0f;
    boolean visible = true;

    public ExitDoor(float x, float y) {
        setName("ExitDoor");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_WIDTH);

        shape = new ShapeRenderer();
        cellX = (int) x / Core.CELL_WIDTH;
        cellY = (int) y / Core.CELL_WIDTH;

        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/exit.png")));
        sprite.setPosition(x, y);

        gameManager = GameManager.getInstance();

        gameManager.cellManager.occupyCell(new Vector2(cellX, cellY), this);
        gameManager.addPhaseListener(this);
    }

    @Override
    public void onPhaseChange(String phase) {
        List<Actor> list = gameManager.cellManager.getElementAtCell(new Vector2(cellX, cellY));

        if (list != null && list.size() > 1) {
            for (Actor actor : list) {
                if (actor instanceof PlayerUnit) {
                    fire(new LevelCompleteEvent(this));
                    return;
                }
            }
        }
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        blinkTimer += delta;
        if (blinkTimer >= blinkInterval) {
            blinkTimer = 0;
            visible = !visible;
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        if (!visible)
            return;
        sprite.draw(batch);
    }

}
