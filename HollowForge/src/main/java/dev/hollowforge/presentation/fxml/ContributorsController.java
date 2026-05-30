package dev.hollowforge.presentation.fxml;

import dev.hollowforge.engine.config.AppConstants;
import dev.hollowforge.infrastructure.external.github.GitHubService;
import dev.hollowforge.infrastructure.external.github.dto.Contributor;
import dev.hollowforge.infrastructure.logging.LogManager;
import dev.hollowforge.presentation.ui.components.FontLoader;
import dev.hollowforge.presentation.ui.components.UIButtonFactory;
import javafx.application.HostServices;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.BoxBlur;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Controlador de la vista de contribuidores.
 * Gestiona la carga y visualización de los contribuidores del proyecto
 * obtenidos desde GitHub, mostrándolos en tarjetas dentro de un contenedor
 * con scroll.
 */
public class ContributorsController {

    @FXML private StackPane root;                    // Contenedor raíz de la vista
    @FXML private ScrollPane scrollPane;             // Panel con scroll para las tarjetas
    @FXML private FlowPane tarjetasContainer;        // Contenedor en flujo para las tarjetas
    @FXML private ProgressIndicator progressIndicator; // Indicador de progreso durante la carga

    private HostServices hostServices;   // Servicio para abrir enlaces externos
    private GitHubService gitHubService; // Servicio para obtener datos de GitHub
    private Runnable onVolver;           // Acción al pulsar "Volver"
    private Task<Void> cargaTask;        // Tarea de carga progresiva de tarjetas

    private static final int TARJETA_ANCHO = 480;        // Ancho de cada tarjeta
    private static final int TARJETA_ALTO = 160;         // Alto de cada tarjeta
    private static final int AVATAR_TAMANO = 85;         // Tamaño del avatar circular
    private static final int TARJETAS_POR_LOTE = 5;      // Tarjetas por lote de carga
    private static final long PAUSA_ENTRE_LOTES_MS = 50; // Pausa entre lotes (ms)

    public void setHostServices(HostServices hs) { this.hostServices = hs; }
    public void setGitHubService(GitHubService gs) { this.gitHubService = gs; }
    public void setOnVolver(Runnable r) { this.onVolver = r; }

    @FXML
    void initialize() {
        // Configura el scrollPane con fondo transparente y posición superior
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        StackPane.setMargin(scrollPane, new Insets(60, 0, 0, 0));
        StackPane.setAlignment(scrollPane, Pos.TOP_CENTER);
        tarjetasContainer.setPadding(new Insets(140, 40, 40, 100));
    }

    /**
     * Construye la interfaz completa: fondo, botón volver e inicia la carga.
     */
    public void buildUI() {
        // Carga y configura la imagen de fondo con efecto blur
        ImageView fondo = new ImageView();
        String fondoPath = "/assets/ui/background/MainScreen.png";
        try {
            var fondoResource = getClass().getResource(fondoPath);
            if (fondoResource != null) {
                Image fondoImg = new Image(fondoResource.toExternalForm());
                fondo.setImage(fondoImg);
                fondo.setPreserveRatio(false);
                fondo.fitWidthProperty().bind(root.widthProperty());
                fondo.fitHeightProperty().bind(root.heightProperty());
                fondo.setEffect(new BoxBlur(15, 15, 3));
            } else {
                root.setStyle("-fx-background-color: #1e1e1e;");
            }
        } catch (Exception e) {
            LogManager.warning("Error al cargar el fondo: " + e.getMessage());
            root.setStyle("-fx-background-color: #1e1e1e;");
        }

        if (fondo.getImage() != null) {
            root.getChildren().add(0, fondo);
        }

        // Botón para volver al menú principal
        Button btnVolver = UIButtonFactory.createButtonWithCenteredText(
                300, 50, "\u2190 Volver al men\u00FA", AppConstants.BUTTON_NEW_GAME_IMAGE, true
        );
        btnVolver.setOnAction(e -> {
            // Cancela la carga si está en progreso al volver
            if (cargaTask != null && !cargaTask.isDone()) {
                cargaTask.cancel(true);
            }
            if (onVolver != null) onVolver.run();
        });
        StackPane.setAlignment(btnVolver, Pos.TOP_LEFT);
        StackPane.setMargin(btnVolver, new Insets(15, 0, 0, 15));
        root.getChildren().add(btnVolver);

        iniciarCarga();
    }

    /**
     * Genera una lista de contribuidores falsos para pruebas.
     */
    private List<Contributor> generarContribuidoresFalsos(int cantidad) {
        List<Contributor> falsos = new ArrayList<>();
        String[] nombres = {"Steve", "Alex", "Creeper", "Zombie", "Esqueleto", "Enderman", "Aldeano", "Piglin", "Wither", "Dragon"};
        String[] apellidos = {"Miner", "Builder", "Explorer", "Hunter", "Mage", "Warrior", "Archer", "Thief", "Healer", "Bard"};
        for (int i = 1; i <= cantidad; i++) {
            String nombre = nombres[i % nombres.length] + "_" + apellidos[i % apellidos.length] + i;
            String avatarUrl = "https://avatars.githubusercontent.com/u/1?v=4";
            String htmlUrl = "https://github.com/fakeuser";
            int contribuciones = (int) (Math.random() * 500);
            falsos.add(new Contributor(nombre, avatarUrl, htmlUrl, contribuciones));
        }
        return falsos;
    }

    /**
     * Inicia la tarea asíncrona para obtener contribuidores desde GitHub.
     */
    private void iniciarCarga() {
        Task<List<Contributor>> fetchTask = new Task<>() {
            @Override
            protected List<Contributor> call() throws Exception {
                return gitHubService.obtenerContribuidores();
            }
        };
        fetchTask.setOnSucceeded(event -> {
            List<Contributor> contributors = fetchTask.getValue();
            if (contributors != null && !contributors.isEmpty()) {
                // Ordena por número de contribuciones descendente
                contributors.sort(Comparator.comparingInt(Contributor::getContribuciones).reversed());
                cargarTarjetasProgresivamente(contributors);
            } else {
                // Muestra mensaje si no hay contribuidores
                Platform.runLater(() -> {
                    progressIndicator.setVisible(false);
                    Label emptyLabel = new Label("No se encontraron contribuidores.");
                    emptyLabel.setTextFill(Color.WHITE);
                    emptyLabel.setFont(FontLoader.getMinecraftFont(16));
                    tarjetasContainer.getChildren().add(emptyLabel);
                });
            }
        });
        fetchTask.setOnFailed(event -> {
            // Muestra mensaje de error si falla la carga
            Throwable e = fetchTask.getException();
            Platform.runLater(() -> {
                progressIndicator.setVisible(false);
                Label errorLabel = new Label("Error al cargar contribuidores: " + e.getMessage());
                errorLabel.setTextFill(Color.RED);
                errorLabel.setFont(FontLoader.getMinecraftFont(14));
                tarjetasContainer.getChildren().add(errorLabel);
            });
        });
        new Thread(fetchTask).start();
    }

    /**
     * Carga las tarjetas de contribuidores progresivamente por lotes
     * para no bloquear la interfaz gráfica.
     */
    private void cargarTarjetasProgresivamente(List<Contributor> listaOrdenada) {
        // Cancela cualquier carga previa
        if (cargaTask != null && !cargaTask.isDone()) {
            cargaTask.cancel(true);
        }
        cargaTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                int total = listaOrdenada.size();
                int indice = 0;
                while (indice < total) {
                    if (isCancelled()) break;
                    int loteFin = Math.min(indice + TARJETAS_POR_LOTE, total);
                    List<Contributor> lote = listaOrdenada.subList(indice, loteFin);
                    // Agrega el lote en el hilo de JavaFX
                    Platform.runLater(() -> {
                        for (Contributor c : lote) {
                            tarjetasContainer.getChildren().add(crearTarjeta(c));
                        }
                    });
                    indice = loteFin;
                    if (indice < total) {
                        Thread.sleep(PAUSA_ENTRE_LOTES_MS);
                    }
                }
                Platform.runLater(() -> progressIndicator.setVisible(false));
                return null;
            }
        };
        tarjetasContainer.getChildren().clear();
        progressIndicator.setVisible(true);
        new Thread(cargaTask).start();
    }

    /**
     * Crea una tarjeta visual con la información de un contribuidor.
     */
    private VBox crearTarjeta(Contributor c) {
        // Configura dimensiones y padding de la tarjeta
        VBox tarjeta = new VBox();
        tarjeta.setPrefWidth(TARJETA_ANCHO);
        tarjeta.setPrefHeight(TARJETA_ALTO);
        tarjeta.setMaxWidth(TARJETA_ANCHO);
        tarjeta.setMaxHeight(TARJETA_ALTO);
        tarjeta.setPadding(new Insets(12));
        tarjeta.setCursor(javafx.scene.Cursor.HAND);
        tarjeta.setAlignment(Pos.CENTER_LEFT);

        // Establece la imagen de fondo de la tarjeta
        try {
            var resource = getClass().getResource(AppConstants.BUTTON_NEW_GAME_IMAGE);
            if (resource != null) {
                Image textura = new Image(resource.toExternalForm());
                BackgroundSize size = new BackgroundSize(1.0, 1.0, true, true, false, false);
                BackgroundImage bgImage = new BackgroundImage(
                        textura, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                        BackgroundPosition.CENTER, size
                );
                tarjeta.setBackground(new Background(bgImage));
            } else {
                tarjeta.setStyle("-fx-background-color: #333; -fx-background-radius: 12;");
            }
        } catch (Exception e) {
            tarjeta.setStyle("-fx-background-color: #333; -fx-background-radius: 12;");
        }

        // Sombra y evento de clic para abrir perfil
        DropShadow shadow = new DropShadow(8, Color.gray(0.3));
        tarjeta.setEffect(shadow);
        tarjeta.setOnMouseClicked(e -> abrirPerfil(c.getHtmlUrl()));

        // Contenedor interno con avatar y textos
        HBox contenido = new HBox(20);
        contenido.setAlignment(Pos.CENTER_LEFT);
        contenido.setPadding(new Insets(8));

        // Avatar del contribuidor con recorte circular
        ImageView avatarView = new ImageView();
        avatarView.setFitWidth(AVATAR_TAMANO);
        avatarView.setFitHeight(AVATAR_TAMANO);
        avatarView.setPreserveRatio(true);
        avatarView.setImage(new Image(c.getAvatarUrl(), true));
        Circle clip = new Circle(AVATAR_TAMANO / 2.0, AVATAR_TAMANO / 2.0, AVATAR_TAMANO / 2.0);
        avatarView.setClip(clip);

        // Nombre y número de contribuciones
        VBox textos = new VBox(5);
        textos.setPadding(new Insets(8, 0, 0, 0));

        Label nombreLabel = new Label(c.getNombre());
        nombreLabel.setFont(FontLoader.getMinecraftFont(20));
        nombreLabel.setTextFill(Color.web("#3B2A1F"));
        nombreLabel.setEffect(new DropShadow(1, Color.rgb(255, 255, 255, 0.7)));

        Label contribLabel = new Label(c.getContribuciones() + " contribuciones");
        contribLabel.setFont(FontLoader.getMinecraftFont(16));
        contribLabel.setTextFill(Color.web("#3B2A1F"));
        contribLabel.setEffect(new DropShadow(1, Color.rgb(255, 255, 255, 0.7)));

        textos.getChildren().addAll(nombreLabel, contribLabel);
        contenido.getChildren().addAll(avatarView, textos);
        tarjeta.getChildren().add(contenido);

        return tarjeta;
    }

    /**
     * Abre el perfil del contribuidor en el navegador o muestra un diálogo.
     */
    private void abrirPerfil(String url) {
        if (hostServices != null) {
            hostServices.showDocument(url);
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Perfil");
            alert.setHeaderText(null);
            alert.setContentText(url);
            alert.showAndWait();
        }
    }
}
