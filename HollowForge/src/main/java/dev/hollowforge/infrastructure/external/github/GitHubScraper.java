package dev.hollowforge.infrastructure.external.github;

import dev.hollowforge.infrastructure.external.github.dto.Contributor;
import dev.hollowforge.infrastructure.logging.LogManager;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Cliente HTTP para obtener la lista de contribuidores del proyecto
 * desde la API REST de GitHub.
 */
public class GitHubScraper {

    /** URL de la API de contribuidores del repositorio */
    private static final String API_URL =
            "https://api.github.com/repos/Adri-Coding-Dev/Adri-Coding-Dev/contributors";

    /** Cliente HTTP reutilizable para las conexiones */
    private final HttpClient httpClient;

    /** Inicializa el cliente HTTP con un pool de hilos y timeout de conexión */
    public GitHubScraper() {
        ExecutorService executor = Executors.newCachedThreadPool();
        this.httpClient = HttpClient.newBuilder()
                .executor(executor)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Obtiene la lista de contribuidores desde la API de GitHub.
     * @return lista de contribuidores
     * @throws Exception si la conexión falla o la respuesta no es 200
     */
    public List<Contributor> fetchContributors() throws Exception {
        // Construye la petición HTTP GET con headers estándar de GitHub API
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("User-Agent", "HollowForge/1.0")
                .header("Accept", "application/vnd.github.v3+json")
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        // Verifica que la respuesta sea exitosa
        if (response.statusCode() != 200) {
            throw new RuntimeException("GitHub respondió con código: " + response.statusCode() +
                    ", body: " + response.body());
        }

        return parseContributors(response.body());
    }

    /**
     * Parsea el JSON de la respuesta de GitHub a objetos Contributor.
     * @param json cuerpo de la respuesta en JSON
     * @return lista de contribuidores extraídos
     */
    private List<Contributor> parseContributors(String json) {
        JSONArray jsonArray = new JSONArray(json);
        List<Contributor> contributors = new ArrayList<>(jsonArray.length());

        // Itera sobre cada elemento del array JSON
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject obj = jsonArray.getJSONObject(i);
            String login = obj.getString("login");
            String avatarUrl = obj.getString("avatar_url");
            String htmlUrl = obj.getString("html_url");
            int contributions = obj.getInt("contributions");
            contributors.add(new Contributor(login, avatarUrl, htmlUrl, contributions));
        }

        LogManager.info("Obtenidos " + contributors.size() + " contribuidores desde la API de GitHub");
        return contributors;
    }
}
