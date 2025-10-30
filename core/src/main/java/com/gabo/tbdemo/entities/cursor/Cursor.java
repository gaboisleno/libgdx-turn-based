package com.gabo.tbdemo.entities.cursor;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.units.Unit;
import com.gabo.tbdemo.entities.units.UnitStates;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.stages.core.interfaces.UnitListener;
import com.gabo.tbdemo.utils.AnimatedSprite;

/*
 * This class is used to show a blinking cursor on the selected or focused unit
 * Usually is a small square that follows the selected unit
*/
public class Cursor extends Actor implements UnitListener {
    static final String ATLAS = "sprites/cursor/atlas/cursor.atlas";

    Vector3 worldPos;
    AnimatedSprite animatedSprite;
    Unit unit;

    public Cursor() {
        setName("Cursor");
        // setSize(Core.CELL_WIDTH, Core.CELL_HEIGHT);
        setTouchable(Touchable.disabled);

        worldPos = new Vector3();

        GameManager.getInstance().addUnitListener(this);
        TextureAtlas texture = new TextureAtlas(Gdx.files.internal(ATLAS));
        animatedSprite = new AnimatedSprite(texture);
        animatedSprite.setAnimation("cursor");
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (getStage() == null)
            return;

        setVisible(unit != null);

        if (unit != null) {
            float newX = unit.getX() - Core.CELL_WIDTH / 2;
            float newY = unit.getY() - Core.CELL_HEIGHT / 2;
            if (getX() != newX || getY() != newY) {
                setPosition(newX, newY);
            }
        }

        animatedSprite.update(delta, getX(), getY());
        toFront();
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        if (unit == null) {
            return;
        }
        if (unit.state == UnitStates.AIMING) {
            return;
        }
        if (unit.state == UnitStates.DISABLED) {
            return;
        }
        animatedSprite.draw(batch);
    }

    @Override
    public void onUnitChange(Unit unit) {
        this.unit = unit;
        toBack();
    }
}
