package com.gabo.tbdemo.entities.player.knight;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Knight extends PlayerUnit {
    static final String ATLAS = "atlases/knight.atlas";

    public Knight(float x, float y) {
        super(x, y);
        setName("Knight");

        animation = new AnimatedSprite(ATLAS);
        animation.setAnimation("idle");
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