package mycraft.yuyears.neofavoriteitems.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import mycraft.yuyears.neofavoriteitems.DebugLogger;
import mycraft.yuyears.neofavoriteitems.PlatformFavoriteSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

public final class TextureRegistry {
   public static final int MAX_TEXTURE_DIMENSION = 1024;
   public static final int MAX_TEXTURE_PIXELS = 1048576;
   private static final TextureRegistry.TextureMetadata DEFAULT = new TextureRegistry.TextureMetadata(16, 16);
   private final Map<ResourceLocation, TextureRegistry.TextureMetadata> metadataByTexture = new HashMap<>();
   private IResourceManager resourceManager;

   public TextureRegistry.TextureMetadata get(ResourceLocation var1) {
      CustomTextureManager var2 = PlatformFavoriteSupport.getCustomTextureManager();
      TextureRegistry.TextureMetadata var3 = var2 == null ? null : var2.metadata(var1);
      if (var3 != null) {
         return var3;
      } else {
         IResourceManager var4 = Minecraft.func_71410_x().func_110442_L();
         if (this.resourceManager != var4) {
            this.resourceManager = var4;
            this.metadataByTexture.clear();
         }

         return this.metadataByTexture.computeIfAbsent(var1, this::readMetadata);
      }
   }

   public void clear() {
      this.metadataByTexture.clear();
      this.resourceManager = null;
   }

   private TextureRegistry.TextureMetadata readMetadata(ResourceLocation var1) {
      try {
         IResource var2 = Minecraft.func_71410_x().func_110442_L().func_110536_a(var1);
         Throwable var3 = null;

         TextureRegistry.TextureMetadata var7;
         try (InputStream var4 = var2.func_110527_b()) {
            BufferedImage var6 = decode(var4);
            var7 = new TextureRegistry.TextureMetadata(var6.getWidth(), var6.getHeight());
         } catch (Throwable var34) {
            var3 = var34;
            throw var34;
         } finally {
            if (var2 != null) {
               if (var3 != null) {
                  try {
                     var2.close();
                  } catch (Throwable var30) {
                     var3.addSuppressed(var30);
                  }
               } else {
                  var2.close();
               }
            }
         }

         return var7;
      } catch (RuntimeException | IOException var36) {
         DebugLogger.debug("Overlay texture metadata lookup failed: texture={} error={}", var1, var36.toString());
         return DEFAULT;
      }
   }

   static BufferedImage decode(InputStream var0) throws IOException {
      BufferedImage var7;
      try (MemoryCacheImageInputStream var1 = new MemoryCacheImageInputStream(var0)) {
         Iterator var3 = ImageIO.getImageReaders(var1);
         if (!var3.hasNext()) {
            throw new IOException("Unsupported image format");
         }

         ImageReader var4 = (ImageReader)var3.next();

         try {
            var4.setInput(var1, true, true);
            int var5 = var4.getWidth(0);
            int var6 = var4.getHeight(0);
            if (var5 <= 0 || var6 <= 0 || var5 > 1024 || var6 > 1024 || (long)var5 * var6 > 1048576L) {
               throw new IOException("Invalid overlay dimensions " + var5 + "x" + var6);
            }

            var7 = var4.read(0);
         } finally {
            var4.dispose();
         }
      }

      return var7;
   }

   public static final class TextureMetadata {
      private final int width;
      private final int height;

      public TextureMetadata(int var1, int var2) {
         if (var1 > 0 && var2 > 0) {
            this.width = var1;
            this.height = var2;
         } else {
            throw new IllegalArgumentException("Texture dimensions must be positive");
         }
      }

      public int width() {
         return this.width;
      }

      public int height() {
         return this.height;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.width, this.height);
      }

      @Override
      public boolean equals(Object var1) {
         if (!(var1 instanceof TextureRegistry.TextureMetadata)) {
            return false;
         } else {
            TextureRegistry.TextureMetadata var2 = (TextureRegistry.TextureMetadata)var1;
            return Objects.equals(this.width, var2.width) && Objects.equals(this.height, var2.height);
         }
      }
   }
}
