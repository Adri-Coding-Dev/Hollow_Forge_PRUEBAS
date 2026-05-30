package dev.hollowforge.world.generation;

import dev.hollowforge.engine.config.GameConfig;
import dev.hollowforge.world.block.BlockRegistry;
import dev.hollowforge.world.block.Blocks;
import dev.hollowforge.world.chunk.Chunk;

/**
 * Generador principal del mundo voxel.
 * Se encarga de generar el terreno, las cuevas, los minerales y los árboles
 * para cada chunk del mundo usando ruido Perlin y FBM.
 */
public final class WorldGenerator {

    /** Semilla del mundo */
    private final long seed;
    /** Altura máxima del mundo en bloques */
    private final int worldHeight;

    /** Generador de ruido para la elevación del terreno */
    private final Noise elevationNoise;
    /** Generador de ruido para la distribución de biomas */
    private final Noise biomeNoise;
    /** Generador de ruido para las cuevas */
    private final Noise caveNoise;
    /** Generador de ruido para los minerales */
    private final Noise oreNoise;
    /** Generador de ruido para los árboles */
    private final Noise treeNoise;

    /** Escala del ruido de biomas */
    private static final double BIOME_SCALE = 0.005;
    /** Escala del ruido de elevación */
    private static final double ELEVATION_SCALE = 0.03;
    /** Escala del ruido de cuevas (principal) */
    private static final double CAVE_SCALE = 0.06;
    /** Escala del ruido de cuevas (detalle fino) */
    private static final double CAVE_DETAIL_SCALE = 0.10;
    /** Escala del ruido de minerales */
    private static final double ORE_SCALE = 0.08;
    /** Profundidad mínima de la capa de tierra */
    private static final int DIRT_MIN_DEPTH = 3;
    /** Profundidad máxima de la capa de tierra */
    private static final int DIRT_MAX_DEPTH = 12;
    /** Altura base de la superficie del mundo */
    private static final int SURFACE_BASE_Y = 120;

    /** IDs de bloques cacheados para acceso rápido */
    private final short airId;
    private final short dirtId;
    private final short stoneId;
    private final short sandId;
    private final short woodId;
    private final short leavesId;
    private final short coalOreId;
    private final short ironOreId;

    /**
     * Inicializa el generador con una semilla y configura todos los
     * generadores de ruido con semillas derivadas.
     * @param seed semilla del mundo
     */
    public WorldGenerator(long seed) {
        this.seed = seed;
        this.worldHeight = 256;
        // Inicializa ruidos con semillas offset para evitar correlación
        this.elevationNoise = new Noise(seed);
        this.biomeNoise = new Noise(seed + 1);
        this.caveNoise = new Noise(seed + 2);
        this.oreNoise = new Noise(seed + 3);
        this.treeNoise = new Noise(seed + 4);

        // Cachea IDs de bloques para evitar búsquedas repetidas
        BlockRegistry reg = BlockRegistry.getInstance();
        this.airId = (short) reg.getId(Blocks.AIR);
        this.dirtId = (short) reg.getId(Blocks.DIRT);
        this.stoneId = (short) reg.getId(Blocks.STONE);
        this.sandId = (short) reg.getId(Blocks.SAND);
        this.woodId = (short) reg.getId(Blocks.WOOD);
        this.leavesId = (short) reg.getId(Blocks.LEAVES);
        this.coalOreId = (short) reg.getId(Blocks.COAL_ORE);
        this.ironOreId = (short) reg.getId(Blocks.IRON_ORE);
    }

    /**
     * Genera un chunk completo: terreno irregular con huecos, minerales y árboles.
     * Los huecos verticales nunca superan los 15 bloques para mantener coherencia.
     * @param chunk el chunk a generar
     */
    public void generate(Chunk chunk) {
        ChunkPosAccessor pos = chunk::getPos;
        int chunkX = chunk.getPos().x();
        int chunkY = chunk.getPos().y();
        int size = chunk.getSize();

        int worldBaseX = chunkX * size;
        int worldBaseY = chunkY * size;

        for (int localX = 0; localX < size; localX++) {
            int worldX = worldBaseX + localX;
            Biome biome = getBiome(worldX);
            int surfaceY = getSurfaceY(worldX, biome);

            double dirtNoise = elevationNoise.noise2d(worldX * 0.05, 999);
            int dirtDepth = DIRT_MIN_DEPTH
                    + (int) ((dirtNoise + 1.0) * 0.5 * (DIRT_MAX_DEPTH - DIRT_MIN_DEPTH));

            // --- Generación columna por columna con límite de hueco vertical ---
            int consecutiveAir = 0; // cuántos bloques de aire seguidos llevamos

            for (int localY = 0; localY < size; localY++) {
                int worldY = worldBaseY + localY;

                if (worldY < 0 || worldY >= worldHeight) {
                    chunk.setBlockId(localX, localY, airId);
                    continue;
                }

                if (worldY < surfaceY) {
                    // Sobre la superficie: siempre aire
                    chunk.setBlockId(localX, localY, airId);
                    consecutiveAir = 0;
                } else if (worldY == surfaceY) {
                    // Bloque de superficie: siempre sólido
                    chunk.setBlockId(localX, localY,
                            (short) BlockRegistry.getInstance().getId(biome.getSurfaceBlock()));
                    consecutiveAir = 0;
                } else {
                    int depth = worldY - surfaceY;

                    double cave1 = caveNoise.fbm(
                            worldX * CAVE_SCALE, worldY * CAVE_SCALE, 3, 2.5, 0.5);
                    double cave2 = caveNoise.noise2d(
                            worldX * CAVE_DETAIL_SCALE, worldY * CAVE_DETAIL_SCALE);
                    double cave = (cave1 + cave2 * 0.5) / 1.5;

                    // Umbrales altos → mucha más piedra/tierra, huecos pequeños y escasos
                    boolean wantAir;
                    if (depth <= dirtDepth) {
                        wantAir = cave <= -0.1; // ~90% sólido en tierra
                    } else {
                        wantAir = cave <= 0.0;  // ~85% sólido en piedra
                    }

                    // Forzar sólido si ya llevamos 15 bloques de aire seguidos
                    if (wantAir && consecutiveAir < 15) {
                        chunk.setBlockId(localX, localY, airId);
                        consecutiveAir++;
                    } else {
                        short id = depth <= dirtDepth ? dirtId : stoneId;
                        chunk.setBlockId(localX, localY, id);
                        consecutiveAir = 0;
                    }
                }
            }
        }

        placeOres(chunk, worldBaseX, worldBaseY, size);
        placeTrees(chunk, worldBaseX, worldBaseY, size);
    }

    /**
     * Determina el bioma para una coordenada X del mundo usando ruido.
     * @param worldX coordenada X del mundo
     * @return bioma correspondiente
     */
    public Biome getBiome(int worldX) {
        double value = biomeNoise.noise2d(worldX * BIOME_SCALE, 0);
        if (value < -0.3) return Biome.DESERT;
        if (value < 0.3) return Biome.PLAINS;
        return Biome.FOREST;
    }

    /**
     * Obtiene la altura de la superficie en una coordenada X.
     * @param worldX coordenada X del mundo
     * @return altura Y de la superficie
     */
    public int getSurfaceY(int worldX) {
        Biome biome = getBiome(worldX);
        return getSurfaceY(worldX, biome);
    }

    /**
     * Calcula la altura de la superficie usando FBM de elevación y la amplitud del bioma.
     * @param worldX coordenada X del mundo
     * @param biome bioma en esa posición
     * @return altura Y de la superficie
     */
    private int getSurfaceY(int worldX, Biome biome) {
        double noise = elevationNoise.fbm(
                worldX * ELEVATION_SCALE, 0, 4, 2.0, 0.5);
        double detail = elevationNoise.noise2d(worldX * 0.08, 500) * 0.3;
        return (int) (SURFACE_BASE_Y + (noise + detail) * biome.getAmplitude());
    }



    /**
     * Coloca minerales (carbón y hierro) en la piedra usando ruido.
     * El hierro aparece más profundo que el carbón.
     */
    private void placeOres(Chunk chunk, int worldBaseX, int worldBaseY, int size) {
        for (int localX = 0; localX < size; localX++) {
            for (int localY = 0; localY < size; localY++) {
                int worldX = worldBaseX + localX;
                int worldY = worldBaseY + localY;

                // Solo reemplaza piedra
                if (chunk.getBlockId(localX, localY) != stoneId) continue;

                double oreValue = oreNoise.fbm(
                        worldX * ORE_SCALE, worldY * ORE_SCALE, 2, 2.0, 0.5);

                if (oreValue > 0.7) {
                    if (worldY > SURFACE_BASE_Y + 80) {
                        // Hierro en capas profundas
                        chunk.setBlockId(localX, localY, ironOreId);
                    } else {
                        // Carbón en capas superiores
                        chunk.setBlockId(localX, localY, coalOreId);
                    }
                }
            }
        }
    }

    /**
     * Coloca árboles de distintos tamaños y cantidades de hojas.
     * Solo procesa chunks cerca de la superficie.
     */
    private void placeTrees(Chunk chunk, int worldBaseX, int worldBaseY, int size) {
        int chunkX = chunk.getPos().x();
        int chunkY = chunk.getPos().y();
        int surfaceChunkY = SURFACE_BASE_Y / size;

        if (chunkY != surfaceChunkY && chunkY != surfaceChunkY - 1) return;

        for (int localX = 2; localX < size - 2; localX++) {
            int worldX = worldBaseX + localX;
            Biome biome = getBiome(worldX);
            if (!biome.hasTrees()) continue;

            double treeRand = treeNoise.noise2d(worldX * 0.5, 0);
            if (Math.abs(treeRand) > biome.getTreeDensity()) continue;

            int surfaceY = getSurfaceY(worldX, biome);
            if (surfaceY < worldBaseY || surfaceY >= worldBaseY + size) continue;

            int localSurfaceY = surfaceY - worldBaseY;

            // Tronco de altura variable: 3-8 bloques
            int trunkHeight = 3 + (int) ((treeNoise.noise2d(worldX, 999) + 1.0) * 2.5);
            if (trunkHeight < 3) trunkHeight = 3;
            if (trunkHeight > 8) trunkHeight = 8;

            if (localSurfaceY - trunkHeight < 0) continue;

            for (int ty = 1; ty <= trunkHeight; ty++) {
                int ly = localSurfaceY - ty;
                if (ly >= 0 && ly < size) {
                    chunk.setBlockId(localX, ly, woodId);
                }
            }

            // Hojas con forma y tamaño según la altura del tronco
            int leafStart = localSurfaceY - trunkHeight;
            // Árboles más altos → hojas más anchas
            int leafRadius = 1 + (trunkHeight >= 5 ? 1 : 0) + (trunkHeight >= 7 ? 1 : 0);

            // Capa superior (dy=+1): 1 hoja justo encima
            // Capa media (dy=0 a dy=-(leafRadius)): radio progresivo
            // Capa inferior (dy=-leafRadius-1): radio reducido
            for (int dy = 1; dy >= -(leafRadius + 1); dy--) {
                int ly = leafStart + dy;
                if (ly < 0 || ly >= size) continue;

                int r;
                if (dy == 1) r = 0;        // solo la punta
                else if (dy == 0) r = 1;    // justo arriba del tronco
                else if (dy <= -leafRadius) r = Math.max(1, leafRadius - 1); // base: un poco menos ancho
                else r = leafRadius;        // parte central: máxima anchura

                for (int dx = -r; dx <= r; dx++) {
                    int lx = localX + dx;
                    if (lx < 0 || lx >= size) continue;
                    if (chunk.getBlockId(lx, ly) == airId) {
                        chunk.setBlockId(lx, ly, leavesId);
                    }
                }
            }
        }
    }

    /** @return semilla del mundo */
    public long getSeed() {
        return seed;
    }

    /** Interfaz funcional para acceder a la posición del chunk */
    @FunctionalInterface
    private interface ChunkPosAccessor {
        dev.hollowforge.world.chunk.ChunkPos getPos();
    }
}
