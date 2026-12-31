package mycraft.yuyears.neofavoriteitems.bootstrap;

import java.util.ArrayList;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

final class CoreHooks extends HookCode {
   static boolean ground(MethodNode var0) {
      if (!match(var0, "func_70100_b_", "onCollideWithPlayer", "(Lnet/minecraft/entity/player/EntityPlayer;)V")) {
         return false;
      } else {
         for (AbstractInsnNode var4 : var0.instructions.toArray()) {
            if (var4 instanceof MethodInsnNode) {
               MethodInsnNode var5 = (MethodInsnNode)var4;
               if (var5.getOpcode() == 182
                  && var5.owner.equals("net/minecraft/entity/player/InventoryPlayer")
                  && (var5.name.equals("func_70441_a") || var5.name.equals("addItemStackToInventory"))
                  && var5.desc.equals("(Lnet/minecraft/item/ItemStack;)Z")) {
                  var0.instructions
                     .set(
                        var5,
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                           "pickup",
                           "(Lnet/minecraft/entity/player/InventoryPlayer;Lnet/minecraft/item/ItemStack;)Z",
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

   static boolean hasCreativeSetter(ClassNode var0) {
      for (Object var2 : var0.methods) {
         if (match((MethodNode)var2, "func_184434_a", "setPickedItemStack", "(Lnet/minecraft/item/ItemStack;)V")) {
            return true;
         }
      }

      return false;
   }

   static boolean inventory(MethodNode var0) {
      if (RecipeHooks.vanilla(var0)) {
         return true;
      } else if (match(var0, "func_184430_d", "pickItem", "(I)V")) {
         return add(var0, "mycraft/yuyears/neofavoriteitems/legacy/SorterCompat", "blockPick", "(Lnet/minecraft/entity/player/InventoryPlayer;I)Z", 0, false);
      } else if (match(var0, "func_184434_a", "setPickedItemStack", "(Lnet/minecraft/item/ItemStack;)V")) {
         return add(
            var0,
            "mycraft/yuyears/neofavoriteitems/legacy/SorterCompat",
            "blockCreativePick",
            "(Lnet/minecraft/entity/player/InventoryPlayer;Lnet/minecraft/item/ItemStack;)Z",
            0,
            false
         );
      } else if (match(var0, "func_191973_d", "addResource", "(ILnet/minecraft/item/ItemStack;)I")) {
         InsnList var13 = new InsnList();
         LabelNode var16 = new LabelNode();
         var13.add(new VarInsnNode(25, 0));
         var13.add(new VarInsnNode(21, 1));
         var13.add(new VarInsnNode(25, 2));
         var13.add(
            new MethodInsnNode(
               184,
               "mycraft/yuyears/neofavoriteitems/legacy/UseGuard",
               "rejectExplicit",
               "(Lnet/minecraft/entity/player/InventoryPlayer;ILnet/minecraft/item/ItemStack;)Z",
               false
            )
         );
         var13.add(new JumpInsnNode(153, var16));
         var13.add(new VarInsnNode(25, 2));
         var13.add(new MethodInsnNode(182, "net/minecraft/item/ItemStack", member("func_190916_E", "getCount"), "()I", false));
         var13.add(new InsnNode(172));
         var13.add(var16);
         var13.add(new FrameNode(3, 0, null, 0, null));
         var0.instructions.insert(var13);
         var0.maxStack = Math.max(var0.maxStack, 3);
         return true;
      } else if (match(var0, "func_70436_m", "dropAllItems", "()V")) {
         for (AbstractInsnNode var20 : var0.instructions.toArray()) {
            if (var20 instanceof MethodInsnNode) {
               MethodInsnNode var22 = (MethodInsnNode)var20;
               if ((var22.name.equals("func_190926_b") || var22.name.equals("isEmpty"))
                  && var20.getPrevious().getOpcode() == 25
                  && var20.getNext().getOpcode() == 154) {
                  InsnList var23 = new InsnList();
                  var23.add(new VarInsnNode(25, 0));
                  var23.add(new VarInsnNode(25, ((VarInsnNode)var20.getPrevious()).var));
                  var23.add(
                     new MethodInsnNode(
                        184,
                        "mycraft/yuyears/neofavoriteitems/legacy/DeathGuard",
                        "skip",
                        "(ZLnet/minecraft/entity/player/InventoryPlayer;Lnet/minecraft/item/ItemStack;)Z",
                        false
                     )
                  );
                  var0.instructions.insert(var20, var23);
                  var0.maxStack += 2;
                  return true;
               }
            }
         }

         return false;
      } else if (match(var0, "func_70432_d", "storeItemStack", "(Lnet/minecraft/item/ItemStack;)I")) {
         for (AbstractInsnNode var19 : var0.instructions.toArray()) {
            if (var19.getOpcode() == 172) {
               InsnList var21 = new InsnList();
               var21.add(new VarInsnNode(25, 0));
               var21.add(new VarInsnNode(25, 1));
               var21.add(new InsnNode(3));
               var21.add(
                  new MethodInsnNode(
                     184,
                     "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                     "choose",
                     "(ILnet/minecraft/entity/player/InventoryPlayer;Lnet/minecraft/item/ItemStack;Z)I",
                     false
                  )
               );
               var0.instructions.insertBefore(var19, var21);
            }
         }

         var0.maxStack += 3;
         return true;
      } else {
         boolean var1 = match(var0, "func_191971_c", "add", "(ILnet/minecraft/item/ItemStack;)Z");
         if (var1) {
            access(var0, "rejectExplicit", "(Lnet/minecraft/entity/player/InventoryPlayer;ILnet/minecraft/item/ItemStack;)Z", 172);
         }

         int var2 = match(var0, "func_70452_e", "storePartialItemStack", "(Lnet/minecraft/item/ItemStack;)I")
            ? 1
            : (
               !match(var0, "func_191971_c", "add", "(ILnet/minecraft/item/ItemStack;)Z")
                     && !match(var0, "func_191975_a", "placeItemBackInInventory", "(Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;)V")
                  ? 0
                  : 2
            );
         if (var2 == 0) {
            return false;
         } else {
            int var3 = var1 ? 1 : 0;

            for (AbstractInsnNode var7 : var0.instructions.toArray()) {
               if (var7 instanceof MethodInsnNode) {
                  MethodInsnNode var8 = (MethodInsnNode)var7;
                  boolean var9 = var8.name.equals("func_70447_i") || var8.name.equals("getFirstEmptyStack");
                  if (var9 && var8.owner.equals("net/minecraft/entity/player/InventoryPlayer") && var8.desc.endsWith(")I")) {
                     InsnList var10 = new InsnList();
                     var10.add(new VarInsnNode(25, 0));
                     var10.add(new VarInsnNode(25, var2));
                     var10.add(new InsnNode(var9 ? 4 : 3));
                     var10.add(
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                           "choose",
                           "(ILnet/minecraft/entity/player/InventoryPlayer;Lnet/minecraft/item/ItemStack;Z)I",
                           false
                        )
                     );
                     var0.instructions.insert(var7, var10);
                     var3++;
                  }
               }
            }

            var0.maxStack += 3;
            return var3 > 0;
         }
      }
   }

   static boolean collect(MethodNode var0) {
      if (!match(
         var0, "func_184996_a", "slotClick", "(IILnet/minecraft/inventory/ClickType;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;"
      )) {
         return false;
      } else {
         for (AbstractInsnNode var4 : var0.instructions.toArray()) {
            if (var4 instanceof MethodInsnNode) {
               MethodInsnNode var5 = (MethodInsnNode)var4;
               if ((var5.name.equals("func_94530_a") || var5.name.equals("canMergeSlot"))
                  && var5.desc.equals("(Lnet/minecraft/item/ItemStack;Lnet/minecraft/inventory/Slot;)Z")) {
                  var0.instructions.insertBefore(var4, new VarInsnNode(25, 4));
                  var0.instructions
                     .set(
                        var4,
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                           "collect",
                           "(Lnet/minecraft/inventory/Container;Lnet/minecraft/item/ItemStack;Lnet/minecraft/inventory/Slot;Lnet/minecraft/entity/player/EntityPlayer;)Z",
                           false
                        )
                     );
                  var0.maxStack++;
                  return true;
               }
            }
         }

         return false;
      }
   }

   static boolean armor(MethodNode var0) {
      if (!match(
         var0,
         "func_77659_a",
         "onItemRightClick",
         "(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;)Lnet/minecraft/util/ActionResult;"
      )) {
         return false;
      } else {
         int var2 = 0;

         for (AbstractInsnNode var6 : var0.instructions.toArray()) {
            if (var6 instanceof MethodInsnNode) {
               MethodInsnNode var7 = (MethodInsnNode)var6;
               if (matchCall(var7, "getItemStackFromSlot", "func_184582_a", "(Lnet/minecraft/inventory/EntityEquipmentSlot;)Lnet/minecraft/item/ItemStack;")) {
                  AbstractInsnNode var8 = opcode(var6, false);
                  AbstractInsnNode var9 = opcode(var8, false);
                  AbstractInsnNode var10 = opcode(var6, true);
                  AbstractInsnNode var11 = opcode(var10, true);
                  AbstractInsnNode var12 = opcode(var11, true);
                  AbstractInsnNode var13 = opcode(var12, true);
                  if (var9 instanceof VarInsnNode
                     && var9.getOpcode() == 25
                     && ((VarInsnNode)var9).var == 2
                     && var8 instanceof VarInsnNode
                     && var8.getOpcode() == 25
                     && var10 instanceof VarInsnNode
                     && var10.getOpcode() == 58
                     && var11 instanceof VarInsnNode
                     && var11.getOpcode() == 25
                     && ((VarInsnNode)var10).var == ((VarInsnNode)var11).var
                     && var12 instanceof MethodInsnNode
                     && matchCall((MethodInsnNode)var12, "isEmpty", "func_190926_b", "()Z")
                     && var13 instanceof JumpInsnNode
                     && var13.getOpcode() == 153) {
                     AbstractInsnNode var14 = null;

                     for (AbstractInsnNode var15 = opcode(var13, true); var15 != ((JumpInsnNode)var13).label && var15 != null; var15 = var15.getNext()) {
                        if (var15 instanceof MethodInsnNode) {
                           MethodInsnNode var16 = (MethodInsnNode)var15;
                           if (matchCall(
                              var16, "setItemStackToSlot", "func_184201_a", "(Lnet/minecraft/inventory/EntityEquipmentSlot;Lnet/minecraft/item/ItemStack;)V"
                           )) {
                              AbstractInsnNode var17 = opcode(var15, true);
                              AbstractInsnNode var18 = opcode(var17, true);
                              AbstractInsnNode var19 = opcode(var18, true);
                              if (var17 instanceof VarInsnNode
                                 && var17.getOpcode() == 25
                                 && var18.getOpcode() == 3
                                 && var19 instanceof MethodInsnNode
                                 && matchCall((MethodInsnNode)var19, "setCount", "func_190920_e", "(I)V")) {
                                 AbstractInsnNode var20 = opcode(var15, false);
                                 AbstractInsnNode var21 = opcode(var20, false);
                                 AbstractInsnNode var22 = opcode(var21, false);
                                 AbstractInsnNode var23 = opcode(var22, false);
                                 if (var20 instanceof MethodInsnNode
                                    && matchCall((MethodInsnNode)var20, "copy", "func_77946_l", "()Lnet/minecraft/item/ItemStack;")
                                    && var21 instanceof VarInsnNode
                                    && ((VarInsnNode)var21).var == ((VarInsnNode)var17).var
                                    && var22 instanceof VarInsnNode
                                    && ((VarInsnNode)var22).var == ((VarInsnNode)var8).var
                                    && var23 instanceof VarInsnNode
                                    && ((VarInsnNode)var23).var == 2) {
                                    var14 = var19;
                                    break;
                                 }
                              }
                           }
                        }
                     }

                     if (var14 != null) {
                        InsnList var24 = new InsnList();
                        var24.add(new VarInsnNode(25, 2));
                        var24.add(new VarInsnNode(25, ((VarInsnNode)var8).var));
                        var24.add(new VarInsnNode(25, 3));
                        var24.add(
                           new MethodInsnNode(
                              184,
                              "mycraft/yuyears/neofavoriteitems/legacy/UseGuard",
                              "armorEligible",
                              "(ZLnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/inventory/EntityEquipmentSlot;Lnet/minecraft/util/EnumHand;)Z",
                              false
                           )
                        );
                        var0.instructions.insert(var12, var24);
                        InsnList var25 = new InsnList();
                        var25.add(new VarInsnNode(25, 2));
                        var25.add(new VarInsnNode(25, ((VarInsnNode)var8).var));
                        var25.add(new VarInsnNode(25, 3));
                        var25.add(
                           new MethodInsnNode(
                              184,
                              "mycraft/yuyears/neofavoriteitems/legacy/UseGuard",
                              "armorCommitted",
                              "(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/inventory/EntityEquipmentSlot;Lnet/minecraft/util/EnumHand;)V",
                              false
                           )
                        );
                        var0.instructions.insert(var14, var25);
                        var2++;
                     }
                  }
               }
            }
         }

         if (var2 != 1) {
            throw new IllegalStateException("Unknown armor destination");
         } else {
            var0.maxStack += 4;
            return true;
         }
      }
   }

   static boolean equipTransfer(MethodNode var0) {
      if (!match(var0, "func_82846_b", "transferStackInSlot", "(Lnet/minecraft/entity/player/EntityPlayer;I)Lnet/minecraft/item/ItemStack;")) {
         return false;
      } else {
         int var1 = 0;

         for (AbstractInsnNode var5 : var0.instructions.toArray()) {
            if (var5 instanceof MethodInsnNode) {
               MethodInsnNode var6 = (MethodInsnNode)var5;
               if (var6.owner.equals("baubles/api/BaubleType") && var6.name.equals("getValidSlots") && var6.desc.equals("()[I")) {
                  InsnList var7 = new InsnList();
                  var7.add(new VarInsnNode(25, 1));
                  var7.add(new VarInsnNode(25, 0));
                  var7.add(new VarInsnNode(21, 2));
                  var7.add(
                     new MethodInsnNode(
                        184,
                        "mycraft/yuyears/neofavoriteitems/legacy/UseGuard",
                        "baubleTransfer",
                        "([ILnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/inventory/Container;I)[I",
                        false
                     )
                  );
                  var0.instructions.insert(var5, var7);
                  var1++;
               }
            }
         }

         if (var1 != 1) {
            throw new IllegalStateException("Unknown equipment candidates");
         } else {
            var0.maxStack += 3;
            return true;
         }
      }
   }

   static boolean equipConsumer(MethodNode var0) {
      if (!match(
         var0,
         "func_77659_a",
         "onItemRightClick",
         "(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;)Lnet/minecraft/util/ActionResult;"
      )) {
         return false;
      } else {
         int var2 = 0;

         for (AbstractInsnNode var6 : var0.instructions.toArray()) {
            if (var6 instanceof MethodInsnNode) {
               MethodInsnNode var7 = (MethodInsnNode)var6;
               if (var7.owner.equals("baubles/api/cap/IBaublesItemHandler")
                  && var7.name.equals("isItemValidForSlot")
                  && var7.desc.equals("(ILnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;)Z")
                  && var7.getOpcode() == 185) {
                  AbstractInsnNode var8 = opcode(var6, false);
                  AbstractInsnNode var9 = opcode(var6, true);
                  if (var8 instanceof VarInsnNode
                     && var8.getOpcode() == 25
                     && ((VarInsnNode)var8).var == 2
                     && var9 instanceof JumpInsnNode
                     && var9.getOpcode() == 153) {
                     int var10 = var0.maxLocals;
                     var0.maxLocals += 4;
                     InsnList var11 = new InsnList();
                     InsnList var12 = new InsnList();
                     var11.add(new VarInsnNode(58, var10 + 3));
                     var11.add(new VarInsnNode(58, var10 + 2));
                     var11.add(new VarInsnNode(54, var10 + 1));
                     var11.add(new VarInsnNode(58, var10));

                     for (InsnList var16 : new InsnList[]{var11, var12}) {
                        var16.add(new VarInsnNode(25, var10));
                        var16.add(new VarInsnNode(21, var10 + 1));
                        var16.add(new VarInsnNode(25, var10 + 2));
                        var16.add(new VarInsnNode(25, var10 + 3));
                     }

                     var12.add(new VarInsnNode(25, 3));
                     var12.add(
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/UseGuard",
                           "baubleCandidate",
                           "(ZLnet/minecraftforge/items/IItemHandler;ILnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/util/EnumHand;)Z",
                           false
                        )
                     );
                     var0.instructions.insertBefore(var6, var11);
                     var0.instructions.insert(var6, var12);
                     var2++;
                  }
               }
            }
         }

         if (var2 == 0) {
            return false;
         } else {
            var0.maxStack += 6;
            return true;
         }
      }
   }

   static boolean splitMerge(MethodNode var0) {
      boolean var1 = var0.name.equals("mergeItemStackRefill");
      boolean var2 = var0.name.equals("mergeItemStackMove");
      if ((var1 || var2) && var0.desc.equals("(Lnet/minecraft/item/ItemStack;IIZ)Z")) {
         int var3 = 0;

         for (AbstractInsnNode var7 : var0.instructions.toArray()) {
            if (var7 instanceof MethodInsnNode) {
               MethodInsnNode var8 = (MethodInsnNode)var7;
               if (var8.owner.equals("net/minecraft/inventory/Slot") && matchCall(var8, "getStack", "func_75211_c", "()Lnet/minecraft/item/ItemStack;")) {
                  AbstractInsnNode var9 = opcode(var7, false);
                  AbstractInsnNode var10 = opcode(var7, true);
                  if (var9 instanceof VarInsnNode && var9.getOpcode() == 25 && var10 instanceof VarInsnNode && var10.getOpcode() == 58) {
                     AbstractInsnNode var11 = opcode(var10, true);
                     AbstractInsnNode var12 = opcode(var11, true);
                     AbstractInsnNode var13 = opcode(var12, true);
                     if (var11 instanceof VarInsnNode
                        && var11.getOpcode() == 25
                        && ((VarInsnNode)var11).var == ((VarInsnNode)var10).var
                        && var12 instanceof MethodInsnNode
                        && matchCall((MethodInsnNode)var12, "isEmpty", "func_190926_b", "()Z")
                        && var13 instanceof JumpInsnNode
                        && var13.getOpcode() == (var1 ? 154 : 153)) {
                        InsnList var14 = new InsnList();
                        var14.add(new VarInsnNode(25, ((VarInsnNode)var9).var));
                        var14.add(new VarInsnNode(25, 1));
                        var14.add(
                           new MethodInsnNode(
                              184,
                              "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                              "skip",
                              "(Lnet/minecraft/inventory/Slot;Lnet/minecraft/item/ItemStack;)Z",
                              false
                           )
                        );
                        var14.add(new JumpInsnNode(154, ((JumpInsnNode)var13).label));
                        var0.instructions.insert(var10, var14);
                        var3++;
                     }
                  }
               }
            }
         }

         if (var3 != 1) {
            throw new IllegalStateException("Unrecognized split merge candidate branch: " + var0.name);
         } else {
            var0.maxStack += 2;
            return true;
         }
      } else {
         return false;
      }
   }

   private static AbstractInsnNode opcode(AbstractInsnNode var0, boolean var1) {
      if (var0 == null) {
         return null;
      } else {
         do {
            var0 = var1 ? var0.getNext() : var0.getPrevious();
         } while (var0 != null && var0.getOpcode() < 0);

         return var0;
      }
   }

   private static boolean matchCall(MethodInsnNode var0, String var1, String var2, String var3) {
      return (var0.name.equals(var1) || var0.name.equals(var2)) && var0.desc.equals(var3);
   }

   static boolean merge(MethodNode var0) {
      if (!match(var0, "func_75135_a", "mergeItemStack", "(Lnet/minecraft/item/ItemStack;IIZ)Z")) {
         return false;
      } else {
         int var1 = 0;

         for (AbstractInsnNode var5 : var0.instructions.toArray()) {
            if (var5 instanceof MethodInsnNode) {
               MethodInsnNode var6 = (MethodInsnNode)var5;
               if ((var6.name.equals("func_75211_c") || var6.name.equals("getStack"))
                  && var5.getPrevious() instanceof VarInsnNode
                  && var5.getPrevious().getOpcode() == 25) {
                  AbstractInsnNode var7 = var5.getNext();
                  if (var7 != null && var7.getOpcode() == 58) {
                     AbstractInsnNode var8 = var7.getNext();

                     for (int var9 = 0; var9 < 10 && var8 != null && !(var8 instanceof JumpInsnNode); var9++) {
                        var8 = var8.getNext();
                     }

                     if (var8 instanceof JumpInsnNode && var8.getOpcode() == (var1 == 0 ? 154 : 153)) {
                        InsnList var10 = new InsnList();
                        var10.add(new VarInsnNode(25, ((VarInsnNode)var5.getPrevious()).var));
                        var10.add(new VarInsnNode(25, 1));
                        var10.add(
                           new MethodInsnNode(
                              184,
                              "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                              "skip",
                              "(Lnet/minecraft/inventory/Slot;Lnet/minecraft/item/ItemStack;)Z",
                              false
                           )
                        );
                        var10.add(new JumpInsnNode(154, ((JumpInsnNode)var8).label));
                        var0.instructions.insert(var7, var10);
                        var1++;
                     }
                  }
               }
            }
         }

         if (var1 != 2) {
            throw new IllegalStateException("Unrecognized merge loop");
         } else {
            var0.maxStack += 2;
            return true;
         }
      }
   }

   static void scopeClick(MethodNode var0) {
      int var1 = 0;

      for (AbstractInsnNode var5 : var0.instructions.toArray()) {
         if (var5 instanceof MethodInsnNode) {
            MethodInsnNode var6 = (MethodInsnNode)var5;
            if (var6.getOpcode() == 182
               && var6.owner.equals("net/minecraft/inventory/Container")
               && (var6.name.equals("func_184996_a") || var6.name.equals("slotClick"))
               && var6.desc.equals("(IILnet/minecraft/inventory/ClickType;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;")) {
               var1++;
               var0.instructions
                  .set(
                     var5,
                     new MethodInsnNode(
                        184,
                        "mycraft/yuyears/neofavoriteitems/legacy/InventoryOperation",
                        "click",
                        "(Lnet/minecraft/inventory/Container;" + var6.desc.substring(1),
                        false
                     )
                  );
            }
         }
      }

      if (var1 == 0) {
         throw new IllegalStateException("Missing slotClick in " + var0.name);
      }
   }

   static boolean controller(MethodNode var0, String var1) {
      if (match(
         var0,
         "func_187098_a",
         "windowClick",
         "(IIILnet/minecraft/inventory/ClickType;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;"
      )) {
         scopeClick(var0);
      }

      if (match(
         var0,
         "func_187098_a",
         "windowClick",
         "(IIILnet/minecraft/inventory/ClickType;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;"
      )) {
         return add(
            var0,
            "mycraft/yuyears/neofavoriteitems/legacy/ClickGuard",
            "window",
            "(IIILnet/minecraft/inventory/ClickType;Lnet/minecraft/entity/player/EntityPlayer;)Z",
            1,
            true
         );
      } else {
         return match(var0, "func_78761_a", "sendSlotPacket", "(Lnet/minecraft/item/ItemStack;I)V")
            ? add(var0, "mycraft/yuyears/neofavoriteitems/legacy/ClickGuard", "creative", "(Lnet/minecraft/item/ItemStack;I)Z", 1, false)
            : false;
      }
   }

   static boolean packets(MethodNode var0, String var1) {
      if (match(var0, "func_147351_a", "processClickWindow", "(Lnet/minecraft/network/play/client/CPacketClickWindow;)V")) {
         scopeClick(var0);
      }

      return !match(var0, "func_194308_a", "func_194308_a", "(Lnet/minecraft/network/play/client/CPacketPlaceRecipe;)V")
            && !match(var0, "func_147351_a", "processClickWindow", "(Lnet/minecraft/network/play/client/CPacketClickWindow;)V")
            && !match(var0, "func_147344_a", "processCreativeInventoryAction", "(Lnet/minecraft/network/play/client/CPacketCreativeInventoryAction;)V")
            && !match(var0, "func_147345_a", "processPlayerDigging", "(Lnet/minecraft/network/play/client/CPacketPlayerDigging;)V")
         ? false
         : add(
            var0,
            "mycraft/yuyears/neofavoriteitems/legacy/ServerLocks",
            "packet",
            "(Lnet/minecraft/network/NetHandlerPlayServer;Ljava/lang/Object;)Z",
            0,
            false
         );
   }

   static boolean gui(MethodNode var0, String var1) {
      return match(var0, "func_184098_a", "handleMouseClick", "(Lnet/minecraft/inventory/Slot;IILnet/minecraft/inventory/ClickType;)V")
         ? add(
            var0,
            "mycraft/yuyears/neofavoriteitems/legacy/ClickGuard",
            "gui",
            "(Lnet/minecraft/client/gui/inventory/GuiContainer;"
               + "(Lnet/minecraft/inventory/Slot;IILnet/minecraft/inventory/ClickType;)V"
                  .substring(1, "(Lnet/minecraft/inventory/Slot;IILnet/minecraft/inventory/ClickType;)V".length() - 1)
               + "Z",
            0,
            false
         )
         : false;
   }

   static boolean slotProbe(MethodNode var0) {
      if (!var0.desc.equals("(Lnet/minecraft/item/ItemStack;)Z") && !var0.desc.equals("(Lnet/minecraft/item/ItemStack;)I")) {
         return false;
      } else {
         ArrayList<MethodInsnNode> var2 = new ArrayList<>();
         MethodInsnNode var3 = null;

         for (AbstractInsnNode var7 : var0.instructions.toArray()) {
            if (var7 instanceof MethodInsnNode) {
               MethodInsnNode var8 = (MethodInsnNode)var7;
               if (var8.owner.equals("net/minecraftforge/items/IItemHandlerModifiable") && var8.getOpcode() == 185) {
                  if (var8.name.equals("setStackInSlot") && var8.desc.equals("(ILnet/minecraft/item/ItemStack;)V")) {
                     var2.add(var8);
                  }

                  if (var8.name.equals("insertItem")
                     && var8.desc.equals("(ILnet/minecraft/item/ItemStack;Z)Lnet/minecraft/item/ItemStack;")
                     && opcode(var8, false).getOpcode() == 4) {
                     if (var3 != null) {
                        throw new IllegalStateException("Ambiguous slot simulation");
                     }

                     var3 = var8;
                  }
               }
            }
         }

         if (var2.isEmpty() && var3 == null) {
            return false;
         } else if (var2.size() == 2
            && var3 != null
            && var0.instructions.indexOf((AbstractInsnNode)var2.get(0)) < var0.instructions.indexOf(var3)
            && var0.instructions.indexOf(var3) < var0.instructions.indexOf((AbstractInsnNode)var2.get(1))) {
            AbstractInsnNode var13 = opcode((AbstractInsnNode)var2.get(0), false);
            AbstractInsnNode var14 = opcode((AbstractInsnNode)var2.get(1), false);
            if (var13 instanceof FieldInsnNode
               && var13.getOpcode() == 178
               && ((FieldInsnNode)var13).desc.equals("Lnet/minecraft/item/ItemStack;")
               && var14 instanceof VarInsnNode
               && var14.getOpcode() == 25) {
               for (MethodInsnNode var17 : var2) {
                  InsnList var19 = new InsnList();
                  var19.add(new InsnNode(88));
                  var19.add(new InsnNode(87));
                  var0.instructions.insertBefore(var17, var19);
                  var0.instructions.remove(var17);
               }

               var0.instructions
                  .set(
                     var3,
                     new MethodInsnNode(
                        184,
                        "mycraft/yuyears/neofavoriteitems/legacy/SlotProbe",
                        "simulate",
                        "(Lnet/minecraftforge/items/IItemHandlerModifiable;ILnet/minecraft/item/ItemStack;Z)Lnet/minecraft/item/ItemStack;",
                        false
                     )
                  );
               boolean var16 = var0.desc.endsWith("Z");

               for (AbstractInsnNode var10 : var0.instructions.toArray()) {
                  if (var10.getOpcode() == 172) {
                     InsnList var11 = new InsnList();
                     var11.add(new VarInsnNode(25, 0));
                     var11.add(new VarInsnNode(25, 1));
                     String var12 = var16 ? "Z" : "I";
                     var11.add(
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/SlotProbe",
                           var16 ? "valid" : "capacity",
                           "(" + var12 + "Lnet/minecraftforge/items/SlotItemHandler;" + "Lnet/minecraft/item/ItemStack;" + ")" + var12,
                           false
                        )
                     );
                     var0.instructions.insertBefore(var10, var11);
                  }
               }

               var0.maxStack += 2;
               return true;
            } else {
               throw new IllegalStateException("Unrecognized slot clear/restore");
            }
         } else {
            throw new IllegalStateException("Unrecognized slot simulation");
         }
      }
   }

   static boolean slot(MethodNode var0, String var1) {
      if (match(var0, "func_75214_a", "isItemValid", "(Lnet/minecraft/item/ItemStack;)Z")) {
         return cancelBoolean(
            var0, "mycraft/yuyears/neofavoriteitems/legacy/SlotGuard", "isItemValid", "(Lnet/minecraft/inventory/Slot;Lnet/minecraft/item/ItemStack;)Z", 0
         );
      } else if (match(var0, "func_82869_a", "canTakeStack", "(Lnet/minecraft/entity/player/EntityPlayer;)Z")) {
         return cancelBoolean(
            var0,
            "mycraft/yuyears/neofavoriteitems/legacy/SlotGuard",
            "canTake",
            "(Lnet/minecraft/inventory/Slot;Lnet/minecraft/entity/player/EntityPlayer;)Z",
            0
         );
      } else if (match(var0, "func_75209_a", "decrStackSize", "(I)Lnet/minecraft/item/ItemStack;")) {
         return add(var0, "mycraft/yuyears/neofavoriteitems/legacy/SlotGuard", "decrStackSize", "(Lnet/minecraft/inventory/Slot;I)Z", 0, true);
      } else {
         return match(var0, "func_75215_d", "putStack", "(Lnet/minecraft/item/ItemStack;)V")
            ? add(
               var0,
               "mycraft/yuyears/neofavoriteitems/legacy/SlotGuard",
               "putStack",
               "(Lnet/minecraft/inventory/Slot;Lnet/minecraft/item/ItemStack;)Z",
               0,
               false
            )
            : false;
      }
   }
}
