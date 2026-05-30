package dev.hollowforge.world.block;

import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registro global de tipos de bloques.
 * Mantiene un mapeo entre identificadores de bloque, objetos Block
 * e IDs numéricos enteros para acceso eficiente.
 * Implementa el patrón Singleton.
 */
public final class BlockRegistry {

    /** Instancia única del registro (Singleton). */
    private static final BlockRegistry INSTANCE = new BlockRegistry();

    /** Mapa de bloques indexado por su identificador String. */
    private final Map<String, Block> blocks;
    /** Lista de bloques indexada por ID numérico. */
    private final List<Block> byId;
    /** Mapa de bloque a ID numérico usando IdentityHashMap para rendimiento. */
    private final Map<Block, Integer> blockToId;

    private BlockRegistry() {
        this.blocks = new ConcurrentHashMap<>();
        this.byId = new ArrayList<>();
        this.blockToId = new IdentityHashMap<>();
    }

    /** @return la instancia única del registro */
    public static BlockRegistry getInstance() {
        return INSTANCE;
    }

    /**
     * Registra un nuevo bloque en el registro.
     *
     * @param block bloque a registrar
     * @throws IllegalStateException si el bloque ya está registrado
     */
    public void register(Block block) {
        if (blocks.containsKey(block.getId())) {
            throw new IllegalStateException("Block already registered: " + block.getId());
        }
        int id = byId.size();
        byId.add(block);
        blocks.put(block.getId(), block);
        blockToId.put(block, id);
    }

    /**
     * Obtiene un bloque por su ID numérico.
     *
     * @param id ID numérico del bloque
     * @return el bloque correspondiente
     * @throws IllegalArgumentException si el ID es inválido
     */
    public Block byId(int id) {
        if (id < 0 || id >= byId.size()) {
            throw new IllegalArgumentException("Invalid block id: " + id);
        }
        return byId.get(id);
    }

    /**
     * Obtiene el ID numérico de un bloque.
     *
     * @param block el bloque
     * @return ID numérico
     * @throws IllegalArgumentException si el bloque no está registrado
     */
    public int getId(Block block) {
        Integer id = blockToId.get(block);
        if (id == null) {
            throw new IllegalArgumentException("Block is not registered: " + block);
        }
        return id;
    }

    /**
     * Obtiene un bloque por su identificador String.
     *
     * @param id identificador del bloque
     * @return el bloque correspondiente
     * @throws IllegalArgumentException si el bloque es desconocido
     */
    public Block get(String id) {
        Block block = blocks.get(id);
        if (block == null) {
            throw new IllegalArgumentException("Unknown block: " + id);
        }
        return block;
    }

    /** @return true si el identificador está registrado */
    public boolean contains(String id) {
        return blocks.containsKey(id);
    }

    /** @return true si el bloque está registrado */
    public boolean contains(Block block) {
        return blockToId.containsKey(block);
    }

    /** @return colección de todos los bloques registrados */
    public Collection<Block> getAll() {
        return blocks.values();
    }

    /** @return cantidad de bloques registrados */
    public int size() {
        return blocks.size();
    }
}
