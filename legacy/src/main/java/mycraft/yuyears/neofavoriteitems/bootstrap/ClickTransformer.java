package mycraft.yuyears.neofavoriteitems.bootstrap;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

public final class ClickTransformer implements IClassTransformer {
   public byte[] transform(String var1, String var2, byte[] var3) {
      if (var2 != null && var3 != null) {
         HookAdapter var4 = HookRegistry.get(var2);
         if (var4 != null) {
            int var13 = 0;

            try {
               ClassNode var14 = new ClassNode();
               new ClassReader(var3).accept(var14, 0);
               if (Loading.dedicated && var2.equals("net.minecraft.entity.player.InventoryPlayer") && !CoreHooks.hasCreativeSetter(var14)) {
                  var4 = new HookAdapter(var2, 9, var4.patch);
               }

               var13 = var4.apply(var14);
               if (var13 != var4.expected) {
                  HookReport.record(var4, "SIGNATURE_MISMATCH", var13, "method count");
                  return var3;
               }

               ClassWriter var15 = new ClassWriter(0);
               var14.accept(var15);
               byte[] var16 = var15.toByteArray();
               HookReport.record(var4, "APPLIED", var13, "");
               System.out.println("[NFI] Click guard installed on " + var2 + " (" + var13 + ")");
               return var16;
            } catch (IllegalStateException var10) {
               HookReport.record(var4, "SIGNATURE_MISMATCH", var13, var10.getMessage());
            } catch (IllegalArgumentException var11) {
               HookReport.record(
                  var4, String.valueOf(var11.getMessage()).contains("Unsupported class file") ? "UNSUPPORTED_VERSION" : "ERROR", var13, var11.toString()
               );
            } catch (LinkageError | RuntimeException var12) {
               HookReport.record(var4, "ERROR", var13, var12.toString());
            }

            return var3;
         } else if (!var2.startsWith("mycraft.yuyears.neofavoriteitems.") && GenericHooks.possible(var3)) {
            try {
               ClassNode var5 = new ClassNode();
               new ClassReader(var3).accept(var5, 0);
               int var6 = GenericHooks.apply(var5);
               if (var6 == 0) {
                  return var3;
               } else {
                  ClassWriter var7 = new ClassWriter(0);
                  var5.accept(var7);
                  byte[] var8 = var7.toByteArray();
                  HookReport.generic(var2, "APPLIED " + var6);
                  return var8;
               }
            } catch (LinkageError | RuntimeException var9) {
               HookReport.generic(var2, "UNPROVEN " + var9.getClass().getSimpleName());
               return var3;
            }
         } else {
            return var3;
         }
      } else {
         return var3;
      }
   }
}
