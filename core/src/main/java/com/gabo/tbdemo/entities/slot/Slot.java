package com.gabo.tbdemo.entities.slot;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;

public class Slot extends Actor {

    Sprite sprite;

    public Slot(float x, float y) {
        setName("Slot");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_WIDTH);
        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/hero/slot.png")));
        sprite.setPosition(x, y);
        setVisible(false);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        sprite.draw(batch);
    }
}
