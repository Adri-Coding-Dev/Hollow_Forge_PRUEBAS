package dev.hollowforge.world.chunk;

import dev.hollowforge.engine.config.GameConfig;
import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.BlockRegistry;
import dev.hollowforge.world.block.Blocks;
import dev.hollowforge.world.generation.WorldGenerator;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestiona la carga, generación y descarga de chunks en el mundo.
 * Mantiene un mapa concurrente de chunks cargados y los actualiza
 * según la posición del jugador para mantener solo los chunks relevantes.
 */
public final class ChunkManager {

    /** Mapa de chunks cargados indexados por su posición. */
    private final Map<ChunkPos, Chunk> loadedChunks;
    /** Tamaño de cada chunk en bloques. */
    private final int chunkSize;
    /** Distancia de renderizado en chunks. */
    private final int renderDistance;
    /** Generador de terreno para crear nuevos chunks. */
    private WorldGenerator generator;
    /** Coordenada X del chunk central (donde está el jugador). */
    private int centerChunkX = Integer.MIN_VALUE;
    /** Coordenada Y del chunk central (donde está el jugador). */
    private int centerChunkY = Integer.MIN_VALUE;

    public ChunkManager() {
        this.loadedChunks = new ConcurrentHashMap<>();
        this.chunkSize = GameConfig.CHUNK_SIZE;
        this.renderDistance = GameConfig.RENDER_DISTANCE;
    }

    /** Establece el generador de terreno. */
    public void setGenerator(WorldGenerator generator) {
        this.generator = generator;
    }

    /**
     * Obtiene o crea un chunk en las coordenadas indicadas.
     * Si el chunk no existe, se genera con el WorldGenerator o se llena de aire.
     *
     * @param chunkX coordenada X del chunk
     * @param chunkY coordenada Y del chunk
     * @return el chunk en esa posición
     */
    public Chunk getOrCreateChunk(int chunkX, int chunkY) {
        ChunkPos pos = new ChunkPos(chunkX, chunkY);
        return loadedChunks.computeIfAbsent(pos, p -> {
            Chunk chunk = new Chunk(p, chunkSize);
            if (generator != null) {
                generator.generate(chunk);
            } else {
                chunk.fill((short) BlockRegistry.getInstance().getId(Blocks.AIR));
            }
            return chunk;
        });
    }

    /**
     * Obtiene un chunk solo si ya está cargado.
     *
     * @param chunkX coordenada X del chunk
     * @param chunkY coordenada Y del chunk
     * @return el chunk o null si no está cargado
     */
    public Chunk getChunkIfLoaded(int chunkX, int chunkY) {
        return loadedChunks.get(new ChunkPos(chunkX, chunkY));
    }

    /**
     * Obtiene el bloque en coordenadas del mundo.
     * Los chunks se crean automáticamente si no existen.
     *
     * @param worldX coordenada X del mundo
     * @param worldY coordenada Y del mundo
     * @return el bloque en esa posición
     */
    public Block getBlockAt(int worldX, int worldY) {
        int chunkX = Math.floorDiv(worldX, chunkSize);
        int chunkY = Math.floorDiv(worldY, chunkSize);
        int localX = Math.floorMod(worldX, chunkSize);
        int localY = Math.floorMod(worldY, chunkSize);
        return getOrCreateChunk(chunkX, chunkY).getBlock(localX, localY);
    }

    /**
     * Establece un bloque en coordenadas del mundo.
     *
     * @param worldX coordenada X del mundo
     * @param worldY coordenada Y del mundo
     * @param block  bloque a colocar
     */
    public void setBlockAt(int worldX, int worldY, Block block) {
        int chunkX = Math.floorDiv(worldX, chunkSize);
        int chunkY = Math.floorDiv(worldY, chunkSize);
        int localX = Math.floorMod(worldX, chunkSize);
        int localY = Math.floorMod(worldY, chunkSize);
        getOrCreateChunk(chunkX, chunkY).setBlock(localX, localY, block);
    }

    /**
     * Actualiza los chunks cargados basándose en la posición del jugador.
     * Carga nuevos chunks dentro de la distancia de renderizado y descarga
     * los que quedan fuera.
     *
     * @param playerChunkX coordenada X del chunk del jugador
     * @param playerChunkY coordenada Y del chunk del jugador
     */
    public void update(int playerChunkX, int playerChunkY) {
        // No actualizar si el jugador no se ha movido de chunk
        if (playerChunkX == this.centerChunkX && playerChunkY == this.centerChunkY) {
            return;
        }
        this.centerChunkX = playerChunkX;
        this.centerChunkY = playerChunkY;

        // Cargar chunks dentro del rango de renderizado
        int minChunkY = Math.max(playerChunkY - renderDistance, 0);
        int maxChunkY = Math.min(playerChunkY + renderDistance, 255 / chunkSize);

        for (int dx = -renderDistance; dx <= renderDistance; dx++) {
            for (int dy = minChunkY; dy <= maxChunkY; dy++) {
                getOrCreateChunk(playerChunkX + dx, dy);
            }
        }

        // Descargar chunks fuera del rango de renderizado
        loadedChunks.entrySet().removeIf(entry -> {
            ChunkPos pos = entry.getKey();
            int dx = Math.abs(pos.x() - playerChunkX);
            int dy = Math.abs(pos.y() - playerChunkY);
            if (dx > renderDistance || dy > renderDistance
                    || pos.y() < 0 || pos.y() > 255 / chunkSize) {
                entry.getValue().markUnloaded();
                return true;
            }
            return false;
        });
    }

    /**
     * Descarga un chunk específico.
     *
     * @param chunkX coordenada X del chunk
     * @param chunkY coordenada Y del chunk
     */
    public void unloadChunk(int chunkX, int chunkY) {
        ChunkPos pos = new ChunkPos(chunkX, chunkY);
        Chunk chunk = loadedChunks.remove(pos);
        if (chunk != null) {
            chunk.markUnloaded();
        }
    }

    /** Descarga todos los chunks. */
    public void unloadAll() {
        loadedChunks.values().forEach(Chunk::markUnloaded);
        loadedChunks.clear();
    }

    /** @return colección de todos los chunks actualmente cargados */
    public Collection<Chunk> getLoadedChunks() {
        return loadedChunks.values();
    }

    /** @return cantidad de chunks cargados */
    public int getLoadedCount() {
        return loadedChunks.size();
    }

    /** @return true si el chunk en las coordenadas está cargado */
    public boolean isLoaded(int chunkX, int chunkY) {
        return loadedChunks.containsKey(new ChunkPos(chunkX, chunkY));
    }

    public int getCenterChunkX() {
        return centerChunkX;
    }

    public int getCenterChunkY() {
        return centerChunkY;
    }

    public int getChunkSize() {
        return chunkSize;
    }
}
