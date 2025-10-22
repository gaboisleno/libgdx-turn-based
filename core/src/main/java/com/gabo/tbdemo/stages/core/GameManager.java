package com.gabo.tbdemo.stages.core;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.badlogic.gdx.graphics.g2d.Animation.PlayMode;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.gabo.tbdemo.actions.Action;
import com.gabo.tbdemo.entities.units.Unit;
import com.gabo.tbdemo.entities.units.UnitStates;
import com.gabo.tbdemo.entities.units.foes.EnemyUnit;
import com.gabo.tbdemo.stages.core.interfaces.PhaseListener;
import com.gabo.tbdemo.stages.core.interfaces.UnitListener;
import com.gabo.tbdemo.utils.MapBuilder;

public class GameManager {
    public static enum GameState {
        PLAYER_TURN,
        ENEMY_TURN,
        GAME_WIN,
        GAME_LOSE
    }

    public static enum Objetive {
        KILL_ALL,
        REACH_EXIT
    }

    public CellManager cellManager;
    public Unit currentUnit;
    public GameState gameState;
    public List<UnitListener> unitChangelisteners;
    public List<PhaseListener> listeners;
    private Action pendingAction;
    private Objetive objetive;

    private static GameManager instance;
    private Stage stage;

    // Initializes the GameManager singleton.
    public static void init() {
        instance = new GameManager();
        instance.listeners = new ArrayList<>();
        instance.unitChangelisteners = new ArrayList<>();
        instance.cellManager = new CellManager();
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
            // Enemy group is empty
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
        for (UnitListener listener : new ArrayList<>(unitChangelisteners)) {
            listener.onUnitChange(currentUnit);
        }
    }

    public void notifyPhaseListeners() {
        for (PhaseListener listener : new ArrayList<>(listeners)) {
            listener.onPhaseChange(gameState.toString());
        }
    }

    public void notifyUnitClick(float x, float y) {
        if (currentUnit != null) {
            currentUnit.onClick(x, y);
        }
    }

    public void setFocusedUnit(Unit newUnit) {
        if (hasPendingAction())
            return;

        if (isCurrentUnitBusy()) {
            return;
        }
        if (currentUnit != null && currentUnit.isActing) {
            return;
        }
        if (currentUnit == newUnit) {
            if (currentUnit == null && newUnit == null) {
                return;
            }
            if (currentUnit.state == UnitStates.SELECTED) {
                currentUnit.onBlur();
                currentUnit = null;
                notifyUnitListeners();
                return;
            }
        }
        if (currentUnit != null) {
            currentUnit.onBlur();
        }
        if (newUnit != null) {
            if (newUnit.state == UnitStates.DISABLED) {
                return;
            }
            currentUnit = newUnit;
            currentUnit.onFocus();
        } else {
            currentUnit = null;
        }
        // Always notify listeners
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

        switch (objetive) {
            case KILL_ALL:
                if (emptyUnits(MapBuilder.ENEMY_GROUP)) {
                    makeAllUnitsWait(MapBuilder.ALLY_GROUP);
                    setGameState(GameState.GAME_WIN);
                    return;
                } else if (emptyUnits(MapBuilder.ALLY_GROUP)) {
                    makeAllUnitsWait(MapBuilder.ENEMY_GROUP);
                    setGameState(GameState.GAME_LOSE);
                    return;
                }
                break;

            case REACH_EXIT:
                break;

            default:
                break;
        }

        if (gameState == GameState.PLAYER_TURN) {
            if (hasUnitsInGroupFinished(MapBuilder.ALLY_GROUP)) {
                makeAllUnitsWait(MapBuilder.ALLY_GROUP);
                makeAllUnitsActive(MapBuilder.ENEMY_GROUP);
                setGameState(GameState.ENEMY_TURN);

                // When the phase changes to the enemy's turn, trigger the first enemy to play
                makeActiveEnemyPlay();
            } else {
                focusNextUnit();
            }
        } else if (gameState == GameState.ENEMY_TURN) {

            if (hasUnitsInGroupFinished(MapBuilder.ENEMY_GROUP)) {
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
    private boolean hasUnitsInGroupFinished(String groupName) {
        Group units = stage.getRoot().findActor(groupName);

        if (units != null) {
            if (units.getChildren().size == 0)
                return true;

            for (Actor actor : units.getChildren()) {
                // check if some actor has not finished yet
                if (actor instanceof Unit && ((Unit) actor).state != UnitStates.DISABLED) {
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
    public void makeAllUnitsWait(String groupName) {
        Group units = stage.getRoot().findActor(groupName);
        if (units != null) {
            for (Actor actor : units.getChildren()) {
                if (actor instanceof Unit) {
                    ((Unit) actor).state = UnitStates.DISABLED;
                    ((Unit) actor).animation.setPlayMode(PlayMode.NORMAL);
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
                    ((Unit) actor).state = UnitStates.IDLE;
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
    public boolean emptyUnits(String groupName) {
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
            if (unit.state == UnitStates.IDLE) {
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

    public List<Unit> getEnemyUnits() {
        Group units = stage.getRoot().findActor(MapBuilder.ENEMY_GROUP);
        List<Unit> unitList = new ArrayList<>();
        for (Actor u : units.getChildren()) {
            unitList.add((Unit) u);
        }
        return unitList;
    }

    public List<Unit> getAllUnits() {
        List<Unit> unitList = new ArrayList<>();
        unitList.addAll(getPlayerUnits());
        unitList.addAll(getEnemyUnits());
        return unitList;
    }

    public boolean isCurrentUnitBusy() {
        return currentUnit != null
                && (currentUnit.state == UnitStates.MOVING ||
                        currentUnit.state == UnitStates.ATTACKING ||
                        currentUnit.state == UnitStates.AIMING);
    }

    public void focusNextUnit() {
        if (gameState != GameState.PLAYER_TURN)
            return;
        // List<Unit> units = getPlayerUnits(); // Get all or filter by active ??
        List<Unit> units = getPlayerUnits().stream()
                .filter(u -> u.state != UnitStates.DISABLED)
                .collect(Collectors.toList());

        if (units.isEmpty())
            return;

        if (currentUnit == null) {
            setFocusedUnit(units.get(0));
            return;
        }

        int currentIndex = units.indexOf(currentUnit);
        int nextIndex = (currentIndex + 1) % units.size(); // circular index
        setFocusedUnit(units.get(nextIndex));
    }

    public void setPendingAction(Action action) {
        this.pendingAction = action;
    }

    public Action getPendingAction() {
        return pendingAction;
    }

    public boolean hasPendingAction() {
        return pendingAction != null;
    }

    public void clearPendingAction() {
        pendingAction = null;
    }

    public void setObjetive(Objetive obj) {
        this.objetive = obj;
    }

    public Objetive getObjetive() {
        return this.objetive;
    }
}
