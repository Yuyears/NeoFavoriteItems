package mycraft.yuyears.neofavoriteitems.application;

import net.minecraft.world.item.ItemStack;

public interface CarriedLock {
    boolean neoFavoriteItems$isCarriedLocked();
    void neoFavoriteItems$setCarriedLocked(boolean locked);

    static boolean get(ItemStack stack) {
        return !stack.isEmpty() && ((CarriedLock) (Object) stack).neoFavoriteItems$isCarriedLocked();
    }

    static void set(ItemStack stack, boolean locked) {
        if (stack != ItemStack.EMPTY) {
            ((CarriedLock) (Object) stack).neoFavoriteItems$setCarriedLocked(locked && !stack.isEmpty());
        }
    }
}
