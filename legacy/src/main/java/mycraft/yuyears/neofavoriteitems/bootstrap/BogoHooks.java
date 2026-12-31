package mycraft.yuyears.neofavoriteitems.bootstrap;

import org.objectweb.asm.Type;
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

final class BogoHooks extends HookCode {
   static boolean shortcut(MethodNode var0) {
      if ((var0.name.equals("moveAllItems") || var0.name.equals("moveItemStack") || var0.name.equals("dropItems"))
         && (var0.access & 8) != 0
         && var0.desc
            .equals(
               "(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/inventory/Container;Lcom/cleanroommc/bogosorter/api/ISlot;"
                  + (var0.name.equals("moveItemStack") ? "ZI)V" : "Z)V")
            )) {
         int var1 = 0;

         for (AbstractInsnNode var5 : var0.instructions.toArray()) {
            if (var5 instanceof MethodInsnNode) {
               MethodInsnNode var6 = (MethodInsnNode)var5;
               if (var6.name.equals("getSlots") && var6.owner.endsWith("/SlotGroup") && var6.desc.equals("()Ljava/util/List;")) {
                  var1++;
                  InsnList var7 = new InsnList();
                  var7.add(new VarInsnNode(25, 0));
                  var7.add(new VarInsnNode(25, 1));
                  var7.add(
                     new MethodInsnNode(
                        184,
                        "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                        "shortcut",
                        "(Ljava/util/List;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/inventory/Container;)Ljava/util/List;",
                        false
                     )
                  );
                  var0.instructions.insert(var5, var7);
               }
            }
         }

         var0.maxStack += 2;
         if (var1 == 0) {
            return false;
         } else {
            return var0.name.equals("moveItemStack")
               ? add(
                  var0,
                  "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                  "blocked",
                  "(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/inventory/Container;Ljava/lang/Object;)Z",
                  0,
                  false
               )
               : true;
         }
      } else {
         return false;
      }
   }

   static boolean bogoHotbarSwap(MethodNode var0, String var1) {
      if (var0.name.equals("executeServer")
         && var0.desc.equals("(Lnet/minecraft/network/NetHandlerPlayServer;)Lcom/cleanroommc/bogosorter/common/network/IPacket;")) {
         InsnList var2 = new InsnList();
         LabelNode var3 = new LabelNode();
         var2.add(new VarInsnNode(25, 1));

         for (String var7 : new String[]{"hotbarIndex", "swapIndex"}) {
            var2.add(new VarInsnNode(25, 0));
            var2.add(new FieldInsnNode(180, var1.replace('.', '/'), var7, "I"));
         }

         AbstractInsnNode var10 = null;

         for (AbstractInsnNode var8 : var0.instructions.toArray()) {
            if (var8 instanceof MethodInsnNode && ((MethodInsnNode)var8).name.equals("set")) {
               var10 = var8;
            }
         }

         if (var10 == null) {
            return false;
         } else {
            InsnList var12 = new InsnList();

            for (AbstractInsnNode var9 : var2.toArray()) {
               var12.add(var9.clone(null));
            }

            var12.add(
               new MethodInsnNode(
                  184, "mycraft/yuyears/neofavoriteitems/legacy/FavoriteMove", "bogo", "(Lnet/minecraft/network/NetHandlerPlayServer;II)V", false
               )
            );
            var0.instructions.insert(var10, var12);
            var0.maxStack += 3;
            var2.add(
               new MethodInsnNode(
                  184, "mycraft/yuyears/neofavoriteitems/legacy/ServerLocks", "bogoHotbarSwap", "(Lnet/minecraft/network/NetHandlerPlayServer;II)Z", false
               )
            );
            var2.add(new JumpInsnNode(153, var3));
            var2.add(new InsnNode(1));
            var2.add(new InsnNode(176));
            var2.add(var3);
            var2.add(new FrameNode(3, 0, null, 0, null));
            var0.instructions.insert(var2);
            var0.maxStack = Math.max(var0.maxStack, 3);
            return true;
         }
      } else {
         return false;
      }
   }

   static boolean bogo(MethodNode var0, String var1) {
      if (var0.name.equals("getSortableSlots") && var0.desc.endsWith(")Ljava/util/List;")) {
         for (AbstractInsnNode var11 : var0.instructions.toArray()) {
            if (var11.getOpcode() == 176) {
               InsnList var6 = new InsnList();
               var6.add(new VarInsnNode(25, 0));
               var6.add(new FieldInsnNode(180, var1.replace('.', '/'), "player", "Lnet/minecraft/entity/player/EntityPlayer;"));
               var6.add(new VarInsnNode(25, 0));
               var6.add(new FieldInsnNode(180, var1.replace('.', '/'), "container", "Lnet/minecraft/inventory/Container;"));
               var6.add(
                  new MethodInsnNode(
                     184,
                     "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                     "sortable",
                     "(Ljava/util/List;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/inventory/Container;)Ljava/util/List;",
                     false
                  )
               );
               var0.instructions.insertBefore(var11, var6);
            }
         }

         var0.maxStack += 2;
         return true;
      } else if (var0.name.equals("handleRefill") && var0.desc.equals("()Z")) {
         InsnList var2 = new InsnList();
         String[] var3 = new String[]{"inventory", "hotbarIndex", "slots"};
         String[] var4 = new String[]{"Lnet/minecraft/entity/player/InventoryPlayer;", "I", "Lit/unimi/dsi/fastutil/ints/IntList;"};

         for (int var5 = 0; var5 < 3; var5++) {
            var2.add(new VarInsnNode(25, 0));
            var2.add(new FieldInsnNode(180, var1.replace('.', '/'), var3[var5], var4[var5]));
         }

         var2.add(
            new MethodInsnNode(
               184,
               "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
               "refill",
               "(Lnet/minecraft/entity/player/InventoryPlayer;ILjava/util/List;)Z",
               false
            )
         );
         LabelNode var10 = new LabelNode();
         var2.add(new JumpInsnNode(153, var10));
         var2.add(new InsnNode(3));
         var2.add(new InsnNode(172));
         var2.add(var10);
         var2.add(new FrameNode(3, 0, null, 0, null));
         var0.instructions.insert(var2);
         var0.maxStack = Math.max(3, var0.maxStack);
         return true;
      } else {
         return false;
      }
   }

   static boolean extraHud(MethodNode var0) {
      if (var0.name.equals("render") && (var0.access & 8) != 0) {
         for (AbstractInsnNode var4 : var0.instructions.toArray()) {
            if (var4 instanceof MethodInsnNode && var4.getPrevious() instanceof MethodInsnNode) {
               MethodInsnNode var5 = (MethodInsnNode)var4;
               MethodInsnNode var6 = (MethodInsnNode)var4.getPrevious();
               if (var5.name.equals("renderHotbarItem")
                  && var5.desc.equals("(IIFLnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;)V")
                  && var6.owner.equals("net/minecraft/entity/player/InventoryPlayer")
                  && (var6.name.equals("func_70301_a") || var6.name.equals("getStackInSlot"))
                  && var6.desc.equals("(I)Lnet/minecraft/item/ItemStack;")) {
                  int var7 = var0.maxLocals;
                  var0.maxLocals += 6;
                  InsnList var8 = new InsnList();
                  var8.add(new InsnNode(89));
                  var8.add(new VarInsnNode(54, var7 + 5));
                  var0.instructions.insertBefore(var6, var8);
                  InsnList var9 = new InsnList();
                  Type[] var10 = Type.getArgumentTypes(var5.desc);

                  for (int var11 = 4; var11 >= 0; var11--) {
                     var9.add(new VarInsnNode(var10[var11].getOpcode(54), var7 + var11));
                  }

                  for (int var12 = 0; var12 < 5; var12++) {
                     var9.add(new VarInsnNode(var10[var12].getOpcode(21), var7 + var12));
                  }

                  var0.instructions.insertBefore(var5, var9);
                  InsnList var13 = new InsnList();
                  var13.add(new VarInsnNode(21, var7));
                  var13.add(new VarInsnNode(21, var7 + 1));
                  var13.add(new VarInsnNode(21, var7 + 5));
                  var13.add(new MethodInsnNode(184, "mycraft/yuyears/neofavoriteitems/legacy/BogoClient", "draw", "(III)V", false));
                  var0.instructions.insert(var5, var13);
                  var0.maxStack++;
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   static boolean network(MethodNode var0, String var1) {
      if (var0.name.equals("sendToServer") && var0.desc.equals("(Lcom/cleanroommc/bogosorter/common/network/IPacket;)V")) {
         for (AbstractInsnNode var5 : var0.instructions.toArray()) {
            if (var5 instanceof MethodInsnNode) {
               MethodInsnNode var6 = (MethodInsnNode)var5;
               if (var6.owner.equals("net/minecraftforge/fml/common/network/simpleimpl/SimpleNetworkWrapper")
                  && var6.name.equals("sendToServer")
                  && var6.desc.equals("(Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;)V")) {
                  var0.instructions
                     .set(
                        var5,
                        new MethodInsnNode(
                           184, "mycraft/yuyears/neofavoriteitems/legacy/BogoClient", "send", "(L" + var6.owner + ";" + var6.desc.substring(1), false
                        )
                     );
                  return true;
               }
            }
         }

         return add(var0, "mycraft/yuyears/neofavoriteitems/legacy/ClickGuard", "bogoPacket", "(Ljava/lang/Object;)Z", 0, false);
      } else {
         return false;
      }
   }
}
