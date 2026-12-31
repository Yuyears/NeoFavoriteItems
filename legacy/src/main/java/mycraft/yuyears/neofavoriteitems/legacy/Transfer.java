package mycraft.yuyears.neofavoriteitems.legacy;

import java.lang.reflect.Method;
import java.util.Arrays;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.SlotItemHandler;

final class Transfer {
   private static final ClassValue<Boolean> VANILLA_COLLECT = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> var1) {
         for (Method var5 : var1.getMethods()) {
            if ((var5.getName().equals("slotClick") || var5.getName().equals("func_184996_a"))
               && Arrays.equals((Object[])var5.getParameterTypes(), (Object[])(new Class[]{int.class, int.class, ClickType.class, EntityPlayer.class}))) {
               return var5.getDeclaringClass() == Container.class && Transfer.hasMerge();
            }
         }

         return false;
      }
   };
   private static final ClassValue<Boolean> KNOWN_QUICK = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> var1) {
         if (Transfer.hasMerge() && Transfer.VANILLA_COLLECT.get(var1)) {
            for (Class var2 = var1; var2 != null; var2 = var2.getSuperclass()) {
               for (Method var6 : var2.getDeclaredMethods()) {
                  if ((var6.getName().equals("mergeItemStack") || var6.getName().equals("func_75135_a")) && var2 != Container.class) {
                     return false;
                  }
               }
            }

            for (Method var12 : var1.getMethods()) {
               if ((var12.getName().equals("transferStackInSlot") || var12.getName().equals("func_82846_b"))
                  && Arrays.equals((Object[])var12.getParameterTypes(), (Object[])(new Class[]{EntityPlayer.class, int.class}))) {
                  Class var13 = var12.getDeclaringClass();
                  if (var13 != ContainerChest.class && var13 != ContainerPlayer.class) {
                     try {
                        return var13.getDeclaredField("nfi18$equip") != null;
                     } catch (NoSuchFieldException var8) {
                        return false;
                     }
                  }

                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      }
   };
   private static final ClassValue<Boolean> AE_DESTINATIONS = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> var1) {
         try {
            return var1.getField("nfi152$destinations") != null;
         } catch (LinkageError | ReflectiveOperationException var3) {
            return false;
         }
      }
   };

   static boolean scopedCollect(Container var0) {
      try {
         return VANILLA_COLLECT.get(var0.getClass());
      } catch (RuntimeException | LinkageError var2) {
         return false;
      }
   }

   static boolean scopedQuick(Container var0) {
      try {
         return KNOWN_QUICK.get(var0.getClass());
      } catch (RuntimeException | LinkageError var2) {
         return false;
      }
   }

   static boolean aePlayer(Slot var0) {
      if (var0 == null) {
         return false;
      } else {
         String var1 = var0.getClass().getName();
         return var1.equals("appeng.container.slot.SlotPlayerInv") || var1.equals("appeng.container.slot.SlotPlayerHotBar");
      }
   }

   static boolean hasMerge() {
      try {
         Container.class.getDeclaredField("nfi15$merge");
         return true;
      } catch (Exception var1) {
         return false;
      }
   }

   static boolean aeDestinations(Container var0) {
      return AE_DESTINATIONS.get(var0.getClass());
   }

   static boolean hits(Container var0, int var1, int var2, Slot var3, ItemStack var4, ClickType var5) {
      if (var5 == ClickType.QUICK_MOVE) {
         if (var0 instanceof ContainerPlayer) {
            if (var1 >= 0 && var1 < 36 && var2 < 36 && var1 < 9 == var2 < 9) {
               return false;
            }

            if (var2 >= 36 && !var3.func_75214_a(var4)) {
               return false;
            }
         } else {
            if (var1 >= 0 && var1 < 41 == var2 < 41) {
               return false;
            }

            if (var2 >= 36 && var2 < 41) {
               return false;
            }
         }
      }

      ItemStack var6 = var3.func_75211_c();
      if (var5 == ClickType.QUICK_MOVE && var3 instanceof SlotItemHandler && var2 >= 0 && var2 < 36 && PlayerSlots.backing(var3) != null) {
         if (var4.func_190926_b()) {
            return false;
         } else {
            int var7 = Math.min(var4.func_77976_d(), var3.func_75219_a());
            return var6.func_190926_b() ? var7 > 0 : var6.func_190916_E() < var7 && ItemHandlerHelper.canItemStacksStack(var6, var4);
         }
      } else {
         if (var6.func_190926_b()) {
            if (var5 == ClickType.QUICK_MOVE) {
               return !var4.func_190926_b() && var3.func_75214_a(var4) && var3.func_178170_b(var4) > 0;
            }
         } else if ((var4.func_190926_b() || ItemHandlerHelper.canItemStacksStack(var6, var4))
            && (var5 == ClickType.PICKUP_ALL || var6.func_190916_E() < Math.min(var6.func_77976_d(), var3.func_178170_b(var6)))) {
            return true;
         }

         return false;
      }
   }
}
