package com.gabo.tbdemo.utils;

import java.util.ArrayList;
import java.util.List;

public class GameManager {
    private static GameManager instance;
    public GameState gameState;
    public List<PhaseListener> listeners;

    public static enum GameState {
        SELECTING_CARD,
        PLAYER_TURN,
        END_TURN,
    }

    public static void init() {
        instance = new GameManager();
        instance.listeners = new ArrayList<>();
        instance.setGameState(GameState.SELECTING_CARD);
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

    public void addPhaseListener(PhaseListener listener) {
        listeners.add(listener);
    }

    public void removePhaseListener(PhaseListener listener) {
        listeners.remove(listener);
    }

    public void notifyPhaseListeners() {
        for (PhaseListener listener : listeners) {
            listener.onPhaseChange(gameState.toString());
        }
    }
}
