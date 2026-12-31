package mycraft.yuyears.neofavoriteitems.bootstrap;

import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

final class HookAdapter {
   final String target;
   final int expected;
   final boolean core;
   final HookAdapter.Patch patch;
   private final String[] flags;

   HookAdapter(String var1, int var2, HookAdapter.Patch var3, String... var4) {
      this.target = var1;
      this.expected = var2;
      this.patch = var3;
      this.flags = var4;
      this.core = var1.startsWith("net.minecraft.") || var1.startsWith("net.minecraftforge.");
   }

   int apply(ClassNode var1) {
      if (!var1.name.equals(this.target.replace('.', '/'))) {
         throw new IllegalStateException("Different class name");
      } else {
         int var2 = 0;

         for (Object var4 : var1.methods) {
            MethodNode var5 = (MethodNode)var4;
            if ((var5.access & 1280) == 0 && this.patch.apply(var5, this.target)) {
               var2++;
            }
         }

         if (var2 != this.expected) {
            return var2;
         } else {
            if (this.target.equals("ae2.util.inv.PlayerInternalInventory")) {
               StorageHooks.aeOwner(var1);
            }

            for (String var6 : this.flags) {
               for (Object var8 : var1.fields) {
                  if (var6.equals(((FieldNode)var8).name)) {
                     throw new IllegalStateException("Duplicate " + var6);
                  }
               }

               int var12 = var6.equals("nfi15$merge") ? 2 : 1;
               var1.fields.add(new FieldNode(var12 | 8 | 16 | 4096, var6, "Z", null, 1));
            }

            return var2;
         }
      }
   }

   interface Patch {
      boolean apply(MethodNode var1, String var2);
   }
}
