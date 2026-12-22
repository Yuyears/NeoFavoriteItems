package mycraft.yuyears.neofavoriteitems.neoforge.mixin;

import mycraft.yuyears.neofavoriteitems.neoforge.NeoForgeSlotInteractionHandler;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {
    // Creative sends the drop separately from the source slot update.
    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void neoFavoriteItems$guardCreativeDrop(Slot slot, int slotId, int button, ClickType type, CallbackInfo ci) {
        if (type == ClickType.THROW && NeoForgeSlotInteractionHandler.shouldCancelGuardedInteraction(slot, type, button)) {
            ci.cancel();
        }
    }
}
