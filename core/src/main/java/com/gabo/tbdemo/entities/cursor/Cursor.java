package com.gabo.tbdemo.entities.cursor;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.interfaces.UnitListener;
import com.gabo.tbdemo.stages.core.GameManager;
import com.gabo.tbdemo.utils.AnimatedSprite;

public class Cursor extends Actor implements UnitListener {
    static final String ATLAS = "sprites/cursor/atlas/cursor.atlas";

    Vector3 worldPos;
    AnimatedSprite animatedSprite;
    Unit unit;

    public Cursor() {
        setName("Cursor");
        setSize(Core.CELL_WIDTH, Core.CELL_HEIGHT);
        setTouchable(Touchable.disabled);

        worldPos = new Vector3();

        GameManager.getInstance().addUnitListener(this);

        TextureAtlas altas = new TextureAtlas(ATLAS);
        animatedSprite = new AnimatedSprite(altas);
        animatedSprite.setAnimation("cursor", false);

    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (getStage() == null)
            return;

        if (unit != null) {
            setPosition(unit.getX(), unit.getY());
            setVisible(true);
        } else {
            setVisible(false);
        }
        animatedSprite.update(delta, getX(), getY());
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
        animatedSprite.draw(batch);
    }

    @Override
    public void onUnitChange(Unit unit) {
        this.unit = unit;
        toBack();
    }
}
