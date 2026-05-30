package dev.hollowforge.world.generation;

import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.Blocks;

/**
 * Enumeración que define los distintos biomas disponibles en el mundo.
 * Cada bioma tiene propiedades únicas como altura base, amplitud,
 * bloque de superficie, densidad de árboles y si genera árboles.
 */
public enum Biome {

    /** Llanura: altura media, poca vegetación, superficie de tierra */
    PLAINS(0.5f, 6.0f, Blocks.DIRT, 0.02f, true),
    /** Bosque: altura elevada, mucha vegetación, superficie de tierra */
    FOREST(0.6f, 10.0f, Blocks.DIRT, 0.10f, true),
    /** Desierto: altura baja, sin vegetación, superficie de arena */
    DESERT(0.4f, 4.0f, Blocks.SAND, 0.0f, false);

    /** Altura base del terreno */
    private final float baseHeight;
    /** Amplitud de las variaciones de altura */
    private final float amplitude;
    /** Bloque que forma la superficie del bioma */
    private final Block surfaceBlock;
    /** Densidad de árboles (probabilidad de aparición) */
    private final float treeDensity;
    /** Indica si el bioma puede generar árboles */
    private final boolean hasTrees;

    /**
     * Constructor del bioma.
     * @param baseHeight altura base del terreno
     * @param amplitude amplitud de las variaciones
     * @param surfaceBlock bloque de superficie
     * @param treeDensity densidad de árboles
     * @param hasTrees si tiene árboles
     */
    Biome(float baseHeight, float amplitude, Block surfaceBlock,
          float treeDensity, boolean hasTrees) {
        this.baseHeight = baseHeight;
        this.amplitude = amplitude;
        this.surfaceBlock = surfaceBlock;
        this.treeDensity = treeDensity;
        this.hasTrees = hasTrees;
    }

    /** @return altura base del bioma */
    public float getBaseHeight() {
        return baseHeight;
    }

    /** @return amplitud de las variaciones de altura */
    public float getAmplitude() {
        return amplitude;
    }

    /** @return bloque que cubre la superficie */
    public Block getSurfaceBlock() {
        return surfaceBlock;
    }

    /** @return densidad de árboles */
    public float getTreeDensity() {
        return treeDensity;
    }

    /** @return true si el bioma genera árboles */
    public boolean hasTrees() {
        return hasTrees;
    }
}
