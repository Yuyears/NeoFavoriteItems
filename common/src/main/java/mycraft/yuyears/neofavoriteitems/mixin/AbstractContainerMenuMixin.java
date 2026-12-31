package mycraft.yuyears.neofavoriteitems.mixin;

import mycraft.yuyears.neofavoriteitems.application.FollowItemMove;
import mycraft.yuyears.neofavoriteitems.application.ServerFavoriteService;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuMixin {
    @Unique private FollowItemMove neoFavoriteItems$move;

    @Inject(method = "removed", at = @At("HEAD"))
    private void neoFavoriteItems$beforeReturn(Player player, CallbackInfo ci) {
        neoFavoriteItems$move = FollowItemMove.begin(player, (AbstractContainerMenu) (Object) this);
    }

    @Inject(method = "removed", at = @At("RETURN"))
    private void neoFavoriteItems$afterReturn(Player player, CallbackInfo ci) {
        neoFavoriteItems$finishMove();
    }

    @Unique
    private void neoFavoriteItems$finishMove() {
        FollowItemMove move = neoFavoriteItems$move;
        neoFavoriteItems$move = null;
        if (move != null) move.finish();
    }

    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void neoFavoriteItems$serverGuardFavoriteSlot(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
        if (player == null) {
            return;
        }
        ServerFavoriteService.beginAuthorizedInstantSwapClick(
            (AbstractContainerMenu) (Object) this,
            player,
            slotId,
            button,
            clickType
        );
        if (ServerFavoriteService.shouldCancelMenuClick((AbstractContainerMenu) (Object) this, player, slotId, button, clickType)) {
            ci.cancel();
        } else {
            neoFavoriteItems$move = FollowItemMove.begin(player, (AbstractContainerMenu) (Object) this);
        }
    }

    @Inject(method = "clicked", at = @At("RETURN"))
    private void neoFavoriteItems$finishAuthorizedInstantSwapClick(int slotId, int button, ClickType clickType, Player player, CallbackInfo ci) {
        neoFavoriteItems$finishMove();
        ServerFavoriteService.finishAuthorizedInstantSwapClick(player);
    }

    @Redirect(
        method = "moveItemStackTo",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/Slot;getItem()Lnet/minecraft/world/item/ItemStack;",
            ordinal = 0
        )
    )
    private ItemStack neoFavoriteItems$skipLockedOccupiedMergeTarget(
        Slot slot, ItemStack incomingStack, int start, int end, boolean reverse
    ) {
        // Only the first loop checks occupied targets. The empty-slot loop still uses mayPlace.
        return ServerFavoriteService.shouldPreventInPlaceSlotMerge(slot, incomingStack)
            ? ItemStack.EMPTY
            : slot.getItem();
    }
}
