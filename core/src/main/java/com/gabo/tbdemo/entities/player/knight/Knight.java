package com.gabo.tbdemo.entities.player.knight;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.gabo.tbdemo.entities.SkillAreaType;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.entities.skills.EndTurn;
import com.gabo.tbdemo.entities.skills.Melee;
import com.gabo.tbdemo.entities.skills.Movement;

public class Knight extends PlayerUnit {
    private Texture textureDot;

    public Knight(float x, float y) {
        super(x, y);
        setName("Knight");

        actionList.add(new Movement(this));
        actionList.add(new Melee(this));
        actionList.add(new EndTurn(this));

        skillAreaType = SkillAreaType.RADIUS;

        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/knight/knight.png")));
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
        if (!active) {
            sprite.setColor(0.5f, 0.5f, 0.5f, 1f);
        } else {
            sprite.setColor(1f, 1f, 1f, 1f);
        }
        sprite.draw(batch);
        super.draw(batch, parentAlpha);
    }
}