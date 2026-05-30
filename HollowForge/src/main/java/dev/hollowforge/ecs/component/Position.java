package dev.hollowforge.ecs.component;

/**
 * Componente que almacena la posición de una entidad en un plano bidimensional.
 * Proporciona métodos para consultar y modificar las coordenadas X e Y,
 * así como para desplazar la entidad mediante un vector de movimiento.
 */
public class Position {
    /** Coordenada horizontal */
    private float x;
    /** Coordenada vertical */
    private float y;

    /** Constructor que inicializa la posición con coordenadas específicas */
    public Position(float x, float y) {
        this.x = x;
        this.y = y;
    }

    /** Devuelve la coordenada X */
    public float getX() { return x; }
    /** Devuelve la coordenada Y */
    public float getY() { return y; }
    /** Establece la coordenada X */
    public void setX(float x) { this.x = x; }
    /** Establece la coordenada Y */
    public void setY(float y) { this.y = y; }
    /** Desplaza la posición sumando un vector (dx, dy) */
    public void translate(float dx, float dy) { this.x += dx; this.y += dy; }
}
