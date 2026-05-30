package dev.hollowforge.engine.navigation;

import dev.hollowforge.engine.audio.AudioManager;
import dev.hollowforge.engine.config.AppConstants;
import dev.hollowforge.engine.config.GameConfig;
import dev.hollowforge.engine.game.GameController;
import dev.hollowforge.infrastructure.external.github.GitHubService;
import dev.hollowforge.infrastructure.logging.LogManager;
import dev.hollowforge.presentation.fxml.ContributorsController;
import dev.hollowforge.presentation.fxml.MainMenuController;
import dev.hollowforge.presentation.fxml.OptionsController;
import javafx.application.HostServices;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Gestiona la navegación entre las distintas pantallas de la aplicación:
 * menú principal, contribuidores, opciones y la partida en sí.
 * Cambia la escena del Stage principal y controla la transición musical.
 */
public class SceneManager {
    /** Ventana principal de la aplicación */
    private final Stage stage;
    /** Servicios del sistema (para abrir enlaces externos) */
    private final HostServices hostServices;
    /** Servicio de GitHub para cargar contribuidores */
    private final GitHubService gitHubService;
    /** Gestor de audio para cambiar la música según la pantalla */
    private final AudioManager audioManager;
    /** Controlador de la partida activa (null si no hay partida) */
    private GameController gameController;
    /** Ruta de la música que se está reproduciendo actualmente */
    private String currentMusic;

    // -- Dimensiones de las distintas escenas (más grandes al abrir) --
    private static final int ANCHO_MENU = 900;
    private static final int ALTO_MENU = 700;
    private static final int ANCHO_CONTRIB = 700;
    private static final int ALTO_CONTRIB = 600;
    private static final int ANCHO_JUEGO = 1500;
    private static final int ALTO_JUEGO = 900;
    private static final int ANCHO_OPCIONES = 600;
    private static final int ALTO_OPCIONES = 520;

    /** Construye el SceneManager con los servicios necesarios */
    public SceneManager(Stage stage, HostServices hostServices, GitHubService gitHubService, AudioManager audioManager) {
        this.stage = stage;
        this.hostServices = hostServices;
        this.gitHubService = gitHubService;
        this.audioManager = audioManager;
        this.currentMusic = AppConstants.MUSIC_MENU;
        GameConfig.loadSettings();
    }

    /** Muestra el menú principal, deteniendo la partida si estaba activa */
    public void mostrarMenuPrincipal() {
        if (gameController != null) {
            gameController.shutdown();
            gameController = null;
        }
        if (!AppConstants.MUSIC_MENU.equals(currentMusic)) {
            audioManager.switchMusic(AppConstants.MUSIC_MENU, 300, 500);
            currentMusic = AppConstants.MUSIC_MENU;
        }
        FxmlScene fxml = new FxmlScene("/fxml/main-menu.fxml");
        MainMenuController ctrl = fxml.getController();
        ctrl.setOnNuevaPartida(this::iniciarJuego);
        ctrl.setOnContribuidores(this::mostrarContribuidores);
        ctrl.setOnOpciones(this::mostrarOpciones);
        ctrl.buildUI();
        cambiarEscena(fxml.getRoot(), ANCHO_MENU, ALTO_MENU);
        aplicarAjustes();
    }

    /** Muestra la pantalla de contribuidores del proyecto */
    public void mostrarContribuidores() {
        FxmlScene fxml = new FxmlScene("/fxml/contributors-view.fxml");
        ContributorsController ctrl = fxml.getController();
        ctrl.setHostServices(hostServices);
        ctrl.setGitHubService(gitHubService);
        ctrl.setOnVolver(this::mostrarMenuPrincipal);
        ctrl.buildUI();
        cambiarEscena(fxml.getRoot(), ANCHO_CONTRIB, ALTO_CONTRIB);
    }

    /** Muestra la pantalla de opciones */
    public void mostrarOpciones() {
        FxmlScene fxml = new FxmlScene("/fxml/options-view.fxml");
        OptionsController ctrl = fxml.getController();
        ctrl.setAudioManager(audioManager);
        ctrl.setOnClose(this::mostrarMenuPrincipal);
        ctrl.setOnExit(stage::close);
        ctrl.setOnApply(this::aplicarAjustes);
        ctrl.setStage(stage);
        ctrl.buildUI();
        cambiarEscena(fxml.getRoot(), ANCHO_OPCIONES, ALTO_OPCIONES);
    }

    /** Aplica los ajustes de resolución y FPS desde las opciones */
    private void aplicarAjustes() {
        int w = GameConfig.getWindowWidth();
        int h = GameConfig.getWindowHeight();
        boolean fs = GameConfig.isFullScreen();

        stage.setFullScreen(fs);
        if (!fs) {
            stage.setWidth(w);
            stage.setHeight(h);
            stage.centerOnScreen();
        }
        LogManager.info("Ajustes aplicados: " + w + "x" + h + (fs ? " FullScreen" : ""));
    }

    /** Inicia una nueva partida: crea el GameController, configura escena e input */
    private void iniciarJuego() {
        LogManager.info("Iniciando nueva partida");
        if (gameController != null) {
            gameController.shutdown();
        }
        currentMusic = AppConstants.MUSIC_GAME;
        gameController = new GameController(audioManager, stage, this::mostrarMenuPrincipal);
        gameController.start();

        int gameW = GameConfig.isFullScreen() ? ANCHO_JUEGO : GameConfig.getWindowWidth();
        int gameH = GameConfig.isFullScreen() ? ALTO_JUEGO : GameConfig.getWindowHeight();
        Scene scene = new Scene(gameController.getView(), gameW, gameH);
        gameController.setupKeyboard(scene);
        gameController.setupMouse(scene);
        stage.setScene(scene);
        if (GameConfig.isFullScreen()) {
            stage.setFullScreen(true);
        } else {
            stage.setWidth(gameW);
            stage.setHeight(gameH);
        }
        stage.centerOnScreen();
    }

    /** Cambia la escena del Stage principal y la centra en pantalla */
    private void cambiarEscena(Parent root, int ancho, int alto) {
        Scene scene = new Scene(root, ancho, alto);
        stage.setScene(scene);
        stage.centerOnScreen();
        LogManager.info("Escena Cambiada a: " + root.getClass().getSimpleName());
    }
}
