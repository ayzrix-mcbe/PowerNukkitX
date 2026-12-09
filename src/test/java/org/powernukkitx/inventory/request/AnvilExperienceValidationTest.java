package org.powernukkitx.inventory.request;

import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.ItemStackRequest;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.CraftRecipeOptionalAction;
import org.cloudburstmc.protocol.bedrock.data.inventory.itemstack.request.action.ItemStackRequestAction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.powernukkitx.Player;
import org.powernukkitx.ServerMockFixture;
import org.powernukkitx.inventory.AnvilInventory;
import org.powernukkitx.inventory.CreativeOutputInventory;
import org.powernukkitx.item.Item;
import org.powernukkitx.item.ItemID;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnvilExperienceValidationTest {

    private Player player;
    private AnvilInventory inventory;
    private CreativeOutputInventory output;
    private Item input;

    @BeforeAll
    static void boot() {
        ServerMockFixture.boot();
    }

    @BeforeEach
    void setUp() {
        player = mock(Player.class);
        inventory = mock(AnvilInventory.class);
        output = new CreativeOutputInventory(player);
        input = Item.get(ItemID.DIAMOND_SWORD);
        doReturn(Optional.of(inventory)).when(player).getTopWindow();
        doReturn(output).when(player).getCreativeOutputInventory();
        doReturn(input).when(inventory).getInputSlot();
        doReturn(Item.AIR).when(inventory).getMaterialSlot();
    }

    @Test
    void rejectsRenamingWithoutEnoughExperienceBeforeConsumingInputs() {
        assertFalse(rename().ok());
        assertNull(output.getItem(0));
        assertFalse(input.hasCustomName());
        verify(inventory, never()).clear(anyInt(), anyBoolean());
        verify(inventory, never()).decreaseCount(anyInt(), anyInt());
    }

    @Test
    void acceptsRenamingAtTheRequiredExperienceLevel() {
        doReturn(1).when(player).getExperienceLevel();
        assertNull(rename());
        assertEquals("Renamed", output.getItem(0).getCustomName());
        verify(player).setExperience(0, 0);
        verify(inventory).clear(AnvilInventory.INPUT, false);
    }

    @Test
    void preservesCreativeRenamingWithoutExperience() {
        doReturn(true).when(player).isCreative();
        assertNull(rename());
        assertEquals("Renamed", output.getItem(0).getCustomName());
        verify(player, never()).setExperience(anyInt(), anyInt());
    }

    private ActionResponse rename() {
        ItemStackRequest request = new ItemStackRequest(1,
                new ItemStackRequestAction[0], new String[]{"Renamed"});
        return new CraftRecipeOptionalProcessor().handle(mock(CraftRecipeOptionalAction.class), player,
                new ItemStackRequestContext(request));
    }
}
