package dev.hollowforge.ecs.system;

import dev.hollowforge.ecs.component.Position;
import dev.hollowforge.ecs.component.Velocity;

/**
 * Sistema de inteligencia artificial para entidades del juego.
 * Proporciona comportamientos básicos como persecución de objetivos
 * y patrullaje entre puntos.
 */
public class AISystem {

    /**
     * Hace que una entidad persiga un objetivo moviéndose hacia sus coordenadas.
     * Calcula la dirección y normaliza la velocidad para mantener la rapidez constante.
     */
    public void chaseTarget(Position position, Velocity velocity, float targetX, float targetY, float speed) {
        if (position == null || velocity == null) return;
        float dx = targetX - position.getX();
        float dy = targetY - position.getY();
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        if (distance > 0) {
            velocity.setVx((dx / distance) * speed);
            velocity.setVy((dy / distance) * speed);
        }
    }

    /**
     * Comportamiento de patrullaje: la entidad se mueve horizontalmente
     * dentro de un rango alrededor de un origen, invirtiendo dirección
     * al alcanzar los límites.
     */
    public void patrol(Position position, Velocity velocity, float originX, float range, float speed) {
        if (position == null || velocity == null) return;
        float dx = position.getX() - originX;
        if (Math.abs(dx) > range) {
            velocity.setVx(-velocity.getVx());
        }
    }
}
