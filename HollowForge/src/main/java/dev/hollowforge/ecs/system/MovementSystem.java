package dev.hollowforge.ecs.system;

import dev.hollowforge.ecs.component.Position;
import dev.hollowforge.ecs.component.Velocity;

/**
 * Sistema encargado de actualizar la posición de las entidades
 * en función de su velocidad y el tiempo transcurrido (delta).
 */
public class MovementSystem {

    /**
     * Actualiza la posición de una entidad desplazándola según su velocidad
     * multiplicada por el delta de tiempo, consiguiendo movimiento
     * independiente de la tasa de fotogramas.
     */
    public void update(Position position, Velocity velocity, float delta) {
        if (position == null || velocity == null) return;
        position.translate(velocity.getVx() * delta, velocity.getVy() * delta);
    }
}
