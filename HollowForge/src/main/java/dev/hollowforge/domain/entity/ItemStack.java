package dev.hollowforge.domain.entity;

import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.Blocks;

public class ItemStack {
    public static final int MAX_STACK = 64;

    private Block block;
    private int amount;

    public ItemStack(Block block, int amount) {
        this.block = block;
        this.amount = Math.clamp(amount, 0, MAX_STACK);
    }

    public ItemStack(Block block) {
        this(block, 1);
    }

    public Block getBlock() { return block; }
    public int getAmount() { return amount; }
    public boolean isEmpty() { return amount <= 0 || block == Blocks.AIR; }
    public boolean isFull() { return amount >= MAX_STACK; }

    public void setBlock(Block block) { this.block = block; }
    public void setAmount(int amount) { this.amount = Math.clamp(amount, 0, MAX_STACK); }
}
