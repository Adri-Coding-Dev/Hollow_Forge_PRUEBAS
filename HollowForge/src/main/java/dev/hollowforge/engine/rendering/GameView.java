package dev.hollowforge.engine.rendering;

import dev.hollowforge.engine.audio.AudioManager;
import dev.hollowforge.presentation.ui.PauseMenu;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Vista principal del juego que contiene el área de renderizado y el menú de pausa.
 * Utiliza un StackPane para superponer los elementos de la interfaz.
 */
public class GameView extends StackPane {
    /** Contenedor raíz que agrupa el contenido del juego y el menú de pausa. */
    private final StackPane root;
    /** Menú de pausa que se muestra al presionar ESC. */
    private PauseMenu pauseMenu;

    public GameView(AudioManager audioManager, Runnable onReturnToMenu, Stage primaryStage) {
        root = new StackPane();

        // Fondo negro mientras el juego está en desarrollo
        Rectangle blackRect = new Rectangle();
        blackRect.setFill(Color.BLACK);
        blackRect.widthProperty().bind(widthProperty());
        blackRect.heightProperty().bind(heightProperty());
        // Texto de depuración temporal
        Text debugText = new Text("Juego en desarrollo\nPresiona ESC para pausa");
        debugText.setFill(Color.WHITE);
        debugText.setStyle("-fx-font-size: 20px;");

        StackPane gameContent = new StackPane(blackRect, debugText);

        // Acción al reanudar el juego desde la pausa
        Runnable onResume = () -> {
            pauseMenu.setVisible(false);
            this.setDisable(false);
        };
        pauseMenu = new PauseMenu(audioManager, onResume, onReturnToMenu, primaryStage);
        pauseMenu.setVisible(false);

        root.getChildren().addAll(gameContent, pauseMenu);
        StackPane.setAlignment(pauseMenu, Pos.CENTER);

        getChildren().add(root);
        root.prefWidthProperty().bind(widthProperty());
        root.prefHeightProperty().bind(heightProperty());
    }

    /** Alterna la visibilidad del menú de pausa. */
    public void togglePauseMenu() {
        boolean visible = pauseMenu.isVisible();
        pauseMenu.setVisible(!visible);
    }

    /** @return true si el menú de pausa está visible */
    public boolean isPauseMenuVisible() {
        return pauseMenu.isVisible();
    }

    /** Oculta el menú de pausa. */
    public void hidePauseMenu() {
        pauseMenu.setVisible(false);
    }
}
