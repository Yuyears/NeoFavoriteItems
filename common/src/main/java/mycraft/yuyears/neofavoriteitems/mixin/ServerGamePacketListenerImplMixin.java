package mycraft.yuyears.neofavoriteitems.mixin;

import mycraft.yuyears.neofavoriteitems.application.FollowItemMove;
import mycraft.yuyears.neofavoriteitems.application.ServerFavoriteService;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    @Shadow public ServerPlayer player;
    @Unique private FollowItemMove neoFavoriteItems$swap;

    @Inject(
        method = "handlePlayerAction",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket;getAction()Lnet/minecraft/network/protocol/game/ServerboundPlayerActionPacket$Action;"),
        cancellable = true
    )
    private void neoFavoriteItems$guardOffhandSwapAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        if (packet.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND
            && ServerFavoriteService.shouldCancelOffhandSwap(player)) {
            ci.cancel();
        } else if (packet.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND) {
            neoFavoriteItems$swap = FollowItemMove.begin(player, player.containerMenu);
        }
    }

    @Inject(method = "handlePlayerAction", at = @At("RETURN"))
    private void neoFavoriteItems$finishSwap(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        if (neoFavoriteItems$swap != null) {
            neoFavoriteItems$swap.finish();
            neoFavoriteItems$swap = null;
        }
    }

    @Inject(method = "handleSetCreativeModeSlot", at = @At("HEAD"), cancellable = true)
    private void neoFavoriteItems$guardCreativeSlotSet(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        if (ServerFavoriteService.shouldCancelCreativeSlotSet(player, packet.getSlotNum(), packet.getItem())) {
            ci.cancel();
        }
    }
}
