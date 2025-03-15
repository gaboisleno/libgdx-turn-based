package com.gabo.tbdemo.entities.cursor;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Cursor extends Actor {
    static final String ATLAS = "sprites/cursor/atlas/cursor.atlas";

    Vector3 worldPos;
    AnimatedSprite animatedSprite;

    public Cursor() {
        setName("Cursor");
        setSize(Core.CELL_WIDTH, Core.CELL_HEIGHT);
        setTouchable(Touchable.disabled);

        worldPos = new Vector3();

        TextureAtlas altas = new TextureAtlas(ATLAS);
        animatedSprite = new AnimatedSprite(altas);
        animatedSprite.setAnimation("cursor", false);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (getStage() == null)
            return;
        /*
         * worldPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
         * 
         * getStage().getCamera().unproject(worldPos);
         * 
         * int posX = (int) (worldPos.x / Core.CELL_WIDTH) * Core.CELL_WIDTH;
         * int posY = (int) (worldPos.y / Core.CELL_HEIGHT) * Core.CELL_HEIGHT;
         * 
         * setPosition(posX, posY);
         */
        animatedSprite.update(delta, getX(), getY());

    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        animatedSprite.draw(batch);
    }
}
