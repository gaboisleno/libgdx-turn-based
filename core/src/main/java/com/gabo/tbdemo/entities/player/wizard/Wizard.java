package com.gabo.tbdemo.entities.player.wizard;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.entities.skills.EndTurn;
import com.gabo.tbdemo.entities.skills.Fireball;
import com.gabo.tbdemo.entities.skills.Movement;

public class Wizard extends PlayerUnit {

    public Wizard(float x, float y) {
        super(x, y);
        setName("Wizard");

        actionList.add(new Movement(this));
        actionList.add(new Fireball(this));
        actionList.add(new EndTurn(this));

        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/wizard/wizard.png")));
    }

    @Override
    public void act(float delta) {
        switch (state) {
            case WALKING:
                if (!position.epsilonEquals(targetPosition, 0.5f)) {
                    position.lerp(targetPosition, SPEED * delta);
                } else {
                    moveTo();
                }
                break;

            case ATTACK:
                endTurn();
                break;

            default:
                break;
        }
        sprite.setPosition(position.x, position.y);
        super.act(delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        switch (state) {
            case IDLE:
                batch.end();
                drawWalkDistance();
                batch.begin();
                break;

            case AIMING:
                batch.end();
                drawAttackDistance();
                batch.begin();
                break;

            case WALKING:
                break;

            case ATTACK:
                break;

            default:
                break;
        }
        if (!active) {
            sprite.setColor(0.5f, 0.5f, 0.5f, 1f);
        } else {
            sprite.setColor(1f, 1f, 1f, 1f);
        }
        sprite.draw(batch);
        super.draw(batch, parentAlpha);
    }
}
