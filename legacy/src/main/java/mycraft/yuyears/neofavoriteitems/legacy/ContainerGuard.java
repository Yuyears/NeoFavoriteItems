package mycraft.yuyears.neofavoriteitems.legacy;

import java.util.function.IntPredicate;
import java.util.function.ToIntFunction;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

final class ContainerGuard {
   private ContainerGuard() {
   }

   static boolean blocks(
      EntityPlayer var0,
      Container var1,
      Slot var2,
      int var3,
      ClickType var4,
      Policy var5,
      NeoFavoriteItemsConfig var6,
      boolean var7,
      boolean var8,
      boolean var9,
      ToIntFunction<Slot> var10,
      IntPredicate var11
   ) {
      boolean var12 = SlotGuard.installed();
      if (var4 != ClickType.PICKUP_ALL || (!var12 || var9) && !Transfer.scopedCollect(var1)) {
         int var13 = var10.applyAsInt(var2);
         ItemStack var14 = var0.field_71071_by.func_70445_o();
         boolean var15 = var11.test(var13);
         if (!var15 || !PlayerSlots.socket(var13) && !var5.block(var6, var13, var2, var4, var3, var14, var7)) {
            if (var4 == ClickType.SWAP && var3 >= 0 && var3 < 9) {
               boolean var20 = var11.test(var3);
               return var20 && var5.block(var6, var3, null, var4, var3, null, var7)
                  ? true
                  : (var15 || var20) && var2 != null && var13 != var3 && !EndpointPolicy.entireSwap(var0, var2, var3);
            } else if (var4 != ClickType.PICKUP_ALL && var4 != ClickType.QUICK_MOVE) {
               return false;
            } else if (!var12 || var9 && (var4 != ClickType.QUICK_MOVE || !Transfer.scopedQuick(var1))) {
               ItemStack var16 = var4 == ClickType.PICKUP_ALL ? var14 : (var2 == null ? ItemStack.field_190927_a : var2.func_75211_c());
               if (var4 == ClickType.QUICK_MOVE && var8 && HandyView.mergeEnabled(var1)) {
                  return false;
               } else {
                  for (Slot var18 : var1.field_75151_b) {
                     int var19 = var10.applyAsInt(var18);
                     if (var19 >= 0 && (!var12 || var19 >= 41) && var11.test(var19)) {
                        if (PlayerSlots.socket(var19)) {
                           if (HandyView.socketHit(var18, var16, var4)) {
                              return true;
                           }
                        } else if ((
                              var4 == ClickType.QUICK_MOVE
                                 ? var5.block(var6, var19, var18, var4, var3, var16, var7) || !var5.accepts(var19, var18.func_75211_c(), var16, var6)
                                 : var5.block(var6, var19, var18, var4, var3, var16, var7)
                           )
                           && Transfer.hits(var1, var13, var19, var18, var16, var4)) {
                           Audit.log(var4 + " #" + var13 + " → #" + var19 + " · " + (var12 ? "扩展槽" : "槽位守卫未加载") + " · " + var1.getClass().getName(), false);
                           return true;
                        }
                     }
                  }

                  return false;
               }
            } else {
               return false;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }
}
