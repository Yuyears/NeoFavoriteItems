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

abstract class HookCode {
   static final String PKG = "mycraft/yuyears/neofavoriteitems/legacy/";
   static final String CLIENT = "mycraft/yuyears/neofavoriteitems/legacy/ClickGuard";
   static final String SERVER = "mycraft/yuyears/neofavoriteitems/legacy/ServerLocks";
   static final String STACK = "Lnet/minecraft/item/ItemStack;";
   static final String TYPE = "Lnet/minecraft/inventory/ClickType;";
   static final String PLAYER = "Lnet/minecraft/entity/player/EntityPlayer;";
   static final String MP = "Lnet/minecraft/entity/player/EntityPlayerMP;";
   static final String GUI = "(Lnet/minecraft/inventory/Slot;IILnet/minecraft/inventory/ClickType;)V";
   static final String PACKET = "(Lnet/minecraft/network/play/client/CPacket";
   static final String INV = "Lnet/minecraft/entity/player/InventoryPlayer;";
   static final String HOOK = "mycraft/yuyears/neofavoriteitems/legacy/InventoryHooks";
   static final String SORTER = "mycraft/yuyears/neofavoriteitems/legacy/SorterCompat";
   static final String HANDLER = "Lnet/minecraftforge/items/IItemHandler;";
   static final String SECTION = "Linvtweaks/api/container/ContainerSection;";

   static String member(String var0, String var1) {
      return Loading.mcpNames ? var1 : var0;
   }

   static boolean match(MethodNode var0, String var1, String var2, String var3) {
      return (var0.name.equals(var1) || var0.name.equals(var2)) && var0.desc.equals(var3);
   }

   static boolean access(MethodNode var0, String var1, String var2, int var3) {
      InsnList var4 = new InsnList();
      int var5 = 0;

      for (Type var9 : Type.getArgumentTypes(var2)) {
         var4.add(new VarInsnNode(var9.getOpcode(21), var5++));
      }

      var4.add(new MethodInsnNode(184, "mycraft/yuyears/neofavoriteitems/legacy/UseGuard", var1, var2, false));
      LabelNode var10 = new LabelNode();
      var4.add(new JumpInsnNode(153, var10));
      if (var3 == 176) {
         if (var1.equals("insert")) {
            var4.add(new VarInsnNode(25, 2));
         } else if (var1.equals("extract")) {
            var4.add(new FieldInsnNode(178, "net/minecraft/item/ItemStack", member("field_190927_a", "EMPTY"), "Lnet/minecraft/item/ItemStack;"));
         } else {
            var4.add(new InsnNode(1));
         }
      } else if (var3 == 172) {
         var4.add(new InsnNode(3));
      }

      var4.add(new InsnNode(var3));
      var4.add(var10);
      var4.add(new FrameNode(3, 0, null, 0, null));
      var0.instructions.insert(var4);
      var0.maxStack = Math.max(var0.maxStack, var5);
      return true;
   }

   static boolean add(MethodNode var0, String var1, String var2, String var3, int var4, boolean var5) {
      for (AbstractInsnNode var6 = var0.instructions.getFirst(); var6 != null; var6 = var6.getNext()) {
         if (var6 instanceof MethodInsnNode && var1.equals(((MethodInsnNode)var6).owner) && var2.equals(((MethodInsnNode)var6).name)) {
            return false;
         }
      }

      InsnList var11 = new InsnList();

      for (Type var10 : Type.getArgumentTypes(var3)) {
         var11.add(new VarInsnNode(var10.getOpcode(21), var4++));
      }

      var11.add(new MethodInsnNode(184, var1, var2, var3, false));
      LabelNode var12 = new LabelNode();
      var11.add(new JumpInsnNode(153, var12));
      if (var5) {
         var11.add(new FieldInsnNode(178, "net/minecraft/item/ItemStack", member("field_190927_a", "EMPTY"), "Lnet/minecraft/item/ItemStack;"));
      }

      var11.add(new InsnNode(var5 ? 176 : 177));
      var11.add(var12);
      var11.add(new FrameNode(3, 0, null, 0, null));
      var0.instructions.insert(var11);
      var0.maxStack = Math.max(var0.maxStack, var4);
      return true;
   }

   static boolean cancelBoolean(MethodNode var0, String var1, String var2, String var3, int var4) {
      for (AbstractInsnNode var5 = var0.instructions.getFirst(); var5 != null; var5 = var5.getNext()) {
         if (var5 instanceof MethodInsnNode && var1.equals(((MethodInsnNode)var5).owner) && var2.equals(((MethodInsnNode)var5).name)) {
            return false;
         }
      }

      InsnList var10 = new InsnList();

      for (Type var9 : Type.getArgumentTypes(var3)) {
         var10.add(new VarInsnNode(var9.getOpcode(21), var4++));
      }

      var10.add(new MethodInsnNode(184, var1, var2, var3, false));
      LabelNode var11 = new LabelNode();
      var10.add(new JumpInsnNode(153, var11));
      var10.add(new InsnNode(3));
      var10.add(new InsnNode(172));
      var10.add(var11);
      var10.add(new FrameNode(3, 0, null, 0, null));
      var0.instructions.insert(var10);
      var0.maxStack = Math.max(var0.maxStack, var4);
      return true;
   }
}
