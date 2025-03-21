package com.gabo.tbdemo.entities;

import java.util.HashSet;
import java.util.List;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.skills.Skill;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.Pathfinder;

public abstract class Unit extends Actor implements PhaseListener {
    // Unit Base Stats
    protected int ATTACK_RADIUS = 16;
    protected int MOVEMENT_RADIUS = 32;
    protected float SPEED = 10f;
    protected int MAX_HP = 10;

    public int hp;
    public boolean active = true;

    public UnitStates state = UnitStates.WAITING;

    public HashSet<Skill> actionList = new HashSet<>();
    public Vector2 position, targetPosition;

    protected Sprite sprite;
    protected GameManager gameManager;
    protected List<Vector2> path;
    protected Pathfinder pathfinder;
    protected ShapeRenderer shapeRenderer;

    protected SkillAreaType skillAreaType = SkillAreaType.CROSSLINE;

    public void receiveDamage(float damage) {
        hp -= damage;
    }

    public abstract void endTurn();

    public void executeAction(Skill skill) {
        skill.execute();
    }

    public Vector2 getGridPosition() {
        int myX = (int) getX() / Core.CELL_WIDTH;
        int myY = (int) getY() / Core.CELL_WIDTH;
        return new Vector2(myX, myY);
    }

}
