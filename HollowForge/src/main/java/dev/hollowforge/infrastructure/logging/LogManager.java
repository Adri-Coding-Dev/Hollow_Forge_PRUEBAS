package dev.hollowforge.infrastructure.logging;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.*;

/**
 * Gestor centralizado de logging para HollowForge.
 * Configura la salida por consola con formato personalizado y
 * un archivo de log rotativo en el directorio del usuario.
 */
public final class LogManager {
    /** Logger principal de la aplicación */
    private static final Logger logger = Logger.getLogger("HollowForge");

    // Bloque estático de inicialización: configura handlers y formateo
    static {
        // Handler de consola con formato de tiempo, nivel y mensaje
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setFormatter(new Formatter() {
        private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
        @Override
        public String format(LogRecord record){
            return String.format("[%s] [%s] %s%n",
                    dtf.format(LocalDateTime.now()),
                    record.getLevel().getName(),
                    record.getMessage());
        }
        });
        logger.setUseParentHandlers(false);
        logger.addHandler(consoleHandler);
        logger.setLevel(Level.INFO);

        // Handler de archivo con rotación: ~1MB por archivo, máximo 3 archivos
        try{
            String userHome = System.getProperty("user.home");
            String logDir = userHome + "/.hollowforge/logs/";
            new java.io.File(logDir).mkdirs();
            FileHandler fileHandler = new FileHandler(logDir + "hollowforge.log", 1_000_000, 3, true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.INFO);
            logger.addHandler(fileHandler);
        }catch (IOException e){
            logger.warning("No se pudo crear el archivo de log: " + e.getMessage());
        }
    }

    /** Constructor privado para evitar instanciación */
    private LogManager(){}

    /** Registra un mensaje de nivel informativo */
    public static void info (String msg){
        logger.info(msg);
    }

    /** Registra un mensaje de advertencia */
    public static void warning (String msg){
        logger.warning(msg);
    }

    /** Registra un mensaje de error grave */
    public static void severe (String msg){
        logger.severe(msg);
    }

    /** Registra un mensaje de depuración */
    public static void debug (String msg){
        logger.fine(msg);
    }

    /** Cambia el nivel de logging global */
    public static void setLevel(Level level){
        logger.setLevel(level);
    }
}
