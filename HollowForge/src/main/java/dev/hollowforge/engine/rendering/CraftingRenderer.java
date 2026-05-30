package dev.hollowforge.engine.rendering;

import dev.hollowforge.domain.entity.ItemStack;
import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.Blocks;
import dev.hollowforge.world.crafting.CraftingGrid;
import dev.hollowforge.world.crafting.CraftingRecipe;
import dev.hollowforge.world.entity.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class CraftingRenderer {

    private static final double SLOT = 48;
    private static final double GAP = 6;
    private static final int BANK_COLS = 5;
    private static final int BANK_ROWS = 4;
    private static final double PANEL_W = 440;
    private static final double PANEL_H = 500;
    private static final double INSET = 4;

    private static final Color PANEL_BG = Color.rgb(30, 30, 40, 0.92);
    private static final Color PANEL_BORDER = Color.rgb(100, 100, 120);
    private static final Color SLOT_BG = Color.rgb(60, 60, 70);
    private static final Color SLOT_BORDER = Color.rgb(100, 100, 110);
    private static final Color RESULT_SLOT_BG = Color.rgb(50, 50, 65);
    private static final Color RESULT_BORDER = Color.rgb(150, 150, 60);
    private static final Color HIGHLIGHT = Color.rgb(255, 255, 200, 0.3);
    private static final Color TITLE_COLOR = Color.WHITE;
    private static final Font FONT_TITLE = Font.font("Monospace", 20);
    private static final Font FONT_AMOUNT = Font.font("Monospace", 14);
    private static final Font FONT_SMALL = Font.font("Monospace", 11);

    private final BlockTextureCache textureCache;

    private double panelX, panelY;
    private double gridX, gridY;
    private double resultX, resultY;
    private double bankX, bankY;

    public CraftingRenderer(BlockTextureCache textureCache) {
        this.textureCache = textureCache;
    }

    public void render(GraphicsContext gc, double vw, double vh,
                       Player player, CraftingGrid grid,
                       CraftingRecipe match, Block cursorBlock, int cursorAmount) {
        double cx = vw / 2;
        double cy = vh / 2;

        double gridW = 3 * SLOT + 2 * GAP;
        double bankW = BANK_COLS * SLOT + (BANK_COLS - 1) * GAP;

        gridX = cx - gridW / 2;
        gridY = cy - PANEL_H / 2 + 60;
        resultX = gridX + gridW + 28;
        resultY = gridY + SLOT + GAP / 2;
        bankX = cx - bankW / 2;
        bankY = gridY + gridW + 50;
        panelX = cx - PANEL_W / 2;
        panelY = cy - PANEL_H / 2;

        drawPanel(gc, vw, vh);
        drawTitle(gc, "Crafting", cx);
        drawGrid(gc, grid);
        drawResultSlot(gc, match);
        drawBank(gc, player);

        if (cursorBlock != null && cursorBlock != Blocks.AIR) {
            drawCursorItem(gc, cursorBlock, cursorAmount, vw, vh);
        }
    }

    private void drawPanel(GraphicsContext gc, double vw, double vh) {
        gc.setFill(PANEL_BG);
        gc.fillRoundRect(panelX, panelY, PANEL_W, PANEL_H, 12, 12);
        gc.setStroke(PANEL_BORDER);
        gc.setLineWidth(2);
        gc.strokeRoundRect(panelX, panelY, PANEL_W, PANEL_H, 12, 12);
    }

    private void drawTitle(GraphicsContext gc, String title, double cx) {
        gc.setFont(FONT_TITLE);
        gc.setFill(TITLE_COLOR);
        gc.fillText(title, cx - 40, panelY + 32);
    }

    private void drawGrid(GraphicsContext gc, CraftingGrid grid) {
        ItemStack[][] slots = grid.getSlots();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                double sx = gridX + c * (SLOT + GAP);
                double sy = gridY + r * (SLOT + GAP);
                drawSlot(gc, sx, sy, slots[r][c], false);
            }
        }
    }

    private void drawResultSlot(GraphicsContext gc, CraftingRecipe match) {
        gc.setFill(RESULT_SLOT_BG);
        gc.fillRect(resultX, resultY, SLOT, SLOT);

        if (match != null) {
            Image tex = textureCache.getTexture(match.getResult());
            if (tex != null) {
                gc.drawImage(tex, resultX + INSET, resultY + INSET, SLOT - INSET * 2, SLOT - INSET * 2);
            } else {
                gc.setFill(textureCache.getFallbackColor(match.getResult()));
                gc.fillRect(resultX + INSET, resultY + INSET, SLOT - INSET * 2, SLOT - INSET * 2);
            }
            gc.setFill(Color.WHITE);
            gc.setFont(FONT_AMOUNT);
            gc.fillText("x" + match.getCount(), resultX + 5, resultY + SLOT - 7);

            gc.setStroke(RESULT_BORDER);
            gc.setLineWidth(2);
            gc.strokeRect(resultX, resultY, SLOT, SLOT);
        } else {
            gc.setStroke(SLOT_BORDER);
            gc.setLineWidth(2);
            gc.strokeRect(resultX, resultY, SLOT, SLOT);
        }

        gc.setFont(FONT_SMALL);
        gc.setFill(Color.LIGHTGRAY);
        gc.fillText("Result", resultX - 2, resultY + SLOT + 16);
    }

    private void drawBank(GraphicsContext gc, Player player) {
        for (int i = 0; i < BANK_ROWS * BANK_COLS; i++) {
            int col = i % BANK_COLS;
            int row = i / BANK_COLS;
            double sx = bankX + col * (SLOT + GAP);
            double sy = bankY + row * (SLOT + GAP);

            ItemStack stack = player.getInventory().getStack(i);
            drawSlot(gc, sx, sy, stack, true);
        }
    }

    private void drawSlot(GraphicsContext gc, double sx, double sy, ItemStack stack, boolean showAmount) {
        gc.setFill(SLOT_BG);
        gc.fillRect(sx, sy, SLOT, SLOT);

        if (stack != null && !stack.isEmpty()) {
            Block block = stack.getBlock();
            Image tex = textureCache.getTexture(block);
            if (tex != null) {
                gc.drawImage(tex, sx + INSET, sy + INSET, SLOT - INSET * 2, SLOT - INSET * 2);
            } else {
                gc.setFill(textureCache.getFallbackColor(block));
                gc.fillRect(sx + INSET, sy + INSET, SLOT - INSET * 2, SLOT - INSET * 2);
            }

            if (showAmount && stack.getAmount() > 1) {
                gc.setFill(Color.WHITE);
                gc.setFont(FONT_AMOUNT);
                gc.fillText(String.valueOf(stack.getAmount()), sx + 5, sy + SLOT - 7);
            }
        }

        gc.setStroke(SLOT_BORDER);
        gc.setLineWidth(1.5);
        gc.strokeRect(sx, sy, SLOT, SLOT);
    }

    private void drawCursorItem(GraphicsContext gc, Block block, int amount, double vw, double vh) {
        double mx = vw / 2 + 20;
        double my = vh / 2 + 20;

        Image tex = textureCache.getTexture(block);
        if (tex != null) {
            gc.drawImage(tex, mx, my, SLOT - INSET * 2, SLOT - INSET * 2);
        } else {
            gc.setFill(textureCache.getFallbackColor(block));
            gc.fillRect(mx, my, SLOT - INSET * 2, SLOT - INSET * 2);
        }
    }

    public HitResult hitTest(double mx, double my) {
        if (resultX > 0 && resultY > 0) {
            if (mx >= resultX && mx < resultX + SLOT && my >= resultY && my < resultY + SLOT) {
                return new HitResult(HitType.RESULT, 0, 0, 0);
            }
        }

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                double sx = gridX + c * (SLOT + GAP);
                double sy = gridY + r * (SLOT + GAP);
                if (mx >= sx && mx < sx + SLOT && my >= sy && my < sy + SLOT) {
                    return new HitResult(HitType.GRID, 0, r, c);
                }
            }
        }

        for (int i = 0; i < BANK_ROWS * BANK_COLS; i++) {
            int col = i % BANK_COLS;
            int row = i / BANK_COLS;
            double sx = bankX + col * (SLOT + GAP);
            double sy = bankY + row * (SLOT + GAP);
            if (mx >= sx && mx < sx + SLOT && my >= sy && my < sy + SLOT) {
                return new HitResult(HitType.BANK, i, 0, 0);
            }
        }

        return null;
    }

    public enum HitType { BANK, GRID, RESULT }

    public record HitResult(HitType type, int index, int row, int col) {}

    public boolean isInsidePanel(double mx, double my) {
        return mx >= panelX && mx < panelX + PANEL_W && my >= panelY && my < panelY + PANEL_H;
    }
}
