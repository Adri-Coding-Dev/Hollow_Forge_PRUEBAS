package dev.hollowforge.engine.config;

/**
 * Configuración global del motor del juego: tasa de ticks, límite de FPS,
 * tamaño de bloques y distancia de renderizado.
 */
public final class GameConfig {

    private GameConfig() {}

    // -- Tick rate (actualizaciones por segundo) --
    public static final double DEFAULT_TICK_RATE = 20.0;
    private static double tickRate = DEFAULT_TICK_RATE;

    // -- Límite de FPS (fotogramas por segundo máximos) --
    public static final double DEFAULT_FPS_LIMIT = 60.0;
    private static double fpsLimit = DEFAULT_FPS_LIMIT;

    // -- Anti-espiral de la muerte: delta de tiempo máximo por fotograma (en segundos) --
    public static final double MAX_DELTA = 0.1;

    // -- Renderizado: tamaño de cada bloque en píxeles --
    public static final int BLOCK_SIZE = 32;
    /** Escala de renderizado de bloques relativa al jugador (1.0 = tamaño real del bloque) */
    public static final double BLOCK_RENDER_SCALE = 1.0;

    // -- Mundo / Chunks --
    public static final int CHUNK_SIZE = 16;
    public static final int RENDER_DISTANCE = 10;

    // -- Volumen (persistido) --
    private static double volume = 0.5;

    // -- Resolución de ventana --
    private static int windowWidth = 1500;
    private static int windowHeight = 900;
    private static boolean fullScreen = false;

    /** @return La tasa de ticks actual */
    public static double getTickRate() {
        return tickRate;
    }

    /** Establece la tasa de ticks, con un mínimo de 1.0 */
    public static void setTickRate(double rate) {
        tickRate = Math.max(1.0, rate);
    }

    /** @return El intervalo de tiempo entre cada tick (1 / tickRate) */
    public static double getTimeStep() {
        return 1.0 / tickRate;
    }

    /** @return El límite de FPS actual (0 = ilimitado) */
    public static double getFpsLimit() {
        return fpsLimit;
    }

    /** Establece el límite de FPS (0 = ilimitado, mínimo 0) */
    public static void setFpsLimit(double limit) {
        fpsLimit = Math.max(0, limit);
    }

    /** @return El intervalo mínimo entre renderizados (0 si es ilimitado) */
    public static double getMinRenderInterval() {
        return fpsLimit > 0 ? 1.0 / fpsLimit : 0;
    }

    public static double getVolume() { return volume; }
    public static void setVolume(double v) { volume = Math.clamp(v, 0, 1); }

    public static int getWindowWidth() { return windowWidth; }
    public static int getWindowHeight() { return windowHeight; }
    public static boolean isFullScreen() { return fullScreen; }

    public static void setWindowSize(int width, int height) {
        windowWidth = width;
        windowHeight = height;
        fullScreen = false;
    }

    public static void setFullScreen(boolean fs) {
        fullScreen = fs;
    }

    // -- Persistencia de configuración --

    private static final String SETTINGS_DIR = System.getProperty("user.home") + "/.hollowforge";
    private static final String SETTINGS_FILE = SETTINGS_DIR + "/settings.json";

    /** Guarda todos los ajustes en un archivo JSON */
    public static void saveSettings() {
        try {
            java.io.File dir = new java.io.File(SETTINGS_DIR);
            if (!dir.exists()) dir.mkdirs();

            org.json.JSONObject json = new org.json.JSONObject();
            json.put("fpsLimit", fpsLimit);
            json.put("volume", volume);
            json.put("windowWidth", windowWidth);
            json.put("windowHeight", windowHeight);
            json.put("fullScreen", fullScreen);

            try (java.io.FileWriter fw = new java.io.FileWriter(SETTINGS_FILE)) {
                fw.write(json.toString(2));
            }
        } catch (Exception e) {
            System.err.println("[GameConfig] Error guardando ajustes: " + e.getMessage());
        }
    }

    /** Carga los ajustes desde el archivo JSON y los aplica */
    public static void loadSettings() {
        java.io.File file = new java.io.File(SETTINGS_FILE);
        if (!file.exists()) return;

        try {
            String content = new String(java.nio.file.Files.readAllBytes(file.toPath()));
            org.json.JSONObject json = new org.json.JSONObject(content);

            if (json.has("fpsLimit")) fpsLimit = json.getDouble("fpsLimit");
            if (json.has("volume")) volume = json.getDouble("volume");
            if (json.has("windowWidth")) windowWidth = json.getInt("windowWidth");
            if (json.has("windowHeight")) windowHeight = json.getInt("windowHeight");
            if (json.has("fullScreen")) fullScreen = json.getBoolean("fullScreen");
        } catch (Exception e) {
            System.err.println("[GameConfig] Error cargando ajustes: " + e.getMessage());
        }
    }
}
