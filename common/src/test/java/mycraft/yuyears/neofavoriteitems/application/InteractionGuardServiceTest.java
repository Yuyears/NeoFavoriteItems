package mycraft.yuyears.neofavoriteitems.application;

import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.FavoritesManager;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.domain.InteractionType;
import mycraft.yuyears.neofavoriteitems.domain.LogicalSlotIndex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InteractionGuardServiceTest {
    @BeforeEach
    void setUp() {
        FavoritesManager.getStateService().clearPlayer();
        FavoritesManager.getStateService().clearFavorites();

        NeoFavoriteItemsConfig config = ConfigManager.getInstance().getConfig();
        config.general.lockEmptySlots = true;
        config.general.autoUnlockEmptySlots = false;
        config.general.allowItemsIntoLockedEmptySlots = true;
        config.lockBehavior.preventClick = true;
        config.lockBehavior.preventDrop = true;
        config.lockBehavior.preventQuickMove = true;
        config.lockBehavior.preventShiftClick = true;
        config.lockBehavior.preventDrag = true;
        config.lockBehavior.preventSwap = true;
        config.lockBehavior.allowBypassWithKey = true;
    }

    @Test
    void lockedEmptyOffhandRejectsIncomingSwapItem() {
        ConfigManager.getInstance().getConfig().general.allowItemsIntoLockedEmptySlots = false;
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(40), true);

        assertTrue(InteractionGuardService.getInstance()
            .evaluateIncomingItem(40, InteractionType.SWAP, false, true, false)
            .denied());
    }

    @Test
    void bypassAllowsIncomingItemIntoLockedTarget() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(40), true);

        assertFalse(InteractionGuardService.getInstance()
            .evaluateIncomingItem(40, InteractionType.SWAP, true, true, true)
            .denied());
    }

    @Test
    void lockedEmptyArmorRejectsQuickMoveEquipTarget() {
        ConfigManager.getInstance().getConfig().general.allowItemsIntoLockedEmptySlots = false;
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(39), true);

        assertTrue(InteractionGuardService.getInstance()
            .evaluateIncomingItem(39, InteractionType.QUICK_MOVE, false, true, false)
            .denied());
    }

    @Test
    void incomingQuickMoveRespectsTargetLockAndBypass() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(9), true);
        var guard = InteractionGuardService.getInstance();

        assertTrue(guard.evaluateIncomingItem(9, InteractionType.QUICK_MOVE, false, true, true).denied());
        assertFalse(guard.evaluateIncomingItem(9, InteractionType.QUICK_MOVE, true, true, true).denied());
        assertFalse(guard.evaluateIncomingItem(10, InteractionType.QUICK_MOVE, false, true, true).denied());
    }

    @Test
    void lockedSourceRejectsQuickMoveRemoval() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(9), true);

        assertTrue(InteractionGuardService.getInstance()
            .evaluate(9, InteractionType.QUICK_MOVE, false, true)
            .denied());
    }

    @Test
    void lockedHotbarSlotRejectsHeldItemUse() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(5), true);

        assertTrue(InteractionGuardService.getInstance()
            .evaluate(5, InteractionType.USE_ITEM, false, true)
            .denied());
    }

    @Test
    void bypassAllowsHeldItemUseFromLockedHotbarSlot() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(5), true);

        assertFalse(InteractionGuardService.getInstance()
            .evaluate(5, InteractionType.USE_ITEM, true, true)
            .denied());
    }

    @Test
    void unlockedSourceAllowsQuickMoveRemoval() {
        assertFalse(InteractionGuardService.getInstance()
            .evaluate(23, InteractionType.QUICK_MOVE, false, true)
            .denied());
    }

    @Test
    void lockedOffhandRejectsQuickMoveRemoval() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(40), true);

        assertTrue(InteractionGuardService.getInstance()
            .evaluate(40, InteractionType.QUICK_MOVE, false, true)
            .denied());
    }

    @Test
    void lockedEmptySlotRejectsCursorPlacementWhenConfigDisallowsIt() {
        ConfigManager.getInstance().getConfig().general.allowItemsIntoLockedEmptySlots = false;
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(9), true);

        assertTrue(InteractionGuardService.getInstance()
            .evaluate(9, InteractionType.CLICK, false, false)
            .denied());
    }

    @Test
    void lockedSourceQuickMoveAllowsBypass() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(9), true);

        assertFalse(InteractionGuardService.getInstance()
            .evaluate(9, InteractionType.QUICK_MOVE, true, true)
            .denied());
    }

    @Test
    void incomingCheckIgnoresUnlockedTargetAndEmptyIncomingStack() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(38), true);

        assertFalse(InteractionGuardService.getInstance()
            .evaluateIncomingItem(37, InteractionType.QUICK_MOVE, false, true, true)
            .denied());
        assertFalse(InteractionGuardService.getInstance()
            .evaluateIncomingItem(38, InteractionType.QUICK_MOVE, false, false, true)
            .denied());
    }

    @Test
    void autoUnlockClearsLockedEmptySlotDuringInteractionEvaluation() {
        ConfigManager.getInstance().getConfig().general.autoUnlockEmptySlots = true;
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(9), true);

        assertFalse(InteractionGuardService.getInstance()
            .evaluate(9, InteractionType.CLICK, false, false)
            .denied());
        assertFalse(FavoritesManager.getStateService().isSlotFavorite(LogicalSlotIndex.of(9)));
    }

    @Test
    void swapChecksBothEndpointsAndBypassOnce() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(4), true);

        assertTrue(InteractionGuardService.getInstance().shouldCancelSwap(4, true, 8, true, false));
        assertTrue(InteractionGuardService.getInstance().shouldCancelSwap(8, true, 4, true, false));
        assertFalse(InteractionGuardService.getInstance().shouldCancelSwap(4, true, 8, true, true));

        FavoritesManager.getStateService().clearFavorites();
        assertFalse(InteractionGuardService.getInstance().shouldCancelSwap(4, true, 8, true, false));
    }

    @Test
    void externalContainerEndpointStillChecksPlayerSwapPartner() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(4), true);

        assertTrue(InteractionGuardService.getInstance().shouldCancelSwap(-1, true, 4, true, false));
        assertFalse(InteractionGuardService.getInstance().shouldCancelSwap(-1, true, 4, true, true));
    }

    @Test
    void swapUsesEmptyTargetPolicyInBothDirections() {
        FavoritesManager.getStateService().setSlotFavorite(LogicalSlotIndex.of(4), true);
        var guard = InteractionGuardService.getInstance();
        assertFalse(guard.shouldCancelSwap(4, false, 8, true, false));
        assertFalse(guard.shouldCancelSwap(8, true, 4, false, false));
        ConfigManager.getInstance().getConfig().general.allowItemsIntoLockedEmptySlots = false;
        assertTrue(guard.shouldCancelSwap(8, true, 4, false, false));
    }
}
