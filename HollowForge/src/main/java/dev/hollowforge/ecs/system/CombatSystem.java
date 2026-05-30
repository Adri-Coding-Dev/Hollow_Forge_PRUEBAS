package dev.hollowforge.ecs.system;

import dev.hollowforge.ecs.component.Damage;
import dev.hollowforge.ecs.component.Health;

/**
 * Sistema que gestiona los combates entre entidades.
 * Proporciona métodos para aplicar daño a objetivos y verificar
 * si una entidad ha sido derrotada.
 */
public class CombatSystem {

    /**
     * Aplica daño a una entidad objetivo restando la cantidad de daño
     * a sus puntos de vida actuales.
     */
    public void applyDamage(Health target, Damage damage) {
        if (target == null || damage == null) return;
        target.setCurrent(target.getCurrent() - damage.getAmount());
    }

    /**
     * Comprueba si la entidad objetivo está muerta o no tiene componente de salud.
     */
    public boolean isTargetDead(Health health) {
        return health == null || !health.isAlive();
    }
}
