package com.gabo.tbdemo.utils;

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

public class GameManager {

    public GameState gameState;
    public List<Unit> listeners;
    public Set<Vector2> occupiedCells;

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
        notifyPhaseListeners();
    }

    public void addPhaseListener(Unit listener) {
        listeners.add(listener);
    }

    public void removePhaseListener(Unit listener) {
        listeners.remove(listener);
    }

    public void notifyPhaseListeners() {
        for (Unit listener : listeners) {
            listener.onPhaseChange(gameState.toString());
        }
    }

    // Revisar si todas las unidades amigas finalizaron su turno
    // Revisar si aun existen enemigos
    // Cambiar estado a Enemy Turn o Game Win
    public void unitTurnEnd() {
        boolean allMoved = true;

        if (gameState == GameState.PLAYER_TURN) {
            Group units = stage.getRoot().findActor(MapBuilder.ALLY_GROUP);
            if (units != null) {
                for (Actor actor : units.getChildren()) {
                    // if (actor instanceof Unit && ((Unit) actor).active) {
                    // allMoved = false;
                    // break;
                    // }
                }
                if (allMoved) {
                    Gdx.app.log("GameManager", "All player units done");
                    setGameState(GameState.ENEMY_TURN);
                }
            }
        }

        else if (gameState == GameState.ENEMY_TURN) {
            // Revisar si todas las unidades enemigas finalizaron su turno
            // Revisar si aun existen amigos
            // Cambiar estado a Player Turn o Game Lose
        }
    }
}
