package com.gabo.tbdemo.entities.hero;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.utils.GameManager;
import com.gabo.tbdemo.utils.PhaseListener;

public class Hero extends Actor implements PhaseListener {
    static final float SPEED = 10f;

    enum States {
        WAITING,
        IDLE,
        MOVING,
        FACE_DIRECTION
    }

    Sprite sprite;
    ShapeRenderer shapeRenderer;
    Vector2 position, targetPosisiton;
    boolean isMoving;
    States state;

    public Hero(float x, float y) {
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);

        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/hero/hero.png")));
        sprite.setPosition(x, y);

        shapeRenderer = new ShapeRenderer();

        position = new Vector2(x, y);
        targetPosisiton = new Vector2(x, y);

        state = States.WAITING;

        GameManager.getInstance().addPhaseListener(this);
    }

    @Override
    public void act(float delta) {

        if (state == States.IDLE) {
            drawDistance();

            if (!isMoving) {
                if (Gdx.input.isKeyPressed(Keys.W)) {
                    moveTo(getX(), getY() + 32);
                }
                if (Gdx.input.isKeyPressed(Keys.S)) {
                    moveTo(getX(), getY() - 32);
                }
                if (Gdx.input.isKeyPressed(Keys.A)) {
                    moveTo(getX() - 32, getY());
                }
                if (Gdx.input.isKeyPressed(Keys.D)) {
                    moveTo(getX() + 32, getY());
                }
            }
        }

        if (!position.epsilonEquals(targetPosisiton, 0.5f)) {
            position.lerp(targetPosisiton, SPEED * delta);
        } else {
            isMoving = false;
        }

        sprite.setPosition(position.x, position.y);
        super.act(delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        sprite.draw(batch);
        super.draw(batch, parentAlpha);
    }

    private void drawDistance() {
        Group actors = (Group) getStage().getRoot().findActor("slots");

        for (Actor actor : actors.getChildren()) {
            Vector2 position = new Vector2(actor.getX(), actor.getY());
            Vector2 me = new Vector2(getX(), getY());
            if (me.dst(position) >= 64) {
                actor.setVisible(false);
            } else {
                actor.setVisible(true);
            }
        }
    }

    private void moveTo(float x, float y) {
        targetPosisiton = new Vector2(x, y);
        setPosition(x, y);
        isMoving = true;
    }

    @Override
    public void onPhaseChange(String phase) {
        if (phase.equals(GameManager.GameState.PLAYER_TURN.toString())) {
            state = States.IDLE;
        }
    }
}
