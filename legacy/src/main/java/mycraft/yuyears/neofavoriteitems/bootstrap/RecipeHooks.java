package mycraft.yuyears.neofavoriteitems.bootstrap;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

final class RecipeHooks extends HookCode {
   private static final String GUARD = "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard";
   private static final String LIST = "Ljava/util/List;";
   private static final String NONNULL = "Lnet/minecraft/util/NonNullList;";
   private static final String TERM = "ae2/container/me/items/ContainerCraftingTerm";
   private static final String FILL = "ae2/core/network/serverbound/FillCraftingGridFromRecipePacket";

   static boolean vanilla(MethodNode var0) {
      boolean var1 = match(var0, "func_194016_a", "fillStackedContents", "(Lnet/minecraft/client/util/RecipeItemHelper;Z)V");
      if (!var1 && !match(var0, "func_194014_c", "findSlotMatchingUnusedItem", "(Lnet/minecraft/item/ItemStack;)I")) {
         return false;
      } else {
         int var2 = 0;

         for (AbstractInsnNode var6 : var0.instructions.toArray()) {
            if (var6 instanceof MethodInsnNode) {
               MethodInsnNode var7 = (MethodInsnNode)var6;
               if (var7.owner.equals("net/minecraft/util/NonNullList")) {
                  if (var1 && var7.name.equals("iterator") && var7.desc.equals("()Ljava/util/Iterator;")) {
                     var0.instructions.insertBefore(var6, new VarInsnNode(25, 0));
                     var0.instructions
                        .set(
                           var6,
                           new MethodInsnNode(
                              184,
                              "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard",
                              "ingredients",
                              "(Lnet/minecraft/util/NonNullList;Lnet/minecraft/entity/player/InventoryPlayer;)Ljava/util/Iterator;",
                              false
                           )
                        );
                     var2++;
                  } else if (var7.name.equals("get") && var7.desc.equals("(I)Ljava/lang/Object;")) {
                     var0.instructions.insertBefore(var6, new VarInsnNode(25, 0));
                     var0.instructions
                        .set(
                           var6,
                           new MethodInsnNode(
                              184,
                              "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard",
                              "ingredient",
                              "(Lnet/minecraft/util/NonNullList;ILnet/minecraft/entity/player/InventoryPlayer;)Ljava/lang/Object;",
                              false
                           )
                        );
                     var2++;
                  }
               }
            }
         }

         var0.maxStack++;
         return var2 > 0;
      }
   }

   static boolean client(MethodNode var0, String var1) {
      if (!var0.name.equals("transferRecipe")) {
         return false;
      } else {
         for (AbstractInsnNode var5 : var0.instructions.toArray()) {
            if (var5 instanceof MethodInsnNode) {
               MethodInsnNode var6 = (MethodInsnNode)var5;
               if (var6.name.equals("getInventorySlots")
                  && var6.owner.endsWith("/IRecipeTransferInfo")
                  && var6.desc.equals("(Lnet/minecraft/inventory/Container;)Ljava/util/List;")) {
                  var0.instructions
                     .insert(
                        var5,
                        new MethodInsnNode(184, "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard", "sources", "(Ljava/util/List;)Ljava/util/List;", false)
                     );
                  return true;
               }
            }
         }

         return false;
      }
   }

   static boolean availability(MethodNode var0, String var1) {
      if (var0.name.equals("localAvailability") && (var0.access & 8) != 0) {
         String var2 = "Lae2/api/stacks/AEKey2LongMap;";
         byte var3;
         if (var0.desc.equals("(Lnet/minecraft/inventory/Container;Lnet/minecraft/entity/player/EntityPlayer;Ljava/util/List;)" + var2)) {
            var3 = 1;
         } else {
            if (!var0.desc.equals("(Lnet/minecraft/entity/player/EntityPlayer;J)" + var2)) {
               return false;
            }

            var3 = 0;
         }

         int var4 = 0;

         for (AbstractInsnNode var8 : var0.instructions.toArray()) {
            if (var8 instanceof MethodInsnNode) {
               MethodInsnNode var9 = (MethodInsnNode)var8;
               if (var9.owner.equals("net/minecraft/util/NonNullList") && var9.name.equals("get") && var9.desc.equals("(I)Ljava/lang/Object;")) {
                  var0.instructions.insertBefore(var8, new VarInsnNode(25, var3));
                  var0.instructions
                     .set(
                        var8,
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard",
                           "localIngredient",
                           "(Lnet/minecraft/util/NonNullList;ILnet/minecraft/entity/player/EntityPlayer;)Ljava/lang/Object;",
                           false
                        )
                     );
                  var4++;
               }
            }
         }

         var0.maxStack++;
         return var4 == 1;
      } else {
         return false;
      }
   }

   static boolean partial(MethodNode var0) {
      if (var0.name.equals("transferRecipe")
         && var0.desc.startsWith("(Lnet/minecraft/inventory/Container;Lmezz/jei/api/gui/IRecipeLayout;Lnet/minecraft/entity/player/EntityPlayer;")) {
         String var1 = "ae2/integration/modules/hei/CraftingRecipeTransferAnalysis";
         int var2 = -1;
         int var3 = -1;

         for (AbstractInsnNode var7 : var0.instructions.toArray()) {
            if (var7 instanceof MethodInsnNode) {
               MethodInsnNode var8 = (MethodInsnNode)var7;
               if (var8.name.equals("analyzeAvailability") && var8.desc.endsWith(")L" + var1 + ";")) {
                  AbstractInsnNode var9 = var7.getPrevious();
                  if (var8.desc.contains("[Lnet/minecraft/inventory/Slot;")) {
                     var9 = var9.getPrevious();
                  }

                  if (var9.getOpcode() != 25 || var9.getPrevious().getOpcode() != 25) {
                     return false;
                  }

                  var3 = ((VarInsnNode)var9).var;
                  var2 = ((VarInsnNode)var9.getPrevious()).var;
               }

               if (var2 >= 0 && var8.owner.equals(var1) && var8.name.equals("canTransfer") && var8.desc.equals("()Z") && var7.getPrevious().getOpcode() == 25) {
                  int var15 = ((VarInsnNode)var7.getPrevious()).var;
                  InsnList var10 = new InsnList();
                  var10.add(new VarInsnNode(25, 3));
                  var10.add(new VarInsnNode(25, var2));
                  var10.add(new VarInsnNode(25, var3));

                  for (String var14 : new String[]{"missingGuiSlots", "craftableGuiSlots"}) {
                     var10.add(new VarInsnNode(25, var15));
                     var10.add(new MethodInsnNode(182, var1, var14, "()Lit/unimi/dsi/fastutil/ints/IntSet;", false));
                  }

                  var10.add(
                     new MethodInsnNode(
                        184,
                        "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard",
                        "partial",
                        "(ZLnet/minecraft/entity/player/EntityPlayer;Ljava/util/List;Ljava/util/List;Ljava/util/Set;Ljava/util/Set;)Z",
                        false
                     )
                  );
                  var0.instructions.insert(var7, var10);
                  var0.maxStack += 6;
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   static boolean playerSource(MethodNode var0, String var1) {
      String var2 = "Ljava/util/function/IntPredicate;";
      if (var0.name.equals("forPlayer") && (var0.access & 8) != 0) {
         String var3 = "(Lnet/minecraft/entity/player/EntityPlayerMP;Lae2/api/implementations/items/WirelessTerminalApi$TerminalContext;";
         String var4 = ")Lae2/api/integrations/recipetransfer/RecipeTransferSource;";
         if (!var0.desc.equals(var3 + var2 + var4) && !var0.desc.equals(var3 + "J" + var4)) {
            return false;
         } else {
            int var5 = 0;

            for (AbstractInsnNode var9 : var0.instructions.toArray()) {
               if (var9 instanceof MethodInsnNode) {
                  MethodInsnNode var10 = (MethodInsnNode)var9;
                  if (var10.owner.equals("ae2/util/inv/PlayerInternalInventory")
                     && var10.name.equals("<init>")
                     && var10.desc.equals("(Lnet/minecraft/entity/player/InventoryPlayer;)V")) {
                     AbstractInsnNode var11 = var9.getNext();

                     while (var11 != null && (var11.getOpcode() < 0 || var11.getOpcode() == 25 || var11.getOpcode() == 22 || var11.getOpcode() == 186)) {
                        var11 = var11.getNext();
                     }

                     if (!(var11 instanceof MethodInsnNode)) {
                        return false;
                     }

                     MethodInsnNode var12 = (MethodInsnNode)var11;
                     if (!var12.owner.equals("ae2/integration/modules/itemlists/transfer/InternalInventoryRecipeTransferSource")
                        || !var12.name.equals("<init>")
                        || !var12.desc.equals("(Lae2/api/inventories/InternalInventory;" + var2 + ")V")) {
                        return false;
                     }

                     InsnList var13 = new InsnList();
                     var13.add(new InsnNode(89));
                     var13.add(new MethodInsnNode(184, "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard", "markRecipeView", "(Ljava/lang/Object;)V", false));
                     var0.instructions.insert(var9, var13);
                     InsnList var14 = new InsnList();
                     var14.add(new VarInsnNode(25, 0));
                     var14.add(
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard",
                           "permitted",
                           "(" + var2 + "Lnet/minecraft/entity/player/EntityPlayer;" + ")" + var2,
                           false
                        )
                     );
                     var0.instructions.insertBefore(var11, var14);
                     var5++;
                  }
               }
            }

            var0.maxStack++;
            return var5 == 1;
         }
      } else {
         return false;
      }
   }

   static boolean terminal(MethodNode var0, String var1) {
      if (var0.name.equals("transferRecipe")) {
         return terminalButton(var0);
      } else {
         boolean var2 = (var0.access & 8) != 0;
         boolean var3 = !var2
            && var0.name.equals("growIngredientFromPlayerPlan")
            && var0.desc.startsWith("(Lae2/container/interfaces/ICraftingGridContainer;Lnet/minecraft/entity/player/EntityPlayerMP;[ILjava/util/List;")
            && var0.desc.endsWith("Lnet/minecraft/item/ItemStack;I)Lnet/minecraft/item/ItemStack;");
         boolean var4 = !var2
            && var0.name.equals("findMissingIngredients")
            && var0.desc.equals("(Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;)Lae2/container/me/items/ContainerCraftingTerm$MissingIngredientSlots;");
         boolean var5 = var2
            && var0.name.equals("getMissingInputsOnClient")
            && (
               var0.desc.equals("(Lae2/container/me/items/ContainerCraftingTerm;Ljava/util/List;)Ljava/util/List;")
                  || var0.desc.equals("(Lae2/container/me/items/ContainerCraftingTerm;Lit/unimi/dsi/fastutil/objects/ObjectArrayList;)Ljava/util/List;")
            );
         if (!var2 && var0.name.equals("canApplyPlayerTakes") && var0.desc.equals("(Lnet/minecraft/entity/player/EntityPlayerMP;Ljava/util/List;)Z")) {
            return checkTakes(var0);
         } else if (!var2 && var0.name.equals("planTransfer")) {
            return terminalPlan(var0);
         } else if (!var3 && !var4 && !var5) {
            return false;
         } else {
            int var6 = 0;

            for (AbstractInsnNode var10 : var0.instructions.toArray()) {
               if (var10 instanceof MethodInsnNode) {
                  MethodInsnNode var11 = (MethodInsnNode)var10;
                  if (var11.name.equals("isPlayerInventorySlotLocked")
                     && var11.desc.equals("(I)Z")
                     && var11.owner.equals(var3 ? "ae2/container/interfaces/ICraftingGridContainer" : "ae2/container/me/items/ContainerCraftingTerm")) {
                     AbstractInsnNode var12 = var10.getPrevious();
                     if (!(var12 instanceof VarInsnNode) || var12.getOpcode() != 21) {
                        return false;
                     }

                     InsnList var13 = new InsnList();
                     var13.add(new VarInsnNode(21, ((VarInsnNode)var12).var));
                     if (var3) {
                        var13.add(new VarInsnNode(25, 2));
                        var13.add(
                           new FieldInsnNode(
                              180,
                              "net/minecraft/entity/player/EntityPlayer",
                              member("field_71071_by", "inventory"),
                              "Lnet/minecraft/entity/player/InventoryPlayer;"
                           )
                        );
                     } else {
                        var13.add(new VarInsnNode(25, 0));
                        var13.add(
                           new MethodInsnNode(
                              182,
                              "ae2/container/me/items/ContainerCraftingTerm",
                              "getPlayerInventory",
                              "()Lnet/minecraft/entity/player/InventoryPlayer;",
                              false
                           )
                        );
                     }

                     var13.add(
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard",
                           "terminalLocked",
                           "(ZILnet/minecraft/entity/player/InventoryPlayer;)Z",
                           false
                        )
                     );
                     var0.instructions.insert(var10, var13);
                     var6++;
                  }
               }
            }

            var0.maxStack += 2;
            return var6 == 1;
         }
      }
   }

   private static AbstractInsnNode previousCode(AbstractInsnNode var0) {
      do {
         var0 = var0.getPrevious();
      } while (var0 != null && var0.getOpcode() < 0);

      return var0;
   }

   private static boolean terminalButton(MethodNode var0) {
      String var1 = "ae2/integration/modules/hei/";
      String var2 = "ae2/container/me/items/ContainerCraftingTerm$MissingIngredientSlots";
      String var3 = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;";
      String var4 = "(Lmezz/jei/api/gui/IRecipeLayout;L" + var1 + "CraftingRecipeTransferAnalysis;";
      String var5 = ")Lmezz/jei/api/recipe/transfer/IRecipeTransferError;";
      if (!var0.desc.startsWith("(Lae2/container/me/items/ContainerCraftingTerm;Lmezz/jei/api/gui/IRecipeLayout;Lnet/minecraft/entity/player/EntityPlayer;ZZ)")
         )
       {
         return false;
      } else {
         int var6 = -1;
         int var7 = -1;
         FieldInsnNode var8 = null;

         for (AbstractInsnNode var12 : var0.instructions.toArray()) {
            if (var12 instanceof MethodInsnNode) {
               MethodInsnNode var13 = (MethodInsnNode)var12;
               if (var13.owner.equals("ae2/container/me/items/ContainerCraftingTerm")
                  && var13.name.equals("findMissingIngredients")
                  && var13.desc.equals("(" + var3 + ")L" + var2 + ";")) {
                  AbstractInsnNode var14 = previousCode(var12);
                  if (var14 == null || var14.getOpcode() != 180 || var12.getNext().getOpcode() != 58) {
                     return false;
                  }

                  var8 = (FieldInsnNode)var14;
                  AbstractInsnNode var15 = previousCode(var8);
                  if (!var8.desc.equals(var3) || var15 == null || var15.getOpcode() != 25) {
                     return false;
                  }

                  var6 = ((VarInsnNode)var15).var;
                  var7 = ((VarInsnNode)var12.getNext()).var;
               }

               if (var8 != null
                  && var13.owner.equals(var1 + "CraftingRecipeTransferUserError")
                  && var13.name.equals("create")
                  && var13.desc.equals(var4 + var5)) {
                  InsnList var19 = new InsnList();
                  var19.add(new VarInsnNode(25, 3));
                  var19.add(new VarInsnNode(25, var6));
                  var19.add(new FieldInsnNode(180, var8.owner, var8.name, var8.desc));

                  for (String var18 : new String[]{"missingSlots", "craftableSlots"}) {
                     var19.add(new VarInsnNode(25, var7));
                     var19.add(new MethodInsnNode(182, var2, var18, "()Lit/unimi/dsi/fastutil/ints/IntSet;", false));
                  }

                  var19.add(
                     new MethodInsnNode(
                        184,
                        "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard",
                        "terminalButton",
                        "(Lnet/minecraft/entity/player/EntityPlayer;Ljava/util/Map;Ljava/util/Set;Ljava/util/Set;)Z",
                        false
                     )
                  );
                  var0.instructions.insertBefore(var12, var19);
                  var13.desc = var4 + "Z" + var5;
                  var0.maxStack += 4;
                  return true;
               }
            }
         }

         return false;
      }
   }

   private static boolean terminalPlan(MethodNode var0) {
      String var1 = "ae2/core/network/serverbound/FillCraftingGridFromRecipePacket$PlannedTransfer";
      String var2 = "Lit/unimi/dsi/fastutil/objects/Object2ObjectMap;";
      if (!var0.desc
         .equals(
            "(Lae2/container/interfaces/ICraftingGridContainer;Lnet/minecraft/entity/player/EntityPlayerMP;Lae2/api/inventories/InternalInventory;Lae2/api/stacks/KeyCounter;Lae2/util/prioritylist/IPartitionList;Lnet/minecraft/util/NonNullList;ZLae2/api/networking/crafting/ICraftingService;)L"
               + var1
               + ";"
         )) {
         return false;
      } else {
         for (AbstractInsnNode var6 : var0.instructions.toArray()) {
            if (var6.getOpcode() == 183 && var6.getNext().getOpcode() == 176) {
               MethodInsnNode var7 = (MethodInsnNode)var6;
               if (var7.owner.equals(var1) && var7.name.equals("<init>") && var7.desc.contains(var2)) {
                  InsnList var8 = new InsnList();
                  var8.add(new InsnNode(89));
                  var8.add(new InsnNode(89));
                  var8.add(new FieldInsnNode(180, var1, "grid", "Lnet/minecraft/util/NonNullList;"));
                  var8.add(new InsnNode(95));
                  var8.add(new FieldInsnNode(180, var1, "toAutoCraft", var2));
                  var8.add(new VarInsnNode(25, 2));
                  var8.add(new VarInsnNode(25, 6));
                  var8.add(new VarInsnNode(21, 7));
                  var8.add(
                     new MethodInsnNode(
                        184,
                        "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard",
                        "terminalPlan",
                        "(Ljava/lang/Object;Ljava/util/List;Ljava/util/Map;Lnet/minecraft/entity/player/EntityPlayer;Ljava/util/List;Z)Ljava/lang/Object;",
                        false
                     )
                  );
                  var8.add(new TypeInsnNode(192, var1));
                  var0.instructions.insert(var6, var8);
                  var0.maxStack += 5;
                  return true;
               }
            }
         }

         return false;
      }
   }

   private static boolean checkTakes(MethodNode var0) {
      int var1 = 0;

      for (AbstractInsnNode var5 : var0.instructions.toArray()) {
         if (var5.getOpcode() == 180 && var5.getNext() != null && var5.getNext().getOpcode() == 155) {
            FieldInsnNode var6 = (FieldInsnNode)var5;
            if (var6.owner.equals("ae2/core/network/serverbound/FillCraftingGridFromRecipePacket$PlayerTake")
               && var6.name.equals("slot")
               && var6.desc.equals("I")) {
               InsnList var7 = new InsnList();
               var7.add(new VarInsnNode(25, 1));
               var7.add(
                  new MethodInsnNode(
                     184, "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard", "checkedTake", "(ILnet/minecraft/entity/player/EntityPlayer;)I", false
                  )
               );
               var0.instructions.insert(var5, var7);
               var1++;
            }
         }
      }

      var0.maxStack++;
      return var1 == 1;
   }

   static boolean server(MethodNode var0, String var1) {
      if (!var0.name.equals("getSlotWithStack")) {
         return false;
      } else {
         for (AbstractInsnNode var5 : var0.instructions.toArray()) {
            if (var5 instanceof MethodInsnNode) {
               MethodInsnNode var6 = (MethodInsnNode)var5;
               if (var6.owner.equals("net/minecraft/inventory/Slot")
                  && (var6.name.equals("canTakeStack") || var6.name.equals("func_82869_a"))
                  && var6.desc.equals("(Lnet/minecraft/entity/player/EntityPlayer;)Z")) {
                  var0.instructions
                     .set(
                        var5,
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/RecipeGuard",
                           "canTake",
                           "(Lnet/minecraft/inventory/Slot;Lnet/minecraft/entity/player/EntityPlayer;)Z",
                           false
                        )
                     );
                  return true;
               }
            }
         }

         return false;
      }
   }
}
