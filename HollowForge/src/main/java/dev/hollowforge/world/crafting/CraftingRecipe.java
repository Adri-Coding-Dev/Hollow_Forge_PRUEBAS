package dev.hollowforge.world.crafting;

import dev.hollowforge.domain.entity.ItemStack;
import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.Blocks;

public class CraftingRecipe {

    private final Block[] pattern;
    private final Block result;
    private final int count;

    public CraftingRecipe(Block[] pattern, Block result, int count) {
        this.pattern = pattern;
        this.result = result;
        this.count = count;
    }

    public Block getResult() {
        return result;
    }

    public int getCount() {
        return count;
    }

    public boolean matches(ItemStack[][] grid) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                ItemStack slot = grid[r][c];
                boolean slotEmpty = (slot == null || slot.isEmpty());
                Block slotBlock = slotEmpty ? Blocks.AIR : slot.getBlock();

                Block expected = pattern[r * 3 + c];
                if (expected == null) {
                    if (!slotEmpty) return false;
                } else {
                    if (slotEmpty || slotBlock != expected) return false;
                }
            }
        }
        return true;
    }

    public void consume(ItemStack[][] grid) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Block expected = pattern[r * 3 + c];
                if (expected != null) {
                    ItemStack slot = grid[r][c];
                    if (slot != null && !slot.isEmpty()) {
                        int amount = slot.getAmount() - 1;
                        if (amount <= 0) {
                            grid[r][c] = new ItemStack(Blocks.AIR, 0);
                        } else {
                            slot.setAmount(amount);
                        }
                    }
                }
            }
        }
    }
}
