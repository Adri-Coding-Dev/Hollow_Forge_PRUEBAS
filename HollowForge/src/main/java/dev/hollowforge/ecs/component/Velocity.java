package dev.hollowforge.ecs.component;

/**
 * Componente que representa la velocidad de una entidad en un plano bidimensional.
 * Almacena los componentes horizontal (vx) y vertical (vy) del vector velocidad.
 */
public class Velocity {
    /** Velocidad en el eje horizontal */
    private float vx;
    /** Velocidad en el eje vertical */
    private float vy;

    /** Constructor que inicializa la velocidad con componentes específicos */
    public Velocity(float vx, float vy) {
        this.vx = vx;
        this.vy = vy;
    }

    /** Devuelve la velocidad horizontal */
    public float getVx() { return vx; }
    /** Devuelve la velocidad vertical */
    public float getVy() { return vy; }
    /** Establece la velocidad horizontal */
    public void setVx(float vx) { this.vx = vx; }
    /** Establece la velocidad vertical */
    public void setVy(float vy) { this.vy = vy; }
}
