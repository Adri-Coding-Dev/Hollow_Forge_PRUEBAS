package dev.hollowforge.world.crafting;

import dev.hollowforge.domain.entity.ItemStack;
import dev.hollowforge.world.block.Blocks;

public class CraftingGrid {

    private final ItemStack[][] slots;

    public CraftingGrid() {
        this.slots = new ItemStack[3][3];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                slots[r][c] = new ItemStack(Blocks.AIR, 0);
            }
        }
    }

    public ItemStack getSlot(int row, int col) {
        if (row < 0 || row > 2 || col < 0 || col > 2) return null;
        return slots[row][col];
    }

    public void setSlot(int row, int col, ItemStack stack) {
        if (row < 0 || row > 2 || col < 0 || col > 2) return;
        slots[row][col] = (stack != null) ? stack : new ItemStack(Blocks.AIR, 0);
    }

    public ItemStack[][] getSlots() {
        return slots;
    }

    public boolean isEmpty() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (slots[r][c] != null && !slots[r][c].isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    public void clear() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                slots[r][c] = new ItemStack(Blocks.AIR, 0);
            }
        }
    }
}
