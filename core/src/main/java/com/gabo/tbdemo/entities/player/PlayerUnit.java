package com.gabo.tbdemo.entities.player;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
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
import com.gabo.tbdemo.utils.MapBuilder;
import com.gabo.tbdemo.utils.Pathfinder;

public abstract class PlayerUnit extends Unit {

    public List<Action> actions = new ArrayList<Action>();

    public PlayerUnit(float x, float y) {
        super(x, y);
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);

        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);
        gameManager.occupyCell(new Vector2(getGridPosition()), this);

        pathfinder = new Pathfinder().setMaxDistance(MOVEMENT_RADIUS);

        actions.add(new AimAction(this));
        actions.add(new MoveAction(this));
        actions.add(new EndTurnAction(this));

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
        super.act(delta);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (path.size() > 0) {
            drawDestinyCell(batch);
        }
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
        state = UnitStates.IDLE;
    }

    @Override
    public void onBlur() {
        if (state == UnitStates.IDLE) {
            state = UnitStates.WAITING;
        }
    }

    public void endTurn() {
        state = UnitStates.WAITING;
        active = false;
        animation.setPlayMode(PlayMode.NORMAL);
        gameManager.unitTurnEnd();
    }

    @Override
    public void move() {
        state = UnitStates.IDLE;
    }

    @Override
    public void aim() {
        state = UnitStates.AIMING;
    }

    @Override
    public void attack(Unit target) {
        state = UnitStates.ATTACK;
        animation.setAnimation("attack");
        animation.setPlayMode(PlayMode.NORMAL);
        target.receiveDamage(1);
    }

    protected void drawWalkDistance() {
        if (alreadyMoved)
            return;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);

        float startX = getX();
        float startY = getY();

        int range = (int) (MOVEMENT_RADIUS / Core.CELL_WIDTH);

        for (int i = -range; i <= range; i++) {
            for (int j = -range; j <= range; j++) {

                int x = (int) startX + i * Core.CELL_WIDTH;
                int y = (int) startY + j * Core.CELL_WIDTH;

                float distance = (float) Math.sqrt(Math.pow(x - getX(), 2) + Math.pow(y - getY(), 2));

                shapeRenderer.setColor(0f, 1f, 0f, .5f); // Green cell

                int cellX = (int) x / Core.CELL_WIDTH;
                int cellY = (int) y / Core.CELL_WIDTH;

                if (gameManager.isCellOccupied(new Vector2(cellX, cellY))) {
                    // shapeRenderer.setColor(1f, 0f, 0f, 0.5f); // Red cell
                    continue;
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

    protected void drawAttackDistance() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(1f, 1f, 0f, .3f);

        float startX = getX();
        float startY = getY();

        int range = (int) Math.ceil(ATTACK_RADIUS / Core.CELL_WIDTH);

        switch (skillAreaType) {
            case RADIUS:
                for (int i = -range; i <= range; i++) {
                    for (int j = -range; j <= range; j++) {

                        int x = (int) startX + i * Core.CELL_WIDTH;
                        int y = (int) startY + j * Core.CELL_WIDTH;

                        float distance = Vector2.dst(startX, startY, x, y);

                        if (x == startX && y == startY) {
                            // Skip the center cell
                            continue;
                        }

                        if (distance > ATTACK_RADIUS) {
                            continue;
                        }
                        shapeRenderer.rect(x + 1, y + 1, Core.CELL_WIDTH - 2, Core.CELL_WIDTH - 2);
                    }

                }
                break;

            case CROSSLINE:
                for (int i = -range; i <= range; i++) {
                    int x = (int) startX + i * Core.CELL_WIDTH;
                    int y = (int) startY;
                    float distance = Math.abs(x - getX()); // Distancia horizontal
                    if (x == startX && y == startY) {
                        // Skip the center cell
                        continue;
                    }
                    if (distance > ATTACK_RADIUS) {
                        continue;
                    }
                    shapeRenderer.rect(x + 1, y + 1, Core.CELL_WIDTH - 2, Core.CELL_WIDTH - 2);
                }

                for (int i = -range; i <= range; i++) {
                    int x = (int) startX;
                    int y = (int) startY + i * Core.CELL_WIDTH;
                    float distance = Math.abs(y - getY()); // Distancia vertical
                    if (x == startX && y == startY) {
                        // Skip the center cell
                        continue;
                    }
                    if (distance > ATTACK_RADIUS) {
                        continue;
                    }
                    shapeRenderer.rect(x + 1, y + 1, Core.CELL_WIDTH - 2, Core.CELL_WIDTH - 2);
                }
                break;

            default:
                break;
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    protected void moveTo() {
        if (path.isEmpty()) {
            state = UnitStates.WAITING;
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
        gameManager.unoccupyCell(new Vector2(myCell));
        // now the actor is occuping this new position
        gameManager.occupyCell(new Vector2((myCell.x + direction.x), (myCell.y + direction.y)), this);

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
            case IDLE:
                float distance = unitCell.dst(worldX, worldY);
                if (!alreadyMoved && distance <= MOVEMENT_RADIUS / Core.CELL_WIDTH) {

                    path = pathfinder.getPath(unitCell.x, unitCell.y, worldX, worldY);

                    if (path.size() > 0) {

                        // limit the path to a maximum of MOVEMENT_RADIUS cells
                        int maxSteps = MOVEMENT_RADIUS / Core.CELL_WIDTH;
                        if (path.size() > maxSteps) {
                            path = path.subList(0, maxSteps);
                        }

                        // toggle the move button && focus unit to update the UI
                        toggleWalkButton(false);
                        gameManager.setFocusedUnit(this);

                        state = UnitStates.WALKING;
                    }

                }
                break;

            case AIMING:
                float unitToClickDistance = unitCell.dst(worldX, worldY);
                int unitCellsRange = (int) Math.ceil(ATTACK_RADIUS / Core.CELL_WIDTH);

                Group foes = getStage().getRoot().findActor(MapBuilder.ENEMY_GROUP);
                if (foes == null)
                    return;

                if (unitToClickDistance <= unitCellsRange) {
                    for (Actor actor : foes.getChildren()) {

                        if (!(actor instanceof EnemyUnit))
                            continue;

                        int foeX = Math.round(actor.getX() / Core.CELL_WIDTH);
                        int foeY = Math.round(actor.getY() / Core.CELL_WIDTH);

                        // Check if the enemy unit is within the unit's attack radius
                        if (unitCell.dst(foeX, foeY) > unitCellsRange)
                            continue;

                        switch (skillAreaType) {
                            case RADIUS:
                                // Check if the enemy unit is in the same cell I clicked
                                if (foeX == worldX && foeY == worldY) {
                                    attack((Unit) actor);
                                }
                                break;

                            case CROSSLINE:
                                // Check if the enemy unit is in the same cell I clicked
                                if (foeX == worldX && foeY == worldY) {
                                    // Check if the unit is aligned vertically or horizontally with the enemy unit
                                    if ((foeX == unitCell.x || foeY == unitCell.y)) {
                                        attack((Unit) actor);
                                    }
                                }
                                break;

                            default:
                                break;
                        }
                    }
                }
                break;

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
            }
        }
    }

    private void enableAllActions() {
        active = true;
        alreadyMoved = false;
        animation.setAnimation("idle");
        animation.setPlayMode(PlayMode.LOOP);
        toFront();
        for (Action action : actions) {
            action.setEnabled(true);
        }
    }
}
