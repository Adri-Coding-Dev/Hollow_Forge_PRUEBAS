package dev.hollowforge.engine.game;

import dev.hollowforge.engine.audio.AudioManager;
import dev.hollowforge.engine.config.AppConstants;
import dev.hollowforge.engine.core.GameLoop;
import dev.hollowforge.engine.core.GameState;
import dev.hollowforge.engine.navigation.FxmlScene;
import dev.hollowforge.engine.rendering.BlockTextureCache;
import dev.hollowforge.engine.rendering.Camera;
import dev.hollowforge.engine.rendering.CraftingRenderer;
import dev.hollowforge.engine.rendering.WorldRenderer;
import dev.hollowforge.world.crafting.CraftingGrid;
import dev.hollowforge.world.crafting.CraftingRecipe;
import dev.hollowforge.world.crafting.CraftingSystem;
import dev.hollowforge.presentation.fxml.GameViewController;
import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.BlockRegistry;
import dev.hollowforge.world.block.Blocks;
import dev.hollowforge.world.chunk.ChunkManager;
import dev.hollowforge.world.entity.Player;
import dev.hollowforge.world.generation.WorldGenerator;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.Set;

/**
 * Controlador principal de la partida. Extiende GameLoop y orquesta la lógica
 * de juego: entrada del teclado/ratón, física del jugador, minado y colocación
 * de bloques, actualización de chunks y renderizado del mundo.
 */
public class GameController extends GameLoop {
    /** Controlador de la vista FXML de la partida */
    private final GameViewController viewController;
    /** Gestor de audio para reproducir música y efectos */
    private final AudioManager audioManager;
    /** Ventana principal de la aplicación */
    private final Stage primaryStage;
    /** Acción a ejecutar al volver al menú principal */
    private final Runnable onReturnToMenu;
    /** Gestor de chunks del mundo */
    private final ChunkManager chunkManager;
    /** Generador procedural del mundo */
    private final WorldGenerator worldGenerator;
    /** Renderizador del mundo 2D */
    private final WorldRenderer worldRenderer;
    /** Cámara que sigue al jugador */
    private final Camera camera;
    /** Entidad del jugador */
    private final Player player;
    /** Conjunto de teclas actualmente presionadas */
    private final Set<KeyCode> pressedKeys;

    // -- Variables para el contador de FPS --
    private long lastFpsTime = 0;
    private int frameCount = 0;
    private int currentFps = 0;

    // -- Variables para el sistema de minado --
    /** Indica si el jugador está minando actualmente */
    private boolean mining;
    /** Temporizador acumulado del minado actual */
    private double miningTimer;
    /** Coordenada X del bloque objetivo */
    private int targetBlockX;
    /** Coordenada Y del bloque objetivo */
    private int targetBlockY;
    /** Bloque que se está minando */
    private Block targetBlock;
    /** Progreso del minado (0.0 a 1.0) */
    private float miningProgress;
    /** Coordenada X del bloque objetivo anterior */
    private int prevTargetBlockX;
    /** Coordenada Y del bloque objetivo anterior */
    private int prevTargetBlockY;

    // -- Variables de puntería y cursor --
    /** Posición X del ratón en pantalla */
    private double mouseScreenX;
    /** Posición Y del ratón en pantalla */
    private double mouseScreenY;
    /** Dirección X normalizada de la mira */
    private double aimDirX;
    /** Dirección Y normalizada de la mira */
    private double aimDirY;
    /** Coordenada X del cursor en el mundo */
    private double cursorWorldX;
    /** Coordenada Y del cursor en el mundo */
    private double cursorWorldY;

    // -- Variables del sistema de crafteo --
    /** Indica si el menú de crafteo está abierto */
    private boolean craftingOpen;
    /** Grid de crafteo de 3x3 */
    private final CraftingGrid craftingGrid;
    /** Sistema de recetas */
    private final CraftingSystem craftingSystem;
    /** Renderizador del menú de crafteo */
    private final CraftingRenderer craftingRenderer;
    /** Bloque actualmente "en el cursor" del ratón */
    private Block cursorBlock;
    /** Cantidad del bloque en el cursor */
    private int cursorAmount;
    /** Receta actualmente coincidente con el grid */
    private CraftingRecipe currentMatch;

    /** Distancia máxima de alcance para interactuar con bloques */
    private static final int REACH = 6;
    /** Oscuridad de la cueva (0.0 = cielo, 1.0 = cueva total) */
    private float caveDarkness;

    /** Construye el controlador e inicializa el mundo, jugador, cámara y renderizador */
    public GameController(AudioManager audioManager, Stage primaryStage, Runnable onReturnToMenu) {
        this.audioManager = audioManager;
        this.primaryStage = primaryStage;
        this.onReturnToMenu = onReturnToMenu;
        this.pressedKeys = new HashSet<>();

        this.worldGenerator = new WorldGenerator(System.currentTimeMillis());
        this.chunkManager = new ChunkManager();
        chunkManager.setGenerator(worldGenerator);

        int spawnX = 0;
        int surfaceY = worldGenerator.getSurfaceY(spawnX);
        this.player = new Player(spawnX, surfaceY + 0.5);

        this.camera = new Camera();
        BlockTextureCache textureCache = new BlockTextureCache();
        this.worldRenderer = new WorldRenderer(camera, textureCache);

        this.craftingGrid = new CraftingGrid();
        this.craftingSystem = new CraftingSystem();
        this.craftingRenderer = new CraftingRenderer(textureCache);
        this.craftingOpen = false;
        this.cursorBlock = null;
        this.cursorAmount = 0;
        this.currentMatch = null;

        FxmlScene fxml = new FxmlScene("/fxml/game-view.fxml");
        this.viewController = fxml.getController();
        viewController.buildPauseMenu(audioManager, this::resumeGame, this::returnToMenu, primaryStage::close, primaryStage);

        audioManager.switchMusic(AppConstants.MUSIC_GAME, 500, 500);

        viewController.getGameCanvas().setFocusTraversable(true);

        this.mining = false;
        this.miningTimer = 0;
        this.targetBlock = Blocks.AIR;
        this.miningProgress = 0;
        this.prevTargetBlockX = Integer.MIN_VALUE;
        this.prevTargetBlockY = Integer.MIN_VALUE;
        this.mouseScreenX = 0;
        this.mouseScreenY = 0;
        this.aimDirX = 1;
        this.aimDirY = 0;

        getStateManager().transitionTo(GameState.IN_GAME);
    }

    /** Detiene el bucle y vuelve al menú principal */
    private void returnToMenu() {
        stop();
        viewController.hidePauseMenu();
        onReturnToMenu.run();
    }

    /** Reanuda la partida desde el menú de pausa */
    private void resumeGame() {
        getStateManager().transitionTo(GameState.IN_GAME);
        viewController.hidePauseMenu();
    }

    /** Configura los manejadores de teclado sobre la escena */
    public void setupKeyboard(Scene scene) {
        scene.setOnKeyPressed(event -> {
            pressedKeys.add(event.getCode());
            switch (event.getCode()) {
                case ESCAPE -> {
                    if (craftingOpen) {
                        closeCrafting();
                    } else {
                        togglePause();
                    }
                }
                case E -> toggleCrafting();
                // Teclas numéricas 1-9 para seleccionar slot de la hotbar
                case DIGIT1 -> player.setSelectedSlot(0);
                case DIGIT2 -> player.setSelectedSlot(1);
                case DIGIT3 -> player.setSelectedSlot(2);
                case DIGIT4 -> player.setSelectedSlot(3);
                case DIGIT5 -> player.setSelectedSlot(4);
                case DIGIT6 -> player.setSelectedSlot(5);
                case DIGIT7 -> player.setSelectedSlot(6);
                case DIGIT8 -> player.setSelectedSlot(7);
                case DIGIT9 -> player.setSelectedSlot(8);
                default -> {}
            }
        });

        scene.setOnKeyReleased(event -> pressedKeys.remove(event.getCode()));
    }

    /** Configura los manejadores de ratón sobre la escena */
    public void setupMouse(Scene scene) {
        scene.setOnMouseMoved(this::updateMousePos);
        scene.setOnMouseDragged(this::updateMousePos);

        scene.setOnMousePressed(event -> {
            if (craftingOpen) {
                handleCraftingClick(event);
                return;
            }
            if (event.getButton() == MouseButton.PRIMARY) {
                mining = true;
                miningTimer = 0;
                miningProgress = 0;
                prevTargetBlockX = targetBlockX;
                prevTargetBlockY = targetBlockY;
            } else if (event.getButton() == MouseButton.SECONDARY) {
                placeBlock();
            }
        });

        scene.setOnMouseReleased(event -> {
            if (craftingOpen) return;
            if (event.getButton() == MouseButton.PRIMARY) {
                mining = false;
                miningTimer = 0;
                miningProgress = 0;
                targetBlock = Blocks.AIR;
            }
        });

        // Rueda del ratón para cambiar de slot
        scene.setOnScroll(event -> {
            int current = player.getSelectedSlot();
            double delta = event.getDeltaY();
            if (delta > 0) {
                player.setSelectedSlot(current == 0 ? player.getHotbarSize() - 1 : current - 1);
            } else if (delta < 0) {
                player.setSelectedSlot(current == player.getHotbarSize() - 1 ? 0 : current + 1);
            }
        });
    }

    /** Actualiza las coordenadas del ratón en pantalla */
    private void updateMousePos(MouseEvent event) {
        mouseScreenX = event.getX();
        mouseScreenY = event.getY();
    }

    /** Alterna entre el estado de juego y el menú de pausa */
    private void togglePause() {
        if (getStateManager().getCurrentState() == GameState.IN_GAME) {
            getStateManager().transitionTo(GameState.PAUSE);
            viewController.togglePauseMenu();
        } else if (getStateManager().getCurrentState() == GameState.PAUSE) {
            resumeGame();
        }
    }

    /** Calcula la dirección de la mira desde el jugador hacia el cursor */
    private void updateAim() {
        double wmx = camera.screenToWorldX(mouseScreenX);
        double wmy = camera.screenToWorldY(mouseScreenY);
        cursorWorldX = wmx;
        cursorWorldY = wmy;

        double dx = wmx - player.getX();
        double dy = wmy - player.getEyeY();
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len > 0.001) {
            aimDirX = dx / len;
            aimDirY = dy / len;
        }
    }

    /**
     * Realiza un raycast desde el jugador en la dirección de la mira para
     * encontrar el primer bloque sólido dentro del alcance.
     */
    private void updateTarget() {
        updateAim();

        double px = player.getX();
        double py = player.getEyeY();
        targetBlock = Blocks.AIR;

        for (int i = 1; i <= REACH; i++) {
            double step = i * 0.5;
            int bx = (int) Math.floor(px + aimDirX * step);
            int by = (int) Math.floor(py + aimDirY * step);

            if (bx == (int) Math.floor(px) && by == (int) Math.floor(py)) continue;

            int cx = Math.floorDiv(bx, chunkManager.getChunkSize());
            int cy = Math.floorDiv(by, chunkManager.getChunkSize());
            var chunk = chunkManager.getChunkIfLoaded(cx, cy);
            if (chunk == null) break;

            short id = chunk.getBlockId(
                    Math.floorMod(bx, chunkManager.getChunkSize()),
                    Math.floorMod(by, chunkManager.getChunkSize())
            );
            Block block = BlockRegistry.getInstance().byId(id);
            if (block != Blocks.AIR) {
                targetBlockX = bx;
                targetBlockY = by;
                targetBlock = block;
                break;
            }
        }
    }

    /** Elimina el bloque objetivo del mundo y lo añade al inventario. */
    private void mineBlock() {
        if (targetBlock == Blocks.AIR) return;

        int lx = Math.floorMod(targetBlockX, chunkManager.getChunkSize());
        int ly = Math.floorMod(targetBlockY, chunkManager.getChunkSize());
        int cx = Math.floorDiv(targetBlockX, chunkManager.getChunkSize());
        int cy = Math.floorDiv(targetBlockY, chunkManager.getChunkSize());

        var chunk = chunkManager.getChunkIfLoaded(cx, cy);
        if (chunk != null) {
            chunk.setBlockId(lx, ly, (short) 0);
            player.addToHotbar(targetBlock);
        }
    }

    /**
     * Coloca un bloque seleccionado en la posición adyacente al bloque
     * sólido que el jugador está mirando.
     */
    private void placeBlock() {
        updateAim();

        double px = player.getX();
        double py = player.getEyeY();

        int placeX = 0, placeY = 0;
        boolean found = false;

        for (int i = 1; i <= REACH; i++) {
            double step = i * 0.5;
            int bx = (int) Math.floor(px + aimDirX * step);
            int by = (int) Math.floor(py + aimDirY * step);

            if (bx == (int) Math.floor(px) && by == (int) Math.floor(py)) continue;

            int cx = Math.floorDiv(bx, chunkManager.getChunkSize());
            int cy = Math.floorDiv(by, chunkManager.getChunkSize());
            var chunk = chunkManager.getChunkIfLoaded(cx, cy);
            if (chunk == null) break;

            short id = chunk.getBlockId(
                    Math.floorMod(bx, chunkManager.getChunkSize()),
                    Math.floorMod(by, chunkManager.getChunkSize())
            );
            if (id != 0) {
                int prevStep = i - 1;
                double prevDist = prevStep * 0.5;
                placeX = (int) Math.floor(px + aimDirX * prevDist);
                placeY = (int) Math.floor(py + aimDirY * prevDist);
                found = true;
                break;
            }
        }

        if (!found) return;
        if (placeX == (int) Math.floor(px) && placeY == (int) Math.floor(py)) return;

        Block selected = player.getSelectedBlock();
        if (selected == Blocks.AIR || selected == null || !selected.isPlaceable()) return;

        int lx = Math.floorMod(placeX, chunkManager.getChunkSize());
        int ly = Math.floorMod(placeY, chunkManager.getChunkSize());
        int cx = Math.floorDiv(placeX, chunkManager.getChunkSize());
        int cy = Math.floorDiv(placeY, chunkManager.getChunkSize());

        var chunk = chunkManager.getChunkIfLoaded(cx, cy);
        if (chunk != null && chunk.getBlockId(lx, ly) == 0) {
            chunk.setBlockId(lx, ly, (short) BlockRegistry.getInstance().getId(selected));
            player.removeFromSelected();
        }
    }

    // ======================== CRAFTING ========================

    private void toggleCrafting() {
        if (craftingOpen) {
            closeCrafting();
        } else {
            craftingOpen = true;
            currentMatch = craftingSystem.findMatch(craftingGrid.getSlots());
        }
    }

    private void closeCrafting() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                var slot = craftingGrid.getSlot(r, c);
                if (slot != null && !slot.isEmpty()) {
                    for (int i = 0; i < slot.getAmount(); i++) {
                        player.getInventory().addItem(slot.getBlock());
                    }
                }
            }
        }
        craftingGrid.clear();
        craftingOpen = false;
        cursorBlock = null;
        cursorAmount = 0;
        currentMatch = null;
    }

    private void handleCraftingClick(MouseEvent event) {
        var hit = craftingRenderer.hitTest(mouseScreenX, mouseScreenY);
        if (hit == null) return;

        if (event.getButton() == MouseButton.PRIMARY) {
            switch (hit.type()) {
                case BANK -> handleBankClick(hit);
                case GRID -> handleGridClick(hit);
                case RESULT -> handleCraftResult();
            }
        } else if (event.getButton() == MouseButton.SECONDARY) {
            if (hit.type() == CraftingRenderer.HitType.GRID) {
                returnGridItem(hit);
            } else if (hit.type() == CraftingRenderer.HitType.BANK) {
                returnBankItem(hit);
            }
        }
    }

    private void handleBankClick(CraftingRenderer.HitResult hit) {
        int idx = hit.index();
        var stack = player.getInventory().getStack(idx);

        if (cursorBlock != null && cursorBlock != Blocks.AIR) {
            if (stack.isEmpty()) {
                stack.setBlock(cursorBlock);
                stack.setAmount(1);
                decrementCursor();
            } else if (stack.getBlock() == cursorBlock
                    && stack.getAmount() < dev.hollowforge.domain.entity.ItemStack.MAX_STACK) {
                stack.setAmount(stack.getAmount() + 1);
                decrementCursor();
            } else {
                Block tmpBlock = stack.getBlock();
                int tmpAmount = stack.getAmount();
                stack.setBlock(cursorBlock);
                stack.setAmount(1);
                cursorBlock = tmpBlock;
                cursorAmount = tmpAmount;
            }
        } else {
            if (!stack.isEmpty()) {
                cursorBlock = stack.getBlock();
                cursorAmount = 1;
                int newAmt = stack.getAmount() - 1;
                if (newAmt <= 0) {
                    stack.setBlock(Blocks.AIR);
                    stack.setAmount(0);
                } else {
                    stack.setAmount(newAmt);
                }
            }
        }
    }

    private void handleGridClick(CraftingRenderer.HitResult hit) {
        int r = hit.row();
        int c = hit.col();
        var slot = craftingGrid.getSlot(r, c);

        if (cursorBlock != null && cursorBlock != Blocks.AIR) {
            if (slot.isEmpty()) {
                craftingGrid.setSlot(r, c, new dev.hollowforge.domain.entity.ItemStack(cursorBlock, 1));
                decrementCursor();
            } else if (slot.getBlock() == cursorBlock
                    && slot.getAmount() < dev.hollowforge.domain.entity.ItemStack.MAX_STACK) {
                slot.setAmount(slot.getAmount() + 1);
                decrementCursor();
            } else {
                Block tmpBlock = slot.getBlock();
                int tmpAmount = slot.getAmount();
                slot.setBlock(cursorBlock);
                slot.setAmount(1);
                cursorBlock = tmpBlock;
                cursorAmount = tmpAmount;
            }
        } else {
            if (!slot.isEmpty()) {
                cursorBlock = slot.getBlock();
                cursorAmount = 1;
                int newAmt = slot.getAmount() - 1;
                if (newAmt <= 0) {
                    craftingGrid.setSlot(r, c, new dev.hollowforge.domain.entity.ItemStack(Blocks.AIR, 0));
                } else {
                    slot.setAmount(newAmt);
                }
            }
        }

        currentMatch = craftingSystem.findMatch(craftingGrid.getSlots());
    }

    private void returnGridItem(CraftingRenderer.HitResult hit) {
        int r = hit.row();
        int c = hit.col();
        var slot = craftingGrid.getSlot(r, c);
        if (slot == null || slot.isEmpty()) return;

        if (cursorBlock != null && cursorBlock != Blocks.AIR) {
            Block tmpBlock = slot.getBlock();
            int tmpAmount = slot.getAmount();
            slot.setBlock(cursorBlock);
            slot.setAmount(cursorAmount);
            cursorBlock = tmpBlock;
            cursorAmount = tmpAmount;
        } else {
            cursorBlock = slot.getBlock();
            cursorAmount = slot.getAmount();
            craftingGrid.setSlot(r, c, new dev.hollowforge.domain.entity.ItemStack(Blocks.AIR, 0));
        }

        currentMatch = craftingSystem.findMatch(craftingGrid.getSlots());
    }

    private void returnBankItem(CraftingRenderer.HitResult hit) {
        if (cursorBlock == null || cursorBlock == Blocks.AIR) return;
        int idx = hit.index();
        var stack = player.getInventory().getStack(idx);

        if (stack.isEmpty()) {
            stack.setBlock(cursorBlock);
            stack.setAmount(cursorAmount);
            cursorBlock = null;
            cursorAmount = 0;
        } else if (stack.getBlock() == cursorBlock
                && stack.getAmount() + cursorAmount <= dev.hollowforge.domain.entity.ItemStack.MAX_STACK) {
            stack.setAmount(stack.getAmount() + cursorAmount);
            cursorBlock = null;
            cursorAmount = 0;
        }
    }

    private void handleCraftResult() {
        if (currentMatch == null) return;

        Block resultBlock = currentMatch.getResult();
        int resultCount = currentMatch.getCount();

        int canFit = 0;
        var inv = player.getInventory();
        for (int i = 0; i < 36; i++) {
            var s = inv.getStack(i);
            if (s.isEmpty()) {
                canFit += dev.hollowforge.domain.entity.ItemStack.MAX_STACK;
            } else if (s.getBlock() == resultBlock) {
                canFit += dev.hollowforge.domain.entity.ItemStack.MAX_STACK - s.getAmount();
            }
            if (canFit >= resultCount) break;
        }
        if (canFit < resultCount) return;

        currentMatch.consume(craftingGrid.getSlots());

        for (int i = 0; i < resultCount; i++) {
            inv.addItem(resultBlock);
        }

        currentMatch = craftingSystem.findMatch(craftingGrid.getSlots());
    }

    private void decrementCursor() {
        cursorAmount--;
        if (cursorAmount <= 0) {
            cursorBlock = null;
            cursorAmount = 0;
        }
    }

    /** Actualización fija: entrada, física del jugador, chunks, minado */
    @Override
    protected void fixedUpdate(double delta) {
        if (craftingOpen) {
            updateTarget();
            return;
        }

        boolean left = pressedKeys.contains(KeyCode.A) || pressedKeys.contains(KeyCode.LEFT);
        boolean right = pressedKeys.contains(KeyCode.D) || pressedKeys.contains(KeyCode.RIGHT);
        boolean jump = pressedKeys.contains(KeyCode.W) || pressedKeys.contains(KeyCode.UP)
                || pressedKeys.contains(KeyCode.SPACE);

        player.update(delta, left, right, jump, chunkManager);

        camera.setPosition(player.getX(), player.getY());

        int playerChunkX = Math.floorDiv((int) player.getX(), chunkManager.getChunkSize());
        int playerChunkY = Math.floorDiv((int) player.getY(), chunkManager.getChunkSize());
        chunkManager.update(playerChunkX, playerChunkY);

        updateTarget();
        caveDarkness = checkCaveDarkness();

        if (mining && targetBlock != Blocks.AIR) {
            if (targetBlockX != prevTargetBlockX || targetBlockY != prevTargetBlockY) {
                miningTimer = 0;
                miningProgress = 0;
                prevTargetBlockX = targetBlockX;
                prevTargetBlockY = targetBlockY;
            }

            double resistance = targetBlock.getResistance();
            Block heldBlock = player.getSelectedBlock();
            double toolSpeed = 1.0;
            if (heldBlock != null && heldBlock.getMiningSpeed() > 1.0) {
                toolSpeed = heldBlock.getMiningSpeed();
                if (heldBlock.getToolLevel() < targetBlock.getToolLevel()) {
                    toolSpeed *= 0.15;
                }
            }
            double mineTime = resistance * 0.5 / toolSpeed;
            miningTimer += delta;
            miningProgress = (float) Math.min(miningTimer / mineTime, 1.0);

            if (miningTimer >= mineTime) {
                mineBlock();
                miningTimer = 0;
                miningProgress = 0;
            }
        } else if (mining && targetBlock == Blocks.AIR) {
            miningTimer = 0;
            miningProgress = 0;
        }
    }

    /**
     * Determina si el jugador está bajo tierra comparando su Y con la altura
     * de la superficie. Una vez bajo tierra, la única forma de salir del modo
     * cueva es subir por encima de la superficie.
     * @return 1.0 si está bajo tierra o en el vacío, 0.0 si está en la superficie
     */
    private float checkCaveDarkness() {
        // Vacío: debajo del mundo
        if (player.getY() >= 256) return 1.0f;

        int surfaceY = worldGenerator.getSurfaceY((int) Math.floor(player.getX()));
        // Si los pies del jugador están por debajo de la superficie → cueva
        return player.getY() > surfaceY + 0.5 ? 1.0f : 0.0f;
    }

    /** StringBuilder reutilizable para el texto informativo del HUD (evita allocaciones de String.format). */
    private final StringBuilder infoBuilder = new StringBuilder(80);
    /** Última cadena FPS para evitar recrear el string cada fotograma si no cambia. */
    private String lastFpsText = "";

    /** Renderizado del mundo, HUD, mira, bloque objetivo y FPS */
    @Override
    protected void render(double alpha) {
        GraphicsContext gc = viewController.getGameCanvas().getGraphicsContext2D();
        worldRenderer.render(gc, chunkManager, caveDarkness);

        // Solo renderizar bloque objetivo si hay uno
        if (targetBlock != Blocks.AIR && targetBlock != null) {
            worldRenderer.renderTarget(gc, targetBlockX, targetBlockY, targetBlock, miningProgress);
        }

        worldRenderer.renderAimLine(gc, player, aimDirX, aimDirY, REACH);
        frameCount++;
        long now = System.nanoTime();
        if (now - lastFpsTime > 1_000_000_000L) {
            currentFps = frameCount;
            frameCount = 0;
            lastFpsTime = now;
        }

        // Construir el texto informativo con StringBuilder (evita String.format)
        infoBuilder.setLength(0);
        infoBuilder.append("Chunks: ").append(chunkManager.getLoadedCount())
                .append("  Pos: ").append((int) player.getX())
                .append(',').append((int) player.getY())
                .append("  Seed: ").append(worldGenerator.getSeed());

        worldRenderer.renderPlayer(gc, player);
        worldRenderer.renderHUD(gc, player, infoBuilder.toString());
        worldRenderer.renderHotbar(gc, player);
        worldRenderer.renderFPS(gc, currentFps);

        if (craftingOpen) {
            double vw = gc.getCanvas().getWidth();
            double vh = gc.getCanvas().getHeight();
            craftingRenderer.render(gc, vw, vh, player, craftingGrid, currentMatch, cursorBlock, cursorAmount);
        }
    }

    public Player getPlayer() {
        return player;
    }

    public ChunkManager getChunkManager() {
        return chunkManager;
    }

    public WorldGenerator getWorldGenerator() {
        return worldGenerator;
    }

    public StackPane getView() {
        return viewController.getRoot();
    }

    /** Libera recursos y detiene el bucle al cerrar la partida */
    public void shutdown() {
        chunkManager.unloadAll();
        stop();
    }
}
