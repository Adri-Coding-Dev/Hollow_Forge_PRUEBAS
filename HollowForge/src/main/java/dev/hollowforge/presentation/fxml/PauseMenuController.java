package dev.hollowforge.presentation.fxml;

import dev.hollowforge.engine.audio.AudioManager;
import dev.hollowforge.engine.config.AppConstants;
import dev.hollowforge.engine.config.GameConfig;
import dev.hollowforge.presentation.ui.components.FontLoader;
import dev.hollowforge.presentation.ui.components.UIButtonFactory;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controlador del menú de pausa.
 * Aparece durante la partida y permite reanudar, volver al menú principal,
 * salir del juego y ajustar el volumen, FPS y resolución.
 */
public class PauseMenuController {

    @FXML private StackPane root;
    @FXML private VBox contentBox;
    @FXML private Label titleLabel;
    @FXML private VBox buttonBox;
    @FXML private Label volumeLabel;
    @FXML private StackPane sliderContainer;

    private AudioManager audioManager;
    private Runnable onResume;
    private Runnable onReturnToMenu;
    private Runnable onExit;
    private Runnable onApply;
    private Stage stage;

    private ChoiceBox<String> fpsChoiceBox;
    private ChoiceBox<String> resolutionChoiceBox;

    public void setAudioManager(AudioManager am) { this.audioManager = am; }
    public void setOnResume(Runnable r) { this.onResume = r; }
    public void setOnReturnToMenu(Runnable r) { this.onReturnToMenu = r; }
    public void setOnExit(Runnable r) { this.onExit = r; }
    public void setOnApply(Runnable r) { this.onApply = r; }
    public void setStage(Stage stage) { this.stage = stage; }

    @FXML
    void initialize() {
        contentBox.setPadding(new Insets(30));
        titleLabel.setFont(FontLoader.getMinecraftFont(42));
        titleLabel.setPadding(new Insets(0, 0, 5, 0));
        volumeLabel.setFont(FontLoader.getMinecraftFont(22));
        volumeLabel.setPadding(new Insets(10, 0, 0, 0));

        ImageView backgroundImage = new ImageView();
        try {
            var resource = getClass().getResource(AppConstants.MENU_OPTIONS_IMAGE);
            if (resource != null) {
                backgroundImage.setImage(new Image(resource.toExternalForm()));
                backgroundImage.setPreserveRatio(true);
                backgroundImage.setSmooth(true);
                backgroundImage.setFitWidth(1000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (backgroundImage.getImage() != null) {
            root.getChildren().add(0, backgroundImage);
            StackPane.setAlignment(backgroundImage, Pos.CENTER);
        }
    }

    public void buildUI() {
        // Botón para reanudar la partida
        Button btnResume = UIButtonFactory.createButtonWithCenteredText(
                350, 70, "Reanudar", AppConstants.BUTTON_NEW_GAME_IMAGE, true, 28
        );
        btnResume.setOnAction(e -> { if (onResume != null) onResume.run(); });

        // Botón para volver al menú principal
        Button btnMenu = UIButtonFactory.createButtonWithCenteredText(
                350, 70, "Volver al men\u00FA", AppConstants.BUTTON_NEW_GAME_IMAGE, true, 28
        );
        btnMenu.setOnAction(e -> { if (onReturnToMenu != null) onReturnToMenu.run(); });

        // Botón para salir del juego
        Button btnExit = UIButtonFactory.createButtonWithCenteredText(
                350, 70, "Salir del juego", AppConstants.BUTTON_NEW_GAME_IMAGE, true, 28
        );
        btnExit.setOnAction(e -> { if (onExit != null) onExit.run(); });

        buttonBox.getChildren().addAll(btnResume, btnMenu);

        // Slider de volumen
        Slider volumeSlider = new Slider(0, 1, audioManager != null ? audioManager.getVolume() : 0.5);
        volumeSlider.setPrefWidth(280);
        volumeSlider.setMaxWidth(300);
        volumeSlider.setMinWidth(200);
        volumeSlider.setShowTickLabels(false);
        volumeSlider.setShowTickMarks(false);

        ImageView trackBg = new ImageView();
        try {
            Image trackImg = new Image(getClass().getResourceAsStream(AppConstants.BUTTON_NEW_GAME_IMAGE));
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

        if (audioManager != null) {
            volumeSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                    audioManager.setVolume(newVal.doubleValue()));
        }

        // -- Selector de FPS --
        Label fpsLabel = new Label("FPS");
        fpsLabel.setFont(FontLoader.getMinecraftFont(22));
        fpsLabel.setStyle("-fx-text-fill: #3B2A1F;");

        fpsChoiceBox = new ChoiceBox<>();
        fpsChoiceBox.getItems().addAll("30", "60", "120", "144", "180", "Ilimitados");
        double currentFps = GameConfig.getFpsLimit();
        fpsChoiceBox.setValue(currentFps > 0 ? String.valueOf((int) currentFps) : "Ilimitados");
        fpsChoiceBox.setPrefWidth(200);
        fpsChoiceBox.setMaxWidth(220);
        styleChoiceBox(fpsChoiceBox);

        // -- Selector de Resolución --
        Label resLabel = new Label("Resolución");
        resLabel.setFont(FontLoader.getMinecraftFont(22));
        resLabel.setStyle("-fx-text-fill: #3B2A1F;");

        resolutionChoiceBox = new ChoiceBox<>();
        resolutionChoiceBox.getItems().addAll("800×600", "1920×1080", "Pantalla Completa");
        if (GameConfig.isFullScreen()) {
            resolutionChoiceBox.setValue("Pantalla Completa");
        } else {
            int w = GameConfig.getWindowWidth();
            String resolutionKey = w + "×" + GameConfig.getWindowHeight();
            resolutionChoiceBox.setValue(
                    resolutionChoiceBox.getItems().contains(resolutionKey) ? resolutionKey : "1920×1080");
        }
        resolutionChoiceBox.setPrefWidth(200);
        resolutionChoiceBox.setMaxWidth(220);
        styleChoiceBox(resolutionChoiceBox);

        // -- Botón Aplicar --
        Button btnApply = UIButtonFactory.createButtonWithCenteredText(280, 55, "Aplicar",
                AppConstants.BUTTON_NEW_GAME_IMAGE, true, 24);
        btnApply.setOnAction(e -> applySettings());

        // Insertar los nuevos elementos en el contentBox antes del btnExit
        contentBox.getChildren().addAll(
                fpsLabel, fpsChoiceBox,
                resLabel, resolutionChoiceBox,
                btnApply,
                btnExit
        );
        VBox.setMargin(btnExit, new Insets(5, 0, 0, 0));
    }

    private void styleChoiceBox(ChoiceBox<String> cb) {
        cb.setStyle(
                "-fx-font-family: 'Minecraft';" +
                "-fx-font-size: 18px;" +
                "-fx-text-fill: #3B2A1F;" +
                "-fx-background-color: #c4a46c;" +
                "-fx-border-color: #3B2A1F;" +
                "-fx-border-width: 2;" +
                "-fx-background-radius: 4;" +
                "-fx-border-radius: 4;"
        );
    }

    private void applySettings() {
        String fpsStr = fpsChoiceBox.getValue();
        if ("Ilimitados".equals(fpsStr)) {
            GameConfig.setFpsLimit(0);
        } else {
            GameConfig.setFpsLimit(Double.parseDouble(fpsStr));
        }

        String resStr = resolutionChoiceBox.getValue();
        if ("Pantalla Completa".equals(resStr)) {
            GameConfig.setFullScreen(true);
        } else {
            String[] parts = resStr.split("×");
            GameConfig.setWindowSize(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        }

        GameConfig.saveSettings();
        if (onApply != null) onApply.run();
    }
}
