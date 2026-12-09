package org.powernukkitx;

import org.powernukkitx.block.Block;
import org.powernukkitx.block.BlockID;
import org.powernukkitx.level.Location;
import org.powernukkitx.math.BlockFace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ServerMovementValidatorTest {

    private Player player;
    private Server server;
    private ServerMovementValidator validator;
    private AtomicLong clock;

    @BeforeEach
    void setUp() {
        player = mock(Player.class);
        server = mock(Server.class);
        Block feet = mock(Block.class);
        Block below = mock(Block.class);
        doReturn(server).when(player).getServer();
        doReturn(100).when(server).getTick();
        doReturn(50_000_000L).when(server).getNanosPerTick();
        doReturn(feet).when(player).getLevelBlock();
        doReturn(below).when(feet).getSide(BlockFace.DOWN);
        doReturn(BlockID.STONE).when(below).getId();
        doReturn(List.of()).when(player).getBlocksAround();
        doReturn(mock(AdventureSettings.class)).when(player).getAdventureSettings();
        doReturn(0.1f).when(player).getMovementSpeed();
        player.y = 64;
        clock = new AtomicLong(-100_000_000L);
        validator = new ServerMovementValidator(player, clock::get);
    }

    @Test
    void acceptsNormalMovementAndRejectsLargeHorizontalSteps() {
        assertTrue(validator.isValid(new Location(0.3, 64, 0.3)));
        assertFalse(validator.isValid(new Location(3, 64, 0)));
    }

    @Test
    void acceptsJumpAndRejectsExcessiveAirborneRise() {
        assertTrue(validator.isValid(new Location(0, 65.25, 0)));
        assertFalse(validator.isValid(new Location(0, 67, 0)));
    }

    @Test
    void rejectsOversizedStepsEvenAfterDelay() {
        assertTrue(validator.isValid(new Location(0, 64, 0)));
        doReturn(105).when(server).getTick();
        clock.addAndGet(250_000_000L);
        assertTrue(validator.isValid(new Location(0.5, 64, 0)));
        assertFalse(validator.isValid(new Location(3, 64, 0)));
        doReturn(1000).when(server).getTick();
        assertFalse(validator.isValid(new Location(30, 64, 0)));
    }

    @Test
    void allowsServerKnockbackUntilGraceExpires() {
        validator.onServerMotion();
        assertTrue(validator.isValid(new Location(3, 64, 0)));
        doReturn(141).when(server).getTick();
        assertFalse(validator.isValid(new Location(10, 64, 0)));
    }

    @Test
    void allowsCreativeFlight() {
        doReturn(true).when(player).isCreative();
        for (int i = 0; i < 25; i++) {
            assertTrue(validator.isValid(new Location(10, 80, 10)));
        }
    }

    @Test
    void rejectsMovementAfterTheBurstBudgetIsUsed() {
        consumeBurst();
        assertFalse(validator.isValid(new Location(0.1, 64, 0)));
    }

    @Test
    void refillsCreditAtTheConfiguredTickRate() {
        doReturn(100_000_000L).when(server).getNanosPerTick();
        consumeBurst();
        clock.addAndGet(50_000_000L);
        assertFalse(validator.isValid(new Location(0.1, 64, 0)));
        clock.addAndGet(50_000_000L);
        assertTrue(validator.isValid(new Location(0.1, 64, 0)));
        assertFalse(validator.isValid(new Location(0.1, 64, 0)));
    }

    @Test
    void capsAccumulatedCreditAfterLongIdlePeriods() {
        consumeBurst();
        clock.addAndGet(10_000_000_000L);
        consumeBurst();
        assertFalse(validator.isValid(new Location(0.1, 64, 0)));
    }

    @Test
    void serverTickAdvancesDoNotCreateRealTimeCredit() {
        consumeBurst();
        doReturn(1000).when(server).getTick();
        assertFalse(validator.isValid(new Location(0.1, 64, 0)));
    }

    @Test
    void expiresSpinAttacksAndTheirMovementGrace() {
        doReturn(true).when(player).isSpinAttacking();
        assertTrue(validator.isValid(new Location(3, 64, 0)));
        doReturn(131).when(server).getTick();
        assertTrue(validator.isValid(new Location(3, 64, 0)));
        verify(player).setSpinAttacking(false);
        doReturn(false).when(player).isSpinAttacking();
        doReturn(171).when(server).getTick();
        assertFalse(validator.isValid(new Location(3, 64, 0)));
    }

    private void consumeBurst() {
        for (int i = 0; i < 20; i++) {
            assertTrue(validator.isValid(new Location(0.1, 64, 0)));
        }
    }
}
