package org.powernukkitx.recipe;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.powernukkitx.ServerMockFixture;
import org.powernukkitx.block.BlockID;
import org.powernukkitx.item.Item;

import static org.junit.jupiter.api.Assertions.*;

class StonecutterRecipeTest {

    @BeforeAll
    static void boot() {
        ServerMockFixture.boot();
    }

    @Test
    void matchesTheIngredientInAnySingleOccupiedSlot() {
        StonecutterRecipe recipe = recipe();
        assertTrue(recipe.match(input(Item.get(BlockID.STONE), Item.AIR)));
        assertTrue(recipe.match(input(Item.AIR, Item.get(BlockID.STONE))));
    }

    @Test
    void rejectsWrongMissingAndExtraIngredients() {
        StonecutterRecipe recipe = recipe();
        assertFalse(recipe.match(input(Item.AIR, Item.AIR)));
        assertFalse(recipe.match(input(Item.get(BlockID.DIRT), Item.AIR)));
        assertFalse(recipe.match(input(Item.get(BlockID.STONE), Item.get(BlockID.STONE))));
    }

    private StonecutterRecipe recipe() {
        return new StonecutterRecipe("test:stonecutting", 1, 10,
                Item.get(BlockID.NORMAL_STONE_SLAB), Item.get(BlockID.STONE));
    }

    private Input input(Item first, Item second) {
        return new Input(2, 1, new Item[][]{{first, second}});
    }
}
