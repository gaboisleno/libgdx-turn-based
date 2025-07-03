package com.gabo.tbdemo.entities.cpu;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Timer;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.UnitStates;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.Pathfinder;

public class EnemyUnit extends Unit {
    static final String ATLAS = "atlases/skeleton.atlas";

    public EnemyUnit(float x, float y) {
        super(x, y);
        setName("Enemy");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);

        isEnemy = true;

        // animation = new AnimatedSprite(ATLAS);
        // animation.setAnimation("idle");

        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);

        Vector2 myCell = getGridPosition();
        gameManager.occupiedCells.add(new Vector2((myCell.x), (myCell.y)));
        shapeRenderer = new ShapeRenderer();
        MAX_HP = 3;

        pathfinder = new Pathfinder().setMaxDistance(MOVEMENT_RADIUS);

        // addListener(new InputListener() {
        // @Override
        // public boolean touchDown(InputEvent event, float x, float y, int pointer, int
        // button) {
        // if (active && gameManager.gameState == GameState.PLAYER_TURN) {
        // gameManager.setFocusedUnit((EnemyUnit) event.getListenerActor());
        // return true;
        // }
        // return false;
        // }
        // });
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
        if (path.size() > 0) {
            drawDestinyCell(batch);
        }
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

    }

    @Override
    public void aim() {
        // TODO Auto-generated method stub
    }

    @Override
    public void move() {
        // TODO Auto-generated method stub

    }

    // doSomething is triggered on player enemy turn
    public void doSomething() {
        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {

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
                            if (gameManager.occupiedCells.contains(new Vector2(adj))) {
                                continue;
                            }
                            distMin = dist;
                            objetive = unit;
                            destiny = adj;
                        }
                    }
                }
                path.clear();

                if (objetive != null) {
                    Vector2 unitCell = getGridPosition();
                    path = pathfinder.getPath(unitCell.x, unitCell.y, (int) destiny.x, (int) destiny.y);
                    // Limit the movement
                    int maxSteps = MOVEMENT_RADIUS / Core.CELL_WIDTH;
                    if (path.size() > maxSteps) {
                        path = path.subList(0, maxSteps);
                    }
                }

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

    protected void drawDestinyCell(Batch batch) {
        batch.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Line);
        shapeRenderer.setColor(1f, 1f, 1f, 1f);

        Vector2 destinyPoint = path.get(path.size() - 1);
        float x = destinyPoint.x * Core.CELL_WIDTH;
        float y = destinyPoint.y * Core.CELL_HEIGHT;
        shapeRenderer.rect(x + 1, y + 1, Core.CELL_WIDTH - 2, Core.CELL_WIDTH - 2);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
        batch.begin();
    }

    @Override
    public void onClick(float x, float y) {
        // TODO Auto-generated method stub

    }

    @Override
    public void onFocus() {
        // TODO Auto-generated method stub

    }

    @Override
    public void onBlur() {
        // TODO Auto-generated method stub

    }
}
