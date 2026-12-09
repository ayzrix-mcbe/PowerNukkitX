package org.powernukkitx.inventory.request;

import org.powernukkitx.block.BlockID;
import org.powernukkitx.item.Item;
import org.powernukkitx.item.ItemHead;
import org.powernukkitx.item.ItemID;
import org.powernukkitx.item.ItemPiglinHead;
import org.powernukkitx.item.utils.ItemArmorType;

final class ArmorSlotRules {

    private ArmorSlotRules() {
    }

    static boolean accepts(int armorSlot, Item item) {
        if (item.isNull()) {
            return true;
        }
        if (item.getCount() != 1) {
            return false;
        }
        ItemArmorType type = item.getWearableType();
        return switch (armorSlot) {
            case 0 -> type == ItemArmorType.HEAD
                    || item instanceof ItemHead
                    || item instanceof ItemPiglinHead
                    // Carved pumpkins also use the pumpkin inventory item.
                    || BlockID.CARVED_PUMPKIN.equals(item.getId())
                    || BlockID.PUMPKIN.equals(item.getId());
            case 1 -> type == ItemArmorType.CHEST || ItemID.ELYTRA.equals(item.getId());
            case 2 -> type == ItemArmorType.LEGS;
            case 3 -> type == ItemArmorType.FEET;
            default -> false;
        };
    }
}
