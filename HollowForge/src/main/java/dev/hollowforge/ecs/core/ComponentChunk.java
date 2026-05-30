package dev.hollowforge.ecs.core;

/**
 * Fragmento (chunk) de almacenamiento contiguo para componentes del ECS.
 * Agrupa componentes del mismo tipo en un array subyacente para mejorar
 * la localidad de caché y el rendimiento en iteraciones.
 *
 * @param <T> Tipo del componente almacenado en este chunk
 */
public class ComponentChunk<T> {
    /** Array interno que almacena los componentes */
    private final Object[] components;
    /** Capacidad máxima de este chunk */
    private final int capacity;
    /** Número de componentes ocupados actualmente */
    private int count;

    /** Constructor que crea un chunk con la capacidad especificada */
    public ComponentChunk(int capacity) {
        this.capacity = capacity;
        this.components = new Object[capacity];
        this.count = 0;
    }

    /** Devuelve el componente en el índice dado, o null si está vacío o fuera de rango */
    @SuppressWarnings("unchecked")
    public T get(int index) {
        if (index < 0 || index >= count) return null;
        return (T) components[index];
    }

    /** Almacena un componente en la posición indicada */
    public void set(int index, T component) {
        if (index < 0 || index >= capacity) return;
        if (components[index] == null) count++;
        components[index] = component;
    }

    /** Devuelve el número de componentes ocupados */
    public int getCount() { return count; }

    /** Devuelve la capacidad total de este chunk */
    public int getCapacity() { return capacity; }

    /** Elimina el componente en el índice dado, liberando la ranura */
    public void remove(int index) {
        if (index < 0 || index >= capacity) return;
        if (components[index] != null) {
            components[index] = null;
            count--;
        }
    }
}
