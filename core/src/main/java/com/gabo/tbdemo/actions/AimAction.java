package com.gabo.tbdemo.actions;

import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.math.Vector2;
import com.gabo.tbdemo.entities.units.Unit;
import com.gabo.tbdemo.entities.units.UnitStates;
import com.gabo.tbdemo.entities.units.allies.PlayerUnit;
import com.gabo.tbdemo.stages.core.GameManager;

public class AimAction extends BaseAction {

    public AimAction(Unit unit) {
        super("Attack", unit);
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }

    @Override
    public boolean start() {
        if (!isEnabled() || unit.isBusy()) {
            return false;
        }
        unit.aim();
        return true;
    }

    @Override
    public boolean onTargetSelected(Object target) {
        if (target instanceof PlayerUnit)
            return false;

        Vector2 targetCell = ((Unit) target).getGridPosition();
        Vector2 unitCell = unit.getGridPosition();

        for (Vector2 offset : unit.attackRange.getCells()) {
            Vector2 cell = new Vector2(
                    (int) (unitCell.x + offset.x),
                    (int) (unitCell.y + offset.y));

            if (cell.epsilonEquals(targetCell, 0.1f)) {
                Unit targetUnit = (Unit) target;
                targetUnit.receiveDamage(1);
                unit.state = UnitStates.ATTACKING;
                unit.animation.setAnimation("attack");
                unit.animation.setPlayMode(PlayMode.NORMAL);

                GameManager.getInstance().clearPendingAction();
                unit.endTurn();
                return true;
            }
        }
        return false;
    }
}
