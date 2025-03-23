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
import com.gabo.tbdemo.entities.player.PlayerUnit;
import com.gabo.tbdemo.interfaces.PhaseListener;
import com.gabo.tbdemo.interfaces.UnitListener;
import com.gabo.tbdemo.utils.MapBuilder;

public class GameManager {

    public GameState gameState;
    public List<PhaseListener> listeners;
    public List<UnitListener> unitChangelisteners;
    public Set<Vector2> occupiedCells;

    public PlayerUnit currentUnit;

    private static GameManager instance;
    private Stage stage;

    public static enum GameState {
        PLAYER_TURN,
        ENEMY_TURN,
        GAME_WIN,
        GAME_LOSE
    }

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
        if (currentUnit != null) {
            currentUnit.onClick(x, y);
        }
    }

    // Focus a unit
    public void setFocusedUnit(PlayerUnit unit) {
        if (currentUnit != null && !(currentUnit.state == UnitStates.WAITING || currentUnit.state == UnitStates.IDLE)) {
            notifyUnitListeners(); // notify anyways to update the UI menu options, maybe some skills are disabled
                                   // now
            return;
        }

        if (currentUnit != null) {
            currentUnit.onBlur();
        }

        currentUnit = unit;

        if (currentUnit != null) {
            currentUnit.onFocus();
            currentUnit.toFront();
        }

        notifyUnitListeners();
    }

    public void unitTurnEnd() {
        setFocusedUnit(null);
        if (gameState == GameState.PLAYER_TURN) {
            if (allUnitsInGroupFinihed(MapBuilder.ALLY_GROUP)) {
                makeAllUnitsWait(MapBuilder.ALLY_GROUP);
                makeAllUnitsActive(MapBuilder.ENEMY_GROUP);
                setGameState(GameState.ENEMY_TURN);
            }
        } else if (gameState == GameState.ENEMY_TURN) {
            if (allUnitsInGroupFinihed(MapBuilder.ENEMY_GROUP)) {
                makeAllUnitsWait(MapBuilder.ENEMY_GROUP);
                makeAllUnitsActive(MapBuilder.ALLY_GROUP);
                setGameState(GameState.PLAYER_TURN);
            }
        }
    }

    private boolean allUnitsInGroupFinihed(String groupName) {
        boolean allMoved = true;
        Group units = stage.getRoot().findActor(groupName);

        if (units != null) {
            if (units.getChildren().size == 0)
                return allMoved;

            for (Actor actor : units.getChildren()) {
                if (actor instanceof Unit && ((Unit) actor).active) {
                    allMoved = false;
                    break;
                }
            }
        }
        return allMoved;
    }

    private void makeAllUnitsWait(String groupName) {
        Group units = stage.getRoot().findActor(groupName);
        if (units != null) {
            for (Actor actor : units.getChildren()) {
                if (actor instanceof Unit) {
                    ((Unit) actor).state = UnitStates.WAITING;
                    break;
                }
            }
        }
    }

    private void makeAllUnitsActive(String groupName) {
        Group units = stage.getRoot().findActor(groupName);
        if (units != null) {
            for (Actor actor : units.getChildren()) {
                if (actor instanceof PlayerUnit) {
                    ((PlayerUnit) actor).active = true;
                    break;
                }
            }
        }
    }

    private boolean emptyUnits(String groupName) {
        Group units = stage.getRoot().findActor(groupName);
        return units.getChildren().size == 0;
    }
}
