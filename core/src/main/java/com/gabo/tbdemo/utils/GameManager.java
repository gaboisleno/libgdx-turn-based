package com.gabo.tbdemo.utils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.badlogic.gdx.math.Vector2;
import com.gabo.tbdemo.entities.Unit;

public class GameManager {
    private static GameManager instance;
    public GameState gameState;
    public List<Unit> listeners;
    public Set<Vector2> occupiedCells;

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

    public void unitTurnEnd() {
        if (gameState == GameState.PLAYER_TURN) {
            // Revisar si todas las unidades amigas finalizaron su turno
            // Revisar si aun existen enemigos
            // Cambiar estado a Enemy Turn o Game Win

        } else if (gameState == GameState.ENEMY_TURN) {
            // Revisar si todas las unidades enemigas finalizaron su turno
            // Revisar si aun existen amigos
            // Cambiar estado a Player Turn o Game Lose
        }
    }
}
