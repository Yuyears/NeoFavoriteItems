package mycraft.yuyears.neofavoriteitems.legacy;

import java.lang.reflect.Method;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.EntityEquipmentSlot.Type;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.SlotItemHandler;

public final class SlotProbe {
   private static final Method ARMOR = armorPredicate();
   private static final ThreadLocal<SlotProbe.Frame> CURRENT = new ThreadLocal<>();
   private static final int CLEAR = 1;
   private static final int SIMULATE = 2;
   private static final int RESTORE = 3;

   private static Method armorPredicate() {
      try {
         return Item.class.getMethod("isValidArmor", ItemStack.class, EntityEquipmentSlot.class, Entity.class);
      } catch (LinkageError | SecurityException | ReflectiveOperationException var1) {
         return null;
      }
   }

   public static ItemStack simulate(IItemHandlerModifiable var0, int var1, ItemStack var2, boolean var3) {
      if (!var3) {
         return var0.insertItem(var1, var2, false);
      } else if (var2.func_190926_b()) {
         return ItemStack.field_190927_a;
      } else {
         PlayerSlots.ProbeView var4 = PlayerSlots.probeView(var0, var1);
         if (var4 == null || var4.armor && ARMOR == null) {
            SlotProbe.Frame var123 = new SlotProbe.Frame(var0.getStackInSlot(var1), var2);
            SlotProbe.Frame var125 = CURRENT.get();
            CURRENT.set(var123);

            ItemStack var126;
            try {
               var123.phase = 1;
               if (!var123.old.func_190926_b()) {
                  var0.setStackInSlot(var1, ItemStack.field_190927_a);
               }

               if (var123.blocked || !var0.getStackInSlot(var1).func_190926_b()) {
                  var123.blocked = true;
                  return var2;
               }

               var123.phase = 2;
               var126 = var0.insertItem(var1, var2, true);
               if (var126 == var123.old) {
                  var126 = var126.func_77946_l();
               }
            } finally {
               try {
                  var123.phase = 3;
                  if (!ItemStack.func_77989_b(var0.getStackInSlot(var1), var123.snapshot)) {
                     if (ItemStack.func_77989_b(var123.old, var123.snapshot)) {
                        var0.setStackInSlot(var1, var123.old);
                     } else {
                        var123.blocked = true;
                        var0.setStackInSlot(var1, var123.snapshot);
                     }
                  }

                  if (!ItemStack.func_77989_b(var0.getStackInSlot(var1), var123.snapshot)) {
                     var123.blocked = true;
                     Audit.log("Handler failed to restore its simulated slot", false);
                  }
               } finally {
                  try {
                     if (var123.cleared && !var123.snapshot.func_190926_b() && var123.owner.func_70301_a(var123.index).func_190926_b()) {
                        var123.owner.func_70299_a(var123.index, var123.snapshot);
                        var123.blocked = true;
                        Audit.log("Recovered player stack after failed probe restoration", false);
                     }
                  } finally {
                     if (var125 == null) {
                        CURRENT.remove();
                     } else {
                        CURRENT.set(var125);
                     }
                  }
               }
            }

            return var123.blocked ? var2 : var126;
         } else {
            if (var4.armor) {
               EntityEquipmentSlot var5 = null;

               for (EntityEquipmentSlot var9 : EntityEquipmentSlot.values()) {
                  if (var9.func_188453_a() == Type.ARMOR && var9.func_188454_b() == var4.index - 36) {
                     var5 = var9;
                     break;
                  }
               }

               try {
                  if (var5 == null || !Boolean.TRUE.equals(ARMOR.invoke(var2.func_77973_b(), var2, var5, var4.inv.field_70458_d))) {
                     return var2;
                  }
               } catch (ReflectiveOperationException var120) {
                  Audit.log("Armor predicate failed", false);
                  return var2;
               }
            }

            if (!var0.isItemValid(var1, var2)) {
               return var2;
            } else {
               int var122 = Math.min(var2.func_77976_d(), var0.getSlotLimit(var1));
               if (var122 <= 0) {
                  return var2;
               } else if (var2.func_190916_E() <= var122) {
                  return ItemStack.field_190927_a;
               } else {
                  ItemStack var124 = var2.func_77946_l();
                  var124.func_190918_g(var122);
                  return var124;
               }
            }
         }
      }
   }

   public static boolean valid(boolean var0, SlotItemHandler var1, ItemStack var2) {
      return InventoryHooks.actualCandidate(var1, var2, var0);
   }

   public static int capacity(int var0, SlotItemHandler var1, ItemStack var2) {
      return var0 > 0 && !InventoryHooks.actualCandidate(var1, var2, true) ? 0 : var0;
   }

   static int write(InventoryPlayer var0, int var1, ItemStack var2) {
      SlotProbe.Frame var3 = CURRENT.get();
      if (var3 == null || var2 == null || InventoryHooks.policy(var0, var1) == null) {
         return 0;
      } else if (var3.phase == 1 && var2.func_190926_b()) {
         if (!var3.cleared && !var3.old.func_190926_b() && var0.func_70301_a(var1) == var3.old) {
            var3.owner = var0;
            var3.index = var1;
            var3.cleared = true;
            return -1;
         } else {
            var3.blocked = true;
            Audit.log("Unproven protected handler capacity probe", false);
            return 1;
         }
      } else if (var3.phase != 3 || var3.owner != var0 || var3.index != var1 || var2 != var3.old && var2 != var3.snapshot) {
         if (var3.phase != 2 && var3.phase != 3 && var3.phase != 1) {
            return 0;
         } else {
            var3.blocked = true;
            return 1;
         }
      } else {
         return -1;
      }
   }

   static boolean allowsSimulation(InventoryPlayer var0, int var1, ItemStack var2, boolean var3) {
      SlotProbe.Frame var4 = CURRENT.get();
      return var4 != null && var3 && var4.phase == 2 && var4.owner == var0 && var4.index == var1 && ItemStack.func_77989_b(var2, var4.request);
   }

   private static final class Frame {
      final ItemStack old;
      final ItemStack request;
      final ItemStack snapshot;
      InventoryPlayer owner;
      int index = -1;
      int phase;
      boolean blocked;
      boolean cleared;

      Frame(ItemStack var1, ItemStack var2) {
         this.old = var1;
         this.request = var2;
         this.snapshot = var1.func_77946_l();
      }
   }
}
