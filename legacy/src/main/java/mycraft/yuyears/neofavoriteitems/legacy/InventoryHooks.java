package mycraft.yuyears.neofavoriteitems.legacy;

import java.util.ArrayList;
import java.util.List;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.ServerConfigAccess;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

public final class InventoryHooks {
   static Policy policy(InventoryPlayer var0, int var1) {
      if (var0 != null && var1 >= 0 && var1 < 41) {
         EntityPlayer var2 = var0.field_70458_d;
         if (var2 instanceof EntityPlayerMP) {
            ServerLocks var3 = ServerLocks.state(((EntityPlayerMP)var2).field_71135_a);
            return var3 != null && var3.guard() && var3.locked(var1) ? var3.policy : null;
         } else {
            return var2 != null && var2.field_70170_p != null && var2.field_70170_p.field_72995_K ? ClickGuard.local(var0, var1) : null;
         }
      } else {
         return null;
      }
   }

   public static ItemStack topOffCandidate(InventoryPlayer var0, int var1) {
      ItemStack var2 = var0.func_70301_a(var1);
      if (var2.func_190926_b()) {
         return var2;
      } else {
         Policy var3 = policy(var0, var1);
         return var3 != null && !var3.allow(var1, Policy.Action.PICK) ? ItemStack.field_190927_a : var2;
      }
   }

   static boolean accepts(InventoryPlayer var0, int var1, ItemStack var2, boolean var3) {
      Policy var4 = policy(var0, var1);
      if (var4 == null) {
         return true;
      } else {
         if (var3) {
            Policy.Action var5 = InventoryOperation.type(var0) == ClickType.QUICK_MOVE ? Policy.Action.SHIFT : Policy.Action.PICK;
            if (var5 == Policy.Action.SHIFT ? EndpointPolicy.denied(var0.field_70458_d, var1, var4, var5) : !var4.allow(var1, var5)) {
               return false;
            }
         }

         return var4.accepts(var1, var0.func_70301_a(var1), var2, var4 == Policy.client ? ServerConfigAccess.rules() : Rules.local());
      }
   }

   public static int choose(int var0, InventoryPlayer var1, ItemStack var2, boolean var3) {
      return var0 >= 0 && var2 != null && !var2.func_190926_b() && !accepts(var1, var0, var2, true) ? destination(var1, var2, var3) : var0;
   }

   private static boolean partial(ItemStack var0, ItemStack var1, int var2) {
      return !var0.func_190926_b()
         && var0.func_77985_e()
         && var0.func_190916_E() < Math.min(var0.func_77976_d(), var2)
         && ItemHandlerHelper.canItemStacksStack(var0, var1);
   }

   private static int destination(InventoryPlayer var0, ItemStack var1, boolean var2) {
      for (int var3 = var2 ? 0 : -2; var3 < 36; var3++) {
         int var4 = var3 == -2 ? var0.field_70461_c : (var3 == -1 ? 40 : var3);
         if (var4 >= 0 && var4 <= 40) {
            ItemStack var5 = var0.func_70301_a(var4);
            if ((var2 ? var5.func_190926_b() : partial(var5, var1, var0.func_70297_j_())) && accepts(var0, var4, var1, true)) {
               return var4;
            }
         }
      }

      return -1;
   }

   public static boolean pickup(InventoryPlayer var0, ItemStack var1) {
      if (var1 == null || var1.func_190926_b()) {
         return false;
      } else if (var0.field_70458_d instanceof EntityPlayerMP && var1.func_77985_e()) {
         ServerLocks var2 = ServerLocks.state(((EntityPlayerMP)var0.field_70458_d).field_71135_a);
         if (var2 != null && var2.guard()) {
            for (long var3 = var2.bits & 1168231104511L; var3 != 0L; var3 &= var3 - 1L) {
               int var5 = Long.numberOfTrailingZeros(var3);
               if (!var2.policy.allow(var5, Policy.Action.PICK) && partial(var0.func_70301_a(var5), var1, var0.func_70297_j_())) {
                  return pickupFiltered(var0, var1);
               }
            }
         }

         return var0.func_70441_a(var1);
      } else {
         return var0.func_70441_a(var1);
      }
   }

   private static boolean pickupFiltered(InventoryPlayer var0, ItemStack var1) {
      for (int var2 = 0; var2 < 37 && !var1.func_190926_b(); var2++) {
         int var3 = destination(var0, var1, false);
         if (var3 < 0) {
            var3 = destination(var0, var1, true);
         }

         if (var3 < 0) {
            break;
         }

         ItemStack var4 = var0.func_70301_a(var3);
         int var5 = Math.min(var0.func_70297_j_(), var4.func_190926_b() ? var1.func_77976_d() : var4.func_77976_d()) - var4.func_190916_E();
         if (var5 <= 0) {
            break;
         }

         int var6 = var1.func_190916_E();
         int var7 = Math.max(0, var6 - var5);
         if (var7 > 0) {
            var1.func_190920_e(var6 - var7);
         }

         try {
            var0.func_191971_c(var3, var1);
         } finally {
            if (var7 > 0) {
               var1.func_190920_e(var1.func_190916_E() + var7);
            }
         }

         if (var1.func_190916_E() >= var6) {
            break;
         }
      }

      return var1.func_190926_b();
   }

   public static boolean collect(Container var0, ItemStack var1, Slot var2, EntityPlayer var3) {
      if (!var0.func_94530_a(var1, var2)) {
         return false;
      } else {
         int var4 = ServerLocks.index(var3, var0, var2);
         if (var4 < 0) {
            return true;
         } else if (PlayerSlots.socket(var4) && protectedSlot(var3, var0, var2)) {
            return false;
         } else if (var3 instanceof EntityPlayerMP) {
            ServerLocks var5 = ServerLocks.state(((EntityPlayerMP)var3).field_71135_a);
            return var5 == null
               || !var5.guard()
               || !var5.protects(var4, var5.bagLocks(var0))
               || !var5.policy.block(Rules.local(), var4, var2, ClickType.PICKUP_ALL, 0, var1, var5.remote);
         } else {
            return !var3.field_70170_p.field_72995_K || ClickGuard.collect(var4, var2, var1);
         }
      }
   }

   public static boolean actualCandidate(Object var0, ItemStack var1, boolean var2) {
      if (var2 && var0 instanceof Slot) {
         EntityPlayer var3 = InventoryOperation.clickPlayer();
         return var3 == null || InventoryOperation.type(var3.field_71071_by) != ClickType.QUICK_MOVE || !skip((Slot)var0, var1);
      } else {
         return var2;
      }
   }

   public static boolean actualSource(Object var0, EntityPlayer var1, boolean var2) {
      if (var2 && var0 instanceof Slot && var1 == InventoryOperation.clickPlayer()) {
         ClickType var3 = InventoryOperation.type(var1.field_71071_by);
         if (var3 != ClickType.QUICK_MOVE && var3 != ClickType.PICKUP_ALL) {
            return var2;
         } else {
            Slot var4 = (Slot)var0;
            Container var5 = var1.field_71070_bA;
            if (var5 != null && protectedSlot(var1, var5, var4)) {
               int var6 = var1 instanceof EntityPlayerMP ? ServerLocks.index(var1, var5, var4) : ClickGuard.localIndex(var4);
               if (PlayerSlots.socket(var6)) {
                  return false;
               } else {
                  Policy var7 = var6 >= 41 && var6 < 96
                     ? (var1 instanceof EntityPlayerMP ? ServerLocks.state(((EntityPlayerMP)var1).field_71135_a).policy : Policy.client)
                     : EndpointPolicy.at(var1, var6);
                  return !EndpointPolicy.denied(var1, var6, var7, var3 == ClickType.QUICK_MOVE ? Policy.Action.SHIFT : Policy.Action.DOUBLE);
               }
            } else {
               return var2;
            }
         }
      } else {
         return var2;
      }
   }

   public static boolean validDestination(Slot var0, ItemStack var1, boolean var2) {
      return var2 && !skip(var0, var1);
   }

   public static boolean skip(Slot var0, ItemStack var1) {
      EntityPlayer var2 = InventoryOperation.clickPlayer();
      if (var2 != null && var2.field_71070_bA != null && InventoryOperation.type(var2.field_71071_by) == ClickType.QUICK_MOVE) {
         Container var3 = var2.field_71070_bA;
         int var4 = var2 instanceof EntityPlayerMP ? ServerLocks.index(var2, var3, var0) : ClickGuard.localIndex(var0);
         if (var4 >= 41 && protectedSlot(var2, var3, var0)) {
            if (PlayerSlots.socket(var4)) {
               return true;
            }

            boolean var11 = var2 instanceof EntityPlayerMP;
            Policy var12 = var11 ? ServerLocks.state(((EntityPlayerMP)var2).field_71135_a).policy : Policy.client;
            NeoFavoriteItemsConfig var13 = var11 ? Rules.local() : Nfi.rules();
            boolean var8 = var11 ? ServerLocks.state(((EntityPlayerMP)var2).field_71135_a).remote : Nfi.online();
            return var12.block(var13, var4, var0, ClickType.QUICK_MOVE, 0, var1, var8) || !var12.accepts(var4, var0.func_75211_c(), var1, var13);
         }
      }

      InventoryPlayer var9 = PlayerSlots.backing(var0);
      if (var9 == null) {
         return false;
      } else {
         int var10 = PlayerSlots.resolve(var0, var9);
         Policy var5 = policy(var9, var10);
         if (var5 == null) {
            return false;
         } else if (var2 != null && var2.field_71071_by != var9) {
            return !accepts(var9, var10, var1, true);
         } else {
            boolean var6 = var9.field_70458_d instanceof EntityPlayerMP;
            boolean var7 = var6 ? ServerLocks.state(((EntityPlayerMP)var9.field_70458_d).field_71135_a).remote : Nfi.online();
            return var5.block(var6 ? Rules.local() : Nfi.rules(), var10, var0, ClickType.QUICK_MOVE, 0, var1, var7) || !accepts(var9, var10, var1, false);
         }
      }
   }

   static boolean protectedSlot(EntityPlayer var0, Container var1, Slot var2) {
      if (var0 instanceof EntityPlayerMP) {
         ServerLocks var3 = ServerLocks.state(((EntityPlayerMP)var0).field_71135_a);
         return var3 != null && var3.guard() && var3.protects(ServerLocks.index(var0, var1, var2), var3.bagLocks(var1));
      } else {
         return var0 != null && var0.field_70170_p.field_72995_K && ClickGuard.protectedSlot(var2);
      }
   }

   public static boolean blocked(EntityPlayer var0, Container var1, Object var2) {
      Slot var3 = bogoSlot(var2);
      return var3 == null || protectedSlot(var0, var1, var3);
   }

   public static List<?> shortcut(List<?> var0, EntityPlayer var1, Container var2) {
      ArrayList var3 = new ArrayList();

      for (Object var5 : var0) {
         if (!blocked(var1, var2, var5)) {
            var3.add(var5);
         }
      }

      return (List<?>)(var3.size() == var0.size() ? var0 : var3);
   }

   public static List<?> sortable(List<?> var0, EntityPlayer var1, Container var2) {
      if (var0 == null) {
         return null;
      } else {
         ArrayList var3 = new ArrayList();

         for (Object var5 : var0) {
            Slot var6 = bogoSlot(var5);
            if (var6 != null) {
               int var7 = var1 instanceof EntityPlayerMP ? ServerLocks.index(var1, var2, var6) : ClickGuard.localIndex(var6);
               if (var7 >= 0 && protectedSlot(var1, var2, var6)) {
                  Policy var8 = var1 instanceof EntityPlayerMP ? ServerLocks.state(((EntityPlayerMP)var1).field_71135_a).policy : Policy.client;
                  if (!var8.allow(var7, Policy.Action.SORT) || PlayerSlots.socket(var7)) {
                     continue;
                  }
               }
            }

            var3.add(var5);
         }

         return (List<?>)(var3.size() == var0.size() ? var0 : var3);
      }
   }

   private static Slot bogoSlot(Object var0) {
      if (var0 == null) {
         return null;
      } else if (var0 instanceof Slot) {
         return (Slot)var0;
      } else {
         try {
            Class var1 = Class.forName("com.cleanroommc.bogosorter.api.ISlot", false, var0.getClass().getClassLoader());
            return (Slot)var1.getMethod("bogo$getRealSlot").invoke(var0);
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var2) {
            return null;
         }
      }
   }

   public static boolean refill(InventoryPlayer var0, int var1, List<Integer> var2) {
      Policy var3 = policy(var0, var1);
      if (var3 != null && !var3.allow(var1, Policy.Action.REFILL)) {
         return true;
      } else {
         for (int var4 = var2.size() - 1; var4 >= 0; var4--) {
            int var5 = (Integer)var2.get(var4);
            var3 = policy(var0, var5);
            if (var3 != null && !var3.allow(var5, Policy.Action.REFILL)) {
               var2.remove(var4);
            }
         }

         return var2.isEmpty();
      }
   }
}
