package dev.hollowforge.engine.rendering;

import dev.hollowforge.domain.entity.ItemStack;
import dev.hollowforge.domain.entity.PlayerStats;
import dev.hollowforge.engine.config.GameConfig;
import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.Blocks;
import dev.hollowforge.world.chunk.Chunk;
import dev.hollowforge.world.chunk.ChunkManager;
import dev.hollowforge.world.entity.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.Collection;
import java.util.Objects;

/**
 * Renderizador principal del mundo del juego.
 * Se encarga de dibujar el cielo, los chunks visibles, el jugador,
 * la línea de mira, la barra de salud/hambre, la hotbar y los FPS.
 * Optimizado con pre-cálculo de origen de chunks en pantalla,
 * colores por array O(1) y fuentes cacheadas.
 */
public final class WorldRenderer {

    private final Camera camera;
    private final BlockTextureCache textureCache;
    private final Image playerSprite;

    /** Escala de render para bloques (más pequeño = bloques más pequeños vs. personaje). */
    private final double blockRenderScale;

    // -- Constantes de cueva (oscuridad y visibilidad) --
    private static final Color SKY_COLOR = Color.web("#87CEEB");
    private static final Color CAVE_BG = Color.rgb(10, 10, 15);
    /** Dentro de este radio (bloques) se ve con claridad total */
    private static final double VISIBILITY_INNER = 3.0;
    /** Fuera de este radio (bloques) no se ve nada */
    private static final double VISIBILITY_OUTER = 6.5;


    // Colores de la interfaz de usuario (constantes, sin recalcular)
    private static final Color HEALTH_COLOR = Color.web("#E74C3C");
    private static final Color HEALTH_BG = Color.web("#1a1a1a", 0.7);
    private static final Color HUNGER_COLOR = Color.web("#E67E22");
    private static final Color HUNGER_BG = Color.web("#1a1a1a", 0.7);
    private static final Color TARGET_OUTLINE = Color.web("#FFFFFF");
    private static final Color MINING_OVERLAY = Color.web("#000000", 0.4);
    private static final Color HOTBAR_BG = Color.web("#1a1a1a", 0.8);
    private static final Color HOTBAR_SELECT = Color.web("#FFFFFF");
    private static final Color HOTBAR_SLOT_BG = Color.web("#555555", 0.6);
    private static final Color FPS_COLOR = Color.web("#00FF00");
    private static final Color FPS_BG = Color.web("#000000", 0.5);
    private static final Color INFO_COLOR = Color.web("#FFFFFF");
    private static final Color BORDER_COLOR = Color.rgb(0, 0, 0, 0.12);
    private static final Color SLOT_BORDER = Color.rgb(100, 100, 100);

    // Dimensiones de la interfaz
    private static final double BAR_WIDTH = 150;
    private static final double BAR_HEIGHT = 12;
    private static final double BAR_PADDING = 4;
    private static final double HOTBAR_SIZE_PX = 60;
    private static final double HOTBAR_GAP = 6;

    // Fuentes cacheadas (evita crear objetos Font repetidamente)
    private static final Font FONT_FPS = Font.font("Monospace", 14);
    private static final Font FONT_HUD = Font.font("Monospace", 12);
    private static final Font FONT_HOTBAR_COUNT = Font.font("Monospace", 14);

    public WorldRenderer(Camera camera, BlockTextureCache textureCache) {
        this.camera = camera;
        this.textureCache = textureCache;
        this.blockRenderScale = GameConfig.BLOCK_RENDER_SCALE;
        this.playerSprite = new Image(Objects.requireNonNull(
                getClass().getResourceAsStream("/assets/personajes/prota-derecha.png")));
    }

    /**
     * Renderiza el mundo: cielo (u oscuridad gradual de cueva) y todos los chunks visibles.
     * En cueva: 0-6 bloques visible total, 6-10 fundido gradual, 10+ invisible.
     *
     * @param gc            contexto gráfico
     * @param chunkManager  gestor de chunks
     * @param caveDarkness  0.0 = exterior (cielo azul), 1.0 = cueva total
     */
    public void render(GraphicsContext gc, ChunkManager chunkManager, float caveDarkness) {
        int width = (int) gc.getCanvas().getWidth();
        int height = (int) gc.getCanvas().getHeight();
        camera.setViewport(width, height);

        gc.clearRect(0, 0, width, height);

        if (caveDarkness > 0) {
            double r = SKY_COLOR.getRed()   * (1 - caveDarkness) + CAVE_BG.getRed()   * caveDarkness;
            double g = SKY_COLOR.getGreen() * (1 - caveDarkness) + CAVE_BG.getGreen() * caveDarkness;
            double b = SKY_COLOR.getBlue()  * (1 - caveDarkness) + CAVE_BG.getBlue()  * caveDarkness;
            gc.setFill(Color.color(r, g, b));
            gc.fillRect(0, 0, width, height);
        } else {
            drawSky(gc, width, height);
        }

        double px = camera.getWorldX();
        double py = camera.getWorldY();

        boolean inCave = caveDarkness > 0.01f;

        Collection<Chunk> loaded = chunkManager.getLoadedChunks();
        for (Chunk chunk : loaded) {
            if (!camera.isChunkVisible(chunk.getPos(), chunk.getSize())) continue;
            renderChunk(gc, chunk, inCave, px, py);
        }
    }

    /**
     * Renderiza el contorno del bloque objetivo y el progreso de minado.
     * Muestra la textura del bloque y el overlay de progreso.
     */
    public void renderTarget(GraphicsContext gc, int worldX, int worldY,
                             Block target, float miningProgress) {
        if (target == Blocks.AIR || target == null) return;

        double sx = camera.worldToScreenX(worldX);
        double sy = camera.worldToScreenY(worldY);
        double bs = camera.getEffectiveBlockSize() * blockRenderScale;

        Image tex = textureCache.getTexture(target);
        if (tex != null) {
            gc.drawImage(tex, sx, sy, bs, bs);
        } else {
            gc.setFill(textureCache.getFallbackColor(target));
            gc.fillRect(sx, sy, bs, bs);
        }

        gc.setStroke(TARGET_OUTLINE);
        gc.setLineWidth(2);
        gc.strokeRect(sx, sy, bs, bs);

        if (miningProgress > 0) {
            gc.setFill(MINING_OVERLAY);
            gc.fillRect(sx, sy, bs, bs * miningProgress);

            gc.setStroke(Color.RED);
            gc.setLineWidth(1);
            gc.strokeLine(sx, sy + bs * miningProgress, sx + bs, sy + bs * miningProgress);
        }
    }

    /**
     * Renderiza la línea de mira desde el jugador en la dirección apuntada.
     */
    public void renderAimLine(GraphicsContext gc, Player player,
                              double dirX, double dirY, double length) {
        double sx = camera.worldToScreenX(player.getX());
        double sy = camera.worldToScreenY(player.getEyeY());
        double bs = camera.getEffectiveBlockSize();

        double visualLen = Math.min(length * 0.35, 2.0);
        double ex = sx + dirX * visualLen * bs;
        double ey = sy + dirY * visualLen * bs;

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(4);
        gc.strokeLine(sx, sy, ex, ey);

        double arrowSize = 10;
        double angle = Math.atan2(dirY, dirX);
        double ax1 = ex - arrowSize * Math.cos(angle - 0.5);
        double ay1 = ey - arrowSize * Math.sin(angle - 0.5);
        double ax2 = ex - arrowSize * Math.cos(angle + 0.5);
        double ay2 = ey - arrowSize * Math.sin(angle + 0.5);

        gc.setFill(Color.WHITE);
        gc.fillPolygon(new double[]{ex, ax1, ax2}, new double[]{ey, ay1, ay2}, 3);
    }

    /**
     * Renderiza al jugador, volteando el sprite horizontalmente según la dirección.
     */
    public void renderPlayer(GraphicsContext gc, Player player) {
        double sx = camera.worldToScreenX(player.getX());
        double sy = camera.worldToScreenY(player.getY());
        double effBs = camera.getEffectiveBlockSize();
        double pw = player.getWidth() * effBs;
        double ph = player.getHeight() * effBs;

        if (player.isFacingRight()) {
            gc.drawImage(playerSprite, sx - pw / 2, sy - ph, pw, ph);
        } else {
            gc.drawImage(playerSprite, sx + pw / 2, sy - ph, -pw, ph);
        }
    }

    /** Renderiza el contador de FPS en la esquina superior izquierda. */
    public void renderFPS(GraphicsContext gc, int fps) {
        gc.setFont(FONT_FPS);
        String text = "FPS: " + fps;
        double tw = 14 * text.length() * 0.6;
        double th = 20;

        gc.setFill(FPS_BG);
        gc.fillRoundRect(8, 8, tw + 12, th, 4, 4);

        gc.setFill(FPS_COLOR);
        gc.fillText(text, 14, 22);
    }

    /**
     * Renderiza el HUD del jugador: barra de salud, hambre e información adicional.
     */
    public void renderHUD(GraphicsContext gc, Player player, String info) {
        PlayerStats stats = player.getStats();

        gc.setFont(FONT_HUD);

        double bx = 16;
        double by = 16;

        drawBar(gc, bx, by, BAR_WIDTH, BAR_HEIGHT,
                (double) stats.getHealth() / stats.getMaxHealth(),
                HEALTH_COLOR, HEALTH_BG, "HP");

        drawBar(gc, bx, by + BAR_HEIGHT + BAR_PADDING, BAR_WIDTH, BAR_HEIGHT,
                1.0, HUNGER_COLOR, HUNGER_BG, "Food");

        if (info != null && !info.isEmpty()) {
            gc.setFill(INFO_COLOR);
            gc.fillText(info, bx, by + (BAR_HEIGHT + BAR_PADDING) * 2 + 12);
        }
    }

    /**
     * Renderiza la hotbar (barra de herramientas) en la parte inferior de la pantalla.
     */
    public void renderHotbar(GraphicsContext gc, Player player) {
        int selected = player.getSelectedSlot();
        ItemStack[] stacks = player.getHotbarStacks();
        int count = player.getHotbarSize();

        double totalWidth = count * HOTBAR_SIZE_PX + (count - 1) * HOTBAR_GAP;
        double startX = (camera.getViewportWidth() - totalWidth) / 2;
        double y = camera.getViewportHeight() - HOTBAR_SIZE_PX - 16;

        gc.setFill(HOTBAR_BG);
        gc.fillRoundRect(startX - 4, y - 4, totalWidth + 8, HOTBAR_SIZE_PX + 8, 6, 6);

        gc.setFont(FONT_HOTBAR_COUNT);

        for (int i = 0; i < count; i++) {
            double sx = startX + i * (HOTBAR_SIZE_PX + HOTBAR_GAP);

            gc.setFill(HOTBAR_SLOT_BG);
            gc.fillRect(sx, y, HOTBAR_SIZE_PX, HOTBAR_SIZE_PX);

            if (i == selected) {
                gc.setStroke(HOTBAR_SELECT);
                gc.setLineWidth(3);
                gc.strokeRect(sx, y, HOTBAR_SIZE_PX, HOTBAR_SIZE_PX);
            } else {
                gc.setStroke(SLOT_BORDER);
                gc.setLineWidth(2);
                gc.strokeRect(sx, y, HOTBAR_SIZE_PX, HOTBAR_SIZE_PX);
            }

            ItemStack stack = stacks[i];
            if (stack != null && !stack.isEmpty()) {
                Block block = stack.getBlock();
                double ins = 6;
                Image tex = textureCache.getTexture(block);
                if (tex != null) {
                    gc.drawImage(tex, sx + ins, y + ins, HOTBAR_SIZE_PX - ins * 2, HOTBAR_SIZE_PX - ins * 2);
                } else {
                    gc.setFill(textureCache.getFallbackColor(block));
                    gc.fillRect(sx + ins, y + ins, HOTBAR_SIZE_PX - ins * 2, HOTBAR_SIZE_PX - ins * 2);
                }

                // Cantidad en la esquina inferior izquierda
                gc.setFill(Color.WHITE);
                gc.fillText(String.valueOf(stack.getAmount()), sx + 5, y + HOTBAR_SIZE_PX - 7);
            }
        }
    }

    /**
     * Dibuja una barra de estado (salud, hambre, etc.).
     */
    private void drawBar(GraphicsContext gc, double x, double y,
                         double width, double height, double ratio,
                         Color fillColor, Color bgColor, String label) {
        gc.setFill(bgColor);
        gc.fillRoundRect(x, y, width, height, 3, 3);

        gc.setFill(fillColor);
        gc.fillRoundRect(x, y, width * Math.clamp(ratio, 0, 1), height, 3, 3);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1);
        gc.strokeRoundRect(x, y, width, height, 3, 3);

        gc.setFill(Color.WHITE);
        gc.fillText(label, x + width + 8, y + height - 2);
    }

    /** Dibuja el fondo del cielo (una sola llamada de relleno). */
    private void drawSky(GraphicsContext gc, int width, int height) {
        gc.setFill(Color.web("#87CEEB"));
        gc.fillRect(0, 0, width, height);
    }

    /**
     * Renderiza un chunk: texturas PNG o colores de fallback.
     * En cueva: 0-6 bloques = visibilidad total, 6-10 = fundido, 10+ = invisible.
     */
    private void renderChunk(GraphicsContext gc, Chunk chunk, boolean inCave,
                             double playerWx, double playerWy) {
        int chunkX = chunk.getPos().x();
        int chunkY = chunk.getPos().y();
        int size = chunk.getSize();

        double effBs = camera.getEffectiveBlockSize();
        double blockSize = effBs * blockRenderScale;

        double originScreenX = camera.worldToScreenX(chunkX * size);
        double originScreenY = camera.worldToScreenY(chunkY * size);

        short airId = textureCache.getAirId();
        double innerSq = VISIBILITY_INNER * VISIBILITY_INNER;
        double outerSq = VISIBILITY_OUTER * VISIBILITY_OUTER;

        for (int ly = 0; ly < size; ly++) {
            double blockWy = chunkY * size + ly + 0.5;
            double sy = originScreenY + ly * blockSize;
            for (int lx = 0; lx < size; lx++) {
                short blockId = chunk.getBlockId(lx, ly);
                if (blockId == airId) continue;

                double sx = originScreenX + lx * blockSize;

                if (inCave) {
                    double blockWx = chunkX * size + lx + 0.5;
                    double dx = blockWx - playerWx;
                    double dy = blockWy - playerWy;
                    double distSq = dx * dx + dy * dy;

                    if (distSq > outerSq) continue; // invisible

                    if (distSq > innerSq) {
                        // Zona de fundido (6-10 bloques)
                        Image tex = textureCache.getTextureById(blockId);
                        if (tex != null) {
                            gc.drawImage(tex, sx, sy, blockSize, blockSize);
                        } else {
                            gc.setFill(textureCache.getFallbackColorById(blockId));
                            gc.fillRect(sx, sy, blockSize, blockSize);
                        }
                        // Overlay negro con opacidad progresiva
                        double fade = (Math.sqrt(distSq) - VISIBILITY_INNER)
                                / (VISIBILITY_OUTER - VISIBILITY_INNER);
                        gc.setFill(Color.rgb(0, 0, 0, Math.clamp(fade * 0.85, 0, 0.85)));
                        gc.fillRect(sx, sy, blockSize, blockSize);
                        continue;
                    }
                }

                Image tex = textureCache.getTextureById(blockId);
                if (tex != null) {
                    gc.drawImage(tex, sx, sy, blockSize, blockSize);
                } else {
                    gc.setFill(textureCache.getFallbackColorById(blockId));
                    gc.fillRect(sx, sy, blockSize, blockSize);
                }
            }
        }
    }

    public Camera getCamera() {
        return camera;
    }

    public BlockTextureCache getTextureCache() {
        return textureCache;
    }
}
