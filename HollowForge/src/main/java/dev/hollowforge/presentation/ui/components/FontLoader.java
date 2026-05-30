package dev.hollowforge.presentation.ui.components;

import dev.hollowforge.engine.config.AppConstants;
import javafx.scene.text.Font;
import java.io.InputStream;

/**
 * Cargador de fuentes personalizadas para la interfaz.
 * Gestiona la carga y caché de la fuente Minecraft para usarla
 * en los diferentes elementos de la UI.
 */
public class FontLoader {
    // Fuente cachead para evitar recargar el archivo múltiples veces
    private static Font minecraftFont;

    /**
     * Obtiene la fuente Minecraft con el tamaño especificado.
     * Carga la fuente desde el archivo de recursos si no está en caché.
     *
     * @param size tamaño de la fuente
     * @return la fuente Minecraft cargada o una fuente del sistema por defecto
     */
    public static Font getMinecraftFont(double size) {
        if (minecraftFont == null) {
            try (InputStream is = FontLoader.class.getResourceAsStream(AppConstants.FONT_MINECRAFT)) {
                if (is == null) {
                    System.err.println("Fuente no encontrada, usando fuente por defecto");
                    return Font.font("System", size);
                }
                minecraftFont = Font.loadFont(is, size);
            } catch (Exception e) {
                e.printStackTrace();
                return Font.font("System", size);
            }
        }
        return Font.font(minecraftFont.getFamily(), size);
    }

    /**
     * Obtiene la fuente Minecraft desde una ruta personalizada.
     *
     * @param size tamaño de la fuente
     * @param font ruta del recurso de la fuente
     * @return la fuente cargada o una fuente del sistema por defecto
     */
    public static Font getMinecraftFont(double size, String font) {
        if (minecraftFont == null) {
            try (InputStream is = FontLoader.class.getResourceAsStream(font)) {
                if (is == null) {
                    System.err.println("Fuente no encontrada, usando fuente por defecto");
                    return Font.font("System", size);
                }
                minecraftFont = Font.loadFont(is, size);
            } catch (Exception e) {
                e.printStackTrace();
                return Font.font("System", size);
            }
        }
        return Font.font(minecraftFont.getFamily(), size);
    }
}
