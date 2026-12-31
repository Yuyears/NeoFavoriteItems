package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

final class EnderSlots {
   static final int BASE = 41;
   private static final String EU = "fi.dy.masa.enderutilities.";
   private static final String ROOT = "fi.dy.masa.enderutilities.inventory.container.base.ContainerEnderUtilities";
   private static final String HANDY = "fi.dy.masa.enderutilities.inventory.container.ContainerHandyBag";
   private Container current;
   private IItemHandler player;
   private IItemHandler storage;
   private IItemHandler sockets;
   private Method selected;
   private Method card;
   private UUID bagId;
   private Method uuidReader;
   private boolean collision;
   private boolean hasCard;
   private boolean boundHandy;
   private int page = -1;
   private boolean warned;
   private List<GuiButton> buttons;
   private Path scope;

   private boolean duplicate(UUID var1) throws ReflectiveOperationException {
      if (this.uuidReader == null) {
         this.uuidReader = Class.forName("fi.dy.masa.enderutilities.util.nbt.NBTUtils")
            .getMethod("getUUIDFromItemStack", ItemStack.class, String.class, boolean.class);
      }

      InventoryPlayer var2 = Minecraft.func_71410_x().field_71439_g.field_71071_by;
      int var3 = 0;

      for (int var4 = 0; var4 < 41; var4++) {
         ItemStack var5 = var2.func_70301_a(var4);
         if (!var5.func_190926_b()
            && var5.func_77973_b().getClass().getName().equals("fi.dy.masa.enderutilities.item.ItemHandyBag")
            && var1.equals(this.uuidReader.invoke(null, var5, "UUID", false))) {
            if (++var3 > 1) {
               return true;
            }
         }
      }

      return false;
   }

   void reset(Favorites var1) {
      this.current = null;
      this.player = null;
      this.storage = null;
      this.sockets = null;
      this.buttons = null;
      this.page = -1;
      this.scope = null;
      this.selected = this.card = null;
      this.bagId = null;
      this.collision = this.hasCard = false;
      var1.useBag(null);
   }

   private void warn(Throwable var1) {
      if (!this.warned) {
         Nfi.LOG.warn("Ender Utilities slot mapping unavailable for this container. Normal inventories remain active.", var1);
      }

      this.warned = true;
   }

   private void bind(Container var1) throws ReflectiveOperationException {
      Class var2 = var1.getClass();

      while (var2 != null && !"fi.dy.masa.enderutilities.inventory.container.base.ContainerEnderUtilities".equals(var2.getName())) {
         var2 = var2.getSuperclass();
      }

      if (var2 != null && var2.getField("player").get(var1) == Minecraft.func_71410_x().field_71439_g) {
         Field var3 = var2.getDeclaredField("playerInv");
         var3.setAccessible(true);
         this.player = (IItemHandler)var3.get(var1);
         if (Policy.client.handy && "fi.dy.masa.enderutilities.inventory.container.ContainerHandyBag".equals(var1.getClass().getName())) {
            Object var4 = var2.getField("inventory").get(var1);
            if (var4 instanceof IItemHandler && var4 == var1.getClass().getField("inventoryItemModular").get(var1)) {
               Class var5 = var4.getClass();
               this.bagId = (UUID)var5.getMethod("getContainerUUID").invoke(var4);
               if (this.bagId != null) {
                  this.selected = var5.getMethod("getSelectedModuleIndex");
                  this.card = var5.getMethod("getContainerItemStack");
                  this.sockets = (IItemHandler)var5.getMethod("getModuleInventory").invoke(var4);
                  this.storage = (IItemHandler)var4;
               }
            }
         }
      }
   }

   void init(GuiContainer var1, List<GuiButton> var2, Favorites var3) {
      this.prepare(var1, var3);
      if (this.current == var1.field_147002_h) {
         this.buttons = var2;
      }
   }

   void prepare(GuiContainer var1, Favorites var2) {
      if (!COMMUNITY_FEATURES) return;
      Container var3 = var1.field_147002_h;
      if (var3 != this.current || this.boundHandy != Policy.client.handy) {
         List var4 = var3 == this.current ? this.buttons : null;
         this.reset(var2);
         this.current = var3;
         this.boundHandy = Policy.client.handy;
         this.buttons = var4;
         if (var3 != null) {
            try {
               this.bind(var3);
            } catch (RuntimeException | LinkageError | ReflectiveOperationException var7) {
               this.warn(var7);
            }
         }
      }

      if (!Policy.client.handy) {
         this.storage = null;
         this.page = -1;
         var2.useBag(null);
      } else if (this.storage != null) {
         try {
            UUID var9 = (UUID)this.storage.getClass().getMethod("getContainerUUID").invoke(this.storage);
            if (var9 != null && this.duplicate(var9)) {
               if (!this.collision) {
                  Audit.log("手提包 UUID 重复，暂停包内锁定", true);
               }

               this.collision = true;
               this.page = -1;
               var2.useBag(null);
               return;
            }

            this.collision = false;
            if (var9 == null) {
               this.page = -1;
               var2.useBag(null);
               return;
            }

            if (!var9.equals(this.bagId)) {
               this.bagId = var9;
               this.page = -1;
               var2.useBag(null);
            }

            int var5 = (Integer)this.selected.invoke(this.storage);
            boolean var6 = !((ItemStack)this.card.invoke(this.storage)).func_190926_b();
            if (var5 < 0 || var5 >= 4) {
               var5 = -1;
            }

            if (var5 != this.page || var2.scope() != this.scope || var6 != this.hasCard) {
               this.page = var5;
               this.scope = var2.scope();
               this.hasCard = var6;
               var2.useBag(
                  var6 && this.page >= 0 && this.scope != null
                     ? this.scope.resolveSibling(this.scope.getFileName().toString().replace(".txt", "") + "-handy-" + this.bagId + "-" + this.page + ".txt")
                     : null
               );
               var2.useSockets(
                  this.page >= 0 && this.scope != null
                     ? this.scope.resolveSibling(this.scope.getFileName().toString().replace(".txt", "") + "-handy-" + this.bagId + "-cards.txt")
                     : null
               );
            }
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var8) {
            this.storage = null;
            this.page = -1;
            var2.useBag(null);
            this.warn(var8);
         }
      }
   }

   UUID id() {
      return this.page >= 0 ? this.bagId : null;
   }

   int page() {
      return this.page;
   }

   int resolve(Slot var1) {
      int var2 = Nfi.index(var1);
      if (var2 < 0 && this.player != null && var1 instanceof SlotItemHandler && var1.func_111238_b()) {
         IItemHandler var3 = ((SlotItemHandler)var1).getItemHandler();
         int var4 = var1.getSlotIndex();
         if (var3 == this.player && Favorites.mask(var4) != 0L) {
            return var4;
         } else if (this.page >= 0 && var3 == this.sockets && var4 >= 0 && var4 < 4) {
            return 118 + var4;
         } else {
            return this.hasCard && this.page >= 0 && var3 == this.storage && var4 >= 0 && var4 < 55 && var4 < this.storage.getSlots() ? 41 + var4 : -1;
         }
      } else {
         return var2;
      }
   }

   boolean batch(int var1, int var2, Favorites var3, boolean var4) {
      if (this.buttons != null && this.storage != null && (!Batch.paired() || !HandyView.installed())) {
         for (GuiButton var6 : this.buttons) {
            int var7 = var6.field_146127_k;
            if (var7 >= 4
               && var7 <= 13
               && var6.getClass().getName().startsWith("fi.dy.masa.enderutilities.gui.client.button.")
               && var6.func_146116_c(Minecraft.func_71410_x(), var1, var2)) {
               long var8 = var3.bits & 68719476224L;
               if (var7 == 13) {
                  return var8 != 0L;
               }

               if (var7 >= 10) {
                  int var10 = var7 == 10 ? 0 : (var7 == 11 ? 27 : 41);
                  long var11 = var7 == 10 ? 134217727L : 16383L;
                  return (var3.bagBits >>> var10 & var11) != 0L;
               }

               return var8 != 0L || (var3.bagBits & 36028797018963967L) != 0L || (var7 > 5 || var4) && (var3.bits & 511L) != 0L;
            }
         }

         return false;
      } else {
         return false;
      }
   }
}
