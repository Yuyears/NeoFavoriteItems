package mycraft.yuyears.neofavoriteitems.client.ui;

import mycraft.yuyears.neofavoriteitems.Compat;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;

public final class NfiUiRenderer {
   private static final float SHADOW_OFFSET = 0.6F;
   private static NfiUiTheme theme = NfiUiTheme.DEFAULT;
   private static final int PANEL_BORDER = -656877352;
   private static final int DIVIDER = 1435537552;
   private static final int CONTROL_BORDER = -8947849;
   private static final int CONTROL_BORDER_HOVER = -1;
   private static final int CONTROL_BORDER_DISABLED = -12434878;
   private static final int CONTROL_FILL = -434431205;
   private static final int CONTROL_FILL_DISABLED = -669772780;
   private static final int CONTROL_INNER_SHADOW = 859848768;
   private static final int SEGMENT_BORDER = -1;

   private NfiUiRenderer() {
   }

   public static void setTheme(NfiUiTheme var0) {
      theme = var0 == null ? NfiUiTheme.DEFAULT : var0;
   }

   public static int controlTextColor(boolean var0) {
      return var0 ? theme.text : theme.text & 16777215 | -2013265920;
   }

   public static int wellColor() {
      return theme.well;
   }

   public static int accentColor() {
      return theme.accent;
   }

   public static int scrollbarColor() {
      return hoverFill();
   }

   public static int scrollbarTrackColor() {
      int var0 = theme.background & 0xFF000000 | (theme == NfiUiTheme.DARK ? 16777215 : 0);
      return mixRgb(theme.background, var0, 0.85F);
   }

   private static int hoverFill() {
      return mixRgb(theme.control, theme.accent, 0.7F);
   }

   private static int mixRgb(int var0, int var1, float var2) {
      float var3 = 1.0F - var2;
      int var4 = Math.round((var0 >> 16 & 0xFF) * var2 + (var1 >> 16 & 0xFF) * var3);
      int var5 = Math.round((var0 >> 8 & 0xFF) * var2 + (var1 >> 8 & 0xFF) * var3);
      int var6 = Math.round((var0 & 0xFF) * var2 + (var1 & 0xFF) * var3);
      int var7 = Math.max(var0 >>> 24, var1 >>> 24);
      return var7 << 24 | var4 << 16 | var5 << 8 | var6;
   }

   public static int shadowColor() {
      return theme.shadow;
   }

   public static float shadowOffset() {
      return 0.6F;
   }

   public static void text(NfiGraphics var0, FontRenderer var1, String var2, int var3, int var4, int var5) {
      drawText(var0, var1, var2, var3, var4, var5);
   }

   private static void drawText(NfiGraphics var0, FontRenderer var1, String var2, int var3, int var4, int var5) {
      offsetText(var0, var1, var2, var3, var4, theme.shadow, 0.6F, 0.6F);
      var1.func_175065_a(var2, var3, var4, var5, false);
   }

   private static void offsetText(NfiGraphics var0, FontRenderer var1, String var2, int var3, int var4, int var5, float var6, float var7) {
      GlStateManager.func_179094_E();
      GlStateManager.func_179109_b(var6, var7, 0.0F);
      var1.func_175065_a(var2, var3, var4, var5, false);
      GlStateManager.func_179121_F();
   }

   public static void centeredText(NfiGraphics var0, FontRenderer var1, String var2, int var3, int var4, int var5) {
      drawText(var0, var1, var2, var3 - var1.func_78256_a(var2) / 2, var4, var5);
   }

   public static void panel(NfiGraphics var0, int var1, int var2, int var3, int var4) {
      panel(var0, var1, var2, var3, var4, theme.background);
   }

   public static void panel(NfiGraphics var0, int var1, int var2, int var3, int var4, int var5) {
      if (var3 > 1 && var4 > 1) {
         var0.fill(var1, var2, var1 + var3, var2 + 1, -656877352);
         var0.fill(var1, var2 + var4 - 1, var1 + var3, var2 + var4, -656877352);
         var0.fill(var1, var2 + 1, var1 + 1, var2 + var4 - 1, -656877352);
         var0.fill(var1 + var3 - 1, var2 + 1, var1 + var3, var2 + var4 - 1, -656877352);
         var0.fill(var1 + 1, var2 + 1, var1 + var3 - 1, var2 + var4 - 1, var5);
      }
   }

   public static void divider(NfiGraphics var0, int var1, int var2, int var3) {
      var0.fill(var1, var2, var1 + var3, var2 + 1, 1435537552);
   }

   public static void sectionHeader(NfiGraphics var0, FontRenderer var1, String var2, int var3, int var4, int var5, int var6, boolean var7, boolean var8) {
      int var9 = controlTextColor(var8);
      text(var0, var1, var2, var3 + 4, var4 + (var6 - var1.field_78288_b) / 2, var9);
      int var10 = var3 + 6 + var1.func_78256_a(var2);
      int var11 = var7 && var8 ? -1 : 1435537552;
      if (var10 < var3 + var5 - 4) {
         var0.fill(var10, var4 + var6 / 2, var3 + var5 - 4, var4 + var6 / 2 + 1, var11);
      }
   }

   public static void control(NfiGraphics var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6, boolean var7) {
      int var8 = !var6 ? -12434878 : (var5 ? -1 : -8947849);
      int var9 = !var6 ? -669772780 : (var5 ? theme.accent : theme.control);
      var0.fill(var1, var2, var1 + var3, var2 + var4, var8);
      var0.fill(var1 + 1, var2 + 1, var1 + var3 - 1, var2 + var4 - 1, var9);
      var0.fill(var1 + 2, var2 + 2, var1 + var3 - 2, var2 + 3, 859848768);
      if (var7) {
         var0.fill(var1 + 1, var2 + var4 - 2, var1 + var3 - 1, var2 + var4 - 1, theme.accent);
      }
   }

   public static void dropdownTrigger(NfiGraphics var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6) {
      int var7 = !var6 ? -12434878 : (var5 ? -1 : -8947849);
      int var8 = !var6 ? -669772780 : (var5 ? theme.accent : theme.control);
      var0.fill(var1, var2, var1 + var3, var2 + var4, var7);
      var0.fill(var1 + 1, var2 + 1, var1 + var3 - 1, var2 + var4 - 1, var8);
      var0.fill(var1 + 1, var2 + 2, var1 + var3 - 2, var2 + 3, 859848768);
   }

   public static void primaryTab(
      NfiGraphics var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6, boolean var7, boolean var8, boolean var9, int var10
   ) {
      if (var3 > 0 && var4 > 0) {
         int var11 = !var6 ? -12434878 : (var7 ? theme.accent : theme.shadow);
         var0.fill(var1, var2 + var4 - 1, var1 + var3, var2 + var4, var11);
         if (var7) {
            var0.fill(var1, var2 + var4 - 2, var1 + var3, var2 + var4 - 1, theme.accent);
         } else if (var5 && var6) {
            var0.fill(var1, var2 + var4 - 2, var1 + var3, var2 + var4 - 1, theme.control);
         }
      }
   }

   public static void segmentedTab(
      NfiGraphics var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6, boolean var7, boolean var8, boolean var9, int var10
   ) {
      if (var3 > 0 && var4 > 0) {
         int var11 = var7 ? theme.accent : (var5 && var6 ? hoverFill() : theme.control);
         int var12 = -8947849;
         int var13 = var1 + (var8 ? 1 : 0);
         int var14 = var1 + var3 - (var9 ? 1 : 0);
         var0.fill(var1, var2, var1 + var3, var2 + 1, var12);
         var0.fill(var1, var2 + var4 - 1, var1 + var3, var2 + var4, var12);
         var0.fill(var13, var2 + 1, var14, var2 + var4 - 1, var11);
         if (var8) {
            var0.fill(var1, var2 + 1, var1 + 1, var2 + var4 - 1, var12);
         }

         if (var9) {
            var0.fill(var1 + var3 - 1, var2 + 1, var1 + var3, var2 + var4 - 1, var12);
         }

         int var15 = var8 ? var1 + 2 : var1;
         int var16 = var9 ? var1 + var3 - 2 : var1 + var3;
         if (var16 > var15) {
            var0.fill(var15, var2 + 2, var16, var2 + 3, 859848768);
         }

         if (var7) {
            int var17 = Math.max(6, var3 / 3);
            int var18 = var1 + (var3 - var17) / 2;
            var0.fill(var18, var2 + var4 - 4, var18 + var17, var2 + var4 - 3, -1);
         }
      }
   }

   public static void valueWell(NfiGraphics var0, int var1, int var2, int var3, int var4) {
      var0.fill(var1, var2, var1 + var3, var2 + var4, -12434878);
      var0.fill(var1 + 1, var2 + 1, var1 + var3 - 1, var2 + var4 - 1, theme.well);
   }

   public static void slider(NfiGraphics var0, int var1, int var2, int var3, int var4, double var5, boolean var7, boolean var8) {
      control(var0, var1, var2, var3, var4, var7, var8, false);
      valueWell(var0, var1 + 3, var2 + 3, var3 - 6, var4 - 6);
      int var9 = var7 ? 6 : 4;
      int var10 = Math.max(0, var3 - 10 - var9);
      int var11 = var1 + 5 + (int)Math.round(Compat.clamp(var5, 0.0, 1.0) * var10);
      control(var0, var11, var2 + 5, var9, var4 - 10, var7, var8, false);
   }
}
