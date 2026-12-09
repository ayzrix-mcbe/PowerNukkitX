package org.powernukkitx;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.powernukkitx.inventory.Inventory;
import org.powernukkitx.inventory.InventoryHolder;
import org.powernukkitx.inventory.fake.FakeInventory;
import org.powernukkitx.level.Level;
import org.powernukkitx.math.Vector3;

import java.lang.reflect.Method;
import java.util.Optional;

import static org.mockito.Mockito.*;

class PlayerWindowDistanceTest {

    private Player player;
    private Inventory window;
    private InventoryHolder holder;

    @BeforeEach
    void setUp() {
        player = mock(Player.class);
        window = mock(Inventory.class);
        holder = mock(InventoryHolder.class);
        player.level = mock(Level.class);
        doReturn(Optional.of(window)).when(player).getTopWindow();
        doReturn(holder).when(window).getHolder();
        doReturn(player.level).when(holder).getLevel();
        doCallRealMethod().when(player).distanceSquared(any(Vector3.class));
        doCallRealMethod().when(player).distanceSquared(anyDouble(), anyDouble(), anyDouble());
    }

    @Test
    void preservesNearbyWindowsAndClosesDistantOnes() throws Exception {
        doReturn(new Vector3(10, 0, 0)).when(holder).getVector3();
        check();
        verify(player, never()).removeWindow(window);
        doReturn(new Vector3(11, 0, 0)).when(holder).getVector3();
        check();
        verify(player).removeWindow(window);
    }

    @Test
    void allowsCreativeReachUpToSixteenBlocks() throws Exception {
        doReturn(true).when(player).isCreative();
        doReturn(new Vector3(16, 0, 0)).when(holder).getVector3();
        check();
        verify(player, never()).removeWindow(window);
        doReturn(new Vector3(17, 0, 0)).when(holder).getVector3();
        check();
        verify(player).removeWindow(window);
    }

    @Test
    void closesWindowsFromAnotherLevel() throws Exception {
        doReturn(mock(Level.class)).when(holder).getLevel();
        check();
        verify(player).removeWindow(window);
    }

    @Test
    void preservesFakeAndPersonalInventories() throws Exception {
        doReturn(player).when(window).getHolder();
        check();
        verify(player, never()).removeWindow(any());
        FakeInventory fake = mock(FakeInventory.class);
        doReturn(Optional.of(fake)).when(player).getTopWindow();
        check();
        verify(player, never()).removeWindow(any());
        verify(fake, never()).getHolder();
    }

    private void check() throws Exception {
        Method check = Player.class.getDeclaredMethod("closeDistantWindow");
        check.setAccessible(true);
        check.invoke(player);
    }
}
