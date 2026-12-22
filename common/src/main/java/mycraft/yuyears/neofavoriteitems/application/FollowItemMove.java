package mycraft.yuyears.neofavoriteitems.application;

import java.util.Set;
import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.FavoritesManager;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.domain.LogicalSlotIndex;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class FollowItemMove {
    private static final int CURSOR = LogicalSlotIndex.MAX_INDEX + 1;
    private final ServerPlayer player;
    private final AbstractContainerMenu menu;
    private final Set<Integer> locks;
    private final ItemStack[] before = new ItemStack[CURSOR + 1];

    public static boolean enabled() {
        return ConfigManager.getInstance().getConfig().slotBehavior.moveBehavior == NeoFavoriteItemsConfig.SlotMoveBehavior.FOLLOW_ITEM;
    }

    public static FollowItemMove begin(Player player, AbstractContainerMenu menu) {
        if (!(player instanceof ServerPlayer server) || !enabled()) return null;
        if (!server.isAlive() || server.hasDisconnected()) {
            CarriedLock.set(menu.getCarried(), false);
            return null;
        }
        if (ServerFavoriteService.isInventoryGuardBypassed(player)) return null;
        Set<Integer> locks = ServerFavoriteService.getFavoritesFor(server);
        if (CarriedLock.get(menu.getCarried())) locks.add(CURSOR);
        return locks.isEmpty() ? null : new FollowItemMove(server, menu, locks);
    }

    private FollowItemMove(ServerPlayer player, AbstractContainerMenu menu, Set<Integer> locks) {
        this.player = player;
        this.menu = menu;
        this.locks = locks;
        for (int i = 0; i <= CURSOR; i++) before[i] = stack(i).copy();
        // Vanilla can hand this exact instance to a dropped entity or an external container.
        // Restore the mark only on the final cursor, including after a rejected move.
        if (locks.contains(CURSOR)) CarriedLock.set(menu.getCarried(), false);
    }

    private ItemStack stack(int index) {
        return index == CURSOR ? menu.getCarried() : player.getInventory().getItem(index);
    }

    public void finish() {
        int[] oldCounts = new int[before.length];
        int[] counts = new int[before.length];
        for (int i = 0; i <= CURSOR; i++) {
            oldCounts[i] = before[i].getCount();
            counts[i] = stack(i).getCount();
        }
        var next = ItemLockTransfer.resolve(locks, oldCounts, counts,
            (from, to) -> ItemStack.isSameItemSameComponents(before[from], stack(to)),
            ConfigManager.getInstance().getConfig().slotBehavior.lockSplitStacks);
        boolean carried = next.remove(CURSOR);
        boolean wasCarried = locks.remove(CURSOR);
        CarriedLock.set(menu.getCarried(), carried);
        var current = ServerFavoriteService.getFavoritesFor(player);
        if (current.equals(next) && locks.equals(next) && carried == wasCarried) return;
        FavoritesManager manager = FavoritesManager.getInstance();
        for (int index : current) if (!next.contains(index)) manager.setSlotFavorite(index, false);
        for (int index : next) if (!current.contains(index)) manager.setSlotFavorite(index, true);
        ServerFavoriteService.syncFollowLocks(player);
    }
}
