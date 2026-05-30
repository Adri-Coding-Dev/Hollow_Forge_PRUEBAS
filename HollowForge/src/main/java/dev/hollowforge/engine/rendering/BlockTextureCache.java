package dev.hollowforge.engine.rendering;

import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.BlockRegistry;
import dev.hollowforge.world.block.Blocks;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Map;

/**
 * Caché de texturas para los bloques del juego.
 * Carga las imágenes PNG y las almacena en arrays de acceso O(1).
 * Para bloques sin textura, mantiene colores de fallback.
 */
public final class BlockTextureCache {

    /** Mapa de texturas indexado por ID numérico (short). */
    private Image[] textureArray;
    /** Array de colores de fallback para acceso O(1). */
    private Color[] fallbackColorArray;
    /** ID numérico del bloque de aire. */
    private short airId;

    public BlockTextureCache() {
        this.textureArray = new Image[0];
        this.fallbackColorArray = new Color[0];
        init();
    }

    /** Inicializa las texturas cargando imágenes desde las rutas definidas en cada bloque. */
    private void init() {
        airId = (short) BlockRegistry.getInstance().getId(Blocks.AIR);

        int size = BlockRegistry.getInstance().size();
        textureArray = new Image[size];
        fallbackColorArray = new Color[size];

        for (int i = 0; i < size; i++) {
            Block block = BlockRegistry.getInstance().byId(i);
            String texPath = block.getTexture();

            if (texPath != null && !texPath.isEmpty()) {
                try {
                    Image img = new Image(getClass().getResourceAsStream(texPath));
                    if (!img.isError()) {
                        textureArray[i] = img;
                    }
                } catch (Exception e) {
                    // No hay textura, se usará color de fallback
                }
            }

            // Generar textura procedural si no se cargó una real
            if (textureArray[i] == null) {
                Image generated = TextureGenerator.generate(block);
                if (generated != null) {
                    textureArray[i] = generated;
                }
            }

            // Color de fallback
            fallbackColorArray[i] = getDefaultColor(block);
        }
    }

    /** @return color por defecto para bloques sin textura */
    private Color getDefaultColor(Block block) {
        return switch (block.getId()) {
            case "air" -> Color.TRANSPARENT;
            case "dirt" -> Color.web("#8B4513");
            case "stone" -> Color.web("#808080");
            case "sand" -> Color.web("#F4E4A0");
            case "wood" -> Color.web("#6B3410");
            case "leaves" -> Color.web("#228B22");
            case "coal_ore" -> Color.web("#333333");
            case "iron_ore" -> Color.web("#B87333");
            case "planks" -> Color.web("#DEB887");
            case "stick" -> Color.web("#8B4513");
            case "crafting_table" -> Color.web("#8B6914");
            case "furnace" -> Color.web("#696969");
            case "wood_pickaxe", "wood_axe", "wood_shovel", "wood_sword" -> Color.web("#8B6914");
            case "stone_pickaxe", "stone_axe", "stone_shovel", "stone_sword" -> Color.web("#A0A0A0");
            default -> Color.MAGENTA;
        };
    }

    /**
     * Obtiene la textura (Image) de un bloque por su ID numérico.
     *
     * @param blockId ID numérico del bloque
     * @return Image si el bloque tiene textura, null si solo tiene color de fallback
     */
    public Image getTextureById(short blockId) {
        if (blockId >= 0 && blockId < textureArray.length) {
            return textureArray[blockId];
        }
        return null;
    }

    /**
     * Obtiene la textura de un bloque por su objeto Block.
     *
     * @param block el bloque
     * @return Image o null si no tiene textura
     */
    public Image getTexture(Block block) {
        try {
            int id = BlockRegistry.getInstance().getId(block);
            return getTextureById((short) id);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Obtiene el color de fallback de un bloque por su ID numérico.
     *
     * @param blockId ID numérico del bloque
     * @return color de fallback
     */
    public Color getFallbackColorById(short blockId) {
        if (blockId >= 0 && blockId < fallbackColorArray.length) {
            return fallbackColorArray[blockId];
        }
        return Color.MAGENTA;
    }

    /**
     * Obtiene el color de fallback de un bloque.
     *
     * @param block el bloque
     * @return color de fallback
     */
    public Color getFallbackColor(Block block) {
        try {
            int id = BlockRegistry.getInstance().getId(block);
            return getFallbackColorById((short) id);
        } catch (Exception e) {
            return Color.MAGENTA;
        }
    }

    /** @return ID numérico del bloque de aire */
    public short getAirId() {
        return airId;
    }
}
