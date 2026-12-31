package mycraft.yuyears.neofavoriteitems.bootstrap;

import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

final class StorageHooks extends HookCode {
   static boolean market(MethodNode var0, String var1) {
      if (var0.name.equals("isReadyToBuy") && var0.desc.equals("()Z") && (var0.access & 8) == 0) {
         String var2 = var1.replace('.', '/');
         String var3 = "net/blay09/mods/farmingforblockheads/api/IMarketEntry";

         for (AbstractInsnNode var7 : var0.instructions.toArray()) {
            if (var7 instanceof MethodInsnNode) {
               MethodInsnNode var8 = (MethodInsnNode)var7;
               if (var8.owner.equals(var3) && var8.name.equals("getCostItem") && var8.desc.equals("()Lnet/minecraft/item/ItemStack;")) {
                  AbstractInsnNode var9 = var7.getPrevious();

                  while (var9 != null && var9.getOpcode() < 0) {
                     var9 = var9.getPrevious();
                  }

                  if (var9 instanceof FieldInsnNode && var9.getOpcode() == 180) {
                     FieldInsnNode var10 = (FieldInsnNode)var9;
                     if (var10.owner.equals(var2) && var10.name.equals("selectedEntry") && var10.desc.equals("L" + var3 + ";")) {
                        InsnList var11 = new InsnList();
                        LabelNode var12 = new LabelNode();
                        var11.add(new VarInsnNode(25, 0));
                        var11.add(new FieldInsnNode(180, var2, var10.name, var10.desc));
                        var11.add(new JumpInsnNode(199, var12));
                        var11.add(new InsnNode(3));
                        var11.add(new InsnNode(172));
                        var11.add(var12);
                        var11.add(new FrameNode(3, 0, null, 0, null));
                        var0.instructions.insert(var11);
                        var0.maxStack = Math.max(1, var0.maxStack);
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   static boolean forestry(MethodNode var0) {
      if ((var0.access & 8) != 0
         && var0.name.equals("topOffPlayerInventory")
         && var0.desc.equals("(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;)V")) {
         MethodInsnNode var1 = null;

         for (AbstractInsnNode var5 : var0.instructions.toArray()) {
            if (var5 instanceof MethodInsnNode) {
               MethodInsnNode var6 = (MethodInsnNode)var5;
               if (var6.getOpcode() == 182
                  && var6.owner.equals("net/minecraft/entity/player/InventoryPlayer")
                  && (var6.name.equals("func_70301_a") || var6.name.equals("getStackInSlot"))
                  && var6.desc.equals("(I)Lnet/minecraft/item/ItemStack;")) {
                  if (var1 != null) {
                     return false;
                  }

                  var1 = var6;
               }
            }
         }

         if (var1 == null) {
            return false;
         } else {
            var0.instructions
               .set(
                  var1,
                  new MethodInsnNode(
                     184,
                     "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                     "topOffCandidate",
                     "(Lnet/minecraft/entity/player/InventoryPlayer;I)Lnet/minecraft/item/ItemStack;",
                     false
                  )
               );
            return true;
         }
      } else {
         return false;
      }
   }

   static boolean euMerge(MethodNode var0) {
      if (var0.name.equals("mergeItemStack")
         && var0.desc
            .equals("(Lnet/minecraft/item/ItemStack;Lfi/dy/masa/enderutilities/inventory/container/base/MergeSlotRange;ZZ)Lnet/minecraft/item/ItemStack;")) {
         int var1 = 0;

         for (AbstractInsnNode var5 : var0.instructions.toArray()) {
            if (var5 instanceof MethodInsnNode) {
               MethodInsnNode var6 = (MethodInsnNode)var5;
               if (var6.name.equals("getSlotItemHandler") && var6.desc.startsWith("(I)L")) {
                  InsnList var7 = new InsnList();
                  var7.add(new VarInsnNode(25, 0));
                  var7.add(
                     new MethodInsnNode(
                        184,
                        "mycraft/yuyears/neofavoriteitems/legacy/HandyView",
                        "destination",
                        "(Lnet/minecraft/inventory/Slot;Lnet/minecraft/inventory/Container;)Lnet/minecraft/inventory/Slot;",
                        false
                     )
                  );
                  var7.add(new TypeInsnNode(192, Type.getReturnType(var6.desc).getInternalName()));
                  var0.instructions.insert(var5, var7);
                  var1++;
               }
            }
         }

         if (var1 != 2) {
            throw new IllegalStateException("EU merge passes " + var1);
         } else {
            var0.maxStack++;
            return true;
         }
      } else {
         return false;
      }
   }

   static boolean handy(MethodNode var0) {
      String var1 = "Lnet/minecraftforge/items/IItemHandlerModifiable;";
      String var2 = "Lnet/minecraftforge/items/IItemHandler;";
      int var3 = 0;
      int var4 = 0;
      int var5 = 0;

      for (AbstractInsnNode var9 : var0.instructions.toArray()) {
         if (var9 instanceof MethodInsnNode) {
            MethodInsnNode var10 = (MethodInsnNode)var9;
            if (var10.name.equals("getWrappedEnabledInv") && var10.desc.equals("(Lnet/minecraft/item/ItemStack;" + var1 + ")" + var2)) {
               InsnList var11 = new InsnList();
               var11.add(new VarInsnNode(25, 0));
               var11.add(
                  new MethodInsnNode(
                     184,
                     "mycraft/yuyears/neofavoriteitems/legacy/HandyView",
                     "bag",
                     "(" + var1 + "Lnet/minecraft/entity/player/EntityPlayer;" + ")" + var1,
                     false
                  )
               );
               var0.instructions.insertBefore(var9, var11);
               var5++;
            } else if (var10.name.equals("sortInventoryWithinRange")) {
               var0.instructions.insertBefore(var9, new VarInsnNode(25, 0));
               var0.instructions
                  .set(
                     var9,
                     new MethodInsnNode(
                        184,
                        "mycraft/yuyears/neofavoriteitems/legacy/HandyView",
                        "sort",
                        "(" + var1 + "Ljava/lang/Object;" + "Lnet/minecraft/entity/player/EntityPlayer;" + ")V",
                        false
                     )
                  );
               var3++;
            }
         } else if (var3 == 0 && var9 instanceof VarInsnNode && var9.getOpcode() == 25 && ((VarInsnNode)var9).var == 9) {
            InsnList var12 = new InsnList();
            var12.add(new VarInsnNode(25, 0));
            var12.add(
               new MethodInsnNode(
                  184,
                  "mycraft/yuyears/neofavoriteitems/legacy/HandyView",
                  "player",
                  "(" + var2 + "Lnet/minecraft/entity/player/EntityPlayer;" + ")" + var2,
                  false
               )
            );
            var0.instructions.insert(var9, var12);
            var4++;
         }
      }

      if (var3 == 2 && var4 == 8 && var5 == 1) {
         var0.maxStack += 2;
         return add(var0, "mycraft/yuyears/neofavoriteitems/legacy/ServerLocks", "handy", "(Lnet/minecraft/entity/player/EntityPlayer;II)Z", 0, false);
      } else {
         throw new IllegalStateException("EU layout " + var3 + "/" + var4 + "/" + var5);
      }
   }

   static boolean supergiant(MethodNode var0) {
      if (match(var0, "getQuickMoveDestinationSlots", "getQuickMoveDestinationSlots", "(Lnet/minecraft/item/ItemStack;Z)Ljava/util/List;")) {
         for (AbstractInsnNode var4 : var0.instructions.toArray()) {
            if (var4 instanceof MethodInsnNode) {
               MethodInsnNode var5 = (MethodInsnNode)var4;
               if (var5.name.equals("isValidQuickMoveDestination") && var5.desc.equals("(Lnet/minecraft/inventory/Slot;Lnet/minecraft/item/ItemStack;Z)Z")) {
                  int var6 = var0.maxLocals++;
                  InsnList var7 = new InsnList();
                  var7.add(new VarInsnNode(54, var6));
                  var7.add(new InsnNode(93));
                  var7.add(new VarInsnNode(21, var6));
                  var0.instructions.insertBefore(var4, var7);
                  var0.instructions
                     .insert(
                        var4,
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                           "validDestination",
                           "(Lnet/minecraft/inventory/Slot;Lnet/minecraft/item/ItemStack;Z)Z",
                           false
                        )
                     );
                  var0.maxStack += 2;
                  return true;
               }
            }
         }
      }

      if (!match(var0, "doAction", "doAction", "(Lnet/minecraft/entity/player/EntityPlayerMP;Lae2/helpers/InventoryAction;IJ)V")) {
         return false;
      } else {
         int var8 = 0;

         for (AbstractInsnNode var12 : var0.instructions.toArray()) {
            if (var12 instanceof MethodInsnNode) {
               MethodInsnNode var13 = (MethodInsnNode)var12;
               if (var13.getOpcode() == 182
                  && var13.owner.equals("ae2/container/AEBaseContainer")
                  && var13.name.equals("isValidQuickMoveSource")
                  && var13.desc.equals("(Lnet/minecraft/inventory/Slot;Lnet/minecraft/entity/player/EntityPlayer;)Z")) {
                  var0.instructions.insertBefore(var12, new InsnNode(93));
                  var0.instructions
                     .insert(
                        var12,
                        new MethodInsnNode(
                           184,
                           "mycraft/yuyears/neofavoriteitems/legacy/ServerLocks",
                           "aeSource",
                           "(Lnet/minecraft/inventory/Slot;Lnet/minecraft/entity/player/EntityPlayer;Z)Z",
                           false
                        )
                     );
                  var8++;
               }
            }
         }

         if (var8 == 0) {
            return false;
         } else {
            var0.maxStack += 2;
            return true;
         }
      }
   }

   static void aeOwner(ClassNode var0) {
      for (Object var2 : var0.fields) {
         FieldNode var3 = (FieldNode)var2;
         if (var3.name.equals("inventory") && var3.desc.equals("Lnet/minecraft/entity/player/InventoryPlayer;")) {
            var0.interfaces.add("mycraft/yuyears/neofavoriteitems/legacy/InventoryOperation$PlayerView");
            MethodVisitor var4 = var0.visitMethod(4097, "nfi152$owner", "()Lnet/minecraft/entity/player/InventoryPlayer;", null, null);
            var4.visitCode();
            var4.visitVarInsn(25, 0);
            var4.visitFieldInsn(180, var0.name, var3.name, "Lnet/minecraft/entity/player/InventoryPlayer;");
            var4.visitInsn(176);
            var4.visitMaxs(1, 1);
            var4.visitEnd();
            var0.visitField(4098, "nfiRecipe", "Z", null, null).visitEnd();
            var4 = var0.visitMethod(4097, "nfiRecipeView", "()Z", null, null);
            var4.visitCode();
            var4.visitVarInsn(25, 0);
            var4.visitFieldInsn(180, var0.name, "nfiRecipe", "Z");
            var4.visitInsn(172);
            var4.visitMaxs(1, 1);
            var4.visitEnd();
            var4 = var0.visitMethod(4097, "nfiRecipeView", "(Z)V", null, null);
            var4.visitCode();
            var4.visitVarInsn(25, 0);
            var4.visitVarInsn(21, 1);
            var4.visitFieldInsn(181, var0.name, "nfiRecipe", "Z");
            var4.visitInsn(177);
            var4.visitMaxs(2, 2);
            var4.visitEnd();
            return;
         }
      }

      throw new IllegalStateException("Missing inventory field");
   }

   static boolean playerView(MethodNode var0, String var1) {
      return var0.name.equals("setItemDirect")
         && var0.desc.equals("(ILnet/minecraft/item/ItemStack;)V")
         && access(var0, "write", "(Ljava/lang/Object;ILnet/minecraft/item/ItemStack;)Z", 177);
   }

   static boolean wrapper(MethodNode var0, String var1) {
      if (var0.name.equals("setStackInSlot") && var0.desc.equals("(ILnet/minecraft/item/ItemStack;)V")) {
         return access(var0, "write", "(Ljava/lang/Object;ILnet/minecraft/item/ItemStack;)Z", 177);
      } else if (match(var0, "insertItem", "insertItem", "(ILnet/minecraft/item/ItemStack;Z)Lnet/minecraft/item/ItemStack;")) {
         return access(var0, "insert", "(Ljava/lang/Object;ILnet/minecraft/item/ItemStack;Z)Z", 176);
      } else {
         return match(var0, "extractItem", "extractItem", "(IIZ)Lnet/minecraft/item/ItemStack;")
            ? access(var0, "extract", "(Ljava/lang/Object;I)Z", 176)
            : false;
      }
   }

   static boolean uel(MethodNode var0, String var1) {
      return match(var0, "doAction", "doAction", "(Lnet/minecraft/entity/player/EntityPlayerMP;Lappeng/helpers/InventoryAction;IJ)V")
         ? add(
            var0,
            "mycraft/yuyears/neofavoriteitems/legacy/ServerLocks",
            "ae",
            "(Lnet/minecraft/inventory/Container;Lnet/minecraft/entity/player/EntityPlayerMP;Ljava/lang/Object;I)Z",
            0,
            false
         )
         : false;
   }

   static boolean bag(MethodNode var0, String var1) {
      return (var0.access & 8) != 0 && match(var0, "performGuiAction", "performGuiAction", "(Lnet/minecraft/entity/player/EntityPlayer;II)V")
         ? handy(var0)
         : false;
   }
}
