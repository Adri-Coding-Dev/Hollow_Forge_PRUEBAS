package dev.hollowforge.engine.navigation;

import dev.hollowforge.infrastructure.logging.LogManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.net.URL;

/**
 * Carga una escena desde un archivo FXML y expone el nodo raíz y su controlador.
 * Encapsula el proceso de carga con FXMLLoader y lanza una excepción en caso de error.
 */
public class FxmlScene {

    /** Nodo raíz de la escena FXML cargada */
    private final Parent root;
    /** Controlador asociado al archivo FXML */
    private final Object controller;

    /** Carga el FXML en la ruta especificada y obtiene su controlador */
    public FxmlScene(String fxmlPath) {
        try {
            URL fxmlUrl = getClass().getResource(fxmlPath);
            if (fxmlUrl == null)
                throw new RuntimeException("FXML no encontrado: " + fxmlPath);
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            root = loader.load();
            controller = loader.getController();
            LogManager.info("FXML cargado: " + fxmlPath);
        } catch (IOException e) {
            throw new RuntimeException("Error cargando FXML: " + fxmlPath, e);
        }
    }

    /** @return El nodo raíz de la escena */
    public Parent getRoot() {
        return root;
    }

    /** @return El controlador asociado, casteado al tipo solicitado */
    @SuppressWarnings("unchecked")
    public <T> T getController() {
        return (T) controller;
    }
}
