package mycraft.yuyears.neofavoriteitems.mixin;

import mycraft.yuyears.neofavoriteitems.application.ServerFavoriteService;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.block.CuttingBoardBlock", remap = false)
public abstract class CuttingBoardCompatMixin {
    @Inject(
        method = "useItemOn",
        at = @At(value = "INVOKE", target = "Lvectorwing/farmersdelight/common/block/entity/CuttingBoardBlockEntity;addItem(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"),
        cancellable = true,
        require = 0
    )
    private void neoFavoriteItems$guardPlacement(
        ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
        InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<ItemInteractionResult> cir
    ) {
        // Farmer's Delight always deposits the main hand, even for offhand interactions.
        if (!player.getAbilities().instabuild
            && ServerFavoriteService.shouldPreventHeldItemUse(player, InteractionHand.MAIN_HAND)) {
            cir.setReturnValue(ItemInteractionResult.FAIL);
        }
    }
}
