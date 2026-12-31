package mycraft.yuyears.neofavoriteitems.legacy;

import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public final class SlotGuard {
   private static final boolean INSTALLED = hasField();
   private static final ThreadLocal<Boolean> INSIDE = new ThreadLocal<>();

   private SlotGuard() {
   }

   private static boolean hasField() {
      try {
         Slot.class.getDeclaredField("nfi20$slot");
         return true;
      } catch (RuntimeException | ReflectiveOperationException var1) {
         return false;
      }
   }

   public static boolean installed() {
      return INSTALLED;
   }

   public static boolean isItemValid(Slot var0, ItemStack var1) {
      return blocked(var0, null, var1);
   }

   public static boolean canTake(Slot var0, EntityPlayer var1) {
      return blocked(var0, var1, null);
   }

   public static boolean decrStackSize(Slot var0, int var1) {
      return blocked(var0, null, null);
   }

   public static boolean putStack(Slot var0, ItemStack var1) {
      return blocked(var0, null, var1);
   }

   private static boolean blocked(Slot var0, EntityPlayer var1, ItemStack var2) {
      if (!InventoryOperation.idle() && !Boolean.TRUE.equals(INSIDE.get())) {
         INSIDE.set(Boolean.TRUE);

         int var7;
         try {
            InventoryPlayer var3 = PlayerSlots.backing(var0);
            if (var3 != null) {
               if (var3.field_70458_d == null || var3.field_70458_d.field_70170_p == null) {
                  return false;
               }

               if (var1 != null && var3.field_70458_d != var1) {
                  return false;
               }

               int var15 = PlayerSlots.resolve(var0, var3);
               if (var15 < 0 || var15 >= 41) {
                  return false;
               }

               ClickType var19 = InventoryOperation.type(var3);
               if (var19 != ClickType.QUICK_MOVE && var19 != ClickType.PICKUP_ALL) {
                  return false;
               }

               Policy var22 = InventoryHooks.policy(var3, var15);
               if (var22 == null) {
                  return false;
               }

               if (var19 != ClickType.QUICK_MOVE || var2 == null || var2.func_190926_b()) {
                  var7 = InventoryOperation.button(var3);
                  boolean var8 = var22 == Policy.client ? Nfi.online() : serverRemote(var3);
                  NeoFavoriteItemsConfig var9 = var22 == Policy.client ? Nfi.rules() : Rules.local();
                  return var22.block(var9, var15, var0, var19, var7, var3.func_70445_o(), var8);
               }

               return InventoryHooks.skip(var0, var2);
            }

            if (!(var0 instanceof SlotItemHandler) && !AccessorySlots.custom()) {
               return false;
            }

            EntityPlayer var4 = InventoryOperation.clickPlayer();
            if (var4 == null || var1 != null && var4 != var1) {
               return false;
            }

            ClickType var5 = InventoryOperation.type(var4.field_71071_by);
            if (var5 != ClickType.QUICK_MOVE && var5 != ClickType.PICKUP_ALL) {
               return false;
            }

            int var6 = PlayerSlots.resolve(var0, var4.field_71071_by);
            if (!AccessorySlots.accessory(var6)) {
               return false;
            }

            if (var5 != ClickType.QUICK_MOVE || var2 == null || var2.func_190926_b()) {
               return EndpointPolicy.denied(var4, var6, var5 == ClickType.QUICK_MOVE ? Policy.Action.SHIFT : Policy.Action.DOUBLE);
            }

            return InventoryHooks.skip(var0, var2);
         } finally {
            INSIDE.remove();
         }

      } else {
         return false;
      }
   }

   private static boolean serverRemote(InventoryPlayer var0) {
      if (!(var0.field_70458_d instanceof EntityPlayerMP)) {
         return false;
      } else {
         ServerLocks var1 = ServerLocks.state(((EntityPlayerMP)var0.field_70458_d).field_71135_a);
         return var1 != null && var1.remote;
      }
   }
}
