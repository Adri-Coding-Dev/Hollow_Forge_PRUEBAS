package dev.hollowforge.domain.entity;

/**
 * Representa una mision o quest dentro del juego.
 * Contiene la informacion basica como identificador, nombre, descripcion
 * y su estado actual (activa/completada).
 */
public class Quest {
    // Identificador unico de la mision
    private final String id;
    // Nombre visible de la mision
    private final String name;
    // Descripcion detallada de los objetivos de la mision
    private final String description;
    // Indica si la mision ha sido completada
    private boolean completed;
    // Indica si la mision esta actualmente activa
    private boolean active;

    /**
     * Crea una nueva mision con los datos proporcionados.
     * Por defecto la mision no esta activa ni completada.
     * @param id identificador unico
     * @param name nombre de la mision
     * @param description descripcion de la mision
     */
    public Quest(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.completed = false;
        this.active = false;
    }

    // Devuelve el identificador de la mision
    public String getId() { return id; }
    // Devuelve el nombre de la mision
    public String getName() { return name; }
    // Devuelve la descripcion de la mision
    public String getDescription() { return description; }
    // Indica si la mision esta completada
    public boolean isCompleted() { return completed; }
    // Indica si la mision esta activa
    public boolean isActive() { return active; }

    // Marca la mision como activa
    public void activate() { this.active = true; }
    // Marca la mision como completada y la desactiva
    public void complete() { this.completed = true; this.active = false; }
}
