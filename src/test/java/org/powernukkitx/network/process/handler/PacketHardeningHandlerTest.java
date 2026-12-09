package org.powernukkitx.network.process.handler;

import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.BookEditAction;
import org.cloudburstmc.protocol.bedrock.packet.BookEditPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerAuthInputPacket;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.powernukkitx.AdventureSettings;
import org.powernukkitx.Player;
import org.powernukkitx.PlayerHandle;
import org.powernukkitx.Server;
import org.powernukkitx.ServerMockFixture;
import org.powernukkitx.inventory.HumanInventory;
import org.powernukkitx.item.Item;
import org.powernukkitx.item.ItemWrittenBook;
import org.powernukkitx.network.process.PlayerSessionHolder;
import org.powernukkitx.network.security.PacketRateLimiter;
import org.powernukkitx.plugin.PluginManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PacketHardeningHandlerTest {

    private Player player;
    private PlayerSessionHolder holder;
    private HumanInventory inventory;
    private Server server;
    private PacketRateLimiter limiter;

    @BeforeAll
    static void boot() {
        ServerMockFixture.boot();
    }

    @BeforeEach
    void setUp() {
        player = mock(Player.class);
        holder = mock(PlayerSessionHolder.class);
        inventory = mock(HumanInventory.class);
        server = mock(Server.class);
        PlayerHandle handle;
        try (var construction = mockConstruction(PacketRateLimiter.class)) {
            handle = new PlayerHandle(player);
            limiter = construction.constructed().getFirst();
        }
        doReturn(player).when(holder).getPlayer();
        doReturn(handle).when(holder).getPlayerHandle();
        doReturn(true).when(limiter).tryWorldInteraction();
        doReturn(inventory).when(player).getInventory();
        doReturn(server).when(player).getServer();
        doReturn(mock(PluginManager.class)).when(server).getPluginManager();
        doReturn(mock(AdventureSettings.class)).when(player).getAdventureSettings();
        doReturn("ActualPlayer").when(player).getName();
        doReturn("12345").when(player).getXUID();
        player.spawned = true;
        doReturn(true).when(player).isAlive();
        doReturn(9).when(inventory).getHotbarSize();
        doReturn(Item.get(Item.WRITABLE_BOOK)).when(inventory).getItem(0);
    }

    @Test
    void signsBooksWithTheServerPlayerIdentity() {
        BookEditPacket packet = book("My book");
        BookEditAction.Finalize operation = (BookEditAction.Finalize) packet.getOperation();
        operation.setAuthor("OtherPlayer");
        operation.setXuid("99999");

        new BookEditHandler().handle(packet, holder, server);

        ItemWrittenBook signed = signedBook();
        assertEquals("ActualPlayer", signed.getAuthor());
        assertEquals("12345", signed.getXUID());
        assertEquals("My book", signed.getTitle());
    }

    @Test
    void rejectsBlankBookTitles() {
        new BookEditHandler().handle(book(" \t\n"), holder, server);
        verify(inventory, never()).setItem(anyInt(), any(Item.class));
    }

    @Test
    void rejectsOverlongBookTitles() {
        new BookEditHandler().handle(book("a".repeat(65)), holder, server);
        verify(inventory, never()).setItem(anyInt(), any(Item.class));
    }

    @Test
    void acceptsTheMaximumBookTitleLength() {
        new BookEditHandler().handle(book("a".repeat(64)), holder, server);
        assertEquals("a".repeat(64), signedBook().getTitle());
    }

    @Test
    void supportsPlayersWithoutAnXuid() {
        doReturn(null).when(player).getXUID();
        new BookEditHandler().handle(book("Offline book"), holder, server);
        assertEquals("", signedBook().getXUID());
    }

    @Test
    void doesNotQueueMovementWhenThePacketLimiterRejectsIt() {
        new PlayerAuthInputHandler().handle(movement(), holder, server);
        verify(limiter).tryMovement();
        verify(player, never()).offerMovementTask(any());
    }

    @Test
    void queuesMovementWhenThePacketLimiterAllowsIt() {
        doReturn(true).when(limiter).tryMovement();
        new PlayerAuthInputHandler().handle(movement(), holder, server);
        verify(player).offerMovementTask(any());
    }

    private BookEditPacket book(String title) {
        BookEditAction.Finalize operation = new BookEditAction.Finalize();
        operation.setTitle(title);
        BookEditPacket packet = new BookEditPacket();
        packet.setBookSlot(0);
        packet.setOperation(operation);
        return packet;
    }

    private ItemWrittenBook signedBook() {
        ArgumentCaptor<Item> signed = ArgumentCaptor.forClass(Item.class);
        verify(inventory).setItem(eq(0), signed.capture());
        return (ItemWrittenBook) signed.getValue();
    }

    private PlayerAuthInputPacket movement() {
        PlayerAuthInputPacket packet = new PlayerAuthInputPacket();
        packet.setPosition(Vector3f.ZERO);
        packet.setPlayerRotation(Vector3f.ZERO);
        return packet;
    }
}
