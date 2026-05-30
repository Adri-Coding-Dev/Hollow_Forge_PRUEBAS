package dev.hollowforge.engine.rendering;

import dev.hollowforge.engine.config.GameConfig;
import dev.hollowforge.world.chunk.ChunkPos;

/**
 * Cámara del juego que controla qué parte del mundo se muestra en pantalla.
 * Proporciona métodos para convertir coordenadas del mundo a coordenadas
 * de pantalla y viceversa, además de manejar el zoom y la visibilidad de chunks.
 */
public final class Camera {

    /** Posición X del centro de la cámara en coordenadas del mundo. */
    private double worldX;
    /** Posición Y del centro de la cámara en coordenadas del mundo. */
    private double worldY;
    /** Factor de zoom aplicado a la vista. */
    private double zoom;
    /** Ancho del viewport en píxeles. */
    private int viewportWidth;
    /** Alto del viewport en píxeles. */
    private int viewportHeight;
    /** Tamaño en píxeles de cada bloque sin aplicar zoom. */
    private int blockPixelSize;
    /** Factor de escala precomputado (blockPixelSize * zoom) para evitar multiplicaciones repetidas. */
    private double scaleFactor;
    /** Mitad del viewport precomputada para conversiones rápidas. */
    private double halfVw, halfVh;
    /** Límites de bloques visibles cacheados para consultas rápidas de visibilidad. */
    private int visMinBlockX, visMaxBlockX, visMinBlockY, visMaxBlockY;
    /** Bandera para saber si los bounds visibles necesitan recalcularse. */
    private boolean boundsDirty;

    public Camera() {
        this.worldX = 0;
        this.worldY = 120;
        this.zoom = 3.5;
        this.blockPixelSize = GameConfig.BLOCK_SIZE;
        this.boundsDirty = true;
        recomputeScale();
    }

    /**
     * Establece las dimensiones del viewport.
     *
     * @param width  ancho en píxeles
     * @param height alto en píxeles
     */
    public void setViewport(int width, int height) {
        this.viewportWidth = width;
        this.viewportHeight = height;
        this.halfVw = width / 2.0;
        this.halfVh = height / 2.0;
        this.boundsDirty = true;
    }

    /** Recomputa el factor de escala cuando cambia zoom o blockPixelSize. */
    private void recomputeScale() {
        this.scaleFactor = blockPixelSize * zoom;
        this.boundsDirty = true;
    }

    /** Recalcula los límites de bloques visibles si es necesario. */
    private void ensureBounds() {
        if (!boundsDirty) return;
        visMinBlockX = (int) Math.floor(screenToWorldX(0));
        visMaxBlockX = (int) Math.ceil(screenToWorldX(viewportWidth)) + 1;
        visMinBlockY = (int) Math.floor(screenToWorldY(0));
        visMaxBlockY = (int) Math.ceil(screenToWorldY(viewportHeight)) + 1;
        boundsDirty = false;
    }

    /** Convierte coordenada X del mundo a coordenada X de pantalla. */
    public double worldToScreenX(double wx) {
        return (wx - worldX) * scaleFactor + halfVw;
    }

    /** Convierte coordenada Y del mundo a coordenada Y de pantalla. */
    public double worldToScreenY(double wy) {
        return (wy - worldY) * scaleFactor + halfVh;
    }

    /** Convierte coordenada X de pantalla a coordenada X del mundo. */
    public double screenToWorldX(double sx) {
        return (sx - halfVw) / scaleFactor + worldX;
    }

    /** Convierte coordenada Y de pantalla a coordenada Y del mundo. */
    public double screenToWorldY(double sy) {
        return (sy - halfVh) / scaleFactor + worldY;
    }

    /** @return coordenada X mínima del bloque visible en el borde izquierdo */
    public int getVisibleMinBlockX() {
        ensureBounds();
        return visMinBlockX;
    }

    /** @return coordenada X máxima del bloque visible en el borde derecho */
    public int getVisibleMaxBlockX() {
        ensureBounds();
        return visMaxBlockX;
    }

    /** @return coordenada Y mínima del bloque visible en el borde superior */
    public int getVisibleMinBlockY() {
        ensureBounds();
        return visMinBlockY;
    }

    /** @return coordenada Y máxima del bloque visible en el borde inferior */
    public int getVisibleMaxBlockY() {
        ensureBounds();
        return visMaxBlockY;
    }

    /**
     * Determina si un chunk es visible en el viewport actual.
     * Los límites visibles se calculan una sola vez y se cachean.
     *
     * @param pos  posición del chunk
     * @param size tamaño del chunk en bloques
     * @return true si el chunk está al menos parcialmente visible
     */
    public boolean isChunkVisible(ChunkPos pos, int size) {
        ensureBounds();

        int chunkMinX = pos.x() * size;
        int chunkMaxX = chunkMinX + size - 1;

        if (chunkMaxX < visMinBlockX || chunkMinX > visMaxBlockX) return false;

        int chunkMinY = pos.y() * size;
        int chunkMaxY = chunkMinY + size - 1;

        return chunkMaxY >= visMinBlockY && chunkMinY <= visMaxBlockY;
    }

    /** @return tamaño efectivo de un bloque en píxeles (tamaño base * zoom) */
    public double getEffectiveBlockSize() {
        return scaleFactor;
    }

    /** Desplaza la cámara. */
    public void move(double dx, double dy) {
        this.worldX += dx;
        this.worldY += dy;
    }

    /** Establece la posición absoluta de la cámara. */
    public void setPosition(double wx, double wy) {
        this.worldX = wx;
        this.worldY = wy;
    }

    /** Establece el zoom (limitado entre 0.25 y 4.0). */
    public void setZoom(double zoom) {
        this.zoom = Math.clamp(zoom, 0.25, 4.0);
        recomputeScale();
    }

    /** Incrementa el zoom en la cantidad indicada. */
    public void addZoom(double delta) {
        setZoom(this.zoom + delta);
    }

    /** @return factor de escala precomputado (blockPixelSize * zoom) */
    public double getScaleFactor() {
        return scaleFactor;
    }

    public double getWorldX() { return worldX; }
    public double getWorldY() { return worldY; }
    public double getZoom() { return zoom; }
    public int getViewportWidth() { return viewportWidth; }
    public int getViewportHeight() { return viewportHeight; }
}
