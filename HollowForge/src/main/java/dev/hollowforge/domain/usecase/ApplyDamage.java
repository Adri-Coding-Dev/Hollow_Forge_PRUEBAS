package dev.hollowforge.domain.usecase;

import dev.hollowforge.domain.entity.PlayerStats;

/**
 * Caso de uso encargado de aplicar dano a un jugador.
 * Valida los parametros de entrada y delega en la entidad PlayerStats
 * la logica de reduccion de salud.
 */
public class ApplyDamage {

    /**
     * Aplica una cantidad de dano a un jugador objetivo.
     * Valida que el objetivo no sea nulo y que el dano no sea negativo.
     * @param target jugador que recibira el dano
     * @param damage cantidad de dano a aplicar
     * @throws IllegalArgumentException si target es nulo o damage es negativo
     */
    public void execute(PlayerStats target, int damage) {
        if (target == null) throw new IllegalArgumentException("Target cannot be null");
        if (damage < 0) throw new IllegalArgumentException("Damage cannot be negative");
        target.takeDamage(damage);
    }

    /**
     * Verifica si el jugador esta muerto (salud menor o igual a cero).
     * @param target jugador a verificar
     * @return true si la salud del jugador es 0 o menor
     */
    public boolean isPlayerDead(PlayerStats target) {
        return target.getHealth() <= 0;
    }
}
