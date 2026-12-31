package mycraft.yuyears.neofavoriteitems.client.ui.layout;

import java.util.List;
import mycraft.yuyears.neofavoriteitems.Compat;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiWidget;

public final class NfiScrollPanel {
   private final NfiWidgetGroup content;
   private final int width;
   private final int height;
   private int x;
   private int y;
   private int contentHeight;
   private int scrollOffset;
   private NfiWidget focused;

   public NfiScrollPanel(int var1, int var2, int var3, int var4, int var5, NfiWidgetGroup var6) {
      this.x = var1;
      this.y = var2;
      this.width = var3;
      this.height = var4;
      this.content = var6;
      this.setContentHeight(var5);
   }

   public int scrollOffset() {
      return this.scrollOffset;
   }

   public void setPosition(int var1, int var2) {
      this.x = var1;
      this.y = var2;
      this.applyLayout();
   }

   public void setContentHeight(int var1) {
      this.contentHeight = Math.max(0, var1);
      this.scrollOffset = Math.min(this.scrollOffset, this.maxScroll());
      this.applyLayout();
   }

   public boolean mouseScrolled(double var1, double var3, double var5) {
      if (var5 != 0.0 && this.contains(var1, var3) && this.maxScroll() != 0) {
         this.scrollOffset = Compat.clamp(this.scrollOffset + (var5 < 0.0 ? 18 : -18), 0, this.maxScroll());
         this.applyLayout();
         return true;
      } else {
         return false;
      }
   }

   public void render(NfiGraphics var1, int var2, int var3, float var4) {
      var1.enableScissor(this.x, this.y, this.x + this.width, this.y + this.height);
      boolean var5 = this.contains(var2, var3);
      this.content.widgets().forEach(var5x -> var5x.render(var1, var5 ? var2 : -1, var5 ? var3 : -1, var4));
      var1.disableScissor();
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (!this.contains(var1, var3)) {
         return false;
      } else {
         List var6 = this.content.widgets();

         for (int var7 = var6.size() - 1; var7 >= 0; var7--) {
            NfiWidget var8 = (NfiWidget)var6.get(var7);
            if (var8.mouseClicked(var1, var3, var5)) {
               this.setFocused(var8);
               return true;
            }
         }

         this.setFocused(null);
         return false;
      }
   }

   public boolean mouseReleased(double var1, double var3, int var5) {
      return this.focused != null && this.focused.mouseReleased(var1, var3, var5);
   }

   public boolean mouseDragged(double var1, double var3, int var5, double var6, double var8) {
      return this.focused != null && this.focused.mouseDragged(var1, var3, var5, var6, var8);
   }

   public boolean keyTyped(char var1, int var2) {
      return this.focused != null && this.focused.keyTyped(var1, var2);
   }

   private int maxScroll() {
      return Math.max(0, this.contentHeight - this.height);
   }

   private boolean contains(double var1, double var3) {
      return var1 >= this.x && var1 < this.x + this.width && var3 >= this.y && var3 < this.y + this.height;
   }

   private void applyLayout() {
      this.content.setPosition(this.x, this.y - this.scrollOffset);
   }

   private void setFocused(NfiWidget var1) {
      if (this.focused != null) {
         this.focused.setFocused(false);
      }

      this.focused = var1;
      if (this.focused != null) {
         this.focused.setFocused(true);
      }
   }
}
