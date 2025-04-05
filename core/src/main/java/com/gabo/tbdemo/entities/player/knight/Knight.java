package com.gabo.tbdemo.entities.player.knight;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.gabo.tbdemo.entities.SkillAreaType;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Knight extends PlayerUnit {
    static final String ATLAS = "atlases/knight.atlas";

    public Knight(float x, float y) {
        super(x, y);
        setName("Knight");
        skillAreaType = SkillAreaType.RADIUS;

        animation = new AnimatedSprite(ATLAS);
        animation.setAnimation("idle", false);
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

            case WALKING:
                /*
                 * 
                 * if (path != null && !path.isEmpty()) {
                 * path.forEach((Vector2 v) -> {
                 * batch.draw(textureDot, v.x * Core.CELL_WIDTH, v.y * Core.CELL_WIDTH);
                 * });
                 * }
                 */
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