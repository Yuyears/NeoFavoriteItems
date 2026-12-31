package mycraft.yuyears.neofavoriteitems.bootstrap;

import java.nio.charset.StandardCharsets;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

final class GenericHooks extends HookCode {
   private static final String EQ = "net/minecraft/inventory/EntityEquipmentSlot";
   private static final String BAUBLE = "baubles/api/cap/IBaublesItemHandler";
   private static final String VALID = "func_75214_a";
   private static final String TAKE = "func_82869_a";
   private static final byte[][] KEYS = keys(
      "onItemRightClick",
      "func_77659_a",
      "func_75214_a",
      "isItemValid",
      "func_82869_a",
      "canTakeStack",
      "transferStackInSlot",
      "func_82846_b",
      "mergeItemStack",
      "func_75135_a"
   );

   private static byte[][] keys(String... var0) {
      byte[][] var1 = new byte[var0.length][];

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2] = var0[var2].getBytes(StandardCharsets.US_ASCII);
      }

      return var1;
   }

   static boolean possible(byte[] var0) {
      for (byte[] var4 : KEYS) {
         label34:
         for (int var5 = 0; var5 <= var0.length - var4.length; var5++) {
            if (var0[var5] == var4[0]) {
               for (int var6 = 1; var6 < var4.length; var6++) {
                  if (var0[var5 + var6] != var4[var6]) {
                     continue label34;
                  }
               }

               return true;
            }
         }
      }

      return false;
   }

   private static boolean call(MethodInsnNode var0, String var1, String var2, String var3) {
      return (var0.name.equals(var1) || var0.name.equals(var2)) && var0.desc.equals(var3);
   }

   private static AbstractInsnNode next(AbstractInsnNode var0) {
      do {
         var0 = var0.getNext();
      } while (var0 != null && var0.getOpcode() < 0);

      return var0;
   }

   private static boolean branch(MethodInsnNode var0) {
      AbstractInsnNode var1 = next(var0);
      return var1 instanceof JumpInsnNode && var1.getOpcode() == 153;
   }

   static int apply(ClassNode var0) {
      int var1 = 0;

      for (Object var3 : var0.methods) {
         MethodNode var4 = (MethodNode)var3;
         if ((var4.access & 1288) == 0) {
            boolean var5 = match(
               var4,
               "func_77659_a",
               "onItemRightClick",
               "(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;)Lnet/minecraft/util/ActionResult;"
            );
            boolean var6 = match(var4, "func_82846_b", "transferStackInSlot", "(Lnet/minecraft/entity/player/EntityPlayer;I)Lnet/minecraft/item/ItemStack;");
            boolean var7 = match(
               var4,
               "func_184996_a",
               "slotClick",
               "(IILnet/minecraft/inventory/ClickType;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;"
            );
            boolean var8 = match(var4, "func_75135_a", "mergeItemStack", "(Lnet/minecraft/item/ItemStack;IIZ)Z");
            int var9 = 0;
            int var10 = 0;
            int var11 = 0;
            int var12 = 0;
            int var13 = 0;
            int var14 = 0;
            int var15 = 0;
            int var16 = 0;

            for (AbstractInsnNode var20 : var4.instructions.toArray()) {
               if (var20 instanceof MethodInsnNode) {
                  MethodInsnNode var21 = (MethodInsnNode)var20;
                  if (var21.owner.equals("baubles/api/cap/IBaublesItemHandler") && var21.name.equals("isItemValidForSlot") && branch(var21)) {
                     var9++;
                  }

                  if (var21.owner.equals("baubles/api/cap/IBaublesItemHandler")
                     && var21.name.equals("setStackInSlot")
                     && var21.desc.equals("(ILnet/minecraft/item/ItemStack;)V")) {
                     var10++;
                  }

                  if (call(var21, "func_184201_a", "setItemStackToSlot", "(Lnet/minecraft/inventory/EntityEquipmentSlot;Lnet/minecraft/item/ItemStack;)V")) {
                     var11++;
                  }

                  if (call(var21, "func_184582_a", "getItemStackFromSlot", "(Lnet/minecraft/inventory/EntityEquipmentSlot;)Lnet/minecraft/item/ItemStack;")) {
                     var12++;
                  }

                  if (call(var21, "func_75214_a", "isItemValid", "(Lnet/minecraft/item/ItemStack;)Z") && branch(var21) && var21.getOpcode() != 184) {
                     var13++;
                  }

                  if (call(var21, "func_82869_a", "canTakeStack", "(Lnet/minecraft/entity/player/EntityPlayer;)Z") && branch(var21) && var21.getOpcode() != 184
                     )
                   {
                     var14++;
                  }

                  if (var21.owner.equals("net/minecraft/item/ItemStack")
                     && (
                        call(var21, "func_190917_f", "grow", "(I)V")
                           || call(var21, "func_190918_g", "shrink", "(I)V")
                           || call(var21, "func_190920_e", "setCount", "(I)V")
                           || call(var21, "func_77979_a", "splitStack", "(I)Lnet/minecraft/item/ItemStack;")
                     )) {
                     var15++;
                  }

                  if (call(var21, "func_75215_d", "putStack", "(Lnet/minecraft/item/ItemStack;)V")) {
                     var16++;
                  }
               }
            }

            if (var5 && var9 == 1 && var10 > 0 && CoreHooks.equipConsumer(var4)) {
               var1++;
            } else if (var5 && var12 == 1 && var11 == 1 && var15 > 0 && CoreHooks.armor(var4)) {
               var1++;
            } else {
               boolean var25 = var4.desc.contains("Lnet/minecraft/item/ItemStack;")
                  && (var4.desc.endsWith("Z") || var4.desc.endsWith("Lnet/minecraft/item/ItemStack;"))
                  && var15 > 0
                  && var16 > 0;
               if ((var6 || var7 || var8 || var25) && var15 + var16 != 0 && var13 + var14 != 0) {
                  int var26 = 0;

                  for (AbstractInsnNode var22 : var4.instructions.toArray()) {
                     if (var22 instanceof MethodInsnNode) {
                        MethodInsnNode var23 = (MethodInsnNode)var22;
                        if (var23.getOpcode() != 184 && branch(var23)) {
                           boolean var24 = call(var23, "func_75214_a", "isItemValid", "(Lnet/minecraft/item/ItemStack;)Z");
                           if (var24 || call(var23, "func_82869_a", "canTakeStack", "(Lnet/minecraft/entity/player/EntityPlayer;)Z")) {
                              var4.instructions.insertBefore(var22, new InsnNode(92));
                              var4.instructions
                                 .insert(
                                    var22,
                                    new MethodInsnNode(
                                       184,
                                       "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks",
                                       var24 ? "actualCandidate" : "actualSource",
                                       "(Ljava/lang/Object;"
                                          + (var24 ? "Lnet/minecraft/item/ItemStack;" : "Lnet/minecraft/entity/player/EntityPlayer;")
                                          + "Z)Z",
                                       false
                                    )
                                 );
                              var26++;
                           }
                        }
                     }
                  }

                  if (var26 > 0) {
                     var4.maxStack += 2;
                     var1++;
                  }
               }
            }
         }
      }

      return var1;
   }
}
