package dev.hollowforge.engine.core;

import dev.hollowforge.engine.config.GameConfig;
import javafx.animation.AnimationTimer;

/**
 * Bucle principal del juego que separa la lógica de actualización fija
 * (fixedUpdate) del renderizado variable (render), utilizando un acumulador
 * de tiempo para mantener la estabilidad independientemente de la tasa de FPS.
 */
public abstract class GameLoop {

    /** Temporizador de JavaFX que impulsa el bucle */
    private AnimationTimer timer;
    /** Marca de tiempo de la última actualización (nanosegundos) */
    private long lastUpdate = 0;
    /** Marca de tiempo del último renderizado (nanosegundos) */
    private long lastRenderTime = 0;
    /** Acumulador de tiempo para ejecutar ticks fijos */
    private double accumulator = 0;
    /** Indica si el bucle está en ejecución */
    private boolean running = false;

    /** Gestor de estados del juego */
    private final GameStateManager stateManager;

    protected GameLoop() {
        this.stateManager = new GameStateManager(GameState.LOADING);
    }

    /** Inicia el bucle principal del juego */
    public void start() {
        if (running) return;
        running = true;
        lastUpdate = System.nanoTime();
        lastRenderTime = System.nanoTime();
        accumulator = 0;

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!running) return;
                tick(now);
            }
        };
        timer.start();
    }

    /** Detiene el bucle principal del juego */
    public void stop() {
        running = false;
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    /**
     * Procesa un tick: calcula el delta, lo limita contra MAX_DELTA,
     * ejecuta fixedUpdate tantas veces como sea necesario y luego renderiza.
     */
    private void tick(long now) {
        double delta = (now - lastUpdate) / 1_000_000_000.0;
        lastUpdate = now;

        if (delta > GameConfig.MAX_DELTA) {
            delta = GameConfig.MAX_DELTA;
        }

        if (stateManager.canUpdate()) {
            accumulator += delta;
            double timeStep = GameConfig.getTimeStep();

            while (accumulator >= timeStep) {
                fixedUpdate(timeStep);
                accumulator -= timeStep;
            }
        } else {
            accumulator = 0;
        }

        double renderDelta = (now - lastRenderTime) / 1_000_000_000.0;
        if (renderDelta >= GameConfig.getMinRenderInterval() && stateManager.canRender()) {
            lastRenderTime = now;
            double alpha = stateManager.canUpdate() ? accumulator / GameConfig.getTimeStep() : 0;
            render(alpha);
        }
    }

    /** Actualización de lógica con paso de tiempo fijo */
    protected abstract void fixedUpdate(double delta);

    /** Renderizado con interpolación alpha para suavizar entre ticks */
    protected abstract void render(double alpha);

    /** @return El gestor de estados del juego */
    public GameStateManager getStateManager() {
        return stateManager;
    }

    /** @return true si el bucle está en ejecución */
    public boolean isRunning() {
        return running;
    }
}
