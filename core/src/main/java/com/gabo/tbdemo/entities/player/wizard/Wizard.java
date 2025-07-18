package com.gabo.tbdemo.entities.player.wizard;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.gabo.tbdemo.entities.SkillAreaType;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Wizard extends PlayerUnit {
    static final String ATLAS = "atlases/wizard.atlas";

    public Wizard(float x, float y) {
        super(x, y);
        setName("Wizard");

        animation = new AnimatedSprite(ATLAS);
        animation.setAnimation("idle");

        // Replace Base Stats
        ATTACK_RADIUS = 32;
        MAX_MOVEMENT_CELLS = 1;
        skillAreaType = SkillAreaType.RADIUS;
        MAX_HP = 1;
        hp = MAX_HP;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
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
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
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
    }
}
