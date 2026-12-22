package mycraft.yuyears.neofavoriteitems.application;

import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.ServerRulesSnapshot;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ItemLockTransferTest {
    // Two inventory slots and the cursor. Counts of zero represent empty slots.
    private static Set<Integer> move(int source, boolean split, int[] before, int... after) {
        return ItemLockTransfer.resolve(Set.of(source), before, after, (i, j) -> true, split);
    }

    @Test
    void pickupPlaceAndReturn() {
        assertEquals(Set.of(2), move(0, false, new int[]{1, 0, 0}, 0, 0, 1));
        assertEquals(Set.of(1), move(2, false, new int[]{0, 0, 1}, 0, 1, 0));
        assertEquals(Set.of(0), move(2, false, new int[]{12, 0, 3}, 15, 0, 0));
        assertEquals(Set.of(0), move(0, false, new int[]{1, 0, 0}, 1, 0, 0));
    }

    @Test
    void splitDragAndPartialMerge() {
        assertEquals(Set.of(0), move(0, false, new int[]{64, 0, 0}, 32, 0, 32));
        assertEquals(Set.of(0, 2), move(0, true, new int[]{64, 0, 0}, 32, 0, 32));
        assertEquals(Set.of(2), move(2, false, new int[]{48, 0, 32}, 64, 0, 16));
        assertEquals(Set.of(0, 2), move(2, true, new int[]{48, 0, 32}, 64, 0, 16));
        assertEquals(Set.of(), move(2, false, new int[]{0, 0, 4}, 2, 2, 0));
        assertEquals(Set.of(0, 1), move(2, true, new int[]{0, 0, 4}, 2, 2, 0));
    }

    @Test
    void swapAndCollect() {
        int[] counts = {1, 1, 0};
        assertEquals(Set.of(1), ItemLockTransfer.resolve(Set.of(0), counts, counts, (i, j) -> i != j, false));
        assertEquals(Set.of(2), move(0, false, new int[]{5, 6, 1}, 0, 0, 12));
        assertEquals(Set.of(1), move(0, false, new int[]{5, 10, 0}, 0, 15, 0));
        assertEquals(Set.of(1), ItemLockTransfer.resolve(Set.of(0, 1), new int[]{1, 2, 0},
            new int[]{0, 3, 0}, (i, j) -> true, false));
    }

    @Test
    void droppingTheLastItemClearsTheCursorEvenWithSplitLocksEnabled() {
        for (boolean split : new boolean[]{false, true}) {
            assertEquals(Set.of(), move(2, split, new int[]{0, 0, 64}, 0, 0, 0));
            assertEquals(Set.of(), move(2, split, new int[]{0, 0, 1}, 0, 0, 0));
            assertEquals(Set.of(2), move(2, split, new int[]{0, 0, 64}, 0, 0, 63));
            assertEquals(Set.of(2), move(2, split, new int[]{0, 0, 64}, 0, 0, 64));
        }
    }

    @Test
    void externalDropAndClone() {
        assertEquals(Set.of(), move(2, true, new int[]{0, 0, 4}, 0, 0, 0));
        assertEquals(Set.of(0), move(0, true, new int[]{1, 0, 0}, 1, 0, 64));
        assertEquals(Set.of(), move(0, false, new int[]{5, 0, 0}, 0, 2, 0));
    }

    @Test
    void followDisablesEmptyLocksWithoutChangingSavedPreferences() {
        var config = new NeoFavoriteItemsConfig();
        assertTrue(FavoriteLockRules.canKeepEmptySlotLocked(config));
        assertFalse(config.slotBehavior.lockSplitStacks);
        config.slotBehavior.moveBehavior = NeoFavoriteItemsConfig.SlotMoveBehavior.FOLLOW_ITEM;
        config.slotBehavior.lockSplitStacks = true;
        var copy = new NeoFavoriteItemsConfig();
        ServerRulesSnapshot.from(config).applyTo(copy);
        assertFalse(FavoriteLockRules.canToggleFavorite(false, false, copy));
        assertTrue(copy.slotBehavior.lockSplitStacks);
        assertTrue(copy.general.lockEmptySlots);
    }

    @Test
    void staleSyncCannotRestoreCursorLock() {
        ClientFavoriteSyncService.resetSession();
        try {
            ClientFavoriteSyncService.applyFullSync(1, Set.of(), 4, true);
            assertTrue(ClientFavoriteSyncService.isCursorLocked(4));
            assertFalse(ClientFavoriteSyncService.isCursorLocked(5));
            ClientFavoriteSyncService.applyFullSync(2, Set.of(), -1, true);
            ClientFavoriteSyncService.applyFullSync(1, Set.of(), 4, true);
            assertFalse(ClientFavoriteSyncService.isCursorLocked(4));
        } finally {
            ClientFavoriteSyncService.resetSession();
        }
    }
}
