package mycraft.yuyears.neofavoriteitems.client.ui.control;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import mycraft.yuyears.neofavoriteitems.Compat;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiUiRenderer;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiWidget;
import mycraft.yuyears.neofavoriteitems.client.ui.binding.NfiValueBinding;
import mycraft.yuyears.neofavoriteitems.client.ui.layout.NfiWidgetGroup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

public final class NfiColorPicker {
   private static final int POPUP_GAP = 5;
   private static final int POPUP_HEIGHT = 225;
   private final NfiValueBinding<Integer> binding;
   private final NfiColorButton colorButton;
   private final List<NfiWidget> popupWidgets = new ArrayList<>();
   private final List<NfiSlider> sliders = new ArrayList<>();
   private final List<NfiEditBox> rgbFields = new ArrayList<>();
   private final NfiWidgetGroup group;
   private final NfiEditBox hexField;
   private final NfiButton applyButton;
   private final NfiButton cancelButton;
   private final NfiButton defaultButton;
   private final NfiColorPicker.SvPicker svPicker;
   private boolean open;
   private boolean syncing;
   private int draftColor;
   private int originalColor;
   private final int defaultColor;
   private int popupTop;
   private int popupLeft;
   private NfiWidget activePopupWidget;

   public NfiColorPicker(int var1, int var2, int var3, NfiValueBinding<Integer> var4) {
      this(null, var1, var2, var3, var4);
   }

   public NfiColorPicker(FontRenderer var1, int var2, int var3, int var4, NfiValueBinding<Integer> var5) {
      this.binding = var5;
      this.defaultColor = (Integer)var5.defaultValue();
      this.group = new NfiWidgetGroup(var2, var3);
      this.colorButton = new NfiColorButton(var2, var3, var4, 20, var5, () -> this.setOpen(!this.open));
      this.hexField = new NfiEditBox(var1, var2, var3, var4, 20, I18n.func_135052_a("screen.neo_favorite_items.color_hex", new Object[0]));
      this.hexField.setResponder(this::parseHex);
      this.applyButton = new NfiButton(var2, var3, 54, 20, I18n.func_135052_a("screen.neo_favorite_items.apply", new Object[0]), var1x -> this.commit());
      this.cancelButton = new NfiButton(var2 + 58, var3, 54, 20, I18n.func_135052_a("screen.neo_favorite_items.cancel", new Object[0]), var1x -> this.cancel());
      this.defaultButton = new NfiButton(
         var2 + 116, var3, 54, 20, I18n.func_135052_a("screen.neo_favorite_items.reset", new Object[0]), var1x -> this.setDraft(this.defaultColor)
      );
      this.svPicker = new NfiColorPicker.SvPicker(var2, var3, var4, 76);
      this.group.addRelative(this.colorButton.widget(), 0, 0);

      for (int var6 = 0; var6 < 3; var6++) {
         int var7 = var6;
         NfiEditBox var8 = new NfiEditBox(var1, 0, 0, 40, 20, "RGB");
         var8.setResponder(var2x -> this.parseRgbField(var7, var2x));
         this.rgbFields.add(var8);
      }

      this.sliders.add(this.hsvSlider(0, "H", 0.0, 360.0, true));
      this.sliders.add(this.hsvSlider(3, "A", 0.0, 255.0, true));
      this.popupWidgets.addAll(this.sliders);
      this.popupWidgets.addAll(this.rgbFields);
      this.popupWidgets.add(this.svPicker);
      this.popupWidgets.add(this.hexField);
      this.popupWidgets.add(this.applyButton);
      this.popupWidgets.add(this.cancelButton);
      this.popupWidgets.add(this.defaultButton);
      this.setOpen(false);
      this.syncFromBinding();
   }

   public NfiButton button() {
      return this.colorButton.widget();
   }

   public List<? extends NfiWidget> popupWidgets() {
      return this.rgbFields;
   }

   public List<? extends NfiWidget> allPopupWidgets() {
      return this.popupWidgets;
   }

   public NfiWidgetGroup group() {
      return this.group;
   }

   public void setWidth(int var1) {
      this.colorButton.widget().setWidth(var1);
      this.hexField.setWidth(var1);
      this.sliders.forEach(var1x -> var1x.setWidth(var1));
   }

   public boolean isOpen() {
      return this.open;
   }

   public NfiWidget activePopupWidget() {
      return this.activePopupWidget;
   }

   public void close() {
      this.cancel();
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (!this.open) {
         return false;
      } else {
         this.activePopupWidget = null;
         if (this.svPicker.isMouseOver(var1, var3) && this.svPicker.mouseClicked(var1, var3, var5)) {
            this.activePopupWidget = this.svPicker;
            return true;
         } else {
            for (int var6 = this.popupWidgets.size() - 1; var6 >= 0; var6--) {
               NfiWidget var7 = this.popupWidgets.get(var6);
               if (var7.visible && var7.mouseClicked(var1, var3, var5)) {
                  this.activePopupWidget = var7;
                  return true;
               }
            }

            if (var1 < this.popupLeft - 10 || var1 > this.popupLeft + this.hexField.getWidth() + 10 || var3 < this.popupTop || var3 > this.popupTop + 225) {
               this.cancel();
            }

            return true;
         }
      }
   }

   public boolean mouseReleased(double var1, double var3, int var5) {
      if (!this.open) {
         return false;
      } else if (this.activePopupWidget != null) {
         this.activePopupWidget.mouseReleased(var1, var3, var5);
         this.activePopupWidget = null;
         return true;
      } else {
         return true;
      }
   }

   public boolean mouseDragged(double var1, double var3, int var5, double var6, double var8) {
      if (!this.open) {
         return false;
      } else if (this.activePopupWidget != null) {
         this.activePopupWidget.mouseDragged(var1, var3, var5, var6, var8);
         return true;
      } else {
         return true;
      }
   }

   public void syncFromBinding() {
      if (!this.open) {
         this.draftColor = this.originalColor = this.binding.get();
         this.colorButton.syncFromBinding();
         this.syncDraftControls();
      }
   }

   public void layoutPopup(int var1, int var2) {
      int var3 = Math.max(170, Math.min(this.button().getWidth(), var1 - 20));
      this.popupLeft = Compat.clamp(this.group.x(), 10, Math.max(10, var1 - 10 - var3));
      this.hexField.setWidth(var3);
      int var4 = this.group.y() + 20 + 5;
      this.popupTop = var4 + 225 <= var2 ? var4 : Compat.clamp(this.group.y() - 5 - 225, 0, Math.max(0, var2 - 225));

      for (int var5 = 0; var5 < 3; var5++) {
         this.rgbFields.get(var5).setX(this.popupLeft + var5 * 42);
         this.rgbFields.get(var5).setY(this.popupTop + 20);
      }

      this.svPicker.setX(this.popupLeft);
      this.svPicker.setY(this.popupTop + 45);
      this.svPicker.setWidth(Math.max(80, this.hexField.getWidth()));
      this.sliders.get(0).setX(this.popupLeft);
      this.sliders.get(0).setY(this.popupTop + 125);
      this.sliders.get(0).setWidth(Math.max(80, this.hexField.getWidth()));
      this.sliders.get(1).setX(this.popupLeft);
      this.sliders.get(1).setY(this.popupTop + 145);
      this.sliders.get(1).setWidth(Math.max(80, this.hexField.getWidth()));
      this.hexField.setX(this.popupLeft);
      this.hexField.setY(this.popupTop + 170);
      this.applyButton.setX(this.popupLeft);
      this.applyButton.setY(this.popupTop + 195);
      this.cancelButton.setX(this.popupLeft + 58);
      this.cancelButton.setY(this.popupTop + 195);
      this.defaultButton.setX(this.popupLeft + 116);
      this.defaultButton.setY(this.popupTop + 195);
   }

   public void renderPopup(NfiGraphics var1, int var2, int var3, float var4, int var5) {
      if (this.open) {
         GlStateManager.func_179094_E();
         GlStateManager.func_179109_b(0.0F, 0.0F, 500.0F);
         NfiUiRenderer.panel(var1, this.popupLeft - 10, this.popupTop, Math.max(170, this.hexField.getWidth() + 20), 225);
         FontRenderer var6 = Minecraft.func_71410_x().field_71466_p;
         NfiUiRenderer.text(var1, var6, I18n.func_135052_a("screen.neo_favorite_items.color_picker", new Object[0]), this.popupLeft, this.popupTop + 3, var5);
         this.svPicker.render(var1, var2, var3, var4);
         this.rgbFields.forEach(var4x -> var4x.render(var1, var2, var3, var4));
         int var7 = this.popupLeft + 126;

         for (byte var8 = 0; var8 < 40; var8 += 4) {
            for (byte var9 = 0; var9 < 20; var9 += 4) {
               int var10 = (var8 / 4 + var9 / 4 & 1) == 0 ? -3092272 : -7829368;
               var1.fill(var7 + var8, this.popupTop + 20 + var9, var7 + var8 + 4, this.popupTop + 24 + var9, var10);
            }
         }

         var1.fill(var7, this.popupTop + 20, var7 + 40, this.popupTop + 40, this.draftColor);
         this.sliders.forEach(var4x -> var4x.render(var1, var2, var3, var4));
         this.hexField.render(var1, var2, var3, var4);
         this.applyButton.render(var1, var2, var3, var4);
         this.cancelButton.render(var1, var2, var3, var4);
         this.defaultButton.render(var1, var2, var3, var4);
         GlStateManager.func_179121_F();
      }
   }

   private NfiSlider hsvSlider(int var1, String var2, double var3, double var5, boolean var7) {
      NfiValueBinding var8 = NfiValueBinding.unchecked(
         () -> hsv(this.draftColor, var1),
         var2x -> this.setDraft(fromHsv(this.draftColor, var1, var2x)),
         () -> hsv(this.draftColor, var1),
         this::syncDraftControls
      );
      return (NfiSlider)(var7
         ? new NfiColorPicker.GradientSlider(0, 0, 100, 18, var3, var5, var8, var2)
         : new NfiSlider(0, 0, 100, 18, var3, var5, var8, var1x -> var2 + ": " + Math.round(var1x)));
   }

   private void setOpen(boolean var1) {
      this.open = var1;
      if (this.open) {
         this.originalColor = this.binding.get();
         this.draftColor = this.originalColor;
         this.syncDraftControls();
      }

      this.popupWidgets.forEach(var1x -> var1x.visible = this.open);
   }

   private void setDraft(int var1) {
      this.draftColor = var1;
      this.syncDraftControls();
   }

   private void commit() {
      this.binding.set(this.draftColor);
      this.setOpen(false);
      this.colorButton.syncFromBinding();
   }

   private void cancel() {
      if (this.open) {
         this.draftColor = this.originalColor;
         this.setOpen(false);
      }
   }

   private void parseHex(String var1) {
      if (!this.syncing) {
         String var2 = var1.trim();
         if (var2.startsWith("#")) {
            var2 = var2.substring(1);
         }

         if ((var2.length() == 6 || var2.length() == 8) && var2.matches("[0-9a-fA-F]+")) {
            int var3 = (int)Long.parseLong(var2, 16);
            this.setDraft(var2.length() == 6 ? 0xFF000000 | var3 : var3);
         }
      }
   }

   private void syncDraftControls() {
      this.syncing = true;
      this.sliders.forEach(NfiSlider::syncFromBinding);

      for (int var1 = 0; var1 < this.rgbFields.size(); var1++) {
         if (!this.rgbFields.get(var1).isFocused()) {
            this.rgbFields.get(var1).setValue(Integer.toString(component(this.draftColor, var1)));
         }
      }

      if (!this.hexField.isFocused()) {
         this.hexField.setValue(String.format("#%08X", this.draftColor));
      }

      this.syncing = false;
   }

   private void parseRgbField(int var1, String var2) {
      if (!this.syncing) {
         try {
            this.setDraft(withComponent(this.draftColor, var1, Integer.parseInt(var2.trim())));
         } catch (NumberFormatException var4) {
         }
      }
   }

   private static int component(int var0, int var1) {
      int var2 = var1 == 0 ? 16 : (var1 == 1 ? 8 : (var1 == 3 ? 24 : 0));
      return var0 >> var2 & 0xFF;
   }

   private static int withComponent(int var0, int var1, int var2) {
      int var3 = var1 == 0 ? 16 : (var1 == 1 ? 8 : (var1 == 3 ? 24 : 0));
      return var0 & ~(255 << var3) | Compat.clamp(var2, 0, 255) << var3;
   }

   private static double hsv(int var0, int var1) {
      if (var1 == 3) {
         return component(var0, 3);
      } else {
         float[] var2 = Color.RGBtoHSB(component(var0, 0), component(var0, 1), component(var0, 2), null);
         return var1 == 0 ? var2[0] * 360.0 : var2[var1] * 100.0;
      }
   }

   private static int fromHsv(int var0, int var1, double var2) {
      if (var1 == 3) {
         return withComponent(var0, 3, (int)Math.round(var2));
      } else {
         float[] var4 = Color.RGBtoHSB(component(var0, 0), component(var0, 1), component(var0, 2), null);
         if (var1 == 0) {
            var4[0] = (float)(Compat.clamp(var2, 0.0, 360.0) / 360.0);
         } else {
            var4[var1] = (float)(Compat.clamp(var2, 0.0, 100.0) / 100.0);
         }

         return var0 & 0xFF000000 | Color.HSBtoRGB(var4[0], var4[1], var4[2]) & 16777215;
      }
   }

   private final class GradientSlider extends NfiSlider {
      private final String label;

      GradientSlider(int var2, int var3, int var4, int var5, double var6, double var8, NfiValueBinding<Double> var10, String var11) {
         super(var2, var3, var4, var5, var6, var8, var10, var1x -> var11 + ": " + Math.round(var1x));
         this.label = var11;
      }

      @Override
      public void renderWidget(NfiGraphics var1, int var2, int var3, float var4) {
         super.renderWidget(var1, var2, var3, var4);
         int var5 = this.getWidth();
         int var6 = Color.HSBtoRGB(
               (float)(NfiColorPicker.hsv(NfiColorPicker.this.draftColor, 0) / 360.0),
               (float)(NfiColorPicker.hsv(NfiColorPicker.this.draftColor, 1) / 100.0),
               (float)(NfiColorPicker.hsv(NfiColorPicker.this.draftColor, 2) / 100.0)
            )
            & 16777215;

         for (byte var7 = 3; var7 < var5 - 3; var7 += 2) {
            float var8 = var5 <= 1 ? 0.0F : (float)var7 / (var5 - 1);
            if (this.label.equals("H")) {
               int var14 = Color.HSBtoRGB(var8, 1.0F, 1.0F) & 16777215;
               var1.fill(this.getX() + var7, this.getY() + 3, this.getX() + var7 + 2, this.getY() + this.getHeight() - 3, 0xFF000000 | var14);
            } else {
               for (byte var9 = 3; var9 < this.getHeight() - 3; var9 += 2) {
                  int var10 = (var7 / 4 + var9 / 4 & 1) == 0 ? -3092272 : -7829368;
                  var1.fill(this.getX() + var7, this.getY() + var9, this.getX() + var7 + 2, this.getY() + var9 + 2, var10);
               }

               int var13 = Math.round(255.0F * var8);
               var1.fill(this.getX() + var7, this.getY() + 3, this.getX() + var7 + 2, this.getY() + this.getHeight() - 3, var13 << 24 | var6);
            }
         }

         int var11 = this.getX() + 5 + (int)Math.round(this.value * Math.max(0, var5 - 16));
         NfiUiRenderer.control(var1, var11, this.getY() + 5, 6, this.getHeight() - 10, this.isHoveredOrFocused(), this.active, false);
         if (this.label.equals("A")) {
            FontRenderer var12 = Minecraft.func_71410_x().field_71466_p;
            NfiUiRenderer.centeredText(
               var1,
               var12,
               Math.round(this.value * 100.0) + "%",
               this.getX() + this.getWidth() / 2,
               this.getY() + (this.getHeight() - var12.field_78288_b) / 2 + 1,
               NfiUiRenderer.controlTextColor(this.active)
            );
         }
      }
   }

   private final class SvPicker extends NfiWidget {
      private boolean dragging;

      SvPicker(int var2, int var3, int var4, int var5) {
         super(var2, var3, var4, var5, "");
         this.visible = false;
      }

      @Override
      protected void renderWidget(NfiGraphics var1, int var2, int var3, float var4) {
         float var5 = (float)(NfiColorPicker.hsv(NfiColorPicker.this.draftColor, 0) / 360.0);

         for (byte var6 = 0; var6 < this.getWidth(); var6 += 4) {
            for (byte var7 = 0; var7 < this.getHeight(); var7 += 4) {
               float var8 = this.getWidth() <= 1 ? 0.0F : (float)var6 / (this.getWidth() - 1);
               float var9 = this.getHeight() <= 1 ? 0.0F : 1.0F - (float)var7 / (this.getHeight() - 1);
               int var10 = Color.HSBtoRGB(var5, var8, var9) & 16777215;
               var1.fill(
                  this.getX() + var6,
                  this.getY() + var7,
                  Math.min(this.getX() + this.getWidth(), this.getX() + var6 + 4),
                  Math.min(this.getY() + this.getHeight(), this.getY() + var7 + 4),
                  0xFF000000 | var10
               );
            }
         }

         int var11 = this.getX() + (int)Math.round(NfiColorPicker.hsv(NfiColorPicker.this.draftColor, 1) / 100.0 * Math.max(0, this.getWidth() - 1));
         int var12 = this.getY() + (int)Math.round((1.0 - NfiColorPicker.hsv(NfiColorPicker.this.draftColor, 2) / 100.0) * Math.max(0, this.getHeight() - 1));
         var1.fill(var11 - 2, var12, var11 + 3, var12 + 1, -1);
         var1.fill(var11, var12 - 2, var11 + 1, var12 + 3, -1);
      }

      @Override
      public boolean mouseClicked(double var1, double var3, int var5) {
         if (var5 == 0 && this.isMouseOver(var1, var3)) {
            this.dragging = true;
            this.setSv(var1, var3);
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean mouseReleased(double var1, double var3, int var5) {
         this.dragging = false;
         return true;
      }

      @Override
      public boolean mouseDragged(double var1, double var3, int var5, double var6, double var8) {
         if (!this.dragging) {
            return false;
         } else {
            this.setSv(var1, var3);
            return true;
         }
      }

      private void setSv(double var1, double var3) {
         double var5 = Compat.clamp((var1 - this.getX()) / Math.max(1, this.getWidth() - 1), 0.0, 1.0);
         double var7 = 1.0 - Compat.clamp((var3 - this.getY()) / Math.max(1, this.getHeight() - 1), 0.0, 1.0);
         float var9 = (float)(NfiColorPicker.hsv(NfiColorPicker.this.draftColor, 0) / 360.0);
         int var10 = Color.HSBtoRGB(var9, (float)var5, (float)var7) & 16777215;
         NfiColorPicker.this.setDraft(NfiColorPicker.this.draftColor & 0xFF000000 | var10);
      }
   }
}
