package com.gabo.tbdemo.entities.hero;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.EnemyUnit;
import com.gabo.tbdemo.entities.PlayerUnit;
import com.gabo.tbdemo.entities.UnitStates;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.stages.core.GameManager.GameState;
import com.gabo.tbdemo.utils.MapBuilder;
import com.gabo.tbdemo.utils.Pathfinder;

public class Hero extends PlayerUnit {
    private Sprite sprite;
    private Texture textureDot;

    Vector2 position, targetPosition;

    public Hero(float x, float y) {
        setName("Hero");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);

        position = new Vector2(x, y);
        targetPosition = new Vector2(x, y);

        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/hero/hero_down.png")));
        shapeRenderer = new ShapeRenderer();

        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);
        gameManager.occupiedCells.add(new Vector2(getGridPosition()));

        textureDot = new Texture(Gdx.files.internal("sprites/dot.png"));
        pathfinder = new Pathfinder().setMaxDistance(MOVEMENT_RADIUS);

        actionList.add("Movement");
        actionList.add("Attack");
        actionList.add("End Turn");

        addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (active && gameManager.gameState == GameState.PLAYER_TURN) {
                    gameManager.setFocusedUnit((PlayerUnit) event.getListenerActor());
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

    @Override
    public void onClick(float x, float y) {
        Vector2 myCell = getGridPosition();
        Vector3 worldcoords = new Vector3(x, y, 0);
        getStage().getCamera().unproject(worldcoords);
        int worldX = (int) worldcoords.x / Core.CELL_WIDTH;
        int worldY = (int) worldcoords.y / Core.CELL_WIDTH;

        switch (state) {
            case IDLE:
                double distance = Math.sqrt(Math.pow(worldX - myCell.x, 2) + Math.pow(worldY - myCell.y, 2));
                if (distance <= MOVEMENT_RADIUS / Core.CELL_WIDTH) {
                    path = pathfinder.getPath(myCell.x, myCell.y, (int) worldX, (int) worldY);
                    state = UnitStates.WALKING;
                }
                break;

            case AIMING:
                if (myCell.dst2(new Vector2(worldX, worldY)) <= Core.CELL_WIDTH / ATTACK_RADIUS) {
                    // Check if exists an enemy in this position then attack
                    Group foes = getStage().getRoot().findActor(MapBuilder.ENEMY_GROUP);
                    if (foes != null) {
                        for (Actor actor : foes.getChildren()) {
                            if (actor instanceof EnemyUnit) {
                                int foeX = (int) actor.getX() / Core.CELL_WIDTH;
                                int foeY = (int) actor.getY() / Core.CELL_WIDTH;
                                if (foeX == worldX && foeY == worldY) {
                                    state = UnitStates.ATTACK;
                                    ((EnemyUnit) actor).receiveDamage(10);
                                }
                            }
                        }
                    }
                }
                break;

            default:
                break;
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
                state = UnitStates.AIMING;
            }
            return;
        }

        Vector2 direction = new Vector2(targetCell).sub(myCell).nor();
        float newX = (myCell.x + direction.x) * Core.CELL_WIDTH;
        float newY = (myCell.y + direction.y) * Core.CELL_HEIGHT;
        setPosition(newX, newY);

        // remove previous occupied position
        gameManager.occupiedCells.remove(new Vector2(myCell));
        // now the actor is occuping this new position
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
        state = UnitStates.IDLE;
    }

    @Override
    public void onBlur() {
        if (state == UnitStates.IDLE) {
            state = UnitStates.WAITING;
        }
    }

    @Override
    public void receiveDamage(float damage) {
        // TODO Auto-generated method stub
    }

    @Override
    public void endTurn() {
        state = UnitStates.WAITING;
        active = false;
        gameManager.unitTurnEnd();
    }

    @Override
    public void executeAction(String actionName) {
        Gdx.app.log(getName(), actionName);
        if (actionName.equals("End Turn")) {
            endTurn();
            return;
        }
        if (actionName.equals("Attack")) {
            state = UnitStates.AIMING;
            return;
        }
        if (actionName.equals("Movement")) {
            state = UnitStates.IDLE;
            return;
        }

    }
}