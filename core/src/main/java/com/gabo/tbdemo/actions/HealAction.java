package com.gabo.tbdemo.actions;

import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.math.Vector2;
import com.gabo.tbdemo.entities.units.Unit;
import com.gabo.tbdemo.entities.units.UnitStates;
import com.gabo.tbdemo.entities.units.foes.EnemyUnit;
import com.gabo.tbdemo.stages.core.GameManager;

public class HealAction extends BaseAction {

    public HealAction(Unit unit) {
        super("Heal", unit);
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }

    @Override
    public boolean start() {
        if (!isEnabled())
            return false;

        if (unit.isBusy()) {
            return false;
        }
        unit.aim();
        return true;
    }

    @Override
    public boolean onTargetSelected(Object target) {
        if (!(target instanceof Unit) || (target instanceof EnemyUnit))
            return false;

        Vector2 targetCell = ((Unit) target).getGridPosition();
        Vector2 unitCell = unit.getGridPosition();

        for (Vector2 offset : unit.attackRange.getCells()) {
            Vector2 cell = new Vector2(
                    (int) (unitCell.x + offset.x),
                    (int) (unitCell.y + offset.y));

            if (cell.epsilonEquals(targetCell, 0.1f)) {
                Unit targetUnit = (Unit) target;
                targetUnit.heal();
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
