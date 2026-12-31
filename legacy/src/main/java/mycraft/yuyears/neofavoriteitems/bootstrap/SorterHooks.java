package mycraft.yuyears.neofavoriteitems.bootstrap;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

final class SorterHooks extends HookCode {
   static boolean quarkSwap(MethodNode var0, boolean var1) {
      String var2 = var1 ? "(Lnet/minecraft/entity/player/EntityPlayer;I)" : "(Lnet/minecraft/inventory/IInventory;II)";
      if (var0.name.equals(var1 ? "switchItems" : "swap") && var0.desc.equals(var2 + "V")) {
         int var3 = 0;

         for (AbstractInsnNode var7 : var0.instructions.toArray()) {
            if (var7 instanceof MethodInsnNode) {
               MethodInsnNode var8 = (MethodInsnNode)var7;
               if ((var8.name.equals("func_70299_a") || var8.name.equals("setInventorySlotContents")) && var8.desc.equals("(ILnet/minecraft/item/ItemStack;)V")
                  )
                {
                  if (++var3 == 2) {
                     InsnList var9 = new InsnList();
                     var9.add(new VarInsnNode(25, var1 ? 0 : 1));
                     var9.add(new VarInsnNode(21, var1 ? 1 : 2));
                     if (!var1) {
                        var9.add(new VarInsnNode(21, 3));
                     }

                     var9.add(new MethodInsnNode(184, "mycraft/yuyears/neofavoriteitems/legacy/FavoriteMove", var1 ? "offhand" : "swapped", var2 + "V", false));
                     var0.instructions.insert(var7, var9);
                     var0.maxStack = Math.max(var0.maxStack, 3);
                  }
               }
            }
         }

         return var3 != 2
            ? false
            : add(var0, "mycraft/yuyears/neofavoriteitems/legacy/SorterCompat", var1 ? "offhand" : "hotbar", var2 + "Z", var1 ? 0 : 1, false);
      } else {
         return false;
      }
   }

   static boolean quarkRange(MethodNode var0) {
      if (var0.name.equals("sortInventory") && var0.desc.equals("(Lnet/minecraftforge/items/IItemHandler;II)V")) {
         String var1 = "mycraft/yuyears/neofavoriteitems/legacy/SorterCompat$Range";
         InsnList var2 = new InsnList();
         var2.add(new VarInsnNode(25, 0));
         var2.add(new VarInsnNode(21, 1));
         var2.add(new VarInsnNode(21, 2));
         var2.add(
            new MethodInsnNode(
               184, "mycraft/yuyears/neofavoriteitems/legacy/SorterCompat", "range", "(Lnet/minecraftforge/items/IItemHandler;II)L" + var1 + ";", false
            )
         );
         var2.add(new InsnNode(89));
         var2.add(new FieldInsnNode(180, var1, "handler", "Lnet/minecraftforge/items/IItemHandler;"));
         var2.add(new VarInsnNode(58, 0));
         var2.add(new InsnNode(89));
         var2.add(new FieldInsnNode(180, var1, "start", "I"));
         var2.add(new VarInsnNode(54, 1));
         var2.add(new FieldInsnNode(180, var1, "end", "I"));
         var2.add(new VarInsnNode(54, 2));
         var0.instructions.insert(var2);
         var0.maxStack = Math.max(var0.maxStack, 3);
         return true;
      } else {
         return false;
      }
   }

   static boolean quarkDropoff(MethodNode var0, String var1) {
      if (var0.name.equals("insert")
         && var0.desc.equals("(Lnet/minecraft/item/ItemStack;Lvazkii/quark/base/handler/DropoffHandler$DropoffPredicate;)Lnet/minecraft/item/ItemStack;")) {
         InsnList var2 = new InsnList();
         var2.add(new VarInsnNode(25, 0));
         var2.add(new FieldInsnNode(180, var1.replace('.', '/'), "player", "Lnet/minecraft/entity/player/EntityPlayer;"));
         var2.add(new VarInsnNode(25, 1));
         var2.add(
            new MethodInsnNode(
               184,
               "mycraft/yuyears/neofavoriteitems/legacy/SorterCompat",
               "dropoff",
               "(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;)Z",
               false
            )
         );
         LabelNode var3 = new LabelNode();
         var2.add(new JumpInsnNode(153, var3));
         var2.add(new VarInsnNode(25, 1));
         var2.add(new InsnNode(176));
         var2.add(var3);
         var2.add(new FrameNode(3, 0, null, 0, null));
         var0.instructions.insert(var2);
         var0.maxStack = Math.max(var0.maxStack, 2);
         return true;
      } else {
         return false;
      }
   }

   static boolean invTweaks(MethodNode var0, String var1) {
      String var2 = var1.replace('.', '/');
      if (var0.name.equals("getFirstEmptyIndex") && var0.desc.equals("(Linvtweaks/api/container/ContainerSection;)I")) {
         for (AbstractInsnNode var6 : var0.instructions.toArray()) {
            if (var6.getOpcode() == 172) {
               InsnList var7 = new InsnList();
               var7.add(new VarInsnNode(25, 0));
               var7.add(new VarInsnNode(25, 0));
               var7.add(new FieldInsnNode(180, var2, "slotRefs", "Ljava/util/Map;"));
               var7.add(new VarInsnNode(25, 1));
               var7.add(
                  new MethodInsnNode(
                     184, "mycraft/yuyears/neofavoriteitems/legacy/SorterCompat", "nextEmpty", "(ILjava/lang/Object;Ljava/util/Map;Ljava/lang/Object;)I", false
                  )
               );
               var0.instructions.insertBefore(var6, var7);
            }
         }

         var0.maxStack = Math.max(var0.maxStack, 4);
         return true;
      } else {
         String var3 = "(Linvtweaks/api/container/ContainerSection;ILinvtweaks/api/container/ContainerSection;I";
         if (var0.name.equals("move") && var0.desc.equals(var3 + ")Z") || var0.name.equals("moveSome") && var0.desc.equals(var3 + "I)Z")) {
            InsnList var4 = new InsnList();
            var4.add(new VarInsnNode(25, 0));
            var4.add(new FieldInsnNode(180, var2, "slotRefs", "Ljava/util/Map;"));

            for (int var5 = 1; var5 <= 4; var5++) {
               var4.add(new VarInsnNode((var5 & 1) == 1 ? 25 : 21, var5));
            }

            var4.add(
               new MethodInsnNode(
                  184, "mycraft/yuyears/neofavoriteitems/legacy/SorterCompat", "blockMove", "(Ljava/util/Map;Ljava/lang/Object;ILjava/lang/Object;I)Z", false
               )
            );
            LabelNode var10 = new LabelNode();
            var4.add(new JumpInsnNode(153, var10));
            var4.add(new InsnNode(3));
            var4.add(new InsnNode(172));
            var4.add(var10);
            var4.add(new FrameNode(3, 0, null, 0, null));
            var0.instructions.insert(var4);
            var0.maxStack = Math.max(var0.maxStack, 5);
            return true;
         } else {
            return false;
         }
      }
   }

   static boolean mouse(MethodNode var0, String var1) {
      if (var0.name.equals("findWheelApplicableSlot") && var0.desc.equals("(Ljava/util/List;Lnet/minecraft/inventory/Slot;Z)Lnet/minecraft/inventory/Slot;")) {
         InsnList var2 = new InsnList();
         var2.add(new VarInsnNode(25, 0));
         var2.add(new VarInsnNode(25, 1));
         var2.add(new VarInsnNode(21, 2));
         var2.add(
            new MethodInsnNode(
               184,
               "mycraft/yuyears/neofavoriteitems/legacy/ClickGuard",
               "wheelCandidates",
               "(Ljava/util/List;Lnet/minecraft/inventory/Slot;Z)Ljava/util/List;",
               false
            )
         );
         var2.add(new VarInsnNode(58, 0));
         var0.instructions.insert(var2);
         var0.maxStack = Math.max(var0.maxStack, 3);
         return true;
      } else {
         return var0.name.equals("onMouseInput")
            && var0.desc.equals("()V")
            && add(var0, "mycraft/yuyears/neofavoriteitems/legacy/ClickGuard", "capturingMouse", "()Z", 0, false);
      }
   }

   static boolean sort(MethodNode var0, String var1) {
      if (var0.name.equals("sort") && var0.desc.equals("()V")) {
         InsnList var2 = new InsnList();
         var2.add(new VarInsnNode(25, 0));
         var2.add(new MethodInsnNode(184, "mycraft/yuyears/neofavoriteitems/legacy/SorterCompat", "freeze", "(Ljava/lang/Object;)V", false));
         var0.instructions.insert(var2);
         var0.maxStack = Math.max(var0.maxStack, 1);
         return true;
      } else {
         return false;
      }
   }
}
