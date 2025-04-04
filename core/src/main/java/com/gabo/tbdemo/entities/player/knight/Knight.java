package com.gabo.tbdemo.entities.player.knight;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.gabo.tbdemo.entities.SkillAreaType;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Knight extends PlayerUnit {
    static final String ATLAS = "atlases/knight.atlas";

    // TODO: remove this
    private Texture textureDot;

    public Knight(float x, float y) {
        super(x, y);
        setName("Knight");
        skillAreaType = SkillAreaType.RADIUS;

        animation = new AnimatedSprite(ATLAS);
        animation.setAnimation("idle", false);

        // TODO: remove this
        textureDot = new Texture(Gdx.files.internal("sprites/dot.png")); // should remove this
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