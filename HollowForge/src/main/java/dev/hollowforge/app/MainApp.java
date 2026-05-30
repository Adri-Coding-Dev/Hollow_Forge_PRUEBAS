package dev.hollowforge.app;

import dev.hollowforge.engine.audio.AudioManager;
import dev.hollowforge.engine.config.AppConstants;
import dev.hollowforge.engine.config.GameConfig;
import dev.hollowforge.engine.navigation.SceneManager;
import dev.hollowforge.infrastructure.external.github.GitHubService;
import dev.hollowforge.infrastructure.logging.LogManager;
import dev.hollowforge.world.block.Blocks;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.stage.Stage;

/**
 * Punto de entrada principal de la aplicacion JavaRPG.
 * Inicializa los componentes principales, configura la ventana y lanza el menu principal.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        // Establece el titulo de la ventana con el nombre del juego
        stage.setTitle(AppConstants.GAME_NAME);

        // Inicializa los bloques del mundo
        Blocks.init();

        // Obtiene los servicios de host de JavaFX
        HostServices hostServices = getHostServices();
        // Crea las instancias de los servicios principales
        GitHubService gitHubService = new GitHubService();
        AudioManager audioManager = new AudioManager();

        // Intenta reproducir la musica del menu principal
        boolean musicStarted = audioManager.playMusic(AppConstants.MUSIC_MENU, 1000);
        if (!musicStarted) {
            LogManager.warning("No se pudo reproducir la musica, verifica el estado del archivo.");
        }

        // Carga ajustes guardados y los aplica al audio
        SceneManager sceneManager = new SceneManager(stage, hostServices, gitHubService, audioManager);
        audioManager.setVolume(GameConfig.getVolume());

        sceneManager.mostrarMenuPrincipal();
        stage.show();
    }

    /**
     * Metodo principal que lanza la aplicacion JavaFX.
     * @param args argumentos de linea de comandos
     */
    public static void main(String[] args) {
        launch(args);
    }
}
