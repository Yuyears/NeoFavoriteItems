package mycraft.yuyears.neofavoriteitems.legacy;

import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;

final class EndpointPolicy {
   static Policy at(EntityPlayer var0, int var1) {
      if (var1 < 41) {
         return InventoryHooks.policy(var0.field_71071_by, var1);
      } else if (!AccessorySlots.accessory(var1)) {
         return null;
      } else if (var0 instanceof EntityPlayerMP) {
         ServerLocks var2 = ServerLocks.state(((EntityPlayerMP)var0).field_71135_a);
         return var2 != null && var2.guard() && var2.locked(var1) ? var2.policy : null;
      } else {
         return var0.field_70170_p != null && var0.field_70170_p.field_72995_K ? ClickGuard.local(var0.field_71071_by, var1) : null;
      }
   }

   static NeoFavoriteItemsConfig rules(EntityPlayer var0) {
      return var0 instanceof EntityPlayerMP ? Rules.local() : Nfi.rules();
   }

   static boolean remote(EntityPlayer var0) {
      if (!(var0 instanceof EntityPlayerMP)) {
         return Nfi.online();
      } else {
         ServerLocks var1 = ServerLocks.state(((EntityPlayerMP)var0).field_71135_a);
         return var1 != null && var1.remote;
      }
   }

   static boolean denied(EntityPlayer var0, int var1, Policy var2, Policy.Action var3) {
      return var2 != null && var2.denies(var1, var3, Rules.enforced(rules(var0).lockBehavior, var3), remote(var0));
   }

   static boolean denied(EntityPlayer var0, int var1, Policy.Action var2) {
      return denied(var0, var1, at(var0, var1), var2);
   }

   static boolean source(EntityPlayer var0, EnumHand var1) {
      if (var1 == null) {
         return true;
      } else {
         int var2 = var1 == EnumHand.OFF_HAND ? 40 : var0.field_71071_by.field_70461_c;
         Policy var3 = at(var0, var2);
         return !denied(var0, var2, var3, Policy.Action.RIGHT) && !denied(var0, var2, var3, Policy.Action.USE);
      }
   }

   static boolean equip(EntityPlayer var0, int var1, ItemStack var2, ItemStack var3, Policy.Action var4) {
      Policy var5 = at(var0, var1);
      if (var5 == null) {
         return true;
      } else {
         return denied(var0, var1, var5, var4) ? false : !var2.func_190926_b() || var5.accepts(var1, var2, var3, rules(var0));
      }
   }

   static boolean entireSwap(EntityPlayer var0, Slot var1, int var2) {
      if (var1 != null && var2 >= 0 && var2 < 9) {
         ItemStack var3 = var1.func_75211_c();
         ItemStack var4 = var0.field_71071_by.func_70301_a(var2);
         if (var3.func_190926_b() || var1.func_82869_a(var0) && var3.func_190916_E() <= Math.min(var3.func_77976_d(), var0.field_71071_by.func_70297_j_())) {
            if (var4.func_190926_b()) {
               return true;
            } else if (!var1.func_75214_a(var4)) {
               return false;
            } else {
               int var5 = var1.func_178170_b(var4);
               return var4.func_190916_E() <= Math.min(var4.func_77976_d(), var5);
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
