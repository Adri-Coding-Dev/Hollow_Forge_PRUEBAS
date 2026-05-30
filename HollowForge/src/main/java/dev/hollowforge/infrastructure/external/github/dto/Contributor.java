package dev.hollowforge.infrastructure.external.github.dto;

import java.util.Objects;

/**
 * DTO que representa a un contribuidor del proyecto obtenido desde la API de GitHub.
 * Contiene información básica como nombre, avatar, perfil y número de contribuciones.
 */
public class Contributor {

    /** Nombre de usuario en GitHub */
    private final String nombre;
    /** URL del avatar del usuario */
    private final String avatarUrl;
    /** URL del perfil de GitHub */
    private final String htmlUrl;
    /** Número de contribuciones al repositorio */
    private final int contribuciones;

    /**
     * Constructor del contribuidor.
     * @param nombre nombre de usuario
     * @param avatarUrl URL del avatar
     * @param htmlUrl URL del perfil
     * @param contribuciones número de contribuciones
     */
    public Contributor(String nombre, String avatarUrl, String htmlUrl, int contribuciones) {
        this.nombre = nombre;
        this.avatarUrl = avatarUrl;
        this.htmlUrl = htmlUrl;
        this.contribuciones = contribuciones;
    }

    /** @return nombre de usuario en GitHub */
    public String getNombre() {
        return nombre;
    }

    /** @return URL del avatar */
    public String getAvatarUrl() {
        return avatarUrl;
    }

    /** @return URL del perfil de GitHub */
    public String getHtmlUrl() {
        return htmlUrl;
    }

    /** @return número de contribuciones realizadas */
    public int getContribuciones(){
        return contribuciones;
    }

    /** Compara contribuidores por nombre */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Contributor that = (Contributor) o;
        return Objects.equals(nombre, that.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre);
    }

    /** @return representación textual del contribuidor */
    @Override
    public String toString() {
        return nombre + "(" + contribuciones + " contribuciones al proyecto)";
    }
}
