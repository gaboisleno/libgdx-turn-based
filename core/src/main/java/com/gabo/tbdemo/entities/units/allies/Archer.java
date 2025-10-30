package com.gabo.tbdemo.entities.units.allies;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.actions.AimAction;
import com.gabo.tbdemo.assets.Atlases;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Archer extends PlayerUnit {

    public Archer(float x, float y) {
        super(x, y);
        setName("Archer");

        actions.add(0, new AimAction(this));

        animation = new AnimatedSprite(Core.assets.get(Atlases.archer));
        animation.setAnimation("idle");

        // Replace Base Stats
        attackRange.crossAttackRange();
        MAX_MOVEMENT_CELLS = 2;
        MAX_HP = 3;
        hp = MAX_HP;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        switch (state) {
            case MOVING:
                if (!position.epsilonEquals(targetPosition, 0.5f)) {
                    position.lerp(targetPosition, SPEED * delta);
                } else {
                    moveTo();
                }
                break;

            case ATTACKING:
                endTurn();
                break;

            default:
                break;
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        switch (state) {
            case IDLE:
                break;

            case SELECTED:
                batch.end();
                drawWalkDistance();
                batch.begin();
                break;

            case AIMING:
                batch.end();
                drawAttackDistance();
                batch.begin();
                break;

            default:
                break;
        }
    }
}
