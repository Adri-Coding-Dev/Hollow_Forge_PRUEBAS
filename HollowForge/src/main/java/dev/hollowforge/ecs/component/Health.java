package dev.hollowforge.ecs.component;

/**
 * Componente que representa los puntos de vida de una entidad.
 * Gestiona la salud actual y máxima, garantizando que la salud
 * actual nunca supere el máximo ni baje de cero.
 */
public class Health {
    /** Puntos de vida actuales */
    private int current;
    /** Puntos de vida máximos */
    private int maximum;

    /** Constructor que establece la vida máxima e inicializa la vida actual al máximo */
    public Health(int maximum) {
        this.current = maximum;
        this.maximum = maximum;
    }

    /** Devuelve la vida actual */
    public int getCurrent() { return current; }
    /** Devuelve la vida máxima */
    public int getMaximum() { return maximum; }
    /** Establece la vida actual, limitándola entre 0 y el máximo */
    public void setCurrent(int current) { this.current = Math.max(0, Math.min(maximum, current)); }
    /** Indica si la entidad sigue con vida (vida actual mayor que cero) */
    public boolean isAlive() { return current > 0; }
}
