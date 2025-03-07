package com.gabo.tbdemo.entities.hero;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.utils.GameManager;
import com.gabo.tbdemo.utils.GameManager.GameState;
import com.gabo.tbdemo.utils.PhaseListener;

public class Hero extends Actor implements PhaseListener {
    static final float SPEED = 10f;

    enum States {
        WAITING,
        IDLE,
        WALKING,
        FACE_DIRECTION
    }

    Sprite sprite;
    ShapeRenderer shapeRenderer;
    Vector2 position, targetPosisiton, destinyPosition;
    boolean isMoving;
    States state;

    public Hero(float x, float y) {
        setName("Hero");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);

        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/hero/hero_down.png")));

        sprite.setPosition(x, y);

        shapeRenderer = new ShapeRenderer();

        position = new Vector2(x, y);
        targetPosisiton = new Vector2(x, y);

        state = States.WAITING;

        GameManager.getInstance().addPhaseListener(this);

        destinyPosition = new Vector2(0, 0);

    }

    @Override
    public void act(float delta) {

        if (!position.epsilonEquals(targetPosisiton, 0.5f)) {
            position.lerp(targetPosisiton, SPEED * delta);
        } else {
            isMoving = false;
        }

        switch (state) {
            case IDLE:
                break;

            case FACE_DIRECTION:
                /*
                 * Vector3 mousePosition = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                 * getStage().getCamera().unproject(mousePosition);
                 * direction = new Vector2(mousePosition.x - getX(), mousePosition.y - getY());
                 * 
                 * float ang = direction.angleDeg();
                 * 
                 * if (ang >= 45 && ang < 135)
                 * //sprite = up;
                 * else if (ang >= 135 && ang < 225)
                 * //sprite = left;
                 * else if (ang >= 225 && ang < 315)
                 * //sprite = down;
                 * else
                 * //sprite = right;
                 * break;
                 */

            case WALKING:
                if (!isMoving) { // repeat until arrive to destiny
                    moveTo();
                }
                break;

            case WAITING:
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

            default:
                break;
        }

        sprite.draw(batch);
        super.draw(batch, parentAlpha);
    }

    private void drawWalkDistance() {
        int radius = 32;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);

        float startX = getX();
        float startY = getY();

        int range = (int) Math.ceil(radius / Core.CELL_WIDTH);

        for (int i = -range; i <= range; i++) {
            for (int j = -range; j <= range; j++) {

                int x = (int) startX + i * Core.CELL_WIDTH;
                int y = (int) startY + j * Core.CELL_WIDTH;

                float distance = (float) Math.sqrt(Math.pow(x - getX(), 2) + Math.pow(y - getY(), 2));

                shapeRenderer.setColor(0f, 1f, 0f, .3f);

                if (GameManager.getInstance().occupiedCells.contains(new Vector2(x, y))) {
                    shapeRenderer.setColor(1f, 0f, 0f, .3f);
                }

                if (distance > radius) {
                    continue;
                }

                shapeRenderer.rect(x + 1, y + 1, Core.CELL_WIDTH - 2, Core.CELL_WIDTH - 2);
            }

        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

    }

    public void onClick(float x, float y) {
        if (state == States.IDLE && !isMoving) {
            Vector3 worldcoords = new Vector3(x, y, 0);
            getStage().getCamera().unproject(worldcoords);
            int worldX = (int) worldcoords.x / Core.CELL_WIDTH;
            int worldY = (int) worldcoords.y / Core.CELL_WIDTH;

            int myX = (int) getX() / Core.CELL_WIDTH;
            int myY = (int) getY() / Core.CELL_WIDTH;

            double distance = Math.sqrt(Math.pow(worldX - myX, 2) + Math.pow(worldY - myY, 2));

            if (distance <= 2) {
                destinyPosition = new Vector2(worldX, worldY);
                state = States.WALKING;
            }
        }
    }

    private void moveTo() {
        int targetX = (int) destinyPosition.x;
        int targetY = (int) destinyPosition.y;

        // check if the target is occupied
        if (GameManager.getInstance().occupiedCells.contains(new Vector2(targetX, targetY))) {
            return;
        }

        int myX = (int) getX() / Core.CELL_WIDTH;
        int myY = (int) getY() / Core.CELL_WIDTH;

        if (!isMoving) {
            // check if arrived to destiny
            if (myX == targetX && myY == targetY) {
                state = States.WAITING;
                GameManager.getInstance().setGameState(GameState.SELECTING_CARD);
                return;
            }
            // move to destiny step by step, first alined on X then on Y
            if (myX < targetX) {
                targetPosisiton = new Vector2(getX() + Core.CELL_WIDTH, getY());
                setPosition(getX() + Core.CELL_WIDTH, getY());

            } else if (myX > targetX) {
                targetPosisiton = new Vector2(getX() - Core.CELL_WIDTH, getY());
                setPosition(getX() - Core.CELL_WIDTH, getY());

            } else if (myY > targetY) {
                targetPosisiton = new Vector2(getX(), getY() - Core.CELL_WIDTH);
                setPosition(getX(), getY() - Core.CELL_WIDTH);

            } else if (myY < targetY) {
                targetPosisiton = new Vector2(getX(), getY() + Core.CELL_WIDTH);
                setPosition(getX(), getY() + Core.CELL_WIDTH);

            }
            isMoving = true;
        }
    }

    @Override
    public void onPhaseChange(String phase) {
        if (phase.equals(GameManager.GameState.PLAYER_TURN.toString())) {
            state = States.IDLE;
        }
    }
}
