package dev.hollowforge.engine.rendering;

import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.Blocks;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

public final class TextureGenerator {

    private static final int S = 32;

    private TextureGenerator() {}

    public static Image generate(Block block) {
        return switch (block.getId()) {
            case "stick"           -> stick();
            case "crafting_table"  -> craftingTable();
            case "furnace"         -> furnace();
            case "wood_pickaxe"    -> tool(wood(), stone(), true, false, false, false);
            case "stone_pickaxe"   -> tool(stone(), darkStone(), true, false, false, false);
            case "wood_axe"        -> tool(wood(), wood(), false, true, false, false);
            case "stone_axe"       -> tool(stone(), darkStone(), false, true, false, false);
            case "wood_shovel"     -> tool(wood(), wood(), false, false, true, false);
            case "stone_shovel"    -> tool(stone(), darkStone(), false, false, true, false);
            case "wood_sword"      -> tool(wood(), wood(), false, false, false, true);
            case "stone_sword"     -> tool(stone(), darkStone(), false, false, false, true);
            default -> null;
        };
    }

    private static Image stick() {
        return draw(gc -> {
            gc.setFill(Color.web("#8B4513"));
            gc.fillRect(13, 4, 6, 24);
            gc.setFill(Color.web("#A0522D"));
            gc.fillRect(14, 4, 4, 24);
        });
    }

    private static Image craftingTable() {
        return draw(gc -> {
            gc.setFill(Color.web("#8B6914"));
            gc.fillRect(0, 0, S, S);
            gc.setStroke(Color.web("#6B4910"));
            gc.setLineWidth(2);
            for (int i = 0; i <= S; i += 8) {
                gc.strokeLine(i, 0, i, S);
                gc.strokeLine(0, i, S, i);
            }
            gc.setFill(Color.web("#A0782A", 0.3));
            gc.fillRect(8, 0, 8, 8);
            gc.fillRect(0, 8, 8, 8);
            gc.fillRect(24, 8, 8, 8);
            gc.fillRect(16, 16, 8, 8);
            gc.fillRect(8, 24, 8, 8);
            gc.fillRect(24, 24, 8, 8);
        });
    }

    private static Image furnace() {
        return draw(gc -> {
            gc.setFill(Color.web("#696969"));
            gc.fillRect(0, 0, S, S);
            gc.setFill(Color.web("#505050"));
            gc.fillRect(2, 2, S - 4, S - 4);
            gc.setFill(Color.web("#333333"));
            gc.fillRect(8, 10, 16, 12);
            gc.setFill(Color.web("#222222"));
            gc.fillRect(10, 12, 12, 8);
            gc.setFill(Color.web("#FF6600", 0.4));
            gc.fillRect(12, 14, 8, 4);
        });
    }

    private static Image tool(Color handleColor, Color headColor,
                               boolean pickaxe, boolean axe, boolean shovel, boolean sword) {
        return draw(gc -> {
            if (pickaxe) {
                gc.setFill(handleColor);
                gc.fillRect(13, 10, 6, 20);
                gc.setFill(headColor);
                gc.fillRect(4, 2, 24, 8);
                gc.fillRect(12, 2, 8, 10);
            } else if (axe) {
                gc.setFill(handleColor);
                gc.fillRect(14, 12, 5, 18);
                gc.setFill(headColor);
                double[] bx = {4, 20, 18, 10, 12};
                double[] by = {6, 6, 14, 14, 10};
                gc.fillPolygon(bx, by, 5);
            } else if (shovel) {
                gc.setFill(handleColor);
                gc.fillRect(14, 10, 5, 20);
                gc.setFill(headColor);
                gc.fillRect(6, 2, 20, 10);
                gc.fillRect(8, 10, 16, 4);
            } else if (sword) {
                gc.setFill(headColor);
                gc.fillRect(13, 2, 6, 18);
                gc.fillRect(11, 16, 10, 4);
                gc.setFill(handleColor);
                gc.fillRect(13, 20, 6, 10);
            }
        });
    }

    private static Color wood() {
        return Color.web("#8B6914");
    }

    private static Color stone() {
        return Color.web("#A0A0A0");
    }

    private static Color darkStone() {
        return Color.web("#606060");
    }

    private static Image draw(java.util.function.Consumer<GraphicsContext> drawer) {
        Canvas canvas = new Canvas(S, S);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.TRANSPARENT);
        gc.fillRect(0, 0, S, S);
        drawer.accept(gc);
        SnapshotParameters sp = new SnapshotParameters();
        sp.setFill(Color.TRANSPARENT);
        return canvas.snapshot(sp, new WritableImage(S, S));
    }
}
