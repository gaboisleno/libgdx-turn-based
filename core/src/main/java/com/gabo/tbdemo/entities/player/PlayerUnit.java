package com.gabo.tbdemo.entities.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.UnitStates;
import com.gabo.tbdemo.entities.actions.Action;
import com.gabo.tbdemo.entities.actions.AimAction;
import com.gabo.tbdemo.entities.actions.EndTurnAction;
import com.gabo.tbdemo.entities.actions.MoveAction;
import com.gabo.tbdemo.entities.cpu.EnemyUnit;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.stages.core.GameManager.GameState;
import com.gabo.tbdemo.utils.Pathfinder;

public abstract class PlayerUnit extends Unit {

    public List<Action> actions = new ArrayList<Action>();

    public PlayerUnit(float x, float y) {
        super(x, y);
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);
        pathfinder = new Pathfinder();

        actions.add(new AimAction(this));
        actions.add(new MoveAction(this));
        actions.add(new EndTurnAction(this));

        addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                // todo gamemanager should block the click if the unit is already moving
                if (gameManager.gameState == GameState.PLAYER_TURN) {
                    gameManager.setFocusedUnit((PlayerUnit) event.getListenerActor());
                    return true;
                }
                return false;
            }

            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (state == UnitStates.IDLE) {
                    state = UnitStates.HOVERED;
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (state == UnitStates.HOVERED) {
                    state = UnitStates.IDLE;
                }
            }
        });
    }

    @Override
    public void act(float delta) {
        super.act(delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
    }

    public void onPhaseChange(String phase) {
        // Refresh the unit to act again
        if (phase.equals(GameManager.GameState.PLAYER_TURN.toString())) {
            enableAllActions();
        }
    }

    @Override
    public void onFocus() {
        if (state == UnitStates.IDLE || state == UnitStates.HOVERED) {
            state = UnitStates.SELECTED;
        }
    }

    @Override
    public void onBlur() {
        if (state == UnitStates.SELECTED) {
            state = UnitStates.IDLE;
        }
    }

    public void endTurn() {
        state = UnitStates.DISABLED;
        animation.setPlayMode(PlayMode.NORMAL);
        gameManager.unitTurnEnd();
    }

    @Override
    public void move() {
        state = UnitStates.SELECTED;
    }

    @Override
    public void aim() {
        state = UnitStates.AIMING;
    }

    @Override
    public void attack(Unit target) {
        if (state == UnitStates.AIMING) {
            state = UnitStates.ATTACKING;
            animation.setAnimation("attack");
            animation.setPlayMode(PlayMode.NORMAL);
            target.receiveDamage(1);
        }
    }

    protected void drawWalkDistance() {
        if (alreadyMoved)
            return;

        Set<Vector2> recheableCells = getReacheableCells();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(0.5f, 1f, 0f, .5f); // green

        for (Vector2 cell : recheableCells) {
            int cellX = (int) cell.x * Core.CELL_WIDTH;
            int cellY = (int) cell.y * Core.CELL_WIDTH;
            // shapeRenderer.rect(cellX, cellY, Core.CELL_HEIGHT, Core.CELL_WIDTH);
            shapeRenderer.rect(cellX + 1, cellY + 1, Core.CELL_WIDTH - 2, Core.CELL_WIDTH - 2); // with gap
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    protected void drawAttackDistance() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(1f, .5f, 0f, .5f);

        float startX = getX();
        float startY = getY();

        for (Vector2 cell : attackRange.cells) {
            int cellX = (int) (startX + cell.x * Core.CELL_WIDTH);
            int cellY = (int) (startY + cell.y * Core.CELL_HEIGHT);
            shapeRenderer.rect(cellX + 1, cellY + 1, Core.CELL_WIDTH - 2, Core.CELL_HEIGHT - 2);
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    protected void moveTo() {
        if (path.isEmpty()) {
            state = UnitStates.SELECTED;
            return;
        }
        Vector2 targetCell = path.get(0);
        Vector2 myCell = getGridPosition();

        if (myCell.epsilonEquals(targetCell, 0.1f)) {
            path.remove(0);
            if (path.isEmpty()) { // If the path is empty, we have reached the target cell
                alreadyMoved = true;
                toggleWalkButton(false);
                gameManager.setFocusedUnit(this);
                state = UnitStates.AIMING;
            }
            return;
        }

        Vector2 direction = new Vector2(targetCell).sub(myCell).nor();
        float newX = (myCell.x + direction.x) * Core.CELL_WIDTH;
        float newY = (myCell.y + direction.y) * Core.CELL_HEIGHT;
        setPosition(newX, newY);

        // remove previous occupied position
        gameManager.cellManager.unoccupyCell(new Vector2(myCell));
        // now the actor is occuping this new position
        gameManager.cellManager.occupyCell(new Vector2((myCell.x + direction.x), (myCell.y + direction.y)), this);

        position.set(myCell.x * Core.CELL_WIDTH, myCell.y * Core.CELL_WIDTH); // grid to coords
        targetPosition.set(targetCell.x * Core.CELL_WIDTH, targetCell.y * Core.CELL_WIDTH); // grid to coords
    }

    @Override
    public void onClick(float x, float y) {
        Vector2 unitCell = getGridPosition();
        Vector3 worldcoords = new Vector3(x, y, 0);
        getStage().getCamera().unproject(worldcoords);

        int worldX = (int) worldcoords.x / Core.CELL_WIDTH;
        int worldY = (int) worldcoords.y / Core.CELL_WIDTH;

        switch (state) {
            case SELECTED:
                Set<Vector2> recheableCells = getReacheableCells();
                boolean inRange = recheableCells.contains(new Vector2(worldX, worldY));

                if (!alreadyMoved && inRange) {
                    path = pathfinder.getPath(unitCell.x, unitCell.y, worldX, worldY);

                    if (path.size() > 0) {
                        // limit the path to a maximum of cells
                        if (path.size() > MAX_MOVEMENT_CELLS) {
                            path = path.subList(0, MAX_MOVEMENT_CELLS);
                        }

                        // toggle the move button && focus unit to update the UI
                        toggleWalkButton(false);
                        state = UnitStates.MOVING;
                    }
                }
                break;

            case AIMING:
                Vector2 targetCell = new Vector2(worldX, worldY);

                for (Vector2 offset : attackRange.cells) {
                    Vector2 cell = new Vector2(
                            (int) (unitCell.x + offset.x),
                            (int) (unitCell.y + offset.y));

                    if (cell.epsilonEquals(targetCell, 0.1f)) {
                        Actor foe = gameManager.cellManager.getElementAtCell(cell);
                        if (foe != null && foe instanceof EnemyUnit) {
                            attack((Unit) foe);
                        }
                    }
                }

            default:
                break;
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        gameManager.removePhaseListener(this);
    }

    private void toggleWalkButton(boolean isEnabled) {
        for (Action action : actions) {
            if (action instanceof MoveAction) {
                action.setEnabled(isEnabled);
                gameManager.notifyUnitListeners(); // TODO this force ui to update, im not sure if its okay this here
            }
        }
    }

    private void enableAllActions() {
        state = UnitStates.IDLE;
        alreadyMoved = false;
        animation.setAnimation("idle");
        animation.setPlayMode(PlayMode.LOOP);
        toFront();
        for (Action action : actions) {
            action.setEnabled(true);
        }
    }
}
