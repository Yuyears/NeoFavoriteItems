package mycraft.yuyears.neofavoriteitems.client.ui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public abstract class NfiScreen extends GuiScreen {
   protected final String title;
   private final List<NfiWidget> widgets = new ArrayList<>();
   private final NfiGraphics graphics = new NfiGraphics(0, 0);
   private NfiWidget focused;
   private double lastX;
   private double lastY;
   private boolean wasRepeating;

   protected NfiScreen(String var1) {
      this.title = var1;
      this.wasRepeating = Keyboard.areRepeatEventsEnabled();
   }

   public void func_73866_w_() {
      Keyboard.enableRepeatEvents(true);
      this.clearWidgets();
      this.init();
   }

   protected abstract void init();

   public abstract void onClose();

   public void func_146281_b() {
      Keyboard.enableRepeatEvents(this.wasRepeating);
      this.clearWidgets();
   }

   public boolean func_73868_f() {
      return false;
   }

   protected void clearWidgets() {
      this.setFocused(null);
      this.widgets.clear();
   }

   protected <W extends NfiWidget> W addRenderableWidget(W var1) {
      if (!this.widgets.contains(var1)) {
         this.widgets.add(var1);
      }

      return (W)var1;
   }

   protected void setFocused(NfiWidget var1) {
      if (this.focused != var1) {
         if (this.focused != null) {
            this.focused.setFocused(false);
         }

         this.focused = var1;
         if (var1 != null) {
            var1.setFocused(true);
         }
      }
   }

   public final void func_73863_a(int var1, int var2, float var3) {
      GlStateManager.func_179140_f();
      GlStateManager.func_179097_i();
      GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
      this.graphics.tooltip(null);

      try {
         this.render(this.graphics, var1, var2, var3);
         String var4 = this.graphics.tooltip();
         if (var4 != null && !var4.isEmpty()) {
            this.func_146283_a(this.field_146289_q.func_78271_c(var4, Math.max(40, Math.min(240, Math.max(var1, this.field_146294_l - var1) - 24))), var1, var2);
         }
      } finally {
         this.graphics.endClipping();
         GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.func_179126_j();
      }
   }

   public void render(NfiGraphics var1, int var2, int var3, float var4) {
      for (NfiWidget var6 : this.widgets) {
         var6.render(var1, var2, var3, var4);
      }
   }

   protected final void func_73864_a(int var1, int var2, int var3) {
      this.lastX = var1;
      this.lastY = var2;
      this.mouseClicked(var1, var2, var3);
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      for (int var6 = this.widgets.size() - 1; var6 >= 0; var6--) {
         NfiWidget var7 = this.widgets.get(var6);
         if (var7.mouseClicked(var1, var3, var5)) {
            if (this.field_146297_k.field_71462_r == this) {
               this.setFocused(var7);
            }

            return true;
         }
      }

      return false;
   }

   protected final void func_146286_b(int var1, int var2, int var3) {
      this.mouseReleased(var1, var2, var3);
   }

   public boolean mouseReleased(double var1, double var3, int var5) {
      return this.focused != null && this.focused.mouseReleased(var1, var3, var5);
   }

   protected final void func_146273_a(int var1, int var2, int var3, long var4) {
      this.mouseDragged(var1, var2, var3, var1 - this.lastX, var2 - this.lastY);
      this.lastX = var1;
      this.lastY = var2;
   }

   public boolean mouseDragged(double var1, double var3, int var5, double var6, double var8) {
      return this.focused != null && this.focused.isActive() && this.focused.mouseDragged(var1, var3, var5, var6, var8);
   }

   public void func_146274_d() {
      super.func_146274_d();
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0) {
         double var2 = (double)(Mouse.getEventX() * this.field_146294_l) / this.field_146297_k.field_71443_c;
         double var4 = this.field_146295_m - (double)(Mouse.getEventY() * this.field_146295_m) / this.field_146297_k.field_71440_d - 1.0;
         this.mouseScrolled(var2, var4, 0.0, Math.signum((float)var1));
      }
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      return false;
   }

   protected final void func_73869_a(char var1, int var2) {
      this.keyPressed(var2, var1);
   }

   public boolean keyPressed(int var1, char var2) {
      if (var1 == 1) {
         this.onClose();
         return true;
      } else if (var1 == 15 && !this.widgets.isEmpty()) {
         int var3 = this.widgets.indexOf(this.focused);
         int var4 = func_146272_n() ? -1 : 1;

         for (int var5 = 0; var5 < this.widgets.size(); var5++) {
            var3 = Math.floorMod(var3 + var4, this.widgets.size());
            if (this.widgets.get(var3).isActive()) {
               this.setFocused(this.widgets.get(var3));
               break;
            }
         }

         return true;
      } else {
         return this.focused != null && this.focused.isActive() && this.focused.keyTyped(var2, var1);
      }
   }
}
