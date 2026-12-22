package mycraft.yuyears.neofavoriteitems.neoforge.mixin.compat;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mycraft.yuyears.neofavoriteitems.application.InventorySortingCompatService;
import mycraft.yuyears.neofavoriteitems.application.ServerFavoriteService;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.sighs.sophisticatedsorter.utils.CoreUtils", remap = false)
public abstract class SophisticatedSorterCoreUtilsCompatMixin {
    private static final ThreadLocal<Inventory> SORT_INVENTORY = new ThreadLocal<>();

    @Inject(method = "sortInventory", at = @At("HEAD"), remap = false)
    private static void neoFavoriteItems$captureSortInventory(
        @Coerce Object player,
        @Coerce Object sortBy,
        boolean usePinyin,
        CallbackInfo ci
    ) {
        SORT_INVENTORY.set(player instanceof Player sortingPlayer ? sortingPlayer.getInventory() : null);
    }

    @Inject(method = "sortInventory", at = @At("RETURN"), remap = false)
    private static void neoFavoriteItems$clearSortInventory(
        @Coerce Object player,
        @Coerce Object sortBy,
        boolean usePinyin,
        CallbackInfo ci
    ) {
        SORT_INVENTORY.remove();
    }

    @Redirect(
        method = "sortInventory",
        at = @At(
            value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedcore/util/InventorySorter;sortHandler(Lnet/neoforged/neoforge/items/IItemHandlerModifiable;Ljava/util/Comparator;Ljava/util/Set;)V"
        ),
        remap = false
    )
    private static void neoFavoriteItems$sortIgnoringLockedSlots(
        IItemHandlerModifiable handler,
        Comparator<?> comparator,
        Set<Integer> noSortSlots
    ) {
        Inventory inventory = SORT_INVENTORY.get();
        if (inventory == null) {
            invokeSorter(handler, comparator, noSortSlots, Set.of());
            return;
        }

        Set<Integer> ignoredSlots = new HashSet<>();
        for (int inventoryIndex = 9; inventoryIndex < 36; inventoryIndex++) {
            if (ServerFavoriteService.shouldProtectInventorySlotForExternalMove(inventory, inventoryIndex)) {
                ignoredSlots.add(InventorySortingCompatService.playerSortHandlerIndex(inventoryIndex));
            }
        }

        try {
            invokeSorter(handler, comparator, noSortSlots, ignoredSlots);
        } finally {
            SORT_INVENTORY.remove();
        }
    }

    private static void invokeSorter(
        IItemHandlerModifiable handler,
        Comparator<?> comparator,
        Set<Integer> noSortSlots,
        Set<Integer> ignoredSlots
    ) {
        try {
            Class<?> sorter = Class.forName("net.p3pp3rf1y.sophisticatedcore.util.InventorySorter");
            Method sortWithIgnoredSlots = sorter.getMethod(
                "sortHandler", IItemHandlerModifiable.class, Comparator.class, Set.class, Set.class
            );
            sortWithIgnoredSlots.invoke(null, handler, comparator, noSortSlots, ignoredSlots);
        } catch (NoSuchMethodException exception) {
            sortUnlockedProjection(handler, comparator, noSortSlots, ignoredSlots);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to call SophisticatedCore InventorySorter", exception);
        }
    }

    private static void sortUnlockedProjection(
        IItemHandlerModifiable handler,
        Comparator<?> comparator,
        Set<Integer> noSortSlots,
        Set<Integer> ignoredSlots
    ) {
        List<Integer> projectedSlots = new ArrayList<>();
        Set<Integer> projectedNoSortSlots = new HashSet<>();
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            if (ignoredSlots.contains(slot)) {
                continue;
            }
            if (noSortSlots.contains(slot)) {
                projectedNoSortSlots.add(projectedSlots.size());
            }
            projectedSlots.add(slot);
        }

        ItemStackHandler projection = new ItemStackHandler(projectedSlots.size());
        for (int projectedSlot = 0; projectedSlot < projectedSlots.size(); projectedSlot++) {
            projection.setStackInSlot(projectedSlot, handler.getStackInSlot(projectedSlots.get(projectedSlot)).copy());
        }

        try {
            Class<?> sorter = Class.forName("net.p3pp3rf1y.sophisticatedcore.util.InventorySorter");
            Method sort = sorter.getMethod("sortHandler", IItemHandlerModifiable.class, Comparator.class, Set.class);
            sort.invoke(null, projection, comparator, projectedNoSortSlots);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to call SophisticatedCore InventorySorter", exception);
        }

        for (int projectedSlot = 0; projectedSlot < projectedSlots.size(); projectedSlot++) {
            handler.setStackInSlot(projectedSlots.get(projectedSlot), projection.getStackInSlot(projectedSlot));
        }
    }
}
