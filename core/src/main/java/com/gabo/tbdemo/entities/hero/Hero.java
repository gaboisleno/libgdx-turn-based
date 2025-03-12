package com.gabo.tbdemo.entities.hero;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.UnitStates;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.stages.core.GameManager.GameState;
import com.gabo.tbdemo.utils.Pathfinder;

public class Hero extends Unit {
    static final int ATTACK_RADIUS = 16;
    static final int MOVEMENT_RADIUS = 32;
    static final float SPEED = 10f;

    Sprite sprite;
    Texture textureDot;
    ShapeRenderer shapeRenderer;

    Vector2 position, targetPosition;

    List<Vector2> path;
    Pathfinder pathfinder;

    GameManager gameManager;

    public Hero(float x, float y) {
        setName("Hero");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);
        position = new Vector2(x, y);
        targetPosition = new Vector2(x, y);

        state = UnitStates.WAITING;

        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/hero/hero_down.png")));
        shapeRenderer = new ShapeRenderer();

        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);
        gameManager.occupiedCells.add(new Vector2(getGridPosition()));

        textureDot = new Texture(Gdx.files.internal("sprites/dot.png"));
        pathfinder = new Pathfinder().setMaxDistance(MOVEMENT_RADIUS);

        addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (active && gameManager.gameState == GameState.PLAYER_TURN) {
                    onFocus();
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void act(float delta) {
        switch (state) {
            case WAITING:
                break;

            case IDLE:
                break;

            case WALKING:
                if (!position.epsilonEquals(targetPosition, 0.5f)) {
                    position.lerp(targetPosition, SPEED * delta);
                } else {
                    moveTo();
                }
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
            case WAITING:
                break;

            case IDLE:
                batch.end();
                drawWalkDistance();
                batch.begin();
                break;

            case WALKING:
                if (path != null && !path.isEmpty()) {
                    path.forEach((Vector2 v) -> {
                        batch.draw(textureDot, v.x * Core.CELL_WIDTH, v.y * Core.CELL_WIDTH);
                    });
                }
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

    private void drawWalkDistance() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);

        float startX = getX();
        float startY = getY();

        int range = (int) Math.ceil(MOVEMENT_RADIUS / Core.CELL_WIDTH);

        for (int i = -range; i <= range; i++) {
            for (int j = -range; j <= range; j++) {

                int x = (int) startX + i * Core.CELL_WIDTH;
                int y = (int) startY + j * Core.CELL_WIDTH;

                float distance = (float) Math.sqrt(Math.pow(x - getX(), 2) + Math.pow(y - getY(), 2));

                shapeRenderer.setColor(0f, 1f, 0f, .3f);

                int cellX = (int) x / Core.CELL_WIDTH;
                int cellY = (int) y / Core.CELL_WIDTH;

                if (gameManager.occupiedCells.contains(new Vector2(cellX, cellY))) {
                    shapeRenderer.setColor(1f, 0f, 0f, .3f);
                }

                if (distance > MOVEMENT_RADIUS) {
                    continue;
                }

                shapeRenderer.rect(x + 1, y + 1, Core.CELL_WIDTH - 2, Core.CELL_WIDTH - 2);
            }

        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void onClick(float x, float y) {
        if (state == UnitStates.IDLE) {
            Vector3 worldcoords = new Vector3(x, y, 0);
            getStage().getCamera().unproject(worldcoords);

            int worldX = (int) worldcoords.x / Core.CELL_WIDTH;
            int worldY = (int) worldcoords.y / Core.CELL_WIDTH;

            Vector2 myCell = getGridPosition();

            double distance = Math.sqrt(Math.pow(worldX - myCell.x, 2) + Math.pow(worldY - myCell.y, 2));

            if (distance <= MOVEMENT_RADIUS / Core.CELL_WIDTH) {
                path = pathfinder.getPath(myCell.x, myCell.y, (int) worldX, (int) worldY);
                state = UnitStates.WALKING;
            }
        }
    }

    private void moveTo() {
        if (path.isEmpty()) {
            state = UnitStates.WAITING;
            return;
        }
        Vector2 targetCell = path.get(0);
        Vector2 myCell = getGridPosition();

        if (myCell.epsilonEquals(targetCell, 0.1f)) {
            path.remove(0);
            if (path.isEmpty()) {
                state = UnitStates.WAITING;
                active = false;
                gameManager.unitTurnEnd();
            }
            return;
        }

        Vector2 direction = new Vector2(targetCell).sub(myCell).nor();
        float newX = (myCell.x + direction.x) * Core.CELL_WIDTH;
        float newY = (myCell.y + direction.y) * Core.CELL_HEIGHT;
        setPosition(newX, newY);

        gameManager.occupiedCells.remove(new Vector2(myCell));
        gameManager.occupiedCells.add(new Vector2((myCell.x + direction.x), (myCell.y + direction.y)));

        position.set(myCell.x * Core.CELL_WIDTH, myCell.y * Core.CELL_WIDTH); // grid to coords
        targetPosition.set(targetCell.x * Core.CELL_WIDTH, targetCell.y * Core.CELL_WIDTH); // grid to coords
    }

    @Override
    public void onPhaseChange(String phase) {
        if (phase.equals(GameManager.GameState.PLAYER_TURN.toString())) {
            active = true; // Refresh the unit to act again
        }
    }

    @Override
    public void onFocus() {
        gameManager.setFocusedUnit(this);
        state = UnitStates.IDLE;
    }

    @Override
    public void onBlur() {
        if (state == UnitStates.IDLE) {
            state = UnitStates.WAITING;
        }
    }
}