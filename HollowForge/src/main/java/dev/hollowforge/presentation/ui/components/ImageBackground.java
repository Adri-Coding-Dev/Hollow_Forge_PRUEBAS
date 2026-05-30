package dev.hollowforge.presentation.ui.components;

import dev.hollowforge.infrastructure.logging.LogManager;
import javafx.scene.effect.BoxBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/**
 * Componente que muestra una imagen como fondo de pantalla,
 * con soporte para efecto de desenfoque (blur) y escalado
 * automático al tamaño del contenedor.
 */
public class ImageBackground extends StackPane {
    private ImageView imageView; // Vista de la imagen de fondo

    /**
     * Crea un fondo con la imagen en la ruta especificada y un radio de desenfoque.
     *
     * @param imageResourcePath ruta del recurso de imagen
     * @param blurRadius        radio del efecto de desenfoque (0 para sin desenfoque)
     */
    public ImageBackground(String imageResourcePath, double blurRadius) {
        try {
            var resource = getClass().getResource(imageResourcePath);
            if (resource == null) throw new RuntimeException("Recurso no encontrado: " + imageResourcePath);
            Image image = new Image(resource.toExternalForm());
            imageView = new ImageView(image);
            imageView.setPreserveRatio(false);
            imageView.setSmooth(true);
            if (blurRadius > 0) {
                imageView.setEffect(new BoxBlur(blurRadius, blurRadius, 3));
            }
            getChildren().add(imageView);
            // Escala la imagen cuando cambie el tamaño del contenedor
            widthProperty().addListener((obs, old, newVal) -> imageView.setFitWidth(getWidth()));
            heightProperty().addListener((obs, old, newVal) -> imageView.setFitHeight(getHeight()));
            imageView.setFitWidth(getWidth());
            imageView.setFitHeight(getHeight());
        } catch (Exception e) {
            LogManager.severe("Error al cargar la imagen: " + e.getMessage());
            setStyle("-fx-background-color: black;");
        }
    }

    /**
     * Libera recursos asociados al fondo.
     */
    public void dispose() {
    }
}
