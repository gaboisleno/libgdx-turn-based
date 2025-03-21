package com.gabo.tbdemo.entities.player.archer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.gabo.tbdemo.entities.SkillAreaType;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.entities.skills.EndTurn;
import com.gabo.tbdemo.entities.skills.Melee;
import com.gabo.tbdemo.entities.skills.Movement;

public class Archer extends PlayerUnit {

    public Archer(float x, float y) {
        super(x, y);
        setName("Archer");

        actionList.add(new Movement(this));
        actionList.add(new Melee(this));
        actionList.add(new EndTurn(this));

        skillAreaType = SkillAreaType.CROSSLINE;

        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/archer/archer.png")));

        // Replace Base Stats
        ATTACK_RADIUS = 32;
        MOVEMENT_RADIUS = 32;
        MAX_HP = 8;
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
