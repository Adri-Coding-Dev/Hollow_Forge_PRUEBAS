package dev.hollowforge.engine.rendering;

import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.Blocks;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Renderizador de bloques individuales en el mundo.
 * Dibuja cada bloque con su textura PNG cuando está disponible,
 * o con un color sólido de fallback.
 */
public final class BlockRenderer {

    private final BlockTextureCache textureCache;

    public BlockRenderer(BlockTextureCache textureCache) {
        this.textureCache = textureCache;
    }

    /**
     * Renderiza un bloque en la pantalla.
     *
     * @param gc      contexto gráfico de JavaFX
     * @param block   el bloque a dibujar
     * @param screenX coordenada X en pantalla
     * @param screenY coordenada Y en pantalla
     * @param size    tamaño en píxeles del bloque
     */
    public void render(GraphicsContext gc, Block block, double screenX, double screenY, double size) {
        if (block == Blocks.AIR) return;

        Image tex = textureCache.getTexture(block);
        if (tex != null) {
            gc.drawImage(tex, screenX, screenY, size, size);
        } else {
            gc.setFill(textureCache.getFallbackColor(block));
            gc.fillRect(screenX, screenY, size, size);
        }

        if (size > 4) {
            gc.setStroke(javafx.scene.paint.Color.rgb(0, 0, 0, 0.15));
            gc.strokeRect(screenX, screenY, size, size);
        }
    }
}
