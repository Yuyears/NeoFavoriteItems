package mycraft.yuyears.neofavoriteitems.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import mycraft.yuyears.neofavoriteitems.Compat;
import mycraft.yuyears.neofavoriteitems.DebugLogger;
import mycraft.yuyears.neofavoriteitems.PlatformFavoriteSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

public final class TintedTextureRegistry {
   private static final int MAX_CACHED_TEXTURES = 16;
   private static final int TINT_LUT_SIZE = 256;
   private static final int GAMUT_SEARCH_STEPS = 7;
   private static final double[] LINEAR_SRGB = createLinearSrgbLut();
   private final Map<TintedTextureRegistry.Key, ResourceLocation> textures = new LinkedHashMap<>(16, 0.75F, true);
   private final Set<ResourceLocation> generatedTextures = new HashSet<>();
   private IResourceManager resourceManager;

   public ResourceLocation resolve(ResourceLocation var1, int var2) {
      return this.resolve(var1, var2, OverlayColorMode.TINT);
   }

   public ResourceLocation resolve(ResourceLocation var1, int var2, OverlayColorMode var3) {
      IResourceManager var4 = Minecraft.func_71410_x().func_110442_L();
      if (var4 != this.resourceManager) {
         this.clear();
         this.resourceManager = var4;
      }

      TintedTextureRegistry.Key var5 = new TintedTextureRegistry.Key(var1, var2 & 16777215, var3 == null ? OverlayColorMode.TINT : var3);
      ResourceLocation var6 = this.textures.get(var5);
      if (var6 == null) {
         var6 = this.create(var5);
         this.textures.put(var5, var6);
         this.evictOldest();
      }

      return var6;
   }

   public void clear() {
      TextureManager var1 = Minecraft.func_71410_x().func_110434_K();
      if (var1 != null) {
         this.generatedTextures.forEach(var1::func_147645_c);
      }

      this.textures.clear();
      this.generatedTextures.clear();
      this.resourceManager = null;
   }

   private ResourceLocation create(TintedTextureRegistry.Key var1) {
      try {
         CustomTextureManager var2 = PlatformFavoriteSupport.getCustomTextureManager();
         BufferedImage var3 = var2 == null ? null : var2.readSource(var1.source);
         if (var3 == null) {
            IResource var4 = Minecraft.func_71410_x().func_110442_L().func_110536_a(var1.source);
            Throwable var5 = null;

            try (InputStream var6 = var4.func_110527_b()) {
               var3 = TextureRegistry.decode(var6);
            } catch (Throwable var34) {
               var5 = var34;
               throw var34;
            } finally {
               if (var4 != null) {
                  if (var5 != null) {
                     try {
                        var4.close();
                     } catch (Throwable var30) {
                        var5.addSuppressed(var30);
                     }
                  } else {
                     var4.close();
                  }
               }
            }
         }

         int var37 = var3.getWidth();
         int var38 = var3.getHeight();
         DynamicTexture var39 = new DynamicTexture(var37, var38);
         int[] var40 = var39.func_110565_c();
         int[] var8 = var1.mode == OverlayColorMode.TINT ? createTintLut(var1.rgb) : null;

         for (int var9 = 0; var9 < var38; var9++) {
            for (int var10 = 0; var10 < var37; var10++) {
               var40[var9 * var37 + var10] = transformPixel(var3.getRGB(var10, var9), var1.rgb, var1.mode, var8);
            }
         }

         var39.func_110564_a();
         ResourceLocation var41 = Minecraft.func_71410_x().func_110434_K().func_110578_a("nfi_tint", var39);
         this.generatedTextures.add(var41);
         return var41;
      } catch (RuntimeException | IOException var36) {
         DebugLogger.warn("Failed to tint overlay texture {}: {}", var1.source, var36.toString());
         return var1.source;
      }
   }

   private void evictOldest() {
      if (this.textures.size() > 16) {
         Iterator var1 = this.textures.entrySet().iterator();
         ResourceLocation var2 = (ResourceLocation)((Entry)var1.next()).getValue();
         var1.remove();
         if (this.generatedTextures.remove(var2)) {
            Minecraft.func_71410_x().func_110434_K().func_147645_c(var2);
         }
      }
   }

   static int transformPixel(int var0, int var1, OverlayColorMode var2) {
      return transformPixel(var0, var1, var2, var2 == OverlayColorMode.TINT ? createTintLut(var1) : null);
   }

   private static int transformPixel(int var0, int var1, OverlayColorMode var2, int[] var3) {
      if (var2 == OverlayColorMode.GRAYSCALE) {
         int var5 = Math.round((var0 >> 16 & 0xFF) * 0.2126F + (var0 >> 8 & 0xFF) * 0.7152F + (var0 & 0xFF) * 0.0722F);
         return var0 & 0xFF000000 | var5 << 16 | var5 << 8 | var5;
      } else if (var2 == OverlayColorMode.REPLACE) {
         return var0 & 0xFF000000 | var1 & 16777215;
      } else if (var2 == OverlayColorMode.TINT && var3 != null) {
         int var4 = (int)Math.round(oklabLightness(var0) * 255.0);
         return var0 & 0xFF000000 | var3[Compat.clamp(var4, 0, 255)];
      } else {
         return var0;
      }
   }

   private static int[] createTintLut(int var0) {
      int var1 = var0 >> 16 & 0xFF;
      int var2 = var0 >> 8 & 0xFF;
      int var3 = var0 & 0xFF;
      double[] var4 = toOklab(var1, var2, var3);
      double var5 = Math.hypot(var4[1], var4[2]);
      double var7 = Math.atan2(var4[2], var4[1]);
      int[] var9 = new int[256];

      for (int var10 = 0; var10 < var9.length; var10++) {
         double var11 = (double)var10 / (var9.length - 1);
         double var13 = Math.sqrt(var11);
         double var15 = Math.sqrt(var4[0]) * var13;
         double var17 = var5 * var13;
         double var19 = inGamut(var15, var17, var7) ? var17 : maxInGamutChroma(var15, var17, var7);
         var9[var10] = oklchToRgb(var15, var19, var7);
      }

      return var9;
   }

   static double oklabLightness(int var0) {
      double var1 = LINEAR_SRGB[var0 >> 16 & 0xFF];
      double var3 = LINEAR_SRGB[var0 >> 8 & 0xFF];
      double var5 = LINEAR_SRGB[var0 & 0xFF];
      double var7 = Math.cbrt(0.4122214708 * var1 + 0.5363325363 * var3 + 0.0514459929 * var5);
      double var9 = Math.cbrt(0.2119034982 * var1 + 0.6806995451 * var3 + 0.1073969566 * var5);
      double var11 = Math.cbrt(0.0883024619 * var1 + 0.2817188376 * var3 + 0.6299787005 * var5);
      return 0.2104542553 * var7 + 0.793617785 * var9 - 0.0040720468 * var11;
   }

   private static double[] toOklab(int var0, int var1, int var2) {
      double var3 = LINEAR_SRGB[var0];
      double var5 = LINEAR_SRGB[var1];
      double var7 = LINEAR_SRGB[var2];
      double var9 = Math.cbrt(0.4122214708 * var3 + 0.5363325363 * var5 + 0.0514459929 * var7);
      double var11 = Math.cbrt(0.2119034982 * var3 + 0.6806995451 * var5 + 0.1073969566 * var7);
      double var13 = Math.cbrt(0.0883024619 * var3 + 0.2817188376 * var5 + 0.6299787005 * var7);
      return new double[]{
         0.2104542553 * var9 + 0.793617785 * var11 - 0.0040720468 * var13,
         1.9779984951 * var9 - 2.428592205 * var11 + 0.4505937099 * var13,
         0.0259040371 * var9 + 0.7827717662 * var11 - 0.808675766 * var13
      };
   }

   private static double srgbToLinear(double var0) {
      return var0 <= 0.04045 ? var0 / 12.92 : Math.pow((var0 + 0.055) / 1.055, 2.4);
   }

   private static double[] createLinearSrgbLut() {
      double[] var0 = new double[256];

      for (int var1 = 0; var1 < var0.length; var1++) {
         var0[var1] = srgbToLinear(var1 / 255.0);
      }

      return var0;
   }

   private static double maxInGamutChroma(double var0, double var2, double var4) {
      double var6 = 0.0;
      double var8 = var2;

      for (int var10 = 0; var10 < 7; var10++) {
         double var11 = (var6 + var8) * 0.5;
         if (inGamut(var0, var11, var4)) {
            var6 = var11;
         } else {
            var8 = var11;
         }
      }

      return var6;
   }

   private static boolean inGamut(double var0, double var2, double var4) {
      double[] var6 = oklchToLinearRgb(var0, var2, var4);
      return var6[0] >= 0.0 && var6[0] <= 1.0 && var6[1] >= 0.0 && var6[1] <= 1.0 && var6[2] >= 0.0 && var6[2] <= 1.0;
   }

   private static int oklchToRgb(double var0, double var2, double var4) {
      double[] var6 = oklchToLinearRgb(var0, var2, var4);
      int var7 = linearToSrgb8(var6[0]);
      int var8 = linearToSrgb8(var6[1]);
      int var9 = linearToSrgb8(var6[2]);
      return var7 << 16 | var8 << 8 | var9;
   }

   private static double[] oklchToLinearRgb(double var0, double var2, double var4) {
      double var6 = var2 * Math.cos(var4);
      double var8 = var2 * Math.sin(var4);
      double var10 = Math.pow(var0 + 0.3963377774 * var6 + 0.2158037573 * var8, 3.0);
      double var12 = Math.pow(var0 - 0.1055613458 * var6 - 0.0638541728 * var8, 3.0);
      double var14 = Math.pow(var0 - 0.0894841775 * var6 - 1.291485548 * var8, 3.0);
      return new double[]{
         4.0767416621 * var10 - 3.3077115913 * var12 + 0.2309699292 * var14,
         -1.2684380046 * var10 + 2.6097574011 * var12 - 0.3413193965 * var14,
         -0.0041960863 * var10 - 0.7034186147 * var12 + 1.707614701 * var14
      };
   }

   private static int linearToSrgb8(double var0) {
      var0 = Compat.clamp(var0, 0.0, 1.0);
      double var2 = var0 <= 0.0031308 ? 12.92 * var0 : 1.055 * Math.pow(var0, 0.4166666666666667) - 0.055;
      return (int)Math.round(var2 * 255.0);
   }

   private static final class Key {
      private final ResourceLocation source;
      private final int rgb;
      private final OverlayColorMode mode;

      public Key(ResourceLocation var1, int var2, OverlayColorMode var3) {
         this.source = var1;
         this.rgb = var2;
         this.mode = var3;
      }

      public ResourceLocation source() {
         return this.source;
      }

      public int rgb() {
         return this.rgb;
      }

      public OverlayColorMode mode() {
         return this.mode;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.source, this.rgb, this.mode);
      }

      @Override
      public boolean equals(Object var1) {
         if (!(var1 instanceof TintedTextureRegistry.Key)) {
            return false;
         } else {
            TintedTextureRegistry.Key var2 = (TintedTextureRegistry.Key)var1;
            return Objects.equals(this.source, var2.source) && Objects.equals(this.rgb, var2.rgb) && Objects.equals(this.mode, var2.mode);
         }
      }
   }
}
