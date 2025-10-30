package com.gabo.tbdemo.entities.units.foes;

import java.util.List;

import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.utils.Timer;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.units.Unit;
import com.gabo.tbdemo.entities.units.UnitStates;
import com.gabo.tbdemo.entities.units.allies.PlayerUnit;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.Pathfinder;

public class EnemyUnit extends Unit {
    static final String ATLAS = "atlases/skeleton.atlas";

    public EnemyUnit(float x, float y) {
        super(x, y);
        setName("Enemy");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);

        shapeRenderer = new ShapeRenderer();
        MAX_HP = 3;

        pathfinder = new Pathfinder();
    }

    @Override
    public void onPhaseChange(String phase) {
        if (phase.equals(GameManager.GameState.ENEMY_TURN.toString())) {
            state = UnitStates.IDLE;
            animation.setPlayMode(PlayMode.LOOP);
        } else {
            state = UnitStates.DISABLED;
        }
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        switch (state) {
            case MOVING:
                if (!position.epsilonEquals(targetPosition, 0.5f)) {
                    position.lerp(targetPosition, SPEED * delta);

                } else {
                    moveTo();
                }
                break;

            case ATTACKING:
                // endTurn();
                break;

            default:
                break;
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
    }

    @Override
    public void endTurn() {
        state = UnitStates.DISABLED;
        animation.setPlayMode(PlayMode.NORMAL);
        gameManager.unitTurnEnd();
    }

    public void attack(Unit target) {
        target.receiveDamage(1);
        endTurn();
    }

    @Override
    public void aim() {
        // TODO
    }

    @Override
    public void move() {
        // TODO
    }

    // doSomething is triggered on player enemy turn
    public void doSomething() {
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {

                Unit target = getEnemyOnTarget();
                if (target != null) {
                    attack(target);
                    return;
                }

                // TODO move all this to a function getClosestTarget()
                List<Unit> units = gameManager.getPlayerUnits();
                Unit objetive = null;
                Vector2 destiny = null;
                float distMin = Float.MAX_VALUE;

                for (Unit unit : units) {
                    // First I search the most closet player unit, and check the four adjacent cells
                    Vector2[] adjacent = new Vector2[] {
                            new Vector2(unit.getGridPosition().x - 1, unit.getGridPosition().y),
                            new Vector2(unit.getGridPosition().x + 1, unit.getGridPosition().y),
                            new Vector2(unit.getGridPosition().x, unit.getGridPosition().y - 1),
                            new Vector2(unit.getGridPosition().x, unit.getGridPosition().y + 1),
                    };

                    for (Vector2 adj : adjacent) {
                        // Check if adjacent cells are occupied, if that happen ignore that cell
                        float dist = getGridPosition().dst2(adj);
                        if (dist < distMin) {
                            // TODO: check that the occupied cell is not me !
                            if (gameManager.cellManager.isCellOccupied(new Vector2(adj))) {
                                continue;
                            }
                            distMin = dist;
                            objetive = unit;
                            destiny = adj;
                        }
                    }
                }

                path.clear();
                Vector2 unitCell = getGridPosition();

                if (objetive != null) {
                    path = pathfinder.getPath(unitCell.x, unitCell.y, (int) destiny.x, (int) destiny.y);
                    // Limit the movement

                    if (path.size() > MAX_MOVEMENT_CELLS) {
                        path = path.subList(0, MAX_MOVEMENT_CELLS);
                    }
                }

                state = UnitStates.MOVING;
            }
        }, 1);
    }

    protected void moveTo() {
        if (path.isEmpty()) {
            // this should be replaced by a logic that checks if the unit can attack
            // state = UnitStates.IDLE;
            endTurn();
            return;
        }
        Vector2 targetCell = path.get(0);
        Vector2 myCell = getGridPosition();

        if (myCell.epsilonEquals(targetCell, 0.1f)) {
            path.remove(0);
            if (path.isEmpty()) { // If the path is empty, we have reached the target cell
                alreadyMoved = true;
                // this should be replaced by a logic that checks if the unit can attack
                Unit target = getEnemyOnTarget();
                if (target != null) {
                    attack(target);
                    return;
                }
                endTurn();
            }
            return;
        }

        Vector2 direction = new Vector2(targetCell).sub(myCell).nor();
        float newX = (myCell.x + direction.x) * Core.CELL_WIDTH;
        float newY = (myCell.y + direction.y) * Core.CELL_HEIGHT;
        setPosition(newX, newY);

        // remove previous occupied position
        gameManager.cellManager.unoccupyCell(new Vector2(myCell), this);
        // now the actor is occuping this new position
        gameManager.cellManager.occupyCell(new Vector2((myCell.x + direction.x), (myCell.y + direction.y)), this);

        position.set(myCell.x * Core.CELL_WIDTH, myCell.y * Core.CELL_WIDTH); // grid to coords
        targetPosition.set(targetCell.x * Core.CELL_WIDTH, targetCell.y * Core.CELL_WIDTH); // grid to coords
    }

    @Override
    public void onClick(float x, float y) {
    }

    @Override
    public void onFocus() {
        // TODO Auto-generated method stub
    }

    @Override
    public void onBlur() {
        // TODO Auto-generated method stub

    }

    public PlayerUnit getEnemyOnTarget() {
        Vector2 unitCell = getGridPosition();

        for (Vector2 offset : attackRange.getCells()) {
            Vector2 cell = new Vector2(
                    (int) (unitCell.x + offset.x),
                    (int) (unitCell.y + offset.y));

            List<Actor> actors = gameManager.cellManager.getElementAtCell(cell);
            if (actors != null) {
                for (Actor u : actors) {
                    if (u instanceof PlayerUnit) {
                        return ((PlayerUnit) u);
                    }
                }
            }
        }
        return null;
    }

}
