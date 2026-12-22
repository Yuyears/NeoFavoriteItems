package mycraft.yuyears.neofavoriteitems.api;

import mycraft.yuyears.neofavoriteitems.FavoritesManager;
import mycraft.yuyears.neofavoriteitems.application.ServerFavoriteService;
import mycraft.yuyears.neofavoriteitems.integration.SlotMappingService;
import net.minecraft.world.entity.player.Player;

/** Server-side lock queries using player inventory indices, not menu slot IDs.
 * Permissions describe NFI restrictions only, not item availability or capacity.
 */
public final class SlotLockApi {
    private SlotLockApi() {}

    /** Returns the stored lock, independent of bypass state. */
    public static boolean isLocked(Player player, int index) {
        if (player.level().isClientSide()) {
            return false;
        }
        FavoritesManager.getInstance().setPlayer(player.getUUID());
        return SlotMappingService.fromPlayerInventoryIndex(index)
            .map(FavoritesManager.getInstance()::isSlotFavorite)
            .orElse(false);
    }

    public static boolean canExtract(Player player, int index) {
        return SlotMappingService.isPlayerInventoryIndex(index)
            && !ServerFavoriteService.shouldPreventInventoryRemove(player.getInventory(), index);
    }

    public static boolean canInsert(Player player, int index) {
        return SlotMappingService.isPlayerInventoryIndex(index)
            && !ServerFavoriteService.shouldPreventInventoryInsert(player.getInventory(), index);
    }
}
