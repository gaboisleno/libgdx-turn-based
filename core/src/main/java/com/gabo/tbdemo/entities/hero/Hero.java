package com.gabo.tbdemo.entities.hero;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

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
import com.gabo.tbdemo.utils.GameManager;
import com.gabo.tbdemo.utils.GameManager.GameState;
import com.gabo.tbdemo.utils.Node;

public class Hero extends Unit {
    static final int MOVEMENT_RADIUS = 32;
    static final float SPEED = 10f;

    enum States {
        WAITING,
        IDLE,
        WALKING,
        ATTACK,
    }

    Sprite sprite;
    ShapeRenderer shapeRenderer;

    Vector2 position, targetPosisiton;
    List<Vector2> path;

    boolean isMoving;
    States state;

    Texture textureDot;

    GameManager gameManager;

    public Hero(float x, float y) {
        setName("Hero");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_HEIGHT);

        sprite = new Sprite(new Texture(Gdx.files.internal("sprites/hero/hero_down.png")));
        sprite.setPosition(x, y);

        shapeRenderer = new ShapeRenderer();

        position = new Vector2(x, y);
        targetPosisiton = new Vector2(x, y);

        state = States.WAITING;

        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);

        textureDot = new Texture(Gdx.files.internal("sprites/dot.png"));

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

        if (!position.epsilonEquals(targetPosisiton, 0.5f)) {
            position.lerp(targetPosisiton, SPEED * delta);
        } else {
            isMoving = false;
        }

        switch (state) {
            case WAITING:
                break;

            case IDLE:
                break;

            case WALKING:
                if (!isMoving) { // repeat until arrive to destiny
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

        if (state == States.IDLE && !isMoving) {
            Vector3 worldcoords = new Vector3(x, y, 0);
            getStage().getCamera().unproject(worldcoords);

            int worldX = (int) worldcoords.x / Core.CELL_WIDTH;
            int worldY = (int) worldcoords.y / Core.CELL_WIDTH;

            int myX = (int) getX() / Core.CELL_WIDTH;
            int myY = (int) getY() / Core.CELL_WIDTH;

            double distance = Math.sqrt(Math.pow(worldX - myX, 2) + Math.pow(worldY - myY, 2));

            if (distance <= MOVEMENT_RADIUS / Core.CELL_WIDTH) {
                path = findPath(myX, myY, (int) worldX, (int) worldY);
                state = States.WALKING;
            }
        }
    }

    private void moveTo() {
        if (path.isEmpty()) {
            state = States.WAITING;
            return;
        }

        int targetX = (int) path.get(0).x;
        int targetY = (int) path.get(0).y;

        int myX = (int) getX() / Core.CELL_WIDTH;
        int myY = (int) getY() / Core.CELL_WIDTH;

        if (!isMoving) {
            // check if arrived to destiny
            if (myX == targetX && myY == targetY) {
                path.remove(0);
                if (path.isEmpty()) {
                    isMoving = false;
                    state = States.WAITING;
                    //
                    active = false;
                    gameManager.unitTurnEnd();
                }
                return;
            }

            Vector2 currentPos = new Vector2(myX, myY);

            Vector2 target = new Vector2(targetX, targetY);

            Vector2 direction = new Vector2(target).sub(currentPos).nor();

            setPosition(getX() + direction.x * Core.CELL_WIDTH, getY() + direction.y * Core.CELL_WIDTH);

            position.set(myX * Core.CELL_WIDTH, myY * Core.CELL_WIDTH);
            targetPosisiton.set(targetX * Core.CELL_WIDTH, targetY * Core.CELL_WIDTH);

            isMoving = true;
        }
    }

    @Override
    public void onPhaseChange(String phase) {
        if (phase.equals(GameManager.GameState.PLAYER_TURN.toString())) {
            active = true;
            state = States.IDLE;
        }
    }

    @Override
    public void onFocus() {
        gameManager.setFocusedUnit(this);
        state = States.IDLE;
    }

    @Override
    public void onBlur() {
        if (state == States.IDLE) {
            state = States.WAITING;
        }
    }

    private List<Vector2> findPath(int startX, int startY, int endX, int endY) {
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingInt(n -> n.cost));
        Map<Vector2, Vector2> cameFrom = new HashMap<>();
        Map<Vector2, Integer> costSoFar = new HashMap<>();

        Vector2 start = new Vector2(startX, startY);
        Vector2 end = new Vector2(endX, endY);

        queue.add(new Node(start, 0));
        cameFrom.put(start, null);
        costSoFar.put(start, 0);

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            if (current.position.epsilonEquals(end, 0.f)) {
                break; // Reached the end
            }
            for (Vector2 neighbor : getNeighbors(current.position)) {
                int newCost = costSoFar.get(current.position) + 1;
                if (!costSoFar.containsKey(neighbor) || newCost < costSoFar.get(neighbor)) {
                    costSoFar.put(neighbor, newCost);
                    queue.add(new Node(neighbor, newCost));
                    cameFrom.put(neighbor, current.position);
                }
            }
        }
        List<Vector2> path = new ArrayList<>();
        Vector2 step = end;
        while (cameFrom.containsKey(step) && cameFrom.get(step) != null) {
            path.add(0, step); // Se inserta al inicio para formar el camino correcto
            step = cameFrom.get(step);
        }

        return path;
    }

    private List<Vector2> getNeighbors(Vector2 position) {
        List<Vector2> neighbors = new ArrayList<>();
        int[][] directions = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
        for (int[] dir : directions) {
            Vector2 neighbor = new Vector2(position.x + dir[0], position.y + dir[1]);
            if (isValidPosition(neighbor) && !gameManager.occupiedCells.contains(neighbor)) {
                neighbors.add(neighbor);
            }
        }
        return neighbors;
    }

    private boolean isValidPosition(Vector2 pos) {
        return pos.x >= 0 && pos.y >= 0 && pos.x < MOVEMENT_RADIUS && pos.y < MOVEMENT_RADIUS;
    }
}