package dev.hollowforge.presentation.fxml;

import dev.hollowforge.engine.audio.AudioManager;
import dev.hollowforge.engine.config.GameConfig;
import dev.hollowforge.engine.navigation.FxmlScene;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controlador de la vista del juego principal.
 * Gestiona el canvas de renderizado, el texto de depuración
 * y la superposición del menú de pausa.
 */
public class GameViewController {

    @FXML private StackPane root;          // Contenedor raíz de la vista de juego
    @FXML private StackPane gameContent;   // Contenedor del contenido del juego
    @FXML private Rectangle blackRect;     // Rectángulo negro de fondo
    @FXML private Text debugText;          // Texto para información de depuración
    @FXML private StackPane pauseOverlay;  // Superposición del menú de pausa

    private PauseMenuController pauseController; // Controlador del menú de pausa
    private Canvas gameCanvas;                   // Canvas donde se renderiza el juego
    private boolean pauseBuilt;                  // Indica si el menú de pausa ya fue construido

    @FXML
    void initialize() {
        // Vincula el rectángulo negro al tamaño de la raíz
        blackRect.widthProperty().bind(root.widthProperty());
        blackRect.heightProperty().bind(root.heightProperty());
        pauseBuilt = false;
        debugText.setText("");

        // Crea y vincula el canvas de juego al contenedor gameContent
        gameCanvas = new Canvas();
        gameCanvas.widthProperty().bind(gameContent.widthProperty());
        gameCanvas.heightProperty().bind(gameContent.heightProperty());
        gameContent.getChildren().add(1, gameCanvas);
    }

    public StackPane getRoot() {
        return root;
    }

    public Canvas getGameCanvas() {
        return gameCanvas;
    }

    public Text getDebugText() {
        return debugText;
    }

    public void setDebugText(String text) {
        debugText.setText(text);
    }

    /**
     * Construye e inserta el menú de pausa en la superposición.
     */
    public void buildPauseMenu(AudioManager audioManager, Runnable onResume,
                                Runnable onReturnToMenu, Runnable onExit, Stage stage) {
        if (pauseBuilt) return;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/pause-menu.fxml"));
            StackPane pauseRoot = loader.load();
            pauseController = loader.getController();
            pauseController.setAudioManager(audioManager);
            pauseController.setOnResume(onResume);
            pauseController.setOnReturnToMenu(onReturnToMenu);
            pauseController.setOnExit(onExit);
            pauseController.setStage(stage);
            pauseController.setOnApply(() -> {
                int w = GameConfig.getWindowWidth();
                int h = GameConfig.getWindowHeight();
                boolean fs = GameConfig.isFullScreen();
                stage.setFullScreen(fs);
                if (!fs) {
                    stage.setWidth(w);
                    stage.setHeight(h);
                    stage.centerOnScreen();
                }
            });
            pauseController.buildUI();

            pauseOverlay.getChildren().add(pauseRoot);
            pauseBuilt = true;
        } catch (IOException e) {
            throw new RuntimeException("Error cargando pause-menu.fxml", e);
        }
    }

    /**
     * Alterna la visibilidad del menú de pausa.
     */
    public void togglePauseMenu() {
        boolean visible = pauseOverlay.isVisible();
        pauseOverlay.setVisible(!visible);
    }

    public boolean isPauseMenuVisible() {
        return pauseOverlay.isVisible();
    }

    public void hidePauseMenu() {
        pauseOverlay.setVisible(false);
    }
}
