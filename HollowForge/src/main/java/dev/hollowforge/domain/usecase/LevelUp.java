package dev.hollowforge.domain.usecase;

import dev.hollowforge.domain.entity.PlayerStats;

/**
 * Caso de uso encargado de gestionar la experiencia y subida de nivel del jugador.
 * Valida los parametros y delega en PlayerStats la logica de nivel.
 */
public class LevelUp {

    /**
     * Anade puntos de experiencia al jugador.
     * Valida que el jugador no sea nulo y que la experiencia no sea negativa.
     * @param player jugador que recibira la experiencia
     * @param xp cantidad de experiencia a anadir
     * @throws IllegalArgumentException si player es nulo o xp es negativo
     */
    public void addExperience(PlayerStats player, int xp) {
        if (player == null) throw new IllegalArgumentException("Player cannot be null");
        if (xp < 0) throw new IllegalArgumentException("XP cannot be negative");
        player.addExperience(xp);
    }

    /**
     * Obtiene el nivel actual del jugador.
     * @param player jugador del que se obtiene el nivel
     * @return nivel actual del jugador
     */
    public int getCurrentLevel(PlayerStats player) {
        return player.getLevel();
    }
}
