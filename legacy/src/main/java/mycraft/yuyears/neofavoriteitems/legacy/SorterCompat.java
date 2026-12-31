package mycraft.yuyears.neofavoriteitems.legacy;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public final class SorterCompat {
   public static boolean hotbar(IInventory var0, int var1, int var2) {
      if (!(var0 instanceof InventoryPlayer)) {
         return false;
      } else {
         InventoryPlayer var3 = (InventoryPlayer)var0;
         return disallowed(var3, var1, Policy.Action.SWAP) || disallowed(var3, var2, Policy.Action.SWAP);
      }
   }

   public static boolean blockPick(InventoryPlayer var0, int var1) {
      if (var1 >= 0 && var1 < 36) {
         int var2 = var0.func_184433_k();
         return var2 != var1 && hotbar(var0, var1, var2);
      } else {
         return true;
      }
   }

   public static boolean blockCreativePick(InventoryPlayer var0, ItemStack var1) {
      int var2 = var0.func_184429_b(var1);
      if (var2 >= 0) {
         return var2 >= 9 && blockPick(var0, var2);
      } else {
         int var3 = var0.func_184433_k();
         if (disallowed(var0, var3, Policy.Action.SWAP)) {
            return true;
         } else {
            int var4 = var0.func_70447_i();
            return var4 >= 0 && !var0.func_70301_a(var3).func_190926_b() && disallowed(var0, var4, Policy.Action.SWAP);
         }
      }
   }

   public static boolean offhand(EntityPlayer var0, int var1) {
      return var1 < 0 || var1 >= 36 || disallowed(var0.field_71071_by, var1, Policy.Action.OFF) || disallowed(var0.field_71071_by, 40, Policy.Action.OFF);
   }

   private static boolean disallowed(InventoryPlayer var0, int var1, Policy.Action var2) {
      Policy var3 = InventoryHooks.policy(var0, var1);
      if (var3 == null) {
         return false;
      } else {
         boolean var4 = var3 == Policy.client ? Nfi.online() : ServerLocks.state(((EntityPlayerMP)var0.field_70458_d).field_71135_a).remote;
         boolean var5 = (var3 == Policy.client ? Nfi.rules() : Rules.local()).lockBehavior.preventSwap;
         return var3.denies(var1, var2, var5, var4);
      }
   }

   public static boolean dropoff(EntityPlayer var0, ItemStack var1) {
      InventoryPlayer var2 = var0.field_71071_by;

      for (int var3 = 0; var3 < 36; var3++) {
         if (var2.func_70301_a(var3) == var1) {
            Policy var4 = InventoryHooks.policy(var2, var3);
            return EndpointPolicy.denied(var0, var3, var4, Policy.Action.SHIFT);
         }
      }

      return false;
   }

   public static SorterCompat.Range range(IItemHandler var0, int var1, int var2) {
      if (var1 >= 0 && var2 <= var0.getSlots() && var1 < var2) {
         int[] var3 = new int[var2 - var1];
         int var4 = 0;
         boolean var5 = false;

         for (int var6 = var1; var6 < var2; var6++) {
            SlotItemHandler var7 = new SlotItemHandler(var0, var6, 0, 0);
            Policy var8 = policy(var7);
            if (var8 != null) {
               if (!var8.allow(PlayerSlots.resolve(var7, PlayerSlots.backing(var7)), Policy.Action.SORT)) {
                  continue;
               }

               var5 = true;
            }

            var3[var4++] = var6;
         }

         return var4 == var3.length && !var5
            ? new SorterCompat.Range(var0, var1, var2)
            : new SorterCompat.Range(new HandyView(var0, Arrays.copyOf(var3, var4)), 0, var4);
      } else {
         return new SorterCompat.Range(var0, var1, var2);
      }
   }

   private static Policy policy(Slot var0) {
      InventoryPlayer var1 = PlayerSlots.backing(var0);
      return var1 == null ? null : InventoryHooks.policy(var1, PlayerSlots.resolve(var0, var1));
   }

   private static boolean freezeSlot(Slot var0) {
      Policy var1 = policy(var0);
      if (var1 == null) {
         return false;
      } else {
         InventoryPlayer var2 = PlayerSlots.backing(var0);
         int var3 = PlayerSlots.resolve(var0, var2);
         return !var1.allow(var3, Policy.Action.SORT)
            || !var1.allow(var3, Policy.Action.STACK)
            || !var1.allow(var3, Policy.Action.LEFT)
            || !var1.allow(var3, Policy.Action.RIGHT)
            || var1 == Policy.client && Nfi.mandatory(Policy.Action.LEFT);
      }
   }

   private static boolean locked(Map<?, ?> var0, Object var1, int var2) {
      Object var3 = var0.get(var1);
      if (var3 instanceof List && var2 >= 0 && var2 < ((List)var3).size()) {
         Object var4 = ((List)var3).get(var2);
         return var4 instanceof Slot && freezeSlot((Slot)var4);
      } else {
         return false;
      }
   }

   public static boolean blockMove(Map<?, ?> var0, Object var1, int var2, Object var3, int var4) {
      return locked(var0, var1, var2) || locked(var0, var3, var4);
   }

   public static int nextEmpty(int var0, Object var1, Map<?, ?> var2, Object var3) {
      if (var0 >= 0 && locked(var2, var3, var0)) {
         try {
            Method var4 = var1.getClass().getMethod("isSlotEmpty", var3.getClass(), int.class);
            int var5 = ((List)var2.get(var3)).size();

            for (int var6 = var0 + 1; var6 < var5; var6++) {
               if (!locked(var2, var3, var6) && Boolean.TRUE.equals(var4.invoke(var1, var3, var6))) {
                  return var6;
               }
            }
         } catch (RuntimeException | ReflectiveOperationException var7) {
            Audit.log("Inventory Tweaks 空槽识别失败", true, var7);
         }

         return -1;
      } else {
         return var0;
      }
   }

   public static void freeze(Object var0) {
      try {
         Class var1 = var0.getClass();
         Field var2 = var1.getDeclaredField("containerMgr");
         Field var3 = var1.getDeclaredField("frozenSlots");
         Field var4 = var1.getDeclaredField("lockPriorities");
         var2.setAccessible(true);
         var3.setAccessible(true);
         var4.setAccessible(true);
         Object var5 = var2.get(var0);
         if (var5 == null || var3.get(var0) == null || var4.get(var0) == null) {
            return;
         }

         List var6 = (List)var5.getClass().getMethod("getSlots").invoke(var5);
         boolean[] var7 = (boolean[])((boolean[])var3.get(var0)).clone();
         int[] var8 = (int[])((int[])var4.get(var0)).clone();

         for (int var9 = 0; var9 < Math.min(var6.size(), Math.min(var7.length, var8.length)); var9++) {
            if (var6.get(var9) instanceof Slot && freezeSlot((Slot)var6.get(var9))) {
               var7[var9] = true;
               var8[var9] = Integer.MAX_VALUE;
            }
         }

         var3.set(var0, var7);
         var4.set(var0, var8);
      } catch (RuntimeException | ReflectiveOperationException var10) {
         Audit.log("Inventory Tweaks 整理适配失败", true, var10);
      }
   }

   public static final class Range {
      public final IItemHandler handler;
      public final int start;
      public final int end;

      Range(IItemHandler var1, int var2, int var3) {
         this.handler = var1;
         this.start = var2;
         this.end = var3;
      }
   }
}
