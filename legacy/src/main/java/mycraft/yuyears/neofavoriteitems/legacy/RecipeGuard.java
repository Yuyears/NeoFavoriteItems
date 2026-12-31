package mycraft.yuyears.neofavoriteitems.legacy;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntPredicate;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;

public final class RecipeGuard {
   private static final ClassValue<Optional<Method>> ACCESS = new ClassValue<Optional<Method>>() {
      protected Optional<Method> computeValue(Class<?> var1) {
         try {
            return Optional.of(var1.getName().endsWith("$Input") ? var1.getMethod("candidates") : var1.getMethod("matches", ItemStack.class));
         } catch (SecurityException | ReflectiveOperationException var3) {
            return Optional.empty();
         }
      }
   };

   private static boolean locked(InventoryPlayer var0, int var1) {
      Policy var2 = InventoryHooks.policy(var0, var1);
      return var2 != null && !var2.allow(var1, Policy.Action.CRAFT);
   }

   public static boolean terminalLocked(boolean var0, int var1, InventoryPlayer var2) {
      return var0 || locked(var2, var1);
   }

   public static int checkedTake(int var0, EntityPlayer var1) {
      return var0 >= 0 && locked(var1.field_71071_by, var0) ? -1 : var0;
   }

   private static boolean protectedMatch(EntityPlayer var0, Object var1) {
      if (var1 instanceof Ingredient && var1 != Ingredient.field_193370_a) {
         InventoryPlayer var2 = var0.field_71071_by;

         for (int var3 = 0; var3 < var2.field_70462_a.size(); var3++) {
            ItemStack var4 = (ItemStack)var2.field_70462_a.get(var3);
            if (!var4.func_190926_b() && locked(var2, var3) && ((Ingredient)var1).apply(var4)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean terminalButton(EntityPlayer var0, Map<?, ?> var1, Set<?> var2, Set<?> var3) {
      for (Object var5 : var2) {
         if (!var3.contains(var5) && protectedMatch(var0, var1.get(var5))) {
            return false;
         }
      }

      return true;
   }

   public static Object terminalPlan(Object var0, List<ItemStack> var1, Map<?, ?> var2, EntityPlayer var3, List<?> var4, boolean var5) {
      if (!var5 && var2.isEmpty() && var4.size() == var1.size()) {
         for (int var6 = 0; var6 < var1.size(); var6++) {
            if (((ItemStack)var1.get(var6)).func_190926_b() && protectedMatch(var3, var4.get(var6))) {
               return null;
            }
         }

         return var0;
      } else {
         return var0;
      }
   }

   public static Object ingredient(NonNullList<ItemStack> var0, int var1, InventoryPlayer var2) {
      ItemStack var3 = (ItemStack)var0.get(var1);
      int var4 = var0 == var2.field_70462_a ? var1 : (var0 == var2.field_184439_c ? 40 : -1);
      return var4 >= 0 && locked(var2, var4) ? ItemStack.field_190927_a : var3;
   }

   public static Object localIngredient(NonNullList<ItemStack> var0, int var1, EntityPlayer var2) {
      return ingredient(var0, var1, var2.field_71071_by);
   }

   public static IntPredicate permitted(IntPredicate var0, EntityPlayer var1) {
      return var0.and(var1x -> !locked(var1.field_71071_by, var1x));
   }

   public static void markRecipeView(Object var0) {
      if (var0 instanceof InventoryOperation.PlayerView) {
         ((InventoryOperation.PlayerView)var0).nfiRecipeView(true);
      }
   }

   static boolean recipeView(Object var0) {
      return var0 instanceof InventoryOperation.PlayerView && ((InventoryOperation.PlayerView)var0).nfiRecipeView();
   }

   public static boolean partial(boolean var0, EntityPlayer var1, List<?> var2, List<?> var3, Set<?> var4, Set<?> var5) {
      if (var0 && !var4.isEmpty() && var2.size() == var3.size()) {
         InventoryPlayer var6 = var1.field_71071_by;

         try {
            for (int var7 = 0; var7 < var6.field_70462_a.size(); var7++) {
               ItemStack var8 = (ItemStack)var6.field_70462_a.get(var7);
               if (!var8.func_190926_b() && locked(var6, var7)) {
                  for (int var9 = 0; var9 < var2.size(); var9++) {
                     Object var10 = var3.get(var9);
                     if (var4.contains(var10) && !var5.contains(var10)) {
                        Object var11 = var2.get(var9);
                        Object var12 = ACCESS.get(var11.getClass()).get().invoke(var11);

                        for (Object var14 : (List)var12) {
                           if (Boolean.TRUE.equals(ACCESS.get(var14.getClass()).get().invoke(var14, var8))) {
                              return false;
                           }
                        }
                     }
                  }
               }
            }
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var15) {
         }

         return var0;
      } else {
         return var0;
      }
   }

   public static Iterator<ItemStack> ingredients(NonNullList<ItemStack> var0, InventoryPlayer var1) {
      ArrayList var2 = null;

      for (int var3 = 0; var3 < var0.size(); var3++) {
         if (!((ItemStack)var0.get(var3)).func_190926_b() && locked(var1, var3)) {
            if (var2 == null) {
               var2 = new ArrayList(var0);
            }

            var2.set(var3, ItemStack.field_190927_a);
         }
      }

      return (var2 == null ? var0 : var2).iterator();
   }

   private static boolean blocked(Slot var0) {
      InventoryPlayer var1 = PlayerSlots.backing(var0);
      return var1 != null && locked(var1, PlayerSlots.resolve(var0, var1));
   }

   public static List<Slot> sources(List<Slot> var0) {
      ArrayList var1 = null;

      for (int var2 = 0; var2 < var0.size(); var2++) {
         Slot var3 = (Slot)var0.get(var2);
         if (var3 != null && blocked(var3)) {
            if (var1 == null) {
               var1 = new ArrayList(var0.subList(0, var2));
            }
         } else if (var1 != null) {
            var1.add(var3);
         }
      }

      return (List<Slot>)(var1 == null ? var0 : var1);
   }

   public static boolean canTake(Slot var0, EntityPlayer var1) {
      return !blocked(var0) && var0.func_82869_a(var1);
   }
}
