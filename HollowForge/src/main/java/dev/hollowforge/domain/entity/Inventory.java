package dev.hollowforge.domain.entity;

import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.Blocks;

public class Inventory {
    private final ItemStack[] slots;
    private final int maxSlots;

    public Inventory(int maxSlots) {
        this.maxSlots = maxSlots;
        this.slots = new ItemStack[maxSlots];
        for (int i = 0; i < maxSlots; i++) {
            slots[i] = new ItemStack(Blocks.AIR, 0);
        }
    }

    /**
     * Añade un bloque apilandolo con stacks existentes del mismo tipo,
     * o crea un nuevo stack si es necesario.
     * Si todos los stacks están llenos y no hay slots vacíos, el bloque se pierde.
     * @return true si se añadió, false si el inventario está lleno
     */
    public boolean addItem(Block block) {
        if (block == Blocks.AIR) return false;

        for (int i = 0; i < maxSlots; i++) {
            ItemStack stack = slots[i];
            if (!stack.isEmpty() && stack.getBlock() == block && !stack.isFull()) {
                stack.setAmount(stack.getAmount() + 1);
                return true;
            }
        }

        for (int i = 0; i < maxSlots; i++) {
            if (slots[i].isEmpty()) {
                slots[i] = new ItemStack(block, 1);
                return true;
            }
        }

        return false;
    }

    /** Elimina una cantidad de un slot específico. */
    public boolean removeItem(int slot, int count) {
        if (slot < 0 || slot >= maxSlots) return false;
        ItemStack stack = slots[slot];
        if (stack.isEmpty()) return false;
        int newAmount = stack.getAmount() - count;
        if (newAmount <= 0) {
            slots[slot] = new ItemStack(Blocks.AIR, 0);
        } else {
            stack.setAmount(newAmount);
        }
        return true;
    }

    /** Elimina una unidad del primer stack encontrado del tipo indicado. */
    public boolean removeItem(Block block) {
        for (int i = 0; i < maxSlots; i++) {
            ItemStack stack = slots[i];
            if (!stack.isEmpty() && stack.getBlock() == block) {
                return removeItem(i, 1);
            }
        }
        return false;
    }

    /** Cuenta cuántos bloques de un tipo hay en total (sumando todos los stacks). */
    public int countItem(Block block) {
        int total = 0;
        for (int i = 0; i < maxSlots; i++) {
            ItemStack stack = slots[i];
            if (!stack.isEmpty() && stack.getBlock() == block) {
                total += stack.getAmount();
            }
        }
        return total;
    }

    public ItemStack getStack(int slot) {
        if (slot < 0 || slot >= maxSlots) return new ItemStack(Blocks.AIR, 0);
        return slots[slot];
    }

    public int getSlotCount() { return maxSlots; }
    public int getMaxSlots() { return maxSlots; }
}
