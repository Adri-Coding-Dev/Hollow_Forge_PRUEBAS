package dev.hollowforge.ecs.component;

/**
 * Componente que representa el daño que una entidad puede infligir.
 * Almacena la cantidad de daño base para usar en cálculos de combate.
 */
public class Damage {
    /** Cantidad de daño infligido */
    private int amount;

    /** Constructor que inicializa el daño con un valor específico */
    public Damage(int amount) {
        this.amount = amount;
    }

    /** Devuelve la cantidad de daño */
    public int getAmount() { return amount; }
    /** Establece la cantidad de daño */
    public void setAmount(int amount) { this.amount = amount; }
}
