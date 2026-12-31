package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.PlayerArmorInvWrapper;
import net.minecraftforge.items.wrapper.PlayerInvWrapper;
import net.minecraftforge.items.wrapper.PlayerMainInvWrapper;
import net.minecraftforge.items.wrapper.PlayerOffhandInvWrapper;
import net.minecraftforge.items.wrapper.RangedWrapper;

final class PlayerSlots {
   private static final Field MIN = range("minSlot");
   private static final Field BASE = range("compose");
   private static final Field CHILDREN = children();
   private static final ClassValue<Method> AE = new ClassValue<Method>() {
      protected Method computeValue(Class<?> var1) {
         for (Class var2 = var1; var2 != null; var2 = var2.getSuperclass()) {
            String var3 = var2.getName();
            if (var3.equals("appeng.container.slot.SlotPlayerInv") || var3.equals("appeng.container.slot.SlotPlayerHotBar")) {
               try {
                  return var2.getMethod("getItemHandler");
               } catch (RuntimeException | LinkageError | ReflectiveOperationException var5) {
                  return null;
               }
            }
         }

         return null;
      }
   };

   private static Field range(String var0) {
      try {
         Field var1 = RangedWrapper.class.getDeclaredField(var0);
         var1.setAccessible(true);
         return var1;
      } catch (Exception var2) {
         return null;
      }
   }

   static IItemHandler baublesInventory(EntityPlayer var0) {
      try {
         return var0 != null && PlayerSlots.Baubles.GET != null ? (IItemHandler)PlayerSlots.Baubles.GET.invoke(null, var0) : null;
      } catch (RuntimeException | LinkageError | ReflectiveOperationException var2) {
         return null;
      }
   }

   static boolean baublesOwner(Object var0, EntityPlayer var1) {
      if (var0 != null && var1 != null && PlayerSlots.Baubles.GET != null) {
         try {
            return var0 == PlayerSlots.Baubles.GET.invoke(null, var1);
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var3) {
            return false;
         }
      } else {
         return false;
      }
   }

   static int resolve(Slot var0, InventoryPlayer var1) {
      if (var0 != null && var1 != null) {
         int var2 = var0.getSlotIndex();
         if (var2 < 0) {
            return -1;
         } else if (var2 < 41 && owns(var0, var1, var2)) {
            return var2;
         } else if (!(var0 instanceof SlotItemHandler)) {
            return AccessorySlots.custom() ? AccessorySlots.resolve(var1.field_70458_d, var0.field_75224_c, var2) : -1;
         } else {
            try {
               IItemHandler var3 = ((SlotItemHandler)var0).getItemHandler();
               return unwrap(var3, var2, var1, null);
            } catch (RuntimeException | LinkageError | ReflectiveOperationException var4) {
               return -1;
            }
         }
      } else {
         return -1;
      }
   }

   static InventoryPlayer backing(Slot var0) {
      if (var0.field_75224_c instanceof InventoryPlayer) {
         return (InventoryPlayer)var0.field_75224_c;
      } else if (!(var0 instanceof SlotItemHandler)) {
         return null;
      } else {
         try {
            IItemHandler var1 = ((SlotItemHandler)var0).getItemHandler();
            if (var1 instanceof PlayerMainInvWrapper) {
               return ((PlayerMainInvWrapper)var1).getInventoryPlayer();
            } else if (!(var1 instanceof RangedWrapper) && !(var1 instanceof InvWrapper) && !(var1 instanceof CombinedInvWrapper)) {
               return null;
            } else {
               InventoryPlayer[] var2 = new InventoryPlayer[1];
               unwrap(var1, var0.getSlotIndex(), null, var2);
               return var2[0];
            }
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var3) {
            return null;
         }
      }
   }

   private static int unwrap(IItemHandler var0, int var1, InventoryPlayer var2, InventoryPlayer[] var3) throws IllegalAccessException {
      for (int var4 = 0; var4 < 16 && var0 != null && var1 >= 0 && var1 < var0.getSlots(); var4++) {
         if (var2 != null && AccessorySlots.custom() && (var0 instanceof InvWrapper || var0 instanceof RangedWrapper || var0 instanceof CombinedInvWrapper)) {
            int var5 = AccessorySlots.resolve(var2.field_70458_d, var0, var1);
            if (var5 >= 0) {
               return var5;
            }
         }

         if (var0 instanceof InvWrapper) {
            IInventory var11 = ((InvWrapper)var0).getInv();
            if (var3 != null && var11 instanceof InventoryPlayer && var1 < 41) {
               var3[0] = (InventoryPlayer)var11;
            }

            return var11 == var2 && var1 < 41 ? var1 : (var2 != null && AccessorySlots.custom() ? AccessorySlots.resolve(var2.field_70458_d, var11, var1) : -1);
         }

         if (var0 instanceof RangedWrapper && BASE != null && MIN != null) {
            var1 += MIN.getInt(var0);
            var0 = (IItemHandler)BASE.get(var0);
         } else {
            if (!(var0 instanceof CombinedInvWrapper) || CHILDREN == null) {
               return var2 == null ? -1 : AccessorySlots.resolve(var2.field_70458_d, var0, var1);
            }

            IItemHandler[] var10 = (IItemHandler[])CHILDREN.get(var0);
            var0 = null;

            for (IItemHandler var9 : var10) {
               if (var1 < var9.getSlots()) {
                  var0 = var9;
                  break;
               }

               var1 -= var9.getSlots();
            }
         }
      }

      return -1;
   }

   static PlayerSlots.ProbeView probeView(IItemHandler var0, int var1) {
      boolean var2 = false;

      try {
         for (int var3 = 0; var3 < 16 && var0 != null && var1 >= 0 && var1 < var0.getSlots(); var3++) {
            Class var4 = var0.getClass();
            if (var4 == InvWrapper.class) {
               IInventory var11 = ((InvWrapper)var0).getInv();
               return var11 != null && var11.getClass() == InventoryPlayer.class && var1 < 41
                  ? new PlayerSlots.ProbeView((InventoryPlayer)var11, var1, var2)
                  : null;
            }

            if (var4 == PlayerArmorInvWrapper.class) {
               var2 = true;
            }

            if ((
                  var4 == RangedWrapper.class
                     || var4 == PlayerMainInvWrapper.class
                     || var4 == PlayerArmorInvWrapper.class
                     || var4 == PlayerOffhandInvWrapper.class
               )
               && BASE != null
               && MIN != null) {
               var1 += MIN.getInt(var0);
               var0 = (IItemHandler)BASE.get(var0);
            } else {
               if (var4 != CombinedInvWrapper.class && var4 != PlayerInvWrapper.class || CHILDREN == null) {
                  return null;
               }

               IItemHandler[] var5 = (IItemHandler[])CHILDREN.get(var0);
               var0 = null;

               for (IItemHandler var9 : var5) {
                  if (var1 < var9.getSlots()) {
                     var0 = var9;
                     break;
                  }

                  var1 -= var9.getSlots();
               }
            }
         }
      } catch (RuntimeException | LinkageError | ReflectiveOperationException var10) {
      }

      return null;
   }

   static boolean socket(int var0) {
      return var0 >= 118 && var0 < 122;
   }

   static long bit(int var0) {
      return var0 >= 0 && var0 < 41 ? 1L << var0 : (COMMUNITY_FEATURES && var0 >= 96 && var0 < 118 ? 1L << var0 - 55 : 0L);
   }

   private static Field children() {
      try {
         Field var0 = CombinedInvWrapper.class.getDeclaredField("itemHandler");
         var0.setAccessible(true);
         return var0;
      } catch (RuntimeException | ReflectiveOperationException var1) {
         return null;
      }
   }

   static boolean owns(Slot var0, InventoryPlayer var1, int var2) {
      if (var0.field_75224_c == var1) {
         return true;
      } else if (var0.getClass() == Slot.class) {
         return false;
      } else {
         try {
            Object var3;
            if (var0 instanceof SlotItemHandler) {
               var3 = ((SlotItemHandler)var0).getItemHandler();
            } else {
               Method var4 = AE.get(var0.getClass());
               if (var4 == null) {
                  return false;
               }

               var3 = var4.invoke(var0);
            }

            if (var3 instanceof PlayerInvWrapper && CHILDREN != null) {
               IItemHandler[] var6 = (IItemHandler[])CHILDREN.get(var3);
               return var6.length > 0 && var6[0] instanceof PlayerMainInvWrapper && ((PlayerMainInvWrapper)var6[0]).getInventoryPlayer() == var1 && var2 < 41;
            } else {
               return var3 instanceof PlayerMainInvWrapper
                  ? var2 < 36 && ((PlayerMainInvWrapper)var3).getInventoryPlayer() == var1
                  : var3 != null && var3.getClass() == InvWrapper.class && ((InvWrapper)var3).getInv() == var1;
            }
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var5) {
            return false;
         }
      }
   }

   private static final class Baubles {
      static final Method GET = find();

      static Method find() {
         try {
            return Class.forName("baubles.api.BaublesApi").getMethod("getBaublesHandler", EntityPlayer.class);
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var1) {
            return null;
         }
      }
   }

   static final class ProbeView {
      final InventoryPlayer inv;
      final int index;
      final boolean armor;

      ProbeView(InventoryPlayer var1, int var2, boolean var3) {
         this.inv = var1;
         this.index = var2;
         this.armor = var3;
      }
   }
}
