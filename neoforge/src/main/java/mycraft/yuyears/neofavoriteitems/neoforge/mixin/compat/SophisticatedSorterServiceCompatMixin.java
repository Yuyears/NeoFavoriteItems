package mycraft.yuyears.neofavoriteitems.neoforge.mixin.compat;

import java.util.List;
import mycraft.yuyears.neofavoriteitems.application.ServerFavoriteService;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "com.sighs.sophisticatedsorter.common.SorterService", remap = false)
public abstract class SophisticatedSorterServiceCompatMixin {
    // 1.1.1 uses the same inventory indices for both collection and write-back.
    @ModifyVariable(method = "sortInventory", at = @At("STORE"), ordinal = 0)
    private List<Integer> neoFavoriteItems$excludeLockedSlots(List<Integer> slots, Object player) {
        if (player instanceof Player sortingPlayer) {
            slots.removeIf(index -> ServerFavoriteService.shouldProtectInventorySlotForExternalMove(
                sortingPlayer.getInventory(), index));
        }
        return slots;
    }
}
