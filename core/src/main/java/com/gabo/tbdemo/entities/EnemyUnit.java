package com.gabo.tbdemo.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.stages.core.GameManager;

public class EnemyUnit extends Actor implements PhaseListener {
    public boolean active;
    public UnitStates state;
    Sprite sprite;

    public EnemyUnit(float x, float y) {
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);
        Texture texture = new Texture(Gdx.files.internal("sprites/thief/thief.png"));
        sprite = new Sprite(texture);
        active = false;
        state = UnitStates.WAITING;
    }

    @Override
    public void onPhaseChange(String phase) {
        GameManager.getInstance().unitTurnEnd();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        sprite.draw(batch);
        super.draw(batch, parentAlpha);
    }

}
