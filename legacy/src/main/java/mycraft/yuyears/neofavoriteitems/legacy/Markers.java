package mycraft.yuyears.neofavoriteitems.legacy;

import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import mycraft.yuyears.neofavoriteitems.domain.LogicalSlotIndex;
import mycraft.yuyears.neofavoriteitems.render.OverlayMode;
import mycraft.yuyears.neofavoriteitems.render.OverlayProfileCompiler;
import mycraft.yuyears.neofavoriteitems.render.SlotRenderTarget;
import mycraft.yuyears.neofavoriteitems.render.pipeline.OverlayDrawEngine;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

final class Markers implements AutoCloseable {
   private final boolean light = GL11.glIsEnabled(2896);
   private final boolean depth = GL11.glIsEnabled(2929);
   private final boolean blend = GL11.glIsEnabled(3042);
   private final boolean texture = GL11.glIsEnabled(3553);
   private final int src = GL11.glGetInteger(32969);
   private final int dst = GL11.glGetInteger(32968);
   private final int sa = GL11.glGetInteger(32971);
   private final int da = GL11.glGetInteger(32970);
   static final OverlayProfileCompiler compiler = new OverlayProfileCompiler();
   static final OverlayDrawEngine engine = new OverlayDrawEngine();
   final NfiGraphics graphics;

   Markers() {
      this(0, 0);
   }

   Markers(int var1, int var2) {
      this.graphics = new NfiGraphics(var1, var2);
      GlStateManager.func_179140_f();
      GlStateManager.func_179097_i();
      GlStateManager.func_179147_l();
      GlStateManager.func_179098_w();
      GlStateManager.func_179120_a(770, 771, 1, 0);
   }

   void draw(int var1, int var2, OverlayMode var3) {
      ConfigManager var4 = ConfigManager.getInstance();
      engine.renderOne(
         this.graphics,
         SlotRenderTarget.standard(LogicalSlotIndex.of(0), true, var1, var2),
         compiler.resolve(var4.getConfig().overlay, var3, var4.getRevision())
      );
   }

   void preview(int var1, int var2, boolean var3) {
      this.draw(var1, var2, var3 ? OverlayMode.UNLOCKABLE : OverlayMode.LOCKABLE);
   }

   void lock(int var1, int var2, int var3, boolean var4) {
      this.draw(var1, var2, var4 ? OverlayMode.BYPASS_LOCKED : OverlayMode.LOCKED);
   }

   @Override
   public void close() {
      this.graphics.endClipping();
      GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.func_179120_a(this.src, this.dst, this.sa, this.da);
      if (!this.blend) {
         GlStateManager.func_179084_k();
      }

      if (this.depth) {
         GlStateManager.func_179126_j();
      }

      if (this.light) {
         GlStateManager.func_179145_e();
      }

      if (!this.texture) {
         GlStateManager.func_179090_x();
      }
   }
}
