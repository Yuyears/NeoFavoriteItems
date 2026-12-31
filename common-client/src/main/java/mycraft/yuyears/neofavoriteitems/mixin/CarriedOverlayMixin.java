package mycraft.yuyears.neofavoriteitems.mixin;

import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.application.ClientFavoriteSyncService;
import mycraft.yuyears.neofavoriteitems.domain.LogicalSlotIndex;
import mycraft.yuyears.neofavoriteitems.render.OverlayMode;
import mycraft.yuyears.neofavoriteitems.render.OverlayProfileCompiler;
import mycraft.yuyears.neofavoriteitems.render.SlotRenderTarget;
import mycraft.yuyears.neofavoriteitems.render.pipeline.OverlayDrawEngine;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class CarriedOverlayMixin {
    @Unique private static final OverlayProfileCompiler neoFavoriteItems$profiles = new OverlayProfileCompiler();
    @Unique private static final OverlayDrawEngine neoFavoriteItems$engine = new OverlayDrawEngine();

    @Inject(method = "renderFloatingItem", at = @At("RETURN"))
    private void neoFavoriteItems$renderCarriedLock(GuiGraphics graphics, ItemStack stack, int x, int y,
                                                    String count, CallbackInfo ci) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (!ClientFavoriteSyncService.isCursorLocked(menu.containerId) || menu.getCarried().isEmpty()) return;
        var config = ConfigManager.getInstance();
        var profile = neoFavoriteItems$profiles.resolve(config.getConfig().overlay, OverlayMode.LOCKED, config.getRevision());
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(0, 0, 232);
            neoFavoriteItems$engine.renderOne(graphics, SlotRenderTarget.standard(LogicalSlotIndex.of(0), true, x, y), profile);
        } finally {
            graphics.pose().popPose();
        }
    }
}
