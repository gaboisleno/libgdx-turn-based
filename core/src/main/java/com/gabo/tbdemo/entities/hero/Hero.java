package com.gabo.tbdemo.entities.hero;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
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
        FACE_DIRECTION
    }

    Sprite sprite;
    ShapeRenderer shapeRenderer;
    Vector2 position, targetPosisiton, direction;
    boolean isMoving;
    States state;

    Sprite up, down, left, right;

    public Hero(float x, float y) {
        setName("Hero");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);

        up = new Sprite(new Texture(Gdx.files.internal("sprites/hero/hero_up.png")));
        down = new Sprite(new Texture(Gdx.files.internal("sprites/hero/hero_down.png")));
        left = new Sprite(new Texture(Gdx.files.internal("sprites/hero/hero_left.png")));
        right = new Sprite(new Texture(Gdx.files.internal("sprites/hero/hero_right.png")));

        sprite = up;
        sprite.setPosition(x, y);

        shapeRenderer = new ShapeRenderer();

        position = new Vector2(x, y);
        targetPosisiton = new Vector2(x, y);

        state = States.WAITING;

        GameManager.getInstance().addPhaseListener(this);

        direction = new Vector2(0, 1);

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

                Vector3 mousePosition = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
                getStage().getCamera().unproject(mousePosition);
                direction = new Vector2(mousePosition.x - getX(), mousePosition.y - getY());

                float ang = direction.angleDeg();

                if (ang >= 45 && ang < 135)
                    sprite = up;
                else if (ang >= 135 && ang < 225)
                    sprite = left;
                else if (ang >= 225 && ang < 315)
                    sprite = down;
                else
                    sprite = right;
                break;

            case WAITING:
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
                drawDistance();
                batch.begin();
                break;

            default:
                break;
        }

        sprite.draw(batch);
        super.draw(batch, parentAlpha);
    }

    private void drawDistance() {
        int gridSize = 9;
        int radius = 32;
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.begin(ShapeType.Filled);

        float startX = getX() - (gridSize / 2) * 32;
        float startY = getY() - (gridSize / 2) * 32;

        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                int x = (int) startX + i * 32;
                int y = (int) startY + j * 32;

                float distance = (float) Math.sqrt(Math.pow(x - getX(), 2) + Math.pow(y - getY(), 2));
                if (x == getX() && y == getY()) {
                    continue;
                }
                if (distance > radius) {
                    continue;
                }
                shapeRenderer.rect(x, y, 32, 32);
            }

        }
        // shapeRenderer.circle(getX() + 16, getY() + 16, radius);
        shapeRenderer.end();

    }

    public void onClick(float x, float y) {
        if (state == States.IDLE) {
            if (!isMoving) {
                Vector3 worldcoords = new Vector3(x, y, 0);
                getStage().getCamera().unproject(worldcoords);
                int worldX = (int) worldcoords.x / 32;
                int worldY = (int) worldcoords.y / 32;

                int myX = (int) getX() / 32;
                int myY = (int) getY() / 32;

                double distance = Math.sqrt(Math.pow(worldX - myX, 2) + Math.pow(worldY - myY, 2));

                if (distance <= 1)
                    moveTo(worldX, worldY);
            }
        }
    }

    private void moveTo(float x, float y) {
        targetPosisiton = new Vector2(x * 32, y * 32);
        setPosition(x * 32, y * 32);
        isMoving = true;

        state = States.WAITING;
        GameManager.getInstance().setGameState(GameState.SELECTING_CARD);
    }

    @Override
    public void onPhaseChange(String phase) {
        if (phase.equals(GameManager.GameState.PLAYER_TURN.toString())) {
            state = States.IDLE;
        }
    }
}
