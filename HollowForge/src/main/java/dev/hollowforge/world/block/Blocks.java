package dev.hollowforge.world.block;

/**
 * Clase que define todos los tipos de bloques disponibles en el juego.
 * Cada bloque se declara como una constante estática y se registra automáticamente
 * en el BlockRegistry al ser cargado.
 */
public final class Blocks {

    /** Indica si los bloques ya han sido inicializados. */
    private static boolean initialized = false;

    private Blocks() {}

    /** Bloque de aire (vacío). */
    public static final Block AIR = register(new Block(
            "air", "Air", null,
            0f, true, false, 0, 0
    ));

    /** Bloque de tierra. */
    public static final Block DIRT = register(new Block(
            "dirt", "Dirt", "/assets/tales/Tile_Tierra.png",
            0.5f, false, true, 0, 0
    ));

    /** Bloque de piedra. */
    public static final Block STONE = register(new Block(
            "stone", "Stone", "/assets/tales/Tale_Piedra.png",
            1.5f, false, true, 1, 0
    ));

    /** Bloque de arena. */
    public static final Block SAND = register(new Block(
            "sand", "Sand", null,
            0.5f, false, true, 0, 0
    ));

    /** Bloque de madera. */
    public static final Block WOOD = register(new Block(
            "wood", "Wood", null,
            2.0f, false, true, 0, 0
    ));

    /** Bloque de hojas. */
    public static final Block LEAVES = register(new Block(
            "leaves", "Leaves", "/assets/tales/Tile_Hojas.png",
            0.3f, true, false, 0, 0
    ));

    /** Bloque de mineral de carbón. */
    public static final Block COAL_ORE = register(new Block(
            "coal_ore", "Coal Ore", null,
            3.0f, false, true, 1, 0
    ));

    /** Bloque de mineral de hierro. */
    public static final Block IRON_ORE = register(new Block(
            "iron_ore", "Iron Ore", null,
            3.0f, false, true, 2, 0
    ));

    /** Bloque de tablones de madera (craftcable). */
    public static final Block PLANKS = register(new Block(
            "planks", "Planks", null,
            1.0f, false, true, 0, 0
    ));

    // ==================== OBJETOS CRAFTEABLES ====================

    /** Palo de madera (componente de crafteo, no colocado). */
    public static final Block STICK = register(new Block(
            "stick", "Stick", null,
            0f, true, false, 0, 0,
            false, 1.0
    ));

    /** Mesa de crafteo. */
    public static final Block CRAFTING_TABLE = register(new Block(
            "crafting_table", "Crafting Table", null,
            1.5f, false, true, 0, 0
    ));

    /** Horno. */
    public static final Block FURNACE = register(new Block(
            "furnace", "Furnace", null,
            2.5f, false, true, 1, 0
    ));

    // ==================== HERRAMIENTAS DE MADERA ====================

    public static final Block WOOD_PICKAXE = register(new Block(
            "wood_pickaxe", "Wood Pickaxe", null,
            0f, true, false, 1, 0,
            false, 1.8
    ));

    public static final Block WOOD_AXE = register(new Block(
            "wood_axe", "Wood Axe", null,
            0f, true, false, 1, 0,
            false, 1.8
    ));

    public static final Block WOOD_SHOVEL = register(new Block(
            "wood_shovel", "Wood Shovel", null,
            0f, true, false, 1, 0,
            false, 1.6
    ));

    public static final Block WOOD_SWORD = register(new Block(
            "wood_sword", "Wood Sword", null,
            0f, true, false, 1, 0,
            false, 1.5
    ));

    // ==================== HERRAMIENTAS DE PIEDRA ====================

    public static final Block STONE_PICKAXE = register(new Block(
            "stone_pickaxe", "Stone Pickaxe", null,
            0f, true, false, 2, 0,
            false, 3.0
    ));

    public static final Block STONE_AXE = register(new Block(
            "stone_axe", "Stone Axe", null,
            0f, true, false, 2, 0,
            false, 3.0
    ));

    public static final Block STONE_SHOVEL = register(new Block(
            "stone_shovel", "Stone Shovel", null,
            0f, true, false, 2, 0,
            false, 2.5
    ));

    public static final Block STONE_SWORD = register(new Block(
            "stone_sword", "Stone Sword", null,
            0f, true, false, 2, 0,
            false, 2.0
    ));

    /** Inicializa los bloques (asegura que la clase sea cargada). */
    public static void init() {
        if (initialized) return;
        initialized = true;
    }

    /**
     * Registra un bloque en el BlockRegistry y lo retorna.
     *
     * @param block bloque a registrar
     * @return el mismo bloque
     */
    private static Block register(Block block) {
        BlockRegistry.getInstance().register(block);
        return block;
    }
}
