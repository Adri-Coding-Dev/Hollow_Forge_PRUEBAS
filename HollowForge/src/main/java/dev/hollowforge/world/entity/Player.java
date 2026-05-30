package dev.hollowforge.world.entity;

import dev.hollowforge.domain.entity.Inventory;
import dev.hollowforge.domain.entity.ItemStack;
import dev.hollowforge.domain.entity.PlayerStats;
import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.BlockRegistry;
import dev.hollowforge.world.block.Blocks;
import dev.hollowforge.world.chunk.ChunkManager;

/**
 * Representa al jugador en el mundo del juego.
 * Maneja la posición, velocidad, físicas (gravedad, colisiones),
 * estadísticas, inventario y la hotbar del jugador.
 */
public final class Player {

    /** Posición actual del jugador en coordenadas del mundo. */
    private double x, y;
    /** Velocidad actual del jugador en cada eje. */
    private double vx, vy;
    /** Indica si el jugador está tocando el suelo. */
    private boolean onGround;
    /** Indica si el jugador está en medio de un salto. */
    private boolean jumping;
    /** Dirección hacia la que mira el jugador. */
    private boolean facingRight;
    /** Multiplicador exponencial de gravedad durante la caída. */
    private double fallGravityMultiplier;
    /** Y más alto alcanzado durante la caída (menor Y = mayor elevación). */
    private double fallHighestY;

    /** Estadísticas del jugador (salud, etc.). */
    private final PlayerStats stats;
    /** Inventario del jugador (slots 0-8 = hotbar). */
    private final Inventory inventory;
    /** Índice del slot seleccionado en la hotbar. */
    private int selectedSlot;

    // Constantes de físicas y dimensiones
    private static final double WIDTH = 1.0;
    private static final double HEIGHT = 2.0;
    private static final double EYE_HEIGHT = 1.0;
    private static final double MOVE_SPEED = 5.0;
    private static final double JUMP_SPEED = -8.5;
    private static final double GRAVITY = 22.0;
    private static final double MAX_FALL_SPEED = 30.0;
    private static final double FRICTION = 0.85;
    private static final double COLLISION_EPSILON = 0.0001;
    private static final int HOTBAR_SIZE = 9;
    private static final int REACH = 4;

    // Constantes de caída
    private static final double FALL_GRAVITY_GROWTH_RATE = 1.5;
    private static final double MAX_GRAVITY_MULTIPLIER = 10.0;
    private static final double FALL_DAMAGE_THRESHOLD = 4.0;
    private static final int BASE_FALL_DAMAGE = 20;
    private static final double FALL_DAMAGE_EXPONENT = 2.0;

    public Player(double spawnX, double spawnY) {
        this.x = spawnX;
        this.y = spawnY;
        this.vx = 0;
        this.vy = 0;
        this.onGround = false;
        this.facingRight = true;
        this.fallGravityMultiplier = 1.0;
        this.fallHighestY = spawnY;
        this.stats = new PlayerStats(100);
        this.inventory = new Inventory(36);
        this.selectedSlot = 0;
        initHotbar();
    }

    /** Inicializa la hotbar con un stack de tierra. */
    private void initHotbar() {
        inventory.getStack(0).setBlock(Blocks.DIRT);
        inventory.getStack(0).setAmount(9);
    }

    /**
     * Actualiza la física del jugador cada frame.
     * Aplica movimiento horizontal, salto, gravedad y resuelve colisiones.
     *
     * @param delta tiempo transcurrido desde el último frame
     * @param left  indica si se presiona la tecla de movimiento izquierdo
     * @param right indica si se presiona la tecla de movimiento derecho
     * @param jump  indica si se presiona la tecla de salto
     * @param cm    gestor de chunks para detección de colisiones
     */
    public void update(double delta, boolean left, boolean right, boolean jump, ChunkManager cm) {
        boolean wasOnGround = onGround;

        // Movimiento horizontal
        if (left) {
            vx = -MOVE_SPEED;
            facingRight = false;
        } else if (right) {
            vx = MOVE_SPEED;
            facingRight = true;
        } else {
            vx *= FRICTION;
        }

        // Detener el movimiento mínimo por fricción
        if (Math.abs(vx) < 0.1) vx = 0;

        // Salto solo si está en el suelo y no está ya saltando
        if (jump && onGround && !jumping) {
            vy = JUMP_SPEED;
            onGround = false;
            jumping = true;
        }
        if (!jump) {
            jumping = false;
        }

        // Gravedad exponencial durante la caída
        if (vy > 0 && !onGround) {
            fallGravityMultiplier *= (1.0 + FALL_GRAVITY_GROWTH_RATE * delta);
            if (fallGravityMultiplier > MAX_GRAVITY_MULTIPLIER)
                fallGravityMultiplier = MAX_GRAVITY_MULTIPLIER;
        }

        // Aplicar gravedad con multiplicador
        vy += GRAVITY * fallGravityMultiplier * delta;
        if (vy > MAX_FALL_SPEED) vy = MAX_FALL_SPEED;

        // Mover y resolver colisiones en X e Y
        x += vx * delta;
        resolveCollisionX(cm);

        y += vy * delta;
        resolveCollisionY(cm);

        // Detectar inicio de caída (salir del suelo)
        if (wasOnGround && !onGround) {
            fallHighestY = y;
        }

        // Tracking de punto más alto y multiplicador de gravedad
        if (!onGround) {
            if (y < fallHighestY) {
                fallHighestY = y;
            }
        } else {
            fallGravityMultiplier = 1.0;
        }

        // Daño por caída al aterrizar
        if (!wasOnGround && onGround) {
            double fallDistance = y - fallHighestY;
            if (fallDistance >= FALL_DAMAGE_THRESHOLD) {
                int damage = (int) (BASE_FALL_DAMAGE * Math.pow(FALL_DAMAGE_EXPONENT, fallDistance - FALL_DAMAGE_THRESHOLD));
                stats.takeDamage(damage);
            }
        }
    }

    /** Resuelve colisiones horizontales contra bloques sólidos. */
    private void resolveCollisionX(ChunkManager cm) {
        if (vx == 0) return;

        double left = getLeft();
        double right = getRight();
        double top = getTop();
        double bottom = getBottom();

        int minBX = floorToBlock(left);
        int maxBX = floorToBlock(right - COLLISION_EPSILON);
        int minBY = floorToBlock(top);
        int maxBY = floorToBlock(bottom - COLLISION_EPSILON);

        for (int by = minBY; by <= maxBY; by++) {
            for (int bx = minBX; bx <= maxBX; bx++) {
                Block block = cm.getBlockAt(bx, by);
                if (block.isSolid()) {
                    if (vx > 0) {
                        x = bx - WIDTH / 2;
                        vx = 0;
                    } else if (vx < 0) {
                        x = bx + 1 + WIDTH / 2;
                        vx = 0;
                    }
                    return;
                }
            }
        }
    }

    /** Resuelve colisiones verticales contra bloques sólidos y detecta si está en el suelo. */
    private void resolveCollisionY(ChunkManager cm) {
        double left = getLeft();
        double right = getRight();
        double top = getTop();
        double bottom = getBottom();

        int minBX = floorToBlock(left);
        int maxBX = floorToBlock(right - COLLISION_EPSILON);
        int minBY = floorToBlock(top);
        int maxBY = floorToBlock(bottom - COLLISION_EPSILON);

        for (int by = minBY; by <= maxBY; by++) {
            for (int bx = minBX; bx <= maxBX; bx++) {
                Block block = cm.getBlockAt(bx, by);
                if (block.isSolid()) {
                    if (vy > 0) {
                        y = by;
                        vy = 0;
                        onGround = true;
                    } else if (vy < 0) {
                        y = by + 1 + HEIGHT;
                        vy = 0;
                    }
                    return;
                }
            }
        }

        // Si no hay colisión y la velocidad vertical es >= 0, no está en el suelo
        if (vy >= 0) {
            onGround = false;
        }
    }

    // Métodos de límites de la caja de colisión
    public double getLeft() {
        return x - WIDTH / 2;
    }

    public double getRight() {
        return x + WIDTH / 2;
    }

    public double getTop() {
        return y - HEIGHT;
    }

    public double getBottom() {
        return y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getVx() {
        return vx;
    }

    public double getVy() {
        return vy;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public PlayerStats getStats() {
        return stats;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public double getWidth() {
        return WIDTH;
    }

    public double getHeight() {
        return HEIGHT;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    /** @return coordenada Y de los ojos del jugador (para la línea de mira) */
    public double getEyeY() {
        return y - EYE_HEIGHT;
    }

    /** @return coordenada X del bloque objetivo según la dirección del jugador */
    public int getTargetBlockX() {
        int px = (int) Math.floor(x);
        return facingRight ? px + 1 : px - 1;
    }

    /** @return coordenada Y del bloque objetivo a la altura de los ojos */
    public int getTargetBlockY() {
        return (int) Math.floor(getEyeY());
    }

    /** @return el bloque seleccionado en la hotbar (slot del inventario) */
    public Block getSelectedBlock() {
        ItemStack stack = inventory.getStack(selectedSlot);
        return stack.isEmpty() ? Blocks.AIR : stack.getBlock();
    }

    /** Establece el slot seleccionado de la hotbar. */
    public void setSelectedSlot(int slot) {
        if (slot >= 0 && slot < HOTBAR_SIZE) {
            this.selectedSlot = slot;
        }
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    /** Devuelve los stacks de la hotbar (primeros 9 slots del inventario). */
    public ItemStack[] getHotbarStacks() {
        ItemStack[] stacks = new ItemStack[HOTBAR_SIZE];
        for (int i = 0; i < HOTBAR_SIZE; i++) {
            stacks[i] = inventory.getStack(i);
        }
        return stacks;
    }

    public int getHotbarSize() {
        return HOTBAR_SIZE;
    }

    /**
     * Añade un bloque al inventario con apilamiento automático.
     *
     * @param block bloque a añadir
     * @return true si se pudo añadir
     */
    public boolean addToHotbar(Block block) {
        return inventory.addItem(block);
    }

    /**
     * Elimina una unidad del bloque seleccionado en la hotbar.
     * Si el stack llega a 0, el slot se vacía.
     */
    public boolean removeFromSelected() {
        return inventory.removeItem(selectedSlot, 1);
    }

    /** @return true si hay al menos un bloque del tipo indicado en el inventario */
    public boolean hotbarHas(Block block) {
        return inventory.countItem(block) > 0;
    }

    /** Convierte un valor double a coordenada de bloque (truncamiento hacia abajo). */
    private static int floorToBlock(double value) {
        return (int) Math.floor(value);
    }
}
