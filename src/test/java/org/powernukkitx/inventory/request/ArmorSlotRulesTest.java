package org.powernukkitx.inventory.request;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.powernukkitx.ServerMockFixture;
import org.powernukkitx.block.BlockID;
import org.powernukkitx.item.Item;
import org.powernukkitx.item.ItemID;

import static org.junit.jupiter.api.Assertions.*;

class ArmorSlotRulesTest {

    @BeforeAll
    static void boot() {
        ServerMockFixture.boot();
    }

    @Test
    void onlyAllowsArmorInItsMatchingSlot() {
        String[] pieces = {ItemID.DIAMOND_HELMET, ItemID.DIAMOND_CHESTPLATE,
                ItemID.DIAMOND_LEGGINGS, ItemID.DIAMOND_BOOTS};
        for (int item = 0; item < pieces.length; item++) {
            for (int slot = 0; slot < pieces.length; slot++) {
                assertEquals(item == slot, ArmorSlotRules.accepts(slot, Item.get(pieces[item])));
            }
        }
    }

    @Test
    void preservesElytraAndPumpkinEquipment() {
        assertTrue(ArmorSlotRules.accepts(1, Item.get(ItemID.ELYTRA)));
        assertFalse(ArmorSlotRules.accepts(0, Item.get(ItemID.ELYTRA)));
        assertTrue(ArmorSlotRules.accepts(0, Item.get(BlockID.CARVED_PUMPKIN)));
        assertFalse(ArmorSlotRules.accepts(1, Item.get(BlockID.CARVED_PUMPKIN)));
    }

    @Test
    void rejectsStackedAndUnwearableItems() {
        assertFalse(ArmorSlotRules.accepts(0, Item.get(ItemID.DIAMOND_HELMET, 0, 2)));
        for (int slot = 0; slot < 4; slot++) {
            assertFalse(ArmorSlotRules.accepts(slot, Item.get(ItemID.DIAMOND_SWORD)));
            assertTrue(ArmorSlotRules.accepts(slot, Item.AIR));
        }
    }
}
