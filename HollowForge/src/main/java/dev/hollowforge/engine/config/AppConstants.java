package dev.hollowforge.engine.config;

/**
 * Constantes globales de la aplicación: rutas de recursos, textos de la interfaz
 * y enlaces a redes sociales.
 */
public final class AppConstants {

    private AppConstants() { }

    // -- Directorios de fuentes --
    public static final String FONTS_DIR = "/fonts/";
    public static final String FONT_MINECRAFT = FONTS_DIR + "HollowForgeMinecraftRegular.otf";

    // -- Imagen de fondo del menú principal --
    public static final String VIDEO_BACKGROUND = "/assets/ui/background/MainScreen.png";

    // -- Directorio y archivos de botones --
    public static final String UI_BUTTONS_DIR = "/assets/ui/buttons/";
    public static final String BUTTON_NEW_GAME_IMAGE = UI_BUTTONS_DIR + "ButtonsBeginTexture.png";

    // -- Imagen del menú de opciones --
    public static final String MENU_OPTIONS_IMAGE = UI_BUTTONS_DIR + "OptionsMenu.png";

    // -- Iconos de redes sociales --
    public static final String SOCIAL_IMAGES_DIR = "/assets/ui/socials/";
    public static final String DISCORD_ICON = SOCIAL_IMAGES_DIR + "DiscordLogo.png";
    public static final String YOUTUBE_ICON  = SOCIAL_IMAGES_DIR + "YoutubeLogo.png";
    public static final String GITHUB_ICON   = SOCIAL_IMAGES_DIR + "GitHubLogo.png";
    public static final String COFFEE_ICON   = SOCIAL_IMAGES_DIR + "Invitame_cafe.png";

    // -- Enlaces externos --
    public static final String DISCORD_INVITE_URL = "https://discord.gg/RRSpAz6sM9";
    public static final String YOUTUBE_URL = "https://www.youtube.com/@Shadow_Error_Hack";
    public static final String GITHUB_PROJECT_URL = "https://github.com/Adri-Coding-Dev/Community-JavaRPG";
    public static final String COFFEE_URL = "https://www.buymeacoffee.com/AdriCodingDev";

    // -- Dimensiones de elementos de la interfaz --
    public static final double SOCIAL_BUTTON_SIZE = 80;
    public static final double NEW_GAME_BUTTON_WIDTH = 400;
    public static final double NEW_GAME_BUTTON_HEIGHT = 80;
    public static final int TITLE_SIZE_GAME = 40;

    // -- Textos visibles en la interfaz --
    public static final String GAME_NAME = "HollowForge";
    public static final String NEW_GAME_TEXT = "Nueva Partida";
    public static final String LOAD_GAME_TEXT = "Cargar Partida";
    public static final String OPTIONS_TEXT = "Opciones";
    public static final String REPOSITORY_TEXT = "Repositorio";
    public static final String CONTRIBUTORS_TEXT = "Contribuidores Oficiales";

    // -- Textos de tooltips para botones sociales --
    public static final String TOOLTIP_GITHUB_TEXT = "Repositorio del Proyecto";
    public static final String TOOLTIP_DISCORD_TEXT = "Únete a Discord";
    public static final String TOOLTIP_YOUTUBE_TEXT = "Síguenos en Youtube";

    // -- Imagen del tooltip --
    public static final String TOOLTIP_IMAGE = "/assets/ui/socials/CartelToolTip.png";

    // -- Audio: directorio y archivos de música --
    public static final String AUDIO_DIR = "/assets/audio/";
    public static final String MUSIC_MENU = AUDIO_DIR + "HollowForgeMainTheme.wav";
    public static final String MUSIC_GAME = AUDIO_DIR + "HollowForgeCaveTheme.wav";
}
