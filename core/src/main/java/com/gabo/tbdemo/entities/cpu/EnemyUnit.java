package com.gabo.tbdemo.entities.cpu;

import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Timer;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.UnitStates;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.AnimatedSprite;
import com.gabo.tbdemo.utils.Pathfinder;

public class EnemyUnit extends Unit {
    static final String ATLAS = "atlases/knight.atlas";

    public EnemyUnit(float x, float y) {
        super(x, y);
        setName("Enemy");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);

        isEnemy = true;

        animation = new AnimatedSprite(ATLAS);
        animation.setAnimation("idle");

        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);

        Vector2 myCell = getGridPosition();
        gameManager.occupiedCells.add(new Vector2((myCell.x), (myCell.y)));
        shapeRenderer = new ShapeRenderer();
        MAX_HP = 3;

        pathfinder = new Pathfinder().setMaxDistance(MOVEMENT_RADIUS);
    }

    @Override
    public void onPhaseChange(String phase) {
        if (phase.equals(GameManager.GameState.ENEMY_TURN.toString())) {
            active = true; // Refresh the unit to act again
            animation.setPlayMode(PlayMode.LOOP);

        } else {
            active = false;
        }
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        switch (state) {
            case WALKING:
                if (!position.epsilonEquals(targetPosition, 0.5f)) {
                    position.lerp(targetPosition, SPEED * delta);
                } else {
                    moveTo();
                }
                break;

            case ATTACK:
                // endTurn();
                break;

            case WAITING:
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
        active = false;
        state = UnitStates.WAITING;
        animation.setPlayMode(PlayMode.NORMAL);
        gameManager.unitTurnEnd();
    }

    @Override
    public void attack(Unit target) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'attack'");
    }

    @Override
    public void aim() {
        // TODO Auto-generated method stub
    }

    @Override
    public void move() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'move'");
    }

    public void doSomething() {
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                path.clear();
                Vector2 unitCell = getGridPosition();
                Vector2 foo = new Vector2(
                        unitCell.x + MathUtils.random(-1, 1),
                        unitCell.y + MathUtils.random(-1, 1));
                path = pathfinder.getPath(unitCell.x, unitCell.y, (int) foo.x, (int) foo.y);
                state = UnitStates.WALKING;
            }
        }, 1);

    }

    protected void moveTo() {
        if (path.isEmpty()) {
            // this should be replaced by a logic that checks if the unit can attack
            state = UnitStates.WAITING;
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
                endTurn();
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

}
