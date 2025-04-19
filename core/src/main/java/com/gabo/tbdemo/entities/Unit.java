package com.gabo.tbdemo.entities;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.particles.DustParticle;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.AnimatedSprite;
import com.gabo.tbdemo.utils.Pathfinder;

public abstract class Unit extends Actor implements PhaseListener {
    // Unit Base Stats
    protected int ATTACK_RADIUS = 16;
    protected int MOVEMENT_RADIUS = 32;
    protected float SPEED = 10f;
    protected int MAX_HP = 3;
    protected boolean isEnemy = false;

    public int hp = MAX_HP;
    public boolean active = true;
    public boolean alreadyMoved = false;

    public UnitStates state = UnitStates.WAITING;
    public Vector2 position, targetPosition;

    protected Sprite sprite;
    protected GameManager gameManager;
    protected List<Vector2> path;
    protected Pathfinder pathfinder;
    protected ShapeRenderer shapeRenderer;

    protected SkillAreaType skillAreaType = SkillAreaType.CROSSLINE;
    protected AnimatedSprite animation;

    public void receiveDamage(float damage) {
        hp -= damage;
        if (hp <= 0) {
            getStage().addActor(
                    new DustParticle().emit(getX() + Core.CELL_WIDTH / 2, getY() + Core.CELL_HEIGHT / 2));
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
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        animation.draw(batch);

        if (!active) {
            animation.sprite.setColor(0.5f, 0.5f, 0.5f, 1f);
            // animation.setFrameSpeed(0);
        } else {
            animation.sprite.setColor(1f, 1f, 1f, 1f);
            // animation.setFrameSpeed(0.2f);
        }

        drawLives(batch, isEnemy);
    }

    public abstract void endTurn();

    public abstract void aim();

    public abstract void attack(Unit target);

    public abstract void move();

    public Vector2 getGridPosition() {
        int myX = (int) getX() / Core.CELL_WIDTH;
        int myY = (int) getY() / Core.CELL_WIDTH;
        return new Vector2(myX, myY);
    }

    public void dispose() {
        if (shapeRenderer != null)
            shapeRenderer.dispose();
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

}
