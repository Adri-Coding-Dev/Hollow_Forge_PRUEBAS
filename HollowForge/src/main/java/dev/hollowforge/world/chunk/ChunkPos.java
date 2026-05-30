package dev.hollowforge.world.chunk;

/**
 * Registro que representa la posición de un chunk en el mundo.
 * Proporciona métodos para convertir a/desde un valor long
 * (útil para usar como clave en mapas) y para obtener posiciones relativas.
 *
 * @param x coordenada X del chunk
 * @param y coordenada Y del chunk
 */
public record ChunkPos(int x, int y) {

    /**
     * Convierte esta posición a un long empaquetando x e y en 32 bits cada uno.
     *
     * @return valor long con x en los 32 bits superiores e y en los inferiores
     */
    public long toLong() {
        return ((long) x << 32) | (y & 0xFFFFFFFFL);
    }

    /**
     * Crea un ChunkPos a partir de un long previamente empaquetado.
     *
     * @param value long con x e y empaquetados
     * @return nuevo ChunkPos
     */
    public static ChunkPos fromLong(long value) {
        return new ChunkPos((int) (value >> 32), (int) value);
    }

    /**
     * Crea un nuevo ChunkPos desplazado desde esta posición.
     *
     * @param dx desplazamiento en X
     * @param dy desplazamiento en Y
     * @return nuevo ChunkPos desplazado
     */
    public ChunkPos offset(int dx, int dy) {
        return new ChunkPos(x + dx, y + dy);
    }

}
