package dev.hollowforge.world.block;

import java.util.Objects;

/**
 * Representa un tipo de bloque en el mundo del juego.
 * Cada bloque tiene propiedades como resistencia, transparencia, solidez,
 * nivel de herramienta requerido y luz emitida.
 */
public final class Block {

    /** Identificador único del bloque (ej: "dirt", "stone"). */
    private final String id;
    /** Nombre legible del bloque (ej: "Dirt", "Stone"). */
    private final String name;
    /** Ruta de la textura del bloque (puede ser null). */
    private final String texture;
    /** Resistencia del bloque al minado. */
    private final float resistance;
    /** Indica si el bloque es transparente (deja pasar la luz). */
    private final boolean transparent;
    /** Indica si el bloque es sólido (colisionable). */
    private final boolean solid;
    /** Nivel de herramienta necesario para minar el bloque. */
    private final int toolLevel;
    /** Cantidad de luz que emite el bloque (0 = ninguna). */
    private final int emittedLight;
    /** Indica si el bloque puede colocarse en el mundo (false = herramienta/objeto). */
    private final boolean placeable;
    /** Multiplicador de velocidad de minado (1.0 = mano, >1.0 = herramienta). */
    private final double miningSpeed;

    public Block(String id, String name, String texture, float resistance,
                 boolean transparent, boolean solid, int toolLevel, int emittedLight) {
        this(id, name, texture, resistance, transparent, solid, toolLevel, emittedLight, true, 1.0);
    }

    public Block(String id, String name, String texture, float resistance,
                 boolean transparent, boolean solid, int toolLevel, int emittedLight,
                 boolean placeable, double miningSpeed) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.texture = texture;
        this.resistance = resistance;
        this.transparent = transparent;
        this.solid = solid;
        this.toolLevel = toolLevel;
        this.emittedLight = emittedLight;
        this.placeable = placeable;
        this.miningSpeed = miningSpeed;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTexture() {
        return texture;
    }

    public float getResistance() {
        return resistance;
    }

    public boolean isTransparent() {
        return transparent;
    }

    public boolean isSolid() {
        return solid;
    }

    public int getToolLevel() {
        return toolLevel;
    }

    public int getEmittedLight() {
        return emittedLight;
    }

    public boolean isPlaceable() {
        return placeable;
    }

    public double getMiningSpeed() {
        return miningSpeed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Block block)) return false;
        return id.equals(block.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Block{id='" + id + "', name='" + name + "'}";
    }
}
