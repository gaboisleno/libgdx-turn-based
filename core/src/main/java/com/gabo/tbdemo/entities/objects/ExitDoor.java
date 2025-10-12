package com.gabo.tbdemo.entities.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.gabo.tbdemo.Core;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.stages.core.GameManager;

public class ExitDoor extends Actor implements PhaseListener {
    int cellX, cellY;

    public ExitDoor(float x, float y) {
        setName("ExitDoor");
        setBounds(x, y, Core.CELL_WIDTH, Core.CELL_WIDTH);

        cellX = (int) x / Core.CELL_WIDTH;
        cellY = (int) y / Core.CELL_WIDTH;

        GameManager
                .getInstance().cellManager
                .occupyCell(new Vector2(cellX, cellY), this);

        GameManager.getInstance().addPhaseListener(this);
    }

    @Override
    public void onPhaseChange(String phase) {

    }
}
