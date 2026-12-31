package mycraft.yuyears.neofavoriteitems.api;

import mycraft.yuyears.neofavoriteitems.domain.LogicalSlotIndex;
import mycraft.yuyears.neofavoriteitems.legacy.ServerLocks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

/** Server-side NFI permissions for player inventory indices 0..40, not container slot IDs. */
public final class SlotLockApi {
    private SlotLockApi() {}

    public static boolean isLocked(EntityPlayer player, int index) {
        return player instanceof EntityPlayerMP && LogicalSlotIndex.isValid(index)
            && ServerLocks.storedLock((EntityPlayerMP) player, index);
    }

    public static boolean canExtract(EntityPlayer player, int index) {
        return canTransfer(player, index, false);
    }

    public static boolean canInsert(EntityPlayer player, int index) {
        return canTransfer(player, index, true);
    }

    private static boolean canTransfer(EntityPlayer player, int index, boolean inserting) {
        return player != null && LogicalSlotIndex.isValid(index) && (!(player instanceof EntityPlayerMP)
            || ServerLocks.allowsTransfer((EntityPlayerMP) player, index, inserting));
    }
}
