package mycraft.yuyears.neofavoriteitems.legacy;

import java.util.Arrays;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;

public final class HandyView implements IItemHandlerModifiable {
   private final IItemHandler base;
   private final int[] map;
   private final boolean sorting;

   static boolean mergeEnabled(Container var0) {
      if (!var0.getClass().getName().equals("fi.dy.masa.enderutilities.inventory.container.ContainerHandyBag")) {
         return false;
      } else {
         try {
            return var0.getClass().getField("nfi151$merge") != null;
         } catch (Exception var2) {
            return false;
         }
      }
   }

   public static Slot destination(Slot var0, Container var1) {
      if (var0 != null && mergeEnabled(var1)) {
         try {
            EntityPlayer var2 = (EntityPlayer)var1.getClass().getField("player").get(var1);
            return InventoryHooks.protectedSlot(var2, var1, var0) ? null : var0;
         } catch (ReflectiveOperationException var3) {
            return null;
         }
      } else {
         return var0;
      }
   }

   static boolean installed() {
      try {
         return Class.forName("fi.dy.masa.enderutilities.item.ItemHandyBag").getField("nfi151$handy") != null;
      } catch (LinkageError | Exception var1) {
         return false;
      }
   }

   static boolean socketHit(Slot var0, ItemStack var1, ClickType var2) {
      if (var1 != null && !var1.func_190926_b()) {
         return var2 == ClickType.PICKUP_ALL
            ? var0.func_75216_d() && ItemStack.func_179545_c(var1, var0.func_75211_c())
            : !var0.func_75216_d() && var0.func_75214_a(var1);
      } else {
         return false;
      }
   }

   private static ServerLocks locks(EntityPlayer var0) {
      if (!(var0 instanceof EntityPlayerMP)) {
         return null;
      } else {
         ServerLocks var1 = ServerLocks.state(((EntityPlayerMP)var0).field_71135_a);
         return var1 != null && var1.guard() ? var1 : null;
      }
   }

   HandyView(IItemHandler var1, int[] var2) {
      this.base = var1;
      this.map = var2;
      this.sorting = true;
   }

   private HandyView(IItemHandler var1, long var2, int var4, int var5, boolean var6, boolean var7, EntityPlayer var8) {
      this.base = var1;
      this.sorting = false;
      Object var9 = null;
      if (var7) {
         try {
            Container var10 = var8.field_71070_bA;
            Object var11 = var10.getClass().getField("inventoryItemModular").get(var10);
            var9 = var11.getClass().getMethod("getModularItemStack").invoke(var11);
         } catch (ReflectiveOperationException var16) {
         }
      }

      int[] var17 = new int[var1.getSlots()];
      int var18 = 0;

      for (int var12 = var4; var12 < var5; var12++) {
         int var13 = var7 && var12 >= 41 ? 40 : var12;
         boolean var14 = var13 < 63 && (var2 & 1L << var13) != 0L;
         if (var7 && !var14) {
            ItemStack var15 = var1.getStackInSlot(var12);
            var14 = !var15.func_190926_b()
               && (var15 == var9 || var9 == null && var15.func_77973_b().getClass().getName().equals("fi.dy.masa.enderutilities.item.ItemHandyBag"));
         }

         if (!var14) {
            var17[var18++] = var12;
         } else if (!var6) {
            var17[var18++] = -1;
         }
      }

      this.map = Arrays.copyOf(var17, var18);
   }

   public static IItemHandlerModifiable bag(IItemHandlerModifiable var0, EntityPlayer var1) {
      ServerLocks var2 = locks(var1);
      long var3 = var2 == null ? 0L : var2.bagLocks(var1.field_71070_bA) & 36028797018963967L;
      return (IItemHandlerModifiable)(var3 == 0L ? var0 : new HandyView(var0, var3, 0, var0.getSlots(), false, false, var1));
   }

   public static IItemHandler player(IItemHandler var0, EntityPlayer var1) {
      ServerLocks var2 = locks(var1);
      return (IItemHandler)(var2 == null ? var0 : new HandyView(var0, var2.bits, 0, var0.getSlots(), false, true, var1));
   }

   public static void sort(IItemHandlerModifiable var0, Object var1, EntityPlayer var2) {
      try {
         Class var3 = var1.getClass();
         int var4 = var3.getField("first").getInt(var1);
         int var5 = var3.getField("lastExc").getInt(var1);
         if (var4 < 0 || var5 > var0.getSlots() || var5 <= var4) {
            return;
         }

         ServerLocks var6 = locks(var2);
         if (var6 != null) {
            boolean var7 = var0 != var2.field_71070_bA.getClass().getField("inventoryItemModular").get(var2.field_71070_bA);
            long var8 = var7 ? var6.bits : var6.bagLocks(var2.field_71070_bA);
            var0 = new HandyView((IItemHandler)var0, var8, var4, var5, true, var7, var2);
            if (var0.getSlots() < 2) {
               return;
            }

            var1 = var3.getConstructor(int.class, int.class).newInstance(0, var0.getSlots());
         }

         Class.forName("fi.dy.masa.enderutilities.util.InventoryUtils")
            .getMethod("sortInventoryWithinRange", IItemHandlerModifiable.class, var3)
            .invoke(null, var0, var1);
      } catch (RuntimeException | ReflectiveOperationException var10) {
         Audit.log("手提包整理失败 " + var10, true, var10);
      }
   }

   public int getSlots() {
      return this.map.length;
   }

   public int getSlotLimit(int var1) {
      return this.map[var1] < 0 ? 0 : this.base.getSlotLimit(this.map[var1]);
   }

   public ItemStack getStackInSlot(int var1) {
      return this.map[var1] < 0 ? ItemStack.field_190927_a : this.base.getStackInSlot(this.map[var1]);
   }

   public ItemStack insertItem(int var1, ItemStack var2, boolean var3) {
      int var4 = this.map[var1];
      if (var4 < 0) {
         return var2;
      } else {
         return !this.sorting
            ? this.base.insertItem(var4, var2, var3)
            : InventoryOperation.sorted(this.base, var4, () -> this.base.insertItem(var4, var2, var3));
      }
   }

   public ItemStack extractItem(int var1, int var2, boolean var3) {
      int var4 = this.map[var1];
      if (var4 < 0) {
         return ItemStack.field_190927_a;
      } else {
         return !this.sorting
            ? this.base.extractItem(var4, var2, var3)
            : InventoryOperation.sorted(this.base, var4, () -> this.base.extractItem(var4, var2, var3));
      }
   }

   public void setStackInSlot(int var1, ItemStack var2) {
      if (this.map[var1] >= 0) {
         ((IItemHandlerModifiable)this.base).setStackInSlot(this.map[var1], var2);
      }
   }

   public boolean isItemValid(int var1, ItemStack var2) {
      return this.map[var1] >= 0 && this.base.isItemValid(this.map[var1], var2);
   }
}
