package mycraft.yuyears.neofavoriteitems.legacy;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.CPacketClickWindow;
import net.minecraft.network.play.client.CPacketCreativeInventoryAction;
import org.lwjgl.input.Keyboard;

public final class ClickGuard {
   static Nfi active;
   private static boolean warned;
   private static int creativeSource = -1;
   private static int creativePartner = -1;

   static Policy local(InventoryPlayer var0, int var1) {
      Minecraft var2 = Minecraft.func_71410_x();
      return active != null && var2 != null && var2.field_71439_g == var0.field_70458_d && active.favorites.locked(var1) && !Nfi.bypassHeld()
         ? Policy.client
         : null;
   }

   public static List<Slot> wheelCandidates(List<Slot> var0, Slot var1, boolean var2) {
      Minecraft var3 = Minecraft.func_71410_x();
      if (var1 != null && var0 != null && ready(var3) && !Nfi.bypassHeld() && active.favorites.any()) {
         ItemStack var4 = var1.func_75211_c();
         int var5 = localIndex(var1);
         if (!active.favorites.locked(var5)
            || !PlayerSlots.socket(var5) && !Policy.client.block(Nfi.rules(), var5, var1, ClickType.QUICK_MOVE, 0, var4, Nfi.online())) {
            ArrayList var6 = null;

            for (int var7 = 0; var7 < var0.size(); var7++) {
               Slot var8 = (Slot)var0.get(var7);
               int var9 = localIndex(var8);
               boolean var10 = active.favorites.locked(var9)
                  && (
                     PlayerSlots.socket(var9)
                        || Policy.client.block(Nfi.rules(), var9, var8, ClickType.QUICK_MOVE, 0, var4, Nfi.online())
                        || var2 && !Policy.client.accepts(var9, var8.func_75211_c(), var4, Nfi.rules())
                  );
               if (!var10 && !var2 && active.favorites.locked(var5) && var8 != null) {
                  var10 = !Policy.client.accepts(var5, var4, var8.func_75211_c(), Nfi.rules());
               }

               if (var10 && var6 == null) {
                  var6 = new ArrayList(var0.subList(0, var7));
               } else if (!var10 && var6 != null) {
                  var6.add(var8);
               }
            }

            return (List<Slot>)(var6 == null ? var0 : var6);
         } else {
            return Collections.emptyList();
         }
      } else {
         return var0;
      }
   }

   public static boolean capturingMouse() {
      return active != null && active.capturingMouse();
   }

   private static boolean ready(Minecraft var0) {
      return active != null && var0.func_152345_ab() && var0.field_71439_g != null && !Nfi.bypassHeld();
   }

   public static boolean creative(ItemStack var0, int var1) {
      Minecraft var2 = Minecraft.func_71410_x();
      if (active != null && var2.field_71439_g != null && var2.func_152345_ab()) {
         if (var1 < 0 || var1 != creativeSource && var1 != creativePartner) {
            active.sync();
            if (!ready(var2)) {
               return false;
            } else {
               Container var3 = var2.field_71439_g.field_71069_bz;
               if (var1 >= 0 && var1 < var3.field_75151_b.size()) {
                  int var4 = Nfi.index((Slot)var3.field_75151_b.get(var1));
                  return active.favorites.locked(var4)
                     && (Nfi.rules().lockBehavior.preventClick || var4 >= 0 && var4 < 9 && EndpointPolicy.denied(var2.field_71439_g, var4, Policy.Action.SWAP));
               } else {
                  return false;
               }
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean window(int var0, int var1, int var2, ClickType var3, EntityPlayer var4) {
      Minecraft var5 = Minecraft.func_71410_x();
      if (active != null && var5.func_152345_ab()) {
         active.sync();
      }

      if (var4 == var5.field_71439_g && ready(var5)) {
         Container var6 = var4.field_71070_bA;
         if (var6 != null && var6.field_75152_c == var0) {
            GuiContainer var7 = var5.field_71462_r instanceof GuiContainer ? (GuiContainer)var5.field_71462_r : null;
            return veto(var7 != null && var7.field_147002_h == var6 ? var7 : null, var6, null, var1, var2, var3);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean gui(GuiContainer var0, Slot var1, int var2, int var3, ClickType var4) {
      Minecraft var5 = Minecraft.func_71410_x();
      if (var0 != var5.field_71462_r || !ready(var5)) {
         return false;
      } else if (var0 instanceof GuiContainerCreative && var1 != null && var4 == ClickType.QUICK_MOVE && Nfi.index(var1) < 0) {
         return false;
      } else if (var0 instanceof GuiContainerCreative
         && var1 != null
         && ((GuiContainerCreative)var0).func_147056_g() != CreativeTabs.field_78036_m.func_78021_a()
         && var4 == ClickType.SWAP
         && var3 >= 0
         && var3 < 9
         && Nfi.index(var1) < 0
         && var2 >= 0
         && var2 < 45
         && var2 < var0.field_147002_h.field_75151_b.size()
         && var0.field_147002_h.func_75139_a(var2) == var1
         && active.favorites.locked(var3)) {
         if (EndpointPolicy.denied(var5.field_71439_g, var3, Policy.Action.SWAP)) {
            active.deny(null);
            return true;
         } else if (var5.field_71439_g.field_71075_bZ.field_75098_d
            && var5.field_71439_g.field_71071_by.func_70445_o().func_190926_b()
            && var1.func_75216_d()
            && var1.func_82869_a(var5.field_71439_g)) {
            ItemStack var6 = var1.func_75211_c().func_77946_l();
            var6.func_190920_e(Math.min(64, var6.func_77976_d()));
            active.sync();
            if (Batch.paired()) {
               if (!CreativePick.Client.send(var5, var3, var6, active.syncedRevision())) {
                  active.deny(null);
               }
            } else {
               var5.field_71439_g.field_71071_by.func_70299_a(var3, var6);
               var5.field_71439_g.field_71174_a.func_147297_a(new CPacketCreativeInventoryAction(36 + var3, var6));
            }

            return true;
         } else {
            return true;
         }
      } else if (veto(var0, var0.field_147002_h, var1, var2, var3, var4)) {
         return true;
      } else {
         return var0 instanceof GuiContainerCreative ? creativeAction(var5, var1, var3, var4) : false;
      }
   }

   private static boolean creativeAction(Minecraft var0, Slot var1, int var2, ClickType var3) {
      boolean var4 = var3 == ClickType.SWAP && var2 >= 0 && var2 < 9;
      if (var4 || var3 == ClickType.THROW && (var2 == 0 || var2 == 1)) {
         int var5 = Nfi.index(var1);
         if (var5 < 0 || var5 >= 41) {
            return false;
         } else if (active.favorites.locked(var5) || var4 && active.favorites.locked(var2)) {
            EntityPlayerSP var6 = var0.field_71439_g;
            Container var7 = var6.field_71069_bz;
            if (var7.field_75152_c == 0 && var6.field_71075_bZ.field_75098_d) {
               int var8 = var5 < 9 ? 36 + var5 : (var5 < 36 ? var5 : (var5 == 40 ? 45 : 44 - var5));
               if (var8 >= var7.field_75151_b.size() || Nfi.index(var7.func_75139_a(var8)) != var5) {
                  return true;
               } else if (var6.field_71071_by.func_70445_o().func_190926_b() && (!var4 || var5 != var2)) {
                  active.sync();
                  short var9 = var7.func_75136_a(var6.field_71071_by);
                  ItemStack var10 = ItemStack.field_190927_a;
                  if (!Batch.paired()) {
                     creativeSource = var8;
                     creativePartner = var4 ? 36 + var2 : -1;

                     try {
                        var10 = InventoryOperation.click(var7, var8, var2, var3, var6);
                        var7.func_75142_b();
                     } finally {
                        creativePartner = -1;
                        creativeSource = -1;
                     }
                  }

                  var0.field_71439_g.field_71174_a.func_147297_a(new CPacketClickWindow(var7.field_75152_c, var8, var2, var3, var10, var9));
                  return true;
               } else {
                  return true;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean veto(GuiContainer var0, Container var1, Slot var2, int var3, int var4, ClickType var5) {
      try {
         if (var0 != null) {
            active.ender.prepare(var0, active.favorites);
         }

         if (var2 == null && var3 >= 0 && var3 < var1.field_75151_b.size()) {
            var2 = (Slot)var1.field_75151_b.get(var3);
         }

         if (!blocks(active, var1, var2, var4, var5, var0 != null && Keyboard.isKeyDown(57))) {
            return false;
         } else {
            Audit.log(var5 + " #" + var3 + " · " + var1.getClass().getName(), false);
            active.deny(null);
            return true;
         }
      } catch (LinkageError | RuntimeException var7) {
         Audit.log("适配异常 " + var1.getClass().getName(), true, var7);
         if (!warned) {
            warned = true;
            Nfi.LOG.warn("Unsupported container click", var7);
         }

         return true;
      }
   }

   static int localIndex(Slot var0) {
      return active == null ? -1 : active.ender.resolve(var0);
   }

   static boolean protectedSlot(Slot var0) {
      return active != null && !Nfi.bypassHeld() && active.favorites.locked(localIndex(var0));
   }

   static boolean bogoRegion(GuiContainer var0, Slot var1) {
      if (active != null
         && var1 != null
         && active.sorting.available()
         && (
            Batch.paired()
               || var0.field_147002_h.getClass() == ContainerChest.class && BogoClient.smart(active.favorites) && !active.favorites.locked(localIndex(var1))
         )
         && !(var0 instanceof GuiContainerCreative)
         && !Batch.enabled(var0)) {
         try {
            Class var2 = Class.forName("com.cleanroommc.bogosorter.BogoSortAPI");
            return Boolean.TRUE.equals(var2.getMethod("isValidSortable", Container.class).invoke(null, var0.field_147002_h));
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var3) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean bogoPacket(Object var0) {
      if (active != null && var0 != null && !Batch.paired() && !Nfi.bypassHeld()) {
         String var1 = var0.getClass().getSimpleName();
         if (!var1.equals("CSort") && !var1.equals("CShortcut") && !var1.equals("CHotbarSwap")) {
            return false;
         } else {
            Favorites var2 = active.favorites;
            if (!var2.any()) {
               return false;
            } else {
               if (var1.equals("CSort") && Minecraft.func_71410_x().field_71439_g != null) {
                  Container var3 = Minecraft.func_71410_x().field_71439_g.field_71070_bA;
                  if (var3.getClass() == ContainerChest.class) {
                     try {
                        Field var4 = var0.getClass().getDeclaredField("hover");
                        var4.setAccessible(true);
                        int var5 = var4.getInt(var0);
                        if (var5 >= 0 && var5 < var3.field_75151_b.size() && var3.func_75139_a(var5).field_75224_c == ((ContainerChest)var3).func_85151_d()) {
                           return false;
                        }
                     } catch (ReflectiveOperationException var6) {
                     }
                  }
               }

               Audit.log("单端无法拆分 BogoSorter " + var1, false);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   static boolean collect(int var0, Slot var1, ItemStack var2) {
      return active == null
         || Nfi.bypassHeld()
         || !active.favorites.locked(var0)
         || !Policy.client.block(Nfi.rules(), var0, var1, ClickType.PICKUP_ALL, 0, var2, Nfi.online());
   }

   static boolean region(Nfi var0, Container var1, Slot var2) {
      if (var2 != null && var0.favorites.any()) {
         boolean var3 = Batch.playerSlot(var1, var2);

         for (Slot var5 : var1.field_75151_b) {
            if ((!var3 || Batch.inGroup(var2, var5)) && var0.favorites.locked(var0.ender.resolve(var5))) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   static boolean blockRegion(Nfi var0, Container var1, Slot var2) {
      if (var2 != null && var0.favorites.any()) {
         return SlotGuard.installed()
               && (Batch.paired() || !Policy.client.strict())
               && !Batch.playerSlot(var1, var2)
               && !Batch.supergiant(var1)
               && !Batch.hasServerHook(var1)
               && var0.favorites.bagBits == 0L
               && !var0.favorites.extra.any()
               && var0.favorites.bits >>> 41 == 0L
            ? false
            : region(var0, var1, var2);
      } else {
         return false;
      }
   }

   static boolean blocks(Nfi var0, Container var1, Slot var2, int var3, ClickType var4, boolean var5) {
      Favorites var6 = var0.favorites;
      if (!var6.any()) {
         return false;
      } else {
         int var7 = var0.ender.resolve(var2);
         Minecraft var8 = Minecraft.func_71410_x();
         if (var5
            && (var4 == ClickType.PICKUP || var4 == ClickType.QUICK_MOVE)
            && (var3 == 0 || var3 == 1)
            && var7 < 0
            && Batch.inbound(var1)
            && var8.field_71462_r instanceof GuiContainer
            && Batch.enabled((GuiContainer)var8.field_71462_r)) {
            return false;
         } else if (var5
            && Batch.playerSlot(var1, var2)
            && var4 == ClickType.PICKUP
            && (var3 == 0 || var3 == 1 && Batch.supergiant(var1))
            && Batch.nativeRegion(var1)
            && var8.field_71462_r instanceof GuiContainer
            && Batch.enabled((GuiContainer)var8.field_71462_r)) {
            return false;
         } else {
            return var5 && !Batch.sending && var4 == ClickType.PICKUP && blockRegion(var0, var1, var2)
               ? true
               : ContainerGuard.blocks(
                  var8.field_71439_g,
                  var1,
                  var2,
                  var3,
                  var4,
                  Policy.client,
                  Nfi.rules(),
                  Nfi.online(),
                  Batch.paired(),
                  var6.bagBits != 0L || var6.extra.any() || var6.bits >>> 41 != 0L,
                  var0.ender::resolve,
                  var6::locked
               );
         }
      }
   }
}
