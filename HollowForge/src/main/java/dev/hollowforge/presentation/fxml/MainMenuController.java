package dev.hollowforge.presentation.fxml;

import dev.hollowforge.engine.config.AppConstants;
import dev.hollowforge.presentation.ui.components.FontLoader;
import dev.hollowforge.presentation.ui.components.ImageBackground;
import dev.hollowforge.presentation.ui.components.UIButtonFactory;
import dev.hollowforge.shared.util.BrowserUtil;
import javafx.application.HostServices;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Controlador del menú principal.
 * Gestiona los botones de navegación (nueva partida, cargar, opciones, contribuidores)
 * y los botones de redes sociales (Discord, YouTube, GitHub).
 */
public class MainMenuController {

    @FXML private StackPane root;         // Contenedor raíz del menú
    @FXML private VBox mainButtons;       // Contenedor de botones principales
    @FXML private HBox socialBox;         // Contenedor de botones de redes sociales
    @FXML private Region spacer;          // Espaciador superior
    @FXML private VBox uiContainer;       // Contenedor general de la interfaz

    private Runnable onNuevaPartida;    // Acción al pulsar "Nueva Partida"
    private Runnable onContribuidores;  // Acción al pulsar "Contribuidores"
    private Runnable onOpciones;        // Acción al pulsar "Opciones"
    private HostServices hostServices;  // Servicio para abrir enlaces externos

    public void setOnNuevaPartida(Runnable r) { this.onNuevaPartida = r; }
    public void setOnContribuidores(Runnable r) { this.onContribuidores = r; }
    public void setOnOpciones(Runnable r) { this.onOpciones = r; }
    public void setHostServices(HostServices hs) { this.hostServices = hs; }

    @FXML
    void initialize() {
        spacer.setPrefHeight(350);
        root.setStyle("-fx-background-color: transparent;");
    }

    /**
     * Construye la interfaz completa: fondo, botones de menú y redes sociales.
     */
    public void buildUI() {
        ImageBackground bg = new ImageBackground(AppConstants.VIDEO_BACKGROUND, 0);
        root.getChildren().add(0, bg);
        buildMenuButtons();
        buildSocialButtons();
    }

    /**
     * Crea los botones principales del menú (Nueva Partida, Cargar, Opciones, Contribuidores).
     */
    private void buildMenuButtons() {
        Button btnNuevaPartida = UIButtonFactory.createButtonWithCenteredText(
                AppConstants.NEW_GAME_BUTTON_WIDTH,
                AppConstants.NEW_GAME_BUTTON_HEIGHT,
                AppConstants.NEW_GAME_TEXT,
                AppConstants.BUTTON_NEW_GAME_IMAGE,
                true
        );
        Button btnCargarPartida = UIButtonFactory.createButtonWithCenteredText(
                AppConstants.NEW_GAME_BUTTON_WIDTH,
                AppConstants.NEW_GAME_BUTTON_HEIGHT,
                AppConstants.LOAD_GAME_TEXT,
                AppConstants.BUTTON_NEW_GAME_IMAGE,
                false
        );
        Button btnOpciones = UIButtonFactory.createButtonWithCenteredText(
                AppConstants.NEW_GAME_BUTTON_WIDTH,
                AppConstants.NEW_GAME_BUTTON_HEIGHT,
                AppConstants.OPTIONS_TEXT,
                AppConstants.BUTTON_NEW_GAME_IMAGE,
                true
        );
        Button btnContribuidores = UIButtonFactory.createButtonWithCenteredText(
                AppConstants.NEW_GAME_BUTTON_WIDTH,
                AppConstants.NEW_GAME_BUTTON_HEIGHT,
                AppConstants.CONTRIBUTORS_TEXT,
                AppConstants.BUTTON_NEW_GAME_IMAGE,
                true
        );

        // Asigna las acciones a cada botón
        btnNuevaPartida.setOnAction(e -> { if (onNuevaPartida != null) onNuevaPartida.run(); });
        btnCargarPartida.setOnAction(e -> {});
        btnOpciones.setOnAction(e -> { if (onOpciones != null) onOpciones.run(); });
        btnContribuidores.setOnAction(e -> { if (onContribuidores != null) onContribuidores.run(); });

        mainButtons.getChildren().addAll(btnNuevaPartida, btnCargarPartida, btnOpciones, btnContribuidores);
    }

    /**
     * Crea los botones de redes sociales con sus respectivos carteles informativos.
     */
    private void buildSocialButtons() {
        // Carga la imagen del cartel para tooltips
        Image cartelImg = null;
        try {
            var is = getClass().getResourceAsStream(AppConstants.TOOLTIP_IMAGE);
            if (is != null) cartelImg = new Image(is);
        } catch (Exception e) {
            System.err.println("Error cargando cartel: " + e.getMessage());
        }

        // Configuración de cada red social: icono, texto y URL
        Object[][] redes = {
                {AppConstants.DISCORD_ICON, "Únete a Discord", AppConstants.DISCORD_INVITE_URL},
                {AppConstants.YOUTUBE_ICON, "Síguenos en YouTube", AppConstants.YOUTUBE_URL},
                {AppConstants.GITHUB_ICON, "GitHub del proyecto", AppConstants.GITHUB_PROJECT_URL},
                {AppConstants.COFFEE_ICON, "Invitame a un cafe", AppConstants.COFFEE_URL}
        };

        for (Object[] red : redes) {
            String icono = (String) red[0];
            String texto = (String) red[1];
            String url = (String) red[2];

            // Botón con el icono de la red social
            Button btn = UIButtonFactory.createImageButton(
                    AppConstants.SOCIAL_BUTTON_SIZE,
                    AppConstants.SOCIAL_BUTTON_SIZE,
                    icono,
                    null,
                    true
            );
            btn.setOnAction(e -> BrowserUtil.abrirUrl(url));

            // Cartel con el texto descriptivo sobre el icono
            StackPane cartel = new StackPane();
            if (cartelImg != null) {
                ImageView cartelBg = new ImageView(cartelImg);
                cartelBg.setFitWidth(180);
                cartelBg.setPreserveRatio(true);
                cartel.getChildren().add(cartelBg);
            } else {
                cartel.setStyle("-fx-background-color: #4a4a4a; -fx-background-radius: 8; -fx-padding: 5;");
            }

            Label etiqueta = new Label(texto);
            etiqueta.setFont(FontLoader.getMinecraftFont(12));
            etiqueta.setTextFill(Color.web("#3B2A1F"));
            etiqueta.setStyle("-fx-background-color: transparent; -fx-padding: 0 14 20 14;");
            cartel.getChildren().add(etiqueta);
            StackPane.setAlignment(etiqueta, Pos.CENTER);

            VBox item = new VBox(10, btn, cartel);
            item.setAlignment(Pos.CENTER);
            socialBox.getChildren().add(item);
        }
    }
}
