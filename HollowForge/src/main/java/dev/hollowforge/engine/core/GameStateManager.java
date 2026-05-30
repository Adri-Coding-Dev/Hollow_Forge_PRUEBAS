package dev.hollowforge.engine.core;

import java.util.EnumSet;
import java.util.Set;

/**
 * Gestiona las transiciones entre estados del juego y determina
 * si se permite la actualización lógica y/o el renderizado en cada estado.
 */
public class GameStateManager {

    /** Estado actual del juego */
    private GameState currentState;
    /** Estado anterior, para poder revertir (volver de pausa al juego) */
    private GameState previousState;

    /** Conjunto de estados en los que se permite la actualización lógica */
    private final Set<GameState> updateEnabled;
    /** Conjunto de estados en los que se permite el renderizado */
    private final Set<GameState> renderEnabled;

    /** Inicializa el gestor con el estado inicial proporcionado */
    public GameStateManager(GameState initialState) {
        this.currentState = initialState;
        this.previousState = null;

        this.updateEnabled = EnumSet.of(GameState.IN_GAME);
        this.renderEnabled = EnumSet.allOf(GameState.class);
    }

    /** Transiciona a un nuevo estado, guardando el anterior */
    public void transitionTo(GameState newState) {
        if (newState == null || newState == currentState) return;
        previousState = currentState;
        currentState = newState;
    }

    /** Vuelve al estado anterior intercambiando current y previous */
    public void revertToPrevious() {
        if (previousState == null) return;
        GameState temp = currentState;
        currentState = previousState;
        previousState = temp;
    }

    /** @return true si el estado actual permite actualizaciones lógicas */
    public boolean canUpdate() {
        return updateEnabled.contains(currentState);
    }

    /** @return true si el estado actual permite renderizado */
    public boolean canRender() {
        return renderEnabled.contains(currentState);
    }

    /** @return El estado actual del juego */
    public GameState getCurrentState() {
        return currentState;
    }

    /** @return El estado anterior del juego */
    public GameState getPreviousState() {
        return previousState;
    }
}
