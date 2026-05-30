package dev.hollowforge.shared.util;

import javafx.scene.control.Alert;

/**
 * Clase de utilidad para abrir URLs en el navegador del sistema.
 * Proporciona metodos alternativos segun la plataforma (AWT Desktop o xdg-open en Linux).
 */
public final class BrowserUtil {

    // Constructor privado para evitar instanciacion
    private BrowserUtil() {
    }

    /**
     * Abre una URL en el navegador predeterminado del sistema.
     * Intenta primero con java.awt.Desktop y falla a xdg-open en Linux.
     * @param url direccion web a abrir
     */
    public static void abrirUrl(String url) {
        try {
            // Intenta abrir la URL con AWT Desktop si esta soportado
            if (java.awt.Desktop.isDesktopSupported() &&
                    java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                java.awt.Desktop.getDesktop().browse(java.net.URI.create(url));
            } else {
                // Alternativa para sistemas sin soporte AWT Desktop
                abrirConXdgOpen(url);
            }
        } catch (Exception e) {
            mostrarAlerta("No se pudo abrir el navegador. Visita manualmente:\n" + url);
        }
    }

    /**
     * Intenta abrir la URL usando xdg-open en sistemas Linux.
     * Si falla o no es Linux, muestra una alerta al usuario.
     * @param url direccion web a abrir
     */
    private static void abrirConXdgOpen(String url) {
        try {
            // Verifica si el sistema operativo es Linux
            if (System.getProperty("os.name").toLowerCase().contains("linux")) {
                Runtime.getRuntime().exec(new String[]{"xdg-open", url});
                return;
            }
        } catch (Exception ignored) {}
        // Muestra alerta si no se pudo abrir el navegador
        mostrarAlerta("No se pudo abrir el navegador. Visita manualmente:\n" + url);
    }

    /**
     * Muestra un dialogo de error con un mensaje personalizado.
     * @param mensaje texto a mostrar en la alerta
     */
    private static void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
