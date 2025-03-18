package com.gabo.tbdemo.entities.player.wizard;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.entities.skills.EndTurn;
import com.gabo.tbdemo.entities.skills.Melee;
import com.gabo.tbdemo.entities.skills.Movement;

public class Wizard extends PlayerUnit {

    public Wizard(float x, float y) {
        super(x, y);
        setName("Wizard");

        actionList.add(new Movement(this));
        actionList.add(new Melee(this));
        actionList.add(new EndTurn(this));

        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/wizard/wizard.png")));
    }

    @Override
    public void act(float delta) {
        sprite.setPosition(position.x, position.y);
        super.act(delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        sprite.draw(batch);
        super.draw(batch, parentAlpha);
    }
}
