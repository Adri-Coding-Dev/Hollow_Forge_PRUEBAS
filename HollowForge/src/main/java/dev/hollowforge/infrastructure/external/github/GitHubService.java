package dev.hollowforge.infrastructure.external.github;

import dev.hollowforge.infrastructure.external.github.dto.Contributor;
import dev.hollowforge.infrastructure.logging.LogManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Servicio que proporciona acceso a los datos de contribuidores de GitHub
 * con un sistema de caché para evitar llamadas repetidas a la API.
 */
public class GitHubService {

    /** Tiempo de vida del caché: 5 minutos en milisegundos */
    private static final long CACHE_TTL_MS = 5 * 60 * 1000;

    /** Cliente HTTP para obtener datos de GitHub */
    private final GitHubScraper scraper;
    /** Lista de contribuidores en caché */
    private List<Contributor> cachedContributors;
    /** Timestamp de la última vez que se actualizó el caché */
    private long lastFetchTime;

    /** Inicializa el servicio con un scraper nuevo y el caché vacío */
    public GitHubService() {
        this.scraper = new GitHubScraper();
        this.cachedContributors = null;
        this.lastFetchTime = 0;
    }

    /**
     * Obtiene la lista de contribuidores, usando el caché si aún es válido.
     * Si el caché expiró o está vacío, consulta la API de GitHub.
     * @return lista de contribuidores
     * @throws Exception si falla la consulta a la API
     */
    public List<Contributor> obtenerContribuidores() throws Exception {
        long ahora = System.currentTimeMillis();

        // Devuelve el caché si aún no ha expirado
        if (cachedContributors != null && (ahora - lastFetchTime) < CACHE_TTL_MS) {
            LogManager.info("Usando Caché de contribuidores");
            return new ArrayList<>(cachedContributors);
        }

        LogManager.info("Caché expirada o vacía. Consultando API de GitHub");
        List<Contributor> contributors = scraper.fetchContributors();

        // Actualiza el caché
        cachedContributors = new ArrayList<>(contributors);
        lastFetchTime = ahora;

        return contributors;
    }

    /** Limpia manualmente el caché de contribuidores */
    public void clearCache() {
        cachedContributors = null;
        lastFetchTime = 0;
        LogManager.info("Caché limpiada manualmente");
    }

    /**
     * Obtiene el tiempo restante antes de que expire el caché.
     * @return milisegundos restantes, 0 si el caché está vacío
     */
    public long getCacheRemainingTime() {
        if (cachedContributors == null) return 0;
        long ahora = System.currentTimeMillis();
        long tiempoVivido = ahora - lastFetchTime;
        return Math.max(0, CACHE_TTL_MS - tiempoVivido);
    }
}
