package com.gabo.tbdemo.entities.cursor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;

public class Cursor extends Actor {

    Sprite sprite;
    Vector3 worldPos;

    public Cursor() {
        setName("Cursor");
        setSize(Core.CELL_WIDTH, Core.CELL_HEIGHT);

        Texture texture = new Texture(Gdx.files.internal("sprites/cursor.png"));
        sprite = new Sprite(texture);

        worldPos = new Vector3();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (getStage() == null)
            return;

        worldPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);

        getStage().getCamera().unproject(worldPos);

        int posX = (int) (worldPos.x / Core.CELL_WIDTH) * Core.CELL_WIDTH;
        int posY = (int) (worldPos.y / Core.CELL_HEIGHT) * Core.CELL_HEIGHT;

        setPosition(posX, posY);
        sprite.setPosition(posX, posY);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        sprite.draw(batch);
    }
}
