package dev.hollowforge.engine.core;

/**
 * Enumeración que representa los posibles estados del juego.
 * Controla qué pantalla se muestra y qué lógica se ejecuta.
 */
public enum GameState {

    /** Pantalla de carga inicial */
    LOADING,
    /** Menú principal del juego */
    MAIN_MENU,
    /** Selección de mundo / partida */
    WORLD_SELECTION,
    /** Jugando dentro del mundo */
    IN_GAME,
    /** Menú de pausa */
    PAUSE

}
