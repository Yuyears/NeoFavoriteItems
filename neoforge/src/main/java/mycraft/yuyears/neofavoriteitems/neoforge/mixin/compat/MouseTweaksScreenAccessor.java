package mycraft.yuyears.neofavoriteitems.neoforge.mixin.compat;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface MouseTweaksScreenAccessor {
    @Accessor("skipNextRelease")
    void neoFavoriteItems$setSkipNextRelease(boolean value);

    @Accessor("isQuickCrafting")
    boolean neoFavoriteItems$isQuickCrafting();

    @Accessor("isQuickCrafting")
    void neoFavoriteItems$setQuickCrafting(boolean value);

    @Accessor("quickCraftingButton")
    int neoFavoriteItems$getQuickCraftingButton();
}
