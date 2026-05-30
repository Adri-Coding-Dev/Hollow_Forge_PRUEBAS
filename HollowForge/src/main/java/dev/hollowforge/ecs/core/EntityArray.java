package dev.hollowforge.ecs.core;

import java.util.Arrays;

/**
 * Array dinámico para almacenar identificadores de entidades.
 * Proporciona operaciones básicas de añadir, obtener y limpiar,
 * con crecimiento automático cuando se supera la capacidad inicial.
 */
public class EntityArray {
    /** Array interno que almacena los IDs de las entidades */
    private int[] entities;
    /** Número actual de entidades almacenadas */
    private int size;

    /** Constructor que crea un array con la capacidad inicial especificada */
    public EntityArray(int initialCapacity) {
        this.entities = new int[initialCapacity];
        this.size = 0;
    }

    /** Añade un ID de entidad al array, redimensionándolo si es necesario */
    public void add(int entityId) {
        if (size >= entities.length) {
            entities = Arrays.copyOf(entities, entities.length * 2);
        }
        entities[size++] = entityId;
    }

    /** Devuelve el ID de entidad en la posición indicada */
    public int get(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        return entities[index];
    }

    /** Devuelve la cantidad de entidades almacenadas */
    public int size() { return size; }

    /** Vacía el array sin liberar la memoria subyacente */
    public void clear() { size = 0; }

    /** Devuelve el array interno de entidades (uso directo para operaciones de bajo nivel) */
    public int[] getRawData() { return entities; }
}
