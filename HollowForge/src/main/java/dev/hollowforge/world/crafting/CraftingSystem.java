package dev.hollowforge.world.crafting;

import dev.hollowforge.domain.entity.ItemStack;
import dev.hollowforge.world.block.Block;
import dev.hollowforge.world.block.Blocks;

import java.util.ArrayList;
import java.util.List;

public class CraftingSystem {

    private final List<CraftingRecipe> recipes;

    public CraftingSystem() {
        this.recipes = new ArrayList<>();
        registerDefaultRecipes();
    }

    private void registerDefaultRecipes() {
        // 2x2 DIRT -> 1 STONE
        register(new CraftingRecipe(new Block[]{
                Blocks.DIRT,  Blocks.DIRT,  null,
                Blocks.DIRT,  Blocks.DIRT,  null,
                null,         null,         null
        }, Blocks.STONE, 1));

        // 3 STONE horizontal -> 2 SAND
        register(new CraftingRecipe(new Block[]{
                Blocks.STONE, Blocks.STONE, Blocks.STONE,
                null,         null,         null,
                null,         null,         null
        }, Blocks.SAND, 2));

        // 2 WOOD vertical -> 4 PLANKS
        register(new CraftingRecipe(new Block[]{
                Blocks.WOOD,  null,         null,
                Blocks.WOOD,  null,         null,
                null,         null,         null
        }, Blocks.PLANKS, 4));

        // 2x2 LEAVES -> 1 DIRT
        register(new CraftingRecipe(new Block[]{
                Blocks.LEAVES, Blocks.LEAVES, null,
                Blocks.LEAVES, Blocks.LEAVES, null,
                null,          null,          null
        }, Blocks.DIRT, 1));

        // ========== CADENA DE CRAFTEO MODULAR ==========

        // 2 PLANKS vertical -> 4 STICK
        register(new CraftingRecipe(new Block[]{
                Blocks.PLANKS, null,         null,
                Blocks.PLANKS, null,         null,
                null,          null,         null
        }, Blocks.STICK, 4));

        // 2x2 PLANKS -> 1 CRAFTING_TABLE
        register(new CraftingRecipe(new Block[]{
                Blocks.PLANKS, Blocks.PLANKS, null,
                Blocks.PLANKS, Blocks.PLANKS, null,
                null,          null,          null
        }, Blocks.CRAFTING_TABLE, 1));

        // Anillo 3x3 de STONE (centro vacío) -> 1 FURNACE
        register(new CraftingRecipe(new Block[]{
                Blocks.STONE, Blocks.STONE, Blocks.STONE,
                Blocks.STONE, null,         Blocks.STONE,
                Blocks.STONE, Blocks.STONE, Blocks.STONE
        }, Blocks.FURNACE, 1));

        // ========== HERRAMIENTAS DE MADERA ==========

        // WOOD_PICKAXE: 3 PLANKS arriba + 2 STICK vertical centro
        register(new CraftingRecipe(new Block[]{
                Blocks.PLANKS, Blocks.PLANKS, Blocks.PLANKS,
                null,          Blocks.STICK,  null,
                null,          Blocks.STICK,  null
        }, Blocks.WOOD_PICKAXE, 1));

        // WOOD_AXE: 2 PLANKS izq arriba + 1 PLANK + 1 STICK
        register(new CraftingRecipe(new Block[]{
                Blocks.PLANKS, Blocks.PLANKS, null,
                Blocks.PLANKS, Blocks.STICK,  null,
                null,          Blocks.STICK,  null
        }, Blocks.WOOD_AXE, 1));

        // WOOD_SHOVEL: 1 PLANK + 2 STICK vertical
        register(new CraftingRecipe(new Block[]{
                Blocks.PLANKS, null,         null,
                Blocks.STICK,  null,         null,
                Blocks.STICK,  null,         null
        }, Blocks.WOOD_SHOVEL, 1));

        // WOOD_SWORD: 2 PLANKS vertical + 1 STICK abajo
        register(new CraftingRecipe(new Block[]{
                null,          Blocks.PLANKS, null,
                null,          Blocks.PLANKS, null,
                null,          Blocks.STICK,  null
        }, Blocks.WOOD_SWORD, 1));

        // ========== HERRAMIENTAS DE PIEDRA ==========

        // STONE_PICKAXE: 3 STONE arriba + 2 STICK vertical centro
        register(new CraftingRecipe(new Block[]{
                Blocks.STONE,  Blocks.STONE,  Blocks.STONE,
                null,          Blocks.STICK,  null,
                null,          Blocks.STICK,  null
        }, Blocks.STONE_PICKAXE, 1));

        // STONE_AXE: 2 STONE izq arriba + 1 STONE + 1 STICK
        register(new CraftingRecipe(new Block[]{
                Blocks.STONE,  Blocks.STONE,  null,
                Blocks.STONE,  Blocks.STICK,  null,
                null,          Blocks.STICK,  null
        }, Blocks.STONE_AXE, 1));

        // STONE_SHOVEL: 1 STONE + 2 STICK vertical
        register(new CraftingRecipe(new Block[]{
                Blocks.STONE,  null,         null,
                Blocks.STICK,  null,         null,
                Blocks.STICK,  null,         null
        }, Blocks.STONE_SHOVEL, 1));

        // STONE_SWORD: 2 STONE vertical + 1 STICK abajo
        register(new CraftingRecipe(new Block[]{
                null,          Blocks.STONE,  null,
                null,          Blocks.STONE,  null,
                null,          Blocks.STICK,  null
        }, Blocks.STONE_SWORD, 1));
    }

    public void register(CraftingRecipe recipe) {
        recipes.add(recipe);
    }

    public CraftingRecipe findMatch(ItemStack[][] grid) {
        for (CraftingRecipe recipe : recipes) {
            if (recipe.matches(grid)) {
                return recipe;
            }
        }
        return null;
    }

    public List<CraftingRecipe> getRecipes() {
        return recipes;
    }
}
