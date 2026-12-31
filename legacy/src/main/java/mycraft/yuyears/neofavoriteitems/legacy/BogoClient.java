package mycraft.yuyears.neofavoriteitems.legacy;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.function.Consumer;
import mycraft.yuyears.neofavoriteitems.domain.InteractionRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.Slot;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;

public final class BogoClient {
   private static final String BASE = "com.cleanroommc.bogosorter.common.";
   private static final long INVENTORY = 68719476735L;

   private BogoClient() {
   }

   static boolean smart(Favorites var0) {
      return !Policy.client.strict() && var0.bagBits == 0L;
   }

   public static void send(SimpleNetworkWrapper var0, IMessage var1) {
      Nfi var2 = ClickGuard.active;
      if (var2 != null && !Batch.paired() && !Nfi.bypassHeld() && var2.favorites.any()) {
         EntityPlayerSP var3 = Minecraft.func_71410_x().field_71439_g;
         if (var3 != null) {
            dispatch(var1, var3.field_71070_bA, var2.favorites, var0::sendToServer);
         }
      } else {
         var0.sendToServer(var1);
      }
   }

   private static Object field(Object var0, String var1) throws ReflectiveOperationException {
      Field var2 = var0.getClass().getDeclaredField(var1);
      var2.setAccessible(true);
      return var2.get(var0);
   }

   static void dispatch(IMessage var0, Container var1, Favorites var2, Consumer<IMessage> var3) {
      String var4 = var0.getClass().getSimpleName();
      if (!var4.equals("CSort") && !var4.equals("CShortcut") && !var4.equals("CHotbarSwap")) {
         var3.accept(var0);
      } else {
         IMessage var5 = null;
         IMessage var6 = null;

         try {
            if (var4.equals("CHotbarSwap")) {
               if (!smart(var2) || InteractionRules.pairTouches(var2.bits, (Integer)field(var0, "hotbarIndex"), (Integer)field(var0, "swapIndex"))) {
                  return;
               }
            } else {
               label235: {
                  boolean var7 = var4.equals("CSort");
                  int var8 = (Integer)field(var0, var7 ? "hover" : "slotNumber");
                  if (var1 != null && var8 >= 0 && var8 < var1.field_75151_b.size()) {
                     Slot var9 = var1.func_75139_a(var8);
                     boolean var10 = var1.getClass() == ContainerChest.class;
                     boolean var11 = var10 && var9.field_75224_c == ((ContainerChest)var1).func_85151_d();
                     if (var7 && var11) {
                        break label235;
                     }

                     if (!smart(var2)) {
                        return;
                     }

                     int var12 = ClickGuard.localIndex(var9);
                     if (var11 || var12 >= 0 && var12 < 36 && var9.getSlotIndex() == var12 && var9.field_75224_c instanceof InventoryPlayer) {
                        if (!var7) {
                           String var13 = ((Enum)field(var0, "type")).name();
                           if (!var10 || !var13.equals("MOVE_ALL") && !var13.equals("MOVE_ALL_SAME") || var2.locked(var12)) {
                              return;
                           }
                        }

                        long var24 = var2.bits & 68719476735L;
                        if (var7) {
                           for (int var15 = 0; var15 < 36; var15++) {
                              if (Policy.client.allow(var15, Policy.Action.SORT)) {
                                 var24 &= ~(1L << var15);
                              }
                           }
                        }

                        if (var24 != 0L) {
                           Object var25 = Class.forName("com.cleanroommc.bogosorter.common.lock.SlotLock").getMethod("getClientCap").invoke(null);
                           long var16 = (Long)Class.forName("com.cleanroommc.bogosorter.common.lock.LockSlotCapability")
                              .getMethod("getLockedSlots")
                              .invoke(var25);
                           if ((var16 | var24) != var16) {
                              Constructor var18 = Class.forName("com.cleanroommc.bogosorter.common.network.UpdateSlotLock")
                                 .asSubclass(IMessage.class)
                                 .getConstructor(long.class);
                              var5 = (IMessage)var18.newInstance(var16 | var24);
                              var6 = (IMessage)var18.newInstance(var16);
                           }
                        }
                        break label235;
                     }

                     return;
                  }

                  return;
               }
            }
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var23) {
            Audit.log("BogoSorter 单端槽位解析失败 " + var4, true, var23);
            return;
         }

         if (var5 == null) {
            var3.accept(var0);
         } else {
            var3.accept(var5);

            try {
               var3.accept(var0);
            } finally {
               var3.accept(var6);
            }
         }
      }
   }

   public static void draw(int var0, int var1, int var2) {
      Nfi var3 = ClickGuard.active;
      if (var3 != null && var3.options.hud && var2 >= 9 && var2 < 36 && var3.favorites.locked(var2)) {
         try (Markers var4 = new Markers()) {
            var4.lock(var0, var1, var3.options.style, Nfi.bypassHeld());
         }
      }
   }
}
