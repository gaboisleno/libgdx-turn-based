package com.gabo.tbdemo.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.actions.Action;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.particles.CriticParticle;
import com.gabo.tbdemo.particles.HealParticle;
import com.gabo.tbdemo.particles.HitParticle;
import com.gabo.tbdemo.particles.MissParticle;
import com.gabo.tbdemo.particles.ParticleActor;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.AnimatedSprite;
import com.gabo.tbdemo.utils.Pathfinder;

public abstract class Unit extends Actor implements PhaseListener {
    // Unit Base Stats
    protected int MAX_MOVEMENT_CELLS = 3;
    protected float SPEED = 10f;

    public int MAX_HP = 3;
    public int hp = MAX_HP;
    public boolean alreadyMoved = false;
    public boolean isActing = false;
    public boolean isHovered = false;

    public UnitStates state = UnitStates.IDLE;
    public Vector2 position, targetPosition;
    public AnimatedSprite animation;
    public AttackRange attackRange;

    protected Sprite sprite;
    protected GameManager gameManager;
    protected List<Vector2> path;
    protected Pathfinder pathfinder;
    protected ShapeRenderer shapeRenderer;

    public Unit(float x, float y) {
        path = new ArrayList<>();
        shapeRenderer = new ShapeRenderer();
        position = new Vector2(x, y);
        targetPosition = new Vector2(x, y);
        attackRange = new AttackRange();
        attackRange.meleeAttackRange();

        gameManager = GameManager.getInstance();
        gameManager.addPhaseListener(this);
        gameManager.cellManager.occupyCell(
                new Vector2((x / Core.CELL_WIDTH), (y / Core.CELL_HEIGHT)),
                this);

        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                executePendingAction();
            }

            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                isHovered = true;
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                isHovered = false;
            }
        });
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

    public void heal() {
        this.hp = MAX_HP;
        ParticleActor particle;
        float x = getX() + Core.CELL_WIDTH / 2;
        float y = getY() + Core.CELL_HEIGHT / 2;
        particle = new HealParticle().emit(x, y);
        getStage().addActor(particle);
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
        if (path.size() > 0) {
            drawDestinyCell(batch);
        }
        super.draw(batch, parentAlpha);
        animation.draw(batch);

        if (state == UnitStates.DISABLED) {
            animation.sprite.setColor(0.5f, 0.5f, 0.5f, 1f);
        } else {
            animation.sprite.setColor(1f, 1f, 1f, 1f);
        }

    }

    public abstract void endTurn();

    public abstract void aim();

    public abstract void move();

    public abstract void onClick(float x, float y);

    public boolean executePendingAction() {
        if (GameManager.getInstance().hasPendingAction()) {
            Action pending = GameManager.getInstance().getPendingAction();
            pending.onTargetSelected(this);
            return true;
        }
        return false;
    }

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
            gameManager.cellManager.unoccupyCell(getGridPosition(), this);
        } catch (Exception e) {
            Gdx.app.log(getName(), "Error disposing unit");
        }
    }

    protected void drawPathLine(List<Vector2> path) {
        if (path != null && path.size() >= 2) {
            shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0.8f, 0f, 0.2f, .4f);

            for (int i = 0; i < path.size() - 1; i++) {
                Vector2 from = path.get(i);
                Vector2 to = path.get(i + 1);

                float fromX = from.x * Core.CELL_WIDTH + Core.CELL_WIDTH / 2;
                float fromY = from.y * Core.CELL_HEIGHT + Core.CELL_HEIGHT / 2;
                float toX = to.x * Core.CELL_WIDTH + Core.CELL_WIDTH / 2;
                float toY = to.y * Core.CELL_HEIGHT + Core.CELL_HEIGHT / 2;

                shapeRenderer.rectLine(fromX, fromY, toX, toY, 2f);
            }

            shapeRenderer.end();
        }
    }

    protected void drawDestinyCell(Batch batch) {
        batch.end();
        Gdx.gl.glEnable(GL20.GL_BLEND);

        drawPathLine(path);

        shapeRenderer.setProjectionMatrix(getStage().getCamera().combined);
        shapeRenderer.begin(ShapeType.Filled);
        shapeRenderer.setColor(0.8f, 0f, 0.2f, 1f);

        Vector2 destinyPoint = path.get(path.size() - 1);
        float x = destinyPoint.x * Core.CELL_WIDTH;
        float y = destinyPoint.y * Core.CELL_HEIGHT;

        shapeRenderer.rectLine(x + 4, y + 4, x + Core.CELL_WIDTH - 4, y + Core.CELL_HEIGHT - 4, 3);
        shapeRenderer.rectLine(x + Core.CELL_WIDTH - 4, y + 4, x + 4, y + Core.CELL_HEIGHT - 4, 3);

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

    public boolean isBusy() {
        return state == UnitStates.MOVING;
    }
}
