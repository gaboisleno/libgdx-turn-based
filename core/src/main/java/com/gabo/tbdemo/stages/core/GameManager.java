package com.gabo.tbdemo.stages.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.gabo.tbdemo.entities.Unit;
import com.gabo.tbdemo.entities.UnitStates;
import com.gabo.tbdemo.entities.cpu.EnemyUnit;
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.interfaces.UnitListener;
import com.gabo.tbdemo.utils.MapBuilder;

public class GameManager {
    public Set<Vector2> occupiedCells;

    public Unit currentUnit;
    public List<UnitListener> unitChangelisteners;

    private static GameManager instance;
    private Stage stage;

    public GameState gameState;
    public List<PhaseListener> listeners;

    public static enum GameState {
        PLAYER_TURN,
        ENEMY_TURN,
        GAME_WIN,
        GAME_LOSE
    }

    /**
     * Initializes the GameManager singleton.
     */
    public static void init() {
        instance = new GameManager();
        instance.listeners = new ArrayList<>();
        instance.unitChangelisteners = new ArrayList<>();
        instance.occupiedCells = new HashSet<>();
        instance.setGameState(GameState.PLAYER_TURN);
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public static GameManager getInstance() {
        return instance;
    }

    public void setGameState(GameState newState) {
        if (this.gameState != newState) {
            this.gameState = newState;
        }

        if (newState == GameState.ENEMY_TURN && emptyUnits(MapBuilder.ENEMY_GROUP)) {
            Gdx.app.log("", "Enemy group is empty");
            unitTurnEnd();
        }

        currentUnit = null;

        notifyUnitListeners();
        notifyPhaseListeners();
    }

    public void addPhaseListener(PhaseListener listener) {
        listeners.add(listener);
    }

    public void removePhaseListener(PhaseListener listener) {
        listeners.remove(listener);
    }

    public void addUnitListener(UnitListener listener) {
        unitChangelisteners.add(listener);
    }

    public void notifyUnitListeners() {
        for (UnitListener listener : unitChangelisteners) {
            listener.onUnitChange(currentUnit);
        }
    }

    public void notifyPhaseListeners() {
        for (PhaseListener listener : listeners) {
            listener.onPhaseChange(gameState.toString());
        }
    }

    public void notifyUnitClick(float x, float y) {
        if (currentUnit instanceof PlayerUnit) {
            if (currentUnit != null) {
                ((PlayerUnit) currentUnit).onClick(x, y);
            }
        }
    }

    /**
     * Sets the focused unit in the game, and notifying the listeners.
     * 
     * If the provided unit is a {@link PlayerUnit}, it checks that the current unit
     * is not in a waiting or idle state before switching focus.
     * 
     * If the previous unit was a {@link PlayerUnit}, its
     * {@code onBlur()} method will be called before assigning the new unit.
     * 
     * @param unit The new unit to focus. It can be a {@link PlayerUnit} or an
     *             {@link EnemyUnit}.
     *             If it is {@code null}, the current unit will be cleared.
     */
    public void setFocusedUnit(Unit unit) {
        if (unit instanceof PlayerUnit) {
            if (currentUnit != null
                    && !(currentUnit.state == UnitStates.WAITING || currentUnit.state == UnitStates.IDLE)) {
                notifyUnitListeners(); // Notificar la UI aunque no se cambie la unidad
                return;
            }

            if (currentUnit instanceof PlayerUnit) {
                ((PlayerUnit) currentUnit).onBlur();
            }

            currentUnit = unit;
            ((PlayerUnit) currentUnit).onFocus();
        }
        if (unit instanceof EnemyUnit) {
            if (currentUnit instanceof PlayerUnit) {
                ((PlayerUnit) currentUnit).onBlur();
            }
            currentUnit = unit;
        }
        if (unit == null) {
            currentUnit = null;
        }

        notifyUnitListeners();
    }

    /**
     * Ends the current unit's turn and checks if all units in the current team have
     * finished.
     * If all units have completed their actions, it transitions to the opponent's
     * turn.
     */
    public void unitTurnEnd() {
        setFocusedUnit(null);

        if (gameState == GameState.PLAYER_TURN) {
            if (allUnitsInGroupFinished(MapBuilder.ALLY_GROUP)) {
                makeAllUnitsWait(MapBuilder.ALLY_GROUP);
                makeAllUnitsActive(MapBuilder.ENEMY_GROUP);
                setGameState(GameState.ENEMY_TURN);

                // When the phase changes to the enemy's turn, trigger the first enemy to play
                makeActiveEnemyPlay();
            }
        } else if (gameState == GameState.ENEMY_TURN) {

            if (allUnitsInGroupFinished(MapBuilder.ENEMY_GROUP)) {
                makeAllUnitsWait(MapBuilder.ENEMY_GROUP);
                makeAllUnitsActive(MapBuilder.ALLY_GROUP);
                setGameState(GameState.PLAYER_TURN);
            } else {
                // If still there are enemies availables, trigger the next enemy
                makeActiveEnemyPlay();
            }
        }
    }

    /**
     * Checks if all units within the specified group have finished their actions.
     *
     * @param groupName The name of the group containing the units.
     * @return {@code true} if all units have finished their actions, {@code false}
     *         otherwise.
     */
    private boolean allUnitsInGroupFinished(String groupName) {
        Group units = stage.getRoot().findActor(groupName);

        if (units != null) {
            if (units.getChildren().size == 0)
                return true;

            for (Actor actor : units.getChildren()) {
                if (actor instanceof Unit && ((Unit) actor).active) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Sets every unit within the specified group to waiting
     * 
     * @param groupName Name of the group to check.
     */
    private void makeAllUnitsWait(String groupName) {
        Group units = stage.getRoot().findActor(groupName);
        if (units != null) {
            for (Actor actor : units.getChildren()) {
                if (actor instanceof Unit) {
                    ((Unit) actor).state = UnitStates.WAITING;
                }
            }
        }
    }

    /**
     * Sets every unit within the specified group to active
     * 
     * @param groupName Name of the group to check.
     */
    private void makeAllUnitsActive(String groupName) {
        Group units = stage.getRoot().findActor(groupName);
        if (units != null) {
            for (Actor actor : units.getChildren()) {
                if (actor instanceof Unit) {
                    ((Unit) actor).active = true;
                }
            }
        }
    }

    /**
     * Checks if the specified group has no children.
     * 
     * @param groupName Name of the group to check.
     * @return {@code true} if the group has no children, {@code false} otherwise.
     */
    private boolean emptyUnits(String groupName) {
        Group units = stage.getRoot().findActor(groupName);
        return units.getChildren().size == 0;
    }

    /**
     * Find the first enemy active, and make it play
     */
    private void makeActiveEnemyPlay() {
        Group units = stage.getRoot().findActor(MapBuilder.ENEMY_GROUP);
        for (Actor enemy : units.getChildren()) {
            EnemyUnit unit = (EnemyUnit) enemy;
            if (unit.active) {
                setFocusedUnit(unit);
                unit.doSomething();
                return;
            }
        }
    }

    public List<Unit> getPlayerUnits() {
        Group units = stage.getRoot().findActor(MapBuilder.ALLY_GROUP);
        List<Unit> unitList = new ArrayList<>();
        for (Actor u : units.getChildren()) {
            unitList.add((Unit) u);
        }
        return unitList;
    }
}
