package mycraft.yuyears.neofavoriteitems.mixin;

import mycraft.yuyears.neofavoriteitems.application.CarriedLock;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements CarriedLock {
    @Unique private boolean neoFavoriteItems$carriedLocked;

    public boolean neoFavoriteItems$isCarriedLocked() {
        return neoFavoriteItems$carriedLocked;
    }

    public void neoFavoriteItems$setCarriedLocked(boolean locked) {
        neoFavoriteItems$carriedLocked = locked;
    }
}
