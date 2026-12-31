package mycraft.yuyears.neofavoriteitems.legacy;

import java.util.function.Supplier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

public final class InventoryOperation {
   private static final ThreadLocal<InventoryOperation> CURRENT = new ThreadLocal<>();
   private final InventoryPlayer inventory;
   private final ClickType type;
   private final int source;
   private final int button;

   private InventoryOperation(EntityPlayer var1, Container var2, int var3, int var4, ClickType var5) {
      this.inventory = var1.field_71071_by;
      this.type = var5;
      this.button = var4;
      this.source = var3 >= 0 && var3 < var2.field_75151_b.size() ? PlayerSlots.resolve(var2.func_75139_a(var3), this.inventory) : -1;
   }

   private InventoryOperation(InventoryPlayer var1, int var2) {
      this.inventory = var1;
      this.source = var2;
      this.type = null;
      this.button = -1;
   }

   static ItemStack sorted(IItemHandler var0, int var1, Supplier<ItemStack> var2) {
      SlotItemHandler var3 = new SlotItemHandler(var0, var1, 0, 0);
      InventoryPlayer var4 = PlayerSlots.backing(var3);
      if (var4 == null) {
         return (ItemStack)var2.get();
      } else {
         int var5 = PlayerSlots.resolve(var3, var4);
         if (var5 < 0) {
            return (ItemStack)var2.get();
         } else {
            InventoryOperation var6 = CURRENT.get();
            CURRENT.set(new InventoryOperation(var4, var5));

            ItemStack var7;
            try {
               var7 = (ItemStack)var2.get();
            } finally {
               if (var6 == null) {
                  CURRENT.remove();
               } else {
                  CURRENT.set(var6);
               }
            }

            return var7;
         }
      }
   }

   public static ItemStack click(Container var0, int var1, int var2, ClickType var3, EntityPlayer var4) {
      InventoryOperation var5 = CURRENT.get();
      InventoryOperation var6 = new InventoryOperation(var4, var0, var1, var2, var3);
      FavoriteMove var7 = var5 == null ? FavoriteMove.before(var4, var3) : null;
      CURRENT.set(var6);

      ItemStack var8;
      try {
         var8 = var0.func_184996_a(var1, var2, var3, var4);
      } finally {
         if (var5 == null) {
            CURRENT.remove();
         } else {
            CURRENT.set(var5);
         }
      }

      if (var7 != null) {
         var7.after(var4);
      }

      if (var4 instanceof EntityPlayerMP
         && var4.field_71075_bZ.field_75098_d
         && var0 == var4.field_71069_bz
         && (var3 == ClickType.SWAP || var3 == ClickType.THROW)) {
         ServerLocks.syncCreative((EntityPlayerMP)var4, var6.source, var2, var3);
      }

      return var8;
   }

   static EntityPlayer clickPlayer() {
      InventoryOperation var0 = CURRENT.get();
      return var0 != null && var0.type != null ? var0.inventory.field_70458_d : null;
   }

   static boolean idle() {
      return CURRENT.get() == null;
   }

   static boolean active(InventoryPlayer var0) {
      InventoryOperation var1 = CURRENT.get();
      return var1 != null && var1.inventory == var0;
   }

   static ClickType type(InventoryPlayer var0) {
      InventoryOperation var1 = CURRENT.get();
      return var1 != null && var1.inventory == var0 ? var1.type : null;
   }

   static int button(InventoryPlayer var0) {
      InventoryOperation var1 = CURRENT.get();
      return var1 != null && var1.inventory == var0 ? var1.button : -1;
   }

   static Policy.Action action(InventoryPlayer var0, int var1) {
      InventoryOperation var2 = CURRENT.get();
      if (var2 == null || var2.inventory != var0) {
         return null;
      } else if (var2.type == null) {
         return var1 == var2.source ? Policy.Action.SORT : null;
      } else if (var2.type == ClickType.QUICK_MOVE) {
         return Policy.Action.SHIFT;
      } else if (var2.type == ClickType.PICKUP_ALL) {
         return Policy.Action.DOUBLE;
      } else if (var2.type == ClickType.QUICK_CRAFT) {
         return Policy.Action.DRAG;
      } else if (var2.type == ClickType.SWAP && var1 == var2.button) {
         return Policy.Action.SWAP;
      } else if (var2.source != var1) {
         return null;
      } else {
         switch (var2.type) {
            case SWAP:
               return Policy.Action.SWAP;
            case THROW:
               return var2.button == 1 ? Policy.Action.THROW : Policy.Action.DROP;
            case PICKUP:
               return var2.button == 1 ? Policy.Action.RIGHT : Policy.Action.LEFT;
            default:
               return null;
         }
      }
   }

   static InventoryPlayer owner(Object var0) {
      if (var0 instanceof InventoryOperation.PlayerView) {
         return ((InventoryOperation.PlayerView)var0).nfi152$owner();
      } else {
         if (var0 instanceof InvWrapper) {
            IInventory var1 = ((InvWrapper)var0).getInv();
            if (var1 instanceof InventoryPlayer) {
               return (InventoryPlayer)var1;
            }
         }

         return null;
      }
   }

   static boolean blockExtract(InventoryPlayer var0, int var1, Policy var2) {
      Policy.Action var3 = action(var0, var1);
      if (var3 != null) {
         return var3 != Policy.Action.SORT && var3 != Policy.Action.SHIFT && var3 != Policy.Action.DOUBLE && var3 != Policy.Action.DRAG
            ? false
            : EndpointPolicy.denied(var0.field_70458_d, var1, var2, var3);
      } else {
         return var2.tier > 0 && !var2.allow(var1, Policy.Action.EXTRACT);
      }
   }

   static boolean blockInsert(InventoryPlayer var0, int var1, ItemStack var2, Policy var3) {
      Policy.Action var4 = action(var0, var1);
      if (var4 == null) {
         return !InventoryHooks.accepts(var0, var1, var2, true);
      } else if (var4 != Policy.Action.SHIFT) {
         return var4 != Policy.Action.SORT && var4 != Policy.Action.DRAG && var4 != Policy.Action.DOUBLE
            ? false
            : EndpointPolicy.denied(var0.field_70458_d, var1, var3, var4);
      } else {
         return EndpointPolicy.denied(var0.field_70458_d, var1, var3, Policy.Action.SHIFT) || !InventoryHooks.accepts(var0, var1, var2, false);
      }
   }

   static boolean blockWrite(InventoryPlayer var0, int var1, ItemStack var2) {
      Policy var3 = InventoryHooks.policy(var0, var1);
      if (var3 == null || var2 == null) {
         return false;
      } else if (var3 == Policy.client && action(var0, var1) == null) {
         return false;
      } else {
         ItemStack var4 = var0.func_70301_a(var1);
         if (var4 != var2 && !ItemStack.func_77989_b(var4, var2)) {
            boolean var5 = !var4.func_190926_b() && !var2.func_190926_b() && ItemHandlerHelper.canItemStacksStack(var4, var2);
            boolean var6 = !var4.func_190926_b() && (!var5 || var2.func_190916_E() < var4.func_190916_E());
            boolean var7 = !var2.func_190926_b() && (!var5 || var2.func_190916_E() > var4.func_190916_E());
            return var6 && blockExtract(var0, var1, var3) || var7 && blockInsert(var0, var1, var2, var3);
         } else {
            return false;
         }
      }
   }

   public interface PlayerView {
      InventoryPlayer nfi152$owner();

      boolean nfiRecipeView();

      void nfiRecipeView(boolean var1);
   }
}
