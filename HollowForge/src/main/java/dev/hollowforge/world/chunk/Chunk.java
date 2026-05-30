package dev.hollowforge.world.chunk;

import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.BlockRegistry;

/**
 * Representa un chunk del mundo: una porción cuadrada de bloques
 * identificada por una posición (ChunkPos). Almacena los IDs de los
 * bloques en un array unidimensional para acceso eficiente.
 */
public final class Chunk {

    /** Posición del chunk en el mundo. */
    private final ChunkPos pos;
    /** Tamaño del chunk en bloques (ancho y alto). */
    private final int size;
    /** Array de IDs de bloques (almacenados como short para eficiencia). */
    private final short[] blocks;
    /** Indica si el chunk está actualmente cargado en memoria. */
    private boolean loaded;

    public Chunk(ChunkPos pos, int size) {
        this.pos = pos;
        this.size = size;
        this.blocks = new short[size * size];
        this.loaded = true;
    }

    /**
     * Obtiene el bloque en coordenadas locales.
     *
     * @param localX coordenada X local (dentro del chunk)
     * @param localY coordenada Y local (dentro del chunk)
     * @return el bloque en esa posición
     */
    public Block getBlock(int localX, int localY) {
        return BlockRegistry.getInstance().byId(getBlockId(localX, localY));
    }

    /**
     * Establece un bloque en coordenadas locales.
     *
     * @param localX coordenada X local
     * @param localY coordenada Y local
     * @param block  bloque a colocar
     */
    public void setBlock(int localX, int localY, Block block) {
        setBlockId(localX, localY, (short) BlockRegistry.getInstance().getId(block));
    }

    /** @return el ID numérico del bloque en coordenadas locales */
    public short getBlockId(int localX, int localY) {
        checkLocal(localX, localY);
        return blocks[index(localX, localY)];
    }

    /** Establece el ID numérico del bloque en coordenadas locales. */
    public void setBlockId(int localX, int localY, short blockId) {
        checkLocal(localX, localY);
        blocks[index(localX, localY)] = blockId;
    }

    /** Rellena todo el chunk con un mismo ID de bloque. */
    public void fill(short blockId) {
        java.util.Arrays.fill(blocks, blockId);
    }

    public ChunkPos getPos() {
        return pos;
    }

    public int getSize() {
        return size;
    }

    /** @return array interno de IDs de bloques (solo lectura) */
    public short[] getRawBlocks() {
        return blocks;
    }

    public boolean isLoaded() {
        return loaded;
    }

    /** Marca el chunk como no cargado. */
    public void markUnloaded() {
        this.loaded = false;
    }

    /** Convierte coordenadas 2D a índice lineal en el array. */
    private int index(int x, int y) {
        return y * size + x;
    }

    /** Valida que las coordenadas locales estén dentro del rango del chunk. */
    private void checkLocal(int x, int y) {
        if (x < 0 || x >= size || y < 0 || y >= size) {
            throw new IndexOutOfBoundsException(
                    "Local coords out of bounds: (" + x + ", " + y + ") in chunk of size " + size);
        }
    }
}
