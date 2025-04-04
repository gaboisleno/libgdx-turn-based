package com.gabo.tbdemo.entities.player.archer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.gabo.tbdemo.entities.SkillAreaType;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Archer extends PlayerUnit {
    static final String ATLAS = "atlases/archer.atlas";

    public Archer(float x, float y) {
        super(x, y);
        setName("Archer");
        skillAreaType = SkillAreaType.CROSSLINE;

        animation = new AnimatedSprite(ATLAS);
        animation.setAnimation("idle", false);

        // Replace Base Stats
        ATTACK_RADIUS = 32;
        MOVEMENT_RADIUS = 32;
        MAX_HP = 4;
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
        animation.update(delta,
                position.x - animation.sprite.getWidth() / 4,
                position.y - animation.sprite.getHeight() / 4);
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
        animation.draw(batch);
        if (!active) {
            animation.sprite.setColor(0.5f, 0.5f, 0.5f, 1f);
            animation.setFrameSpeed(0);
        } else {
            animation.sprite.setColor(1f, 1f, 1f, 1f);
            animation.setFrameSpeed(0.2f);
        }
        super.draw(batch, parentAlpha);
        drawLives(batch, false);
    }
}
