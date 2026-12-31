package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraftforge.items.IItemHandler;

public final class AccessorySlots {
   static final int START = 128;
   static final int WIDTH = 65536;
   private static final String BAUBLES = "baubles:wearable";
   private static volatile AccessorySlots.Source[] sources = new AccessorySlots.Source[]{
      new AccessorySlots.Source("baubles:wearable", PlayerSlots::baublesInventory)
   };

   private AccessorySlots() {
   }

   public static synchronized void register(String var0, Function<EntityPlayer, ?> var1) {
      if (!COMMUNITY_FEATURES) return;
      Objects.requireNonNull(var1);
      if (validName(var0) && sources.length < 256) {
         for (AccessorySlots.Source var5 : sources) {
            if (var5.name.equals(var0)) {
               throw new IllegalArgumentException("Duplicate accessory source " + var0);
            }
         }

         AccessorySlots.Source[] var6 = Arrays.copyOf(sources, sources.length + 1);
         var6[var6.length - 1] = new AccessorySlots.Source(var0, var1);
         sources = var6;
      } else {
         throw new IllegalArgumentException("Invalid accessory source");
      }
   }

   static boolean validName(String var0) {
      return var0 != null && var0.length() <= 64 && var0.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
   }

   public static boolean isLocked(EntityPlayer var0, Object var1, int var2) {
      int var3 = resolve(var0, var1, var2);
      return var3 >= 0 && EndpointPolicy.at(var0, var3) != null;
   }

   static boolean custom() {
      return COMMUNITY_FEATURES && sources.length > 1;
   }

   static boolean extra(int var0) {
      return COMMUNITY_FEATURES && var0 >= 128 && (var0 - 128) / 65536 < sources.length;
   }

   static boolean accessory(int var0) {
      return COMMUNITY_FEATURES && (var0 >= 96 && var0 < 118 || extra(var0));
   }

   static String name(int var0) {
      return sources[(var0 - 128) / 65536].name;
   }

   static int index(int var0) {
      return (var0 - 128) % 65536;
   }

   static int bauble(int var0) {
      if (!COMMUNITY_FEATURES) return -1;
      return var0 >= 0 && var0 < 65536 ? (var0 < 22 ? 96 + var0 : 128 + var0) : -1;
   }

   static int resolve(EntityPlayer var0, Object var1, int var2) {
      if (!COMMUNITY_FEATURES) return -1;
      if (var0 != null && var1 != null && var1 != var0.field_71071_by && var2 >= 0 && var2 < 65536) {
         AccessorySlots.Source[] var3 = sources;

         for (int var4 = var1 instanceof IItemHandler ? 0 : 1; var4 < var3.length; var4++) {
            try {
               if (var3[var4].getter.apply(var0) == var1) {
                  int var5 = var1 instanceof IItemHandler
                     ? ((IItemHandler)var1).getSlots()
                     : (var1 instanceof IInventory ? ((IInventory)var1).func_70302_i_() : 0);
                  if (var2 >= var5) {
                     return -1;
                  }

                  return var4 == 0 ? bauble(var2) : 128 + var4 * 65536 + var2;
               }
            } catch (LinkageError | RuntimeException var6) {
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static boolean canEquip(EntityPlayer var0, EnumHand var1, Object var2, int var3, ItemStack var4) {
      int var5 = resolve(var0, var2, var3);
      return var5 >= 0 && var1 != null && var4 != null && !var4.func_190926_b()
         ? EndpointPolicy.source(var0, var1) && EndpointPolicy.equip(var0, var5, stack(var2, var3), var4, Policy.Action.RIGHT)
         : false;
   }

   public static boolean canQuickMove(EntityPlayer var0, Object var1, int var2, ItemStack var3, boolean var4) {
      if (var0 == null) {
         return false;
      } else {
         int var5 = var1 == var0.field_71071_by && var2 >= 0 && var2 < 41 ? var2 : resolve(var0, var1, var2);
         if (var5 < 0) {
            return false;
         } else {
            Policy var6 = EndpointPolicy.at(var0, var5);
            return EndpointPolicy.denied(var0, var5, var6, Policy.Action.SHIFT)
               ? false
               : !var4 || var6 == null || var6.accepts(var5, stack(var1, var2), var3, EndpointPolicy.rules(var0));
         }
      }
   }

   private static ItemStack stack(Object var0, int var1) {
      return var0 instanceof IItemHandler ? ((IItemHandler)var0).getStackInSlot(var1) : ((IInventory)var0).func_70301_a(var1);
   }

   private static final class Source {
      final String name;
      final Function<EntityPlayer, ?> getter;

      Source(String var1, Function<EntityPlayer, ?> var2) {
         this.name = var1;
         this.getter = var2;
      }
   }
}
