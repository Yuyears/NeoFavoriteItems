package mycraft.yuyears.neofavoriteitems.application;

import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;

public final class FavoriteLockRules {
    private FavoriteLockRules() {}

    public static boolean canKeepEmptySlotLocked(NeoFavoriteItemsConfig config) {
        return config.slotBehavior.moveBehavior != NeoFavoriteItemsConfig.SlotMoveBehavior.FOLLOW_ITEM
            && config.general.lockEmptySlots && !config.general.autoUnlockEmptySlots;
    }

    public static boolean canToggleOnClient(boolean isFavorite, boolean hasItem, NeoFavoriteItemsConfig config) {
        return (isFavorite || hasItem || !ClientFavoriteSyncService.followsItems())
            && canToggleFavorite(isFavorite, hasItem, config);
    }

    public static boolean canToggleFavorite(boolean isFavorite, boolean hasItem, NeoFavoriteItemsConfig config) {
        return isFavorite || hasItem || canKeepEmptySlotLocked(config);
    }
}
