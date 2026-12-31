package mycraft.yuyears.neofavoriteitems.render;

import com.google.common.io.BaseEncoding;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import mycraft.yuyears.neofavoriteitems.Compat;
import mycraft.yuyears.neofavoriteitems.DebugLogger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

public final class CustomTextureManager implements AutoCloseable {
   private final CustomAssetRegistry registry;
   private final Map<String, CustomTextureManager.Loaded> loaded = new HashMap<>();
   private final Map<ResourceLocation, CustomAssetEntry> entriesByTexture = new HashMap<>();
   private IResourceManager resourceManager;
   private boolean initialized;

   public CustomTextureManager(CustomAssetRegistry var1) {
      this.registry = var1;
   }

   public synchronized CustomTextureManager.RefreshResult refresh() {
      if (Minecraft.func_71410_x().func_110434_K() == null) {
         return new CustomTextureManager.RefreshResult(this.registry.refresh(), Arrays.asList(), Arrays.asList(), Arrays.asList());
      } else {
         IResourceManager var1 = Minecraft.func_71410_x().func_110442_L();
         if (var1 != this.resourceManager) {
            this.releaseAll();
            this.resourceManager = var1;
         }

         List<CustomAssetEntry> var2 = this.registry.refresh();
         HashMap<String, CustomAssetEntry> var3 = new HashMap<>();
         var2.forEach(var1x -> {
            var3.put(var1x.id(), var1x);
         });
         ArrayList var4 = new ArrayList();

         for (String var6 : Compat.copy(this.loaded.keySet())) {
            CustomTextureManager.Loaded var7 = this.loaded.get(var6);
            CustomAssetEntry var8 = (CustomAssetEntry)var3.get(var6);
            if (var8 == null || !sameFile(var7.entry, var8)) {
               this.release(var6);
               var4.add(var6);
            }
         }

         ArrayList var9 = new ArrayList();
         ArrayList var10 = new ArrayList();

         for (CustomAssetEntry var12 : var2) {
            if (!this.loaded.containsKey(var12.id())) {
               if (this.load(var12)) {
                  var9.add(var12.id());
               } else {
                  var10.add(var12.id());
               }
            }
         }

         this.initialized = true;
         return new CustomTextureManager.RefreshResult(Compat.copy(var2), Compat.copy(var9), Compat.copy(var4), Compat.copy(var10));
      }
   }

   public synchronized ResourceLocation resolve(String var1) {
      this.ensureLoaded();
      CustomTextureManager.Loaded var2 = this.loaded.get(var1);
      return var2 == null ? null : var2.location;
   }

   public synchronized TextureRegistry.TextureMetadata metadata(ResourceLocation var1) {
      CustomAssetEntry var2 = this.entriesByTexture.get(var1);
      if (var2 == null) {
         return null;
      } else {
         CustomTextureManager.Loaded var3 = this.loaded.get(var2.id());
         return var3 == null ? null : var3.metadata;
      }
   }

   public synchronized BufferedImage readSource(ResourceLocation var1) {
      CustomAssetEntry var2 = this.entriesByTexture.get(var1);
      if (var2 == null) {
         return null;
      } else {
         try {
            return readImage(var2);
         } catch (RuntimeException | IOException var4) {
            DebugLogger.warn("Custom texture reread failed: file={} error={}", var2.fileName(), var4.toString());
            return null;
         }
      }
   }

   public synchronized boolean contains(String var1) {
      this.ensureLoaded();
      return this.loaded.containsKey(var1);
   }

   public synchronized int loadedCount() {
      return this.loaded.size();
   }

   @Override
   public synchronized void close() {
      this.releaseAll();
      this.initialized = false;
      this.resourceManager = null;
   }

   private void ensureLoaded() {
      if (!this.initialized || this.resourceManager != Minecraft.func_71410_x().func_110442_L()) {
         this.refresh();
      }
   }

   private boolean load(CustomAssetEntry var1) {
      BufferedImage var2 = null;

      try {
         var2 = readImage(var1);
         int var3 = var2.getWidth();
         int var4 = var2.getHeight();
         if (var3 <= 1024 && var4 <= 1024 && (long)var3 * var4 <= 1048576L) {
            ResourceLocation var5 = locationFor(var1.id());
            Minecraft.func_71410_x().func_110434_K().func_110579_a(var5, new DynamicTexture(var2));
            var2 = null;
            CustomTextureManager.Loaded var6 = new CustomTextureManager.Loaded(var1, var5, new TextureRegistry.TextureMetadata(var3, var4));
            this.loaded.put(var1.id(), var6);
            this.entriesByTexture.put(var5, var1);
            return true;
         } else {
            throw new IOException("image exceeds 1024px/1048576px limits: " + var3 + "x" + var4);
         }
      } catch (RuntimeException | IOException var7) {
         if (var2 != null) {
            var2.flush();
         }

         DebugLogger.warn("Custom texture rejected: file={} error={}", var1.fileName(), var7.toString());
         return false;
      }
   }

   private static BufferedImage readImage(CustomAssetEntry var0) throws IOException {
      try (InputStream var1 = Files.newInputStream(var0.path())) {
         byte[] var3 = new byte[8];
         new DataInputStream(var1).readFully(var3);
         if (!supportedSignature(var3, var0.extension())) {
            throw new IOException("file signature does not match " + var0.extension());
         }
      }

      BufferedImage var31;
      try (InputStream var29 = Files.newInputStream(var0.path())) {
         var31 = TextureRegistry.decode(var29);
      }

      return var31;
   }

   static boolean supportedSignature(byte[] var0, String var1) {
      if ("png".equalsIgnoreCase(var1)) {
         byte[] var2 = new byte[]{-119, 80, 78, 71, 13, 10, 26, 10};
         return Arrays.equals(var0, var2);
      } else {
         return var0.length >= 3 && (var0[0] & 255) == 255 && (var0[1] & 255) == 216 && (var0[2] & 255) == 255;
      }
   }

   private void release(String var1) {
      CustomTextureManager.Loaded var2 = this.loaded.remove(var1);
      if (var2 != null) {
         this.entriesByTexture.remove(var2.location);
         Minecraft.func_71410_x().func_110434_K().func_147645_c(var2.location);
      }
   }

   private void releaseAll() {
      Compat.copy(this.loaded.keySet()).forEach(this::release);
   }

   private static boolean sameFile(CustomAssetEntry var0, CustomAssetEntry var1) {
      return var0.size() == var1.size() && var0.modifiedMillis() == var1.modifiedMillis();
   }

   private static ResourceLocation locationFor(String var0) {
      try {
         byte[] var1 = MessageDigest.getInstance("SHA-256").digest(var0.getBytes(StandardCharsets.UTF_8));
         return new ResourceLocation("neo_favorite_items", "dynamic/custom/" + BaseEncoding.base16().lowerCase().encode(var1));
      } catch (NoSuchAlgorithmException var2) {
         throw new IllegalStateException(var2);
      }
   }

   private static final class Loaded {
      private final CustomAssetEntry entry;
      private final ResourceLocation location;
      private final TextureRegistry.TextureMetadata metadata;

      public Loaded(CustomAssetEntry var1, ResourceLocation var2, TextureRegistry.TextureMetadata var3) {
         this.entry = var1;
         this.location = var2;
         this.metadata = var3;
      }

      public CustomAssetEntry entry() {
         return this.entry;
      }

      public ResourceLocation location() {
         return this.location;
      }

      public TextureRegistry.TextureMetadata metadata() {
         return this.metadata;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.entry, this.location, this.metadata);
      }

      @Override
      public boolean equals(Object var1) {
         if (!(var1 instanceof CustomTextureManager.Loaded)) {
            return false;
         } else {
            CustomTextureManager.Loaded var2 = (CustomTextureManager.Loaded)var1;
            return Objects.equals(this.entry, var2.entry) && Objects.equals(this.location, var2.location) && Objects.equals(this.metadata, var2.metadata);
         }
      }
   }

   public static final class RefreshResult {
      private final List<CustomAssetEntry> entries;
      private final List<String> loaded;
      private final List<String> removed;
      private final List<String> rejected;

      public RefreshResult(List<CustomAssetEntry> var1, List<String> var2, List<String> var3, List<String> var4) {
         this.entries = var1;
         this.loaded = var2;
         this.removed = var3;
         this.rejected = var4;
      }

      public List<CustomAssetEntry> entries() {
         return this.entries;
      }

      public List<String> loaded() {
         return this.loaded;
      }

      public List<String> removed() {
         return this.removed;
      }

      public List<String> rejected() {
         return this.rejected;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.entries, this.loaded, this.removed, this.rejected);
      }

      @Override
      public boolean equals(Object var1) {
         if (!(var1 instanceof CustomTextureManager.RefreshResult)) {
            return false;
         } else {
            CustomTextureManager.RefreshResult var2 = (CustomTextureManager.RefreshResult)var1;
            return Objects.equals(this.entries, var2.entries)
               && Objects.equals(this.loaded, var2.loaded)
               && Objects.equals(this.removed, var2.removed)
               && Objects.equals(this.rejected, var2.rejected);
         }
      }
   }
}
