package dev.hollowforge.presentation.ui;

import dev.hollowforge.engine.audio.AudioManager;
import dev.hollowforge.engine.config.AppConstants;
import dev.hollowforge.presentation.ui.components.FontLoader;
import dev.hollowforge.presentation.ui.components.UIButtonFactory;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * Menú de pausa (versión programática, extiende VBox).
 * Se muestra durante la partida y permite reanudar, volver al menú principal,
 * salir del juego y ajustar el volumen.
 */
public class PauseMenu extends VBox {
    private final AudioManager audioManager;  // Gestor de audio
    private final Runnable onResume;          // Acción al reanudar la partida
    private final Runnable onReturnToMenu;    // Acción al volver al menú principal
    private final Stage primaryStage;         // Ventana principal para cerrar la aplicación

    public PauseMenu(AudioManager audioManager, Runnable onResume, Runnable onReturnToMenu, Stage primaryStage) {
        this.audioManager = audioManager;
        this.onResume = onResume;
        this.onReturnToMenu = onReturnToMenu;
        this.primaryStage = primaryStage;

        // Contenedor raíz centrado
        StackPane root = new StackPane();
        root.setAlignment(Pos.CENTER);

        // Contenedor del contenido del menú
        VBox contentBox = new VBox(15);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(30));
        contentBox.setMaxSize(500, 550);
        contentBox.setMinSize(400, 450);
        contentBox.setStyle("-fx-background-color: transparent;");

        // Fondo del menú de pausa
        ImageView backgroundImage = new ImageView();
        try {
            String imagePath = AppConstants.MENU_OPTIONS_IMAGE;
            var resource = getClass().getResource(imagePath);
            if (resource != null) {
                Image img = new Image(resource.toExternalForm());
                backgroundImage.setImage(img);
                backgroundImage.setPreserveRatio(true);
                backgroundImage.setSmooth(true);
                backgroundImage.setFitWidth(1000);
            } else {
                System.err.println("No se encontró MENU_OPTIONS_IMAGE en " + imagePath);
                contentBox.setStyle("-fx-background-color: #2b2b2b; -fx-border-color: #8b5a2b; -fx-border-width: 4; -fx-border-radius: 15; -fx-background-radius: 15;");
            }
        } catch (Exception e) {
            e.printStackTrace();
            contentBox.setStyle("-fx-background-color: #2b2b2b; -fx-border-color: #8b5a2b; -fx-border-width: 4; -fx-border-radius: 15; -fx-background-radius: 15;");
        }

        // Título del menú
        Label title = new Label("OPCIONES");
        title.setFont(FontLoader.getMinecraftFont(42));
        title.setStyle("-fx-text-fill: #3B2A1F;");
        title.setPadding(new Insets(0, 0, 5, 0));

        // Botón para reanudar la partida
        Button btnResume = UIButtonFactory.createButtonWithCenteredText(350, 70, "Reanudar", AppConstants.BUTTON_NEW_GAME_IMAGE, true, 28);
        btnResume.setOnAction(e -> onResume.run());

        // Botón para volver al menú principal
        Button btnMenu = UIButtonFactory.createButtonWithCenteredText(350, 70, "Volver al menú", AppConstants.BUTTON_NEW_GAME_IMAGE, true, 28);
        btnMenu.setOnAction(e -> onReturnToMenu.run());

        // Botón para salir del juego
        Button btnExit = UIButtonFactory.createButtonWithCenteredText(350, 70, "Salir del juego", AppConstants.BUTTON_NEW_GAME_IMAGE, true, 28);
        btnExit.setOnAction(e -> primaryStage.close());

        // Etiqueta de volumen
        Label volumeLabel = new Label("Volumen");
        volumeLabel.setFont(FontLoader.getMinecraftFont(22));
        volumeLabel.setStyle("-fx-text-fill: #3B2A1F;");
        volumeLabel.setPadding(new Insets(10, 0, 0, 0));

        // Slider para controlar el volumen
        Slider volumeSlider = new Slider(0, 1, audioManager.getVolume());
        volumeSlider.setPrefWidth(280);
        volumeSlider.setMaxWidth(300);
        volumeSlider.setMinWidth(200);
        volumeSlider.setShowTickLabels(false);
        volumeSlider.setShowTickMarks(false);

        // Fondo del track del slider
        StackPane sliderContainer = new StackPane();
        ImageView trackBg = new ImageView();
        try {
            String trackImagePath = AppConstants.BUTTON_NEW_GAME_IMAGE;
            Image trackImg = new Image(getClass().getResourceAsStream(trackImagePath));
            trackBg.setImage(trackImg);
            trackBg.setPreserveRatio(false);
            trackBg.fitWidthProperty().bind(volumeSlider.widthProperty());
            trackBg.fitHeightProperty().bind(volumeSlider.heightProperty());
        } catch (Exception e) {
            trackBg.setStyle("-fx-background-color: #8b5a2b;");
        }
        volumeSlider.setStyle("-fx-background-color: transparent; -fx-control-inner-background: transparent; -fx-track-color: rgba(0,0,0,0.3);");
        sliderContainer.getChildren().addAll(trackBg, volumeSlider);
        sliderContainer.prefWidthProperty().bind(volumeSlider.widthProperty());
        sliderContainer.prefHeightProperty().bind(volumeSlider.heightProperty());

        // Escucha cambios en el slider para actualizar el volumen
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            audioManager.setVolume(newVal.doubleValue());
        });

        contentBox.getChildren().addAll(title, btnResume, btnMenu, volumeLabel, sliderContainer, btnExit);
        VBox.setMargin(sliderContainer, new Insets(5, 0, 15, 0));
        VBox.setMargin(btnExit, new Insets(5, 0, 0, 0));

        root.getChildren().addAll(backgroundImage, contentBox);
        StackPane.setAlignment(backgroundImage, Pos.CENTER);
        StackPane.setAlignment(contentBox, Pos.CENTER);
        getChildren().add(root);
        setAlignment(Pos.CENTER);
    }
}
