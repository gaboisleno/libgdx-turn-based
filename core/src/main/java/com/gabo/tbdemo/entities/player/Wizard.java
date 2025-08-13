package com.gabo.tbdemo.entities.player;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.gabo.tbdemo.entities.actions.HealAction;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Wizard extends PlayerUnit {
    static final String ATLAS = "atlases/wizard.atlas";

    public Wizard(float x, float y) {
        super(x, y);
        setName("Wizard");

        actions.add(0, new HealAction(this));

        animation = new AnimatedSprite(ATLAS);
        animation.setAnimation("idle");

        // Replace Base Stats //
        attackRange.circleAttackRange(2);
        MAX_MOVEMENT_CELLS = 2;
        MAX_HP = 1;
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
