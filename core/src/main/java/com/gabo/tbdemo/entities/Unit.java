package com.gabo.tbdemo.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.particles.CriticParticle;
import com.gabo.tbdemo.particles.HitParticle;
import com.gabo.tbdemo.particles.MissParticle;
import com.gabo.tbdemo.particles.ParticleActor;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.AnimatedSprite;
import com.gabo.tbdemo.utils.Pathfinder;

public abstract class Unit extends Actor implements PhaseListener {
    // Unit Base Stats
    protected int ATTACK_RADIUS = 16;
    protected int MOVEMENT_RADIUS = 32; // deprecated use MAX_MOVEMENT_CELLS instead
    protected int MAX_MOVEMENT_CELLS = 3;
    protected float SPEED = 10f;
    protected int MAX_HP = 3;
    protected boolean isEnemy = false;

    public int hp = MAX_HP;
    public boolean active = true;
    public boolean alreadyMoved = false;

    public UnitStates state = UnitStates.WAITING;
    public Vector2 position, targetPosition;
    public AnimatedSprite animation;

    protected Sprite sprite;
    protected GameManager gameManager;
    protected List<Vector2> path;
    protected Pathfinder pathfinder;
    protected ShapeRenderer shapeRenderer;
    protected SkillAreaType skillAreaType = SkillAreaType.CROSSLINE;

    public Unit(float x, float y) {
        path = new ArrayList<>();
        shapeRenderer = new ShapeRenderer();
        position = new Vector2(x, y);
        targetPosition = new Vector2(x, y);
    }

    public void receiveDamage(float damage) {
        int dice = MathUtils.random(1, 20);
        ParticleActor particle;
        float x = getX() + Core.CELL_WIDTH / 2;
        float y = getY() + Core.CELL_HEIGHT / 2;

        if (dice == 20) {
            damage *= 2;
            particle = new CriticParticle().emit(x, y);
            getStage().addActor(particle);
        } else if (dice == 1) {
            damage = 0;
            particle = new MissParticle().emit(x, y);
            getStage().addActor(particle);
        } else {
            particle = new HitParticle().emit(x, y);
            getStage().addActor(particle);
        }
        hp -= damage;
        if (hp <= 0) {
            dispose();
            remove();
        }
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        animation.update(delta,
                position.x - animation.sprite.getWidth() / 4,
                position.y - animation.sprite.getHeight() / 4);

        if (animation.isAnimationFinished(delta)) {
            if (animation.currentAnimation.equals("attack")) {
                animation.setAnimation("idle");
            }
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        animation.draw(batch);

        if (active) {
            animation.sprite.setColor(1f, 1f, 1f, 1f);
        } else {
            animation.sprite.setColor(0.5f, 0.5f, 0.5f, 1f);
        }

        drawLives(batch, isEnemy);
    }

    public abstract void endTurn();

    public abstract void aim();

    public abstract void attack(Unit target);

    public abstract void move();

    public abstract void onClick(float x, float y);

    public abstract void onFocus();

    public abstract void onBlur();

    public Vector2 getGridPosition() {
        int myX = (int) getX() / Core.CELL_WIDTH;
        int myY = (int) getY() / Core.CELL_WIDTH;
        return new Vector2(myX, myY);
    }

    public void dispose() {
        if (shapeRenderer != null)
            shapeRenderer.dispose();
        try {
            gameManager.unoccupyCell(getGridPosition());
        } catch (Exception e) {
            Gdx.app.log(getName(), "Error disposing unit");
        }
    }

    protected void drawLives(Batch batch, boolean isEnemy) {
        batch.end();
        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(Color.RED);

        float unitCenterX = getX() + getWidth() / 2;
        float unitTopY = getY() + getHeight() + 2;
        float startX = unitCenterX - ((MAX_HP - 1) * 2);

        Color c1 = isEnemy ? Color.RED : Color.GREEN;
        Color c2 = isEnemy ? Color.BROWN : Color.FOREST;

        for (int i = 0; i < MAX_HP; i++) {

            if (hp > i) {
                shapeRenderer.setColor(c1);
            } else {
                shapeRenderer.setColor(c2);
            }
            shapeRenderer.rect(startX + (i * 4), unitTopY, 2, 2);
        }

        shapeRenderer.end();
        batch.begin();
    }

    // TODO unused and only for testing
    protected void drawPathLine(List<Vector2> path) {
        if (path != null && path.size() >= 2) { // 2 points to draw a line
            shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(Color.WHITE);

            for (int i = 0; i < path.size() - 1; i++) {
                // draw line, multiply by cell width to get pixel position
                // plus half cell width to get center of cell
                shapeRenderer.rectLine(
                        new Vector2((path.get(i).x * Core.CELL_WIDTH) + Core.CELL_WIDTH / 2,
                                (path.get(i).y * Core.CELL_WIDTH) + Core.CELL_WIDTH / 2),
                        new Vector2((path.get(i + 1).x * Core.CELL_WIDTH) + Core.CELL_WIDTH / 2,
                                (path.get(i + 1).y * Core.CELL_WIDTH) + Core.CELL_WIDTH / 2),
                        1);
            }
            shapeRenderer.end();
        }
    }

    protected void drawDestinyCell(Batch batch) {
        batch.end();
        drawPathLine(path);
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

    /**
     * @return Set of Vector2 with the reachable cells, excluding the starting cell
     */
    public Set<Vector2> getReacheableCells() {
        int startX = (int) getGridPosition().x;
        int startY = (int) getGridPosition().y;
        Set<Vector2> recheableCells = pathfinder.getReacheableCells(startX, startY, MAX_MOVEMENT_CELLS);
        recheableCells.remove(new Vector2(startX, startY)); // remove the starting cell
        return recheableCells;
    }
}
