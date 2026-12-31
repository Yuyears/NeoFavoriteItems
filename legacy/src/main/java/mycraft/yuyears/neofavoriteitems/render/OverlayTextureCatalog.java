package mycraft.yuyears.neofavoriteitems.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import mycraft.yuyears.neofavoriteitems.Compat;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.PlatformFavoriteSupport;
import net.minecraft.util.ResourceLocation;

public final class OverlayTextureCatalog {
   public static final String NO_MATERIAL = "builtin:none";

   private OverlayTextureCatalog() {
   }

   public static List<String> presetIds() {
      ArrayList var0 = new ArrayList();

      for (OverlayTextureCatalog.BuiltinMaterial var4 : OverlayTextureCatalog.BuiltinMaterial.values()) {
         var0.add(var4.id);
      }

      return Compat.copy(var0);
   }

   public static String presetId(NeoFavoriteItemsConfig.OverlayStyle var0) {
      OverlayTextureCatalog.BuiltinMaterial var1 = OverlayTextureCatalog.BuiltinMaterial.fromLegacyStyle(var0);
      return var1 == null ? "preset:" + var0.name().toLowerCase(Locale.ROOT) : var1.id;
   }

   public static NeoFavoriteItemsConfig.OverlayStyle presetStyle(String var0) {
      OverlayTextureCatalog.BuiltinMaterial var1 = OverlayTextureCatalog.BuiltinMaterial.fromId(var0);
      return var1 == null ? null : var1.legacyStyle;
   }

   public static String canonicalPresetId(String var0) {
      OverlayTextureCatalog.BuiltinMaterial var1 = OverlayTextureCatalog.BuiltinMaterial.fromId(var0);
      return var1 == null ? var0 : var1.id;
   }

   public static ResourceLocation textureFor(NeoFavoriteItemsConfig.OverlayStyle var0, String var1) {
      if ("builtin:none".equals(var1)) {
         return null;
      } else {
         if (var1 != null && var1.startsWith("custom:")) {
            CustomTextureManager var2 = PlatformFavoriteSupport.getCustomTextureManager();
            ResourceLocation var3 = var2 == null ? null : var2.resolve(var1);
            if (var3 != null) {
               return var3;
            }
         }

         OverlayTextureCatalog.BuiltinMaterial var4 = OverlayTextureCatalog.BuiltinMaterial.fromId(var1);
         if (var4 != null) {
            return texture(var4.filename);
         } else {
            NeoFavoriteItemsConfig.OverlayStyle var5 = presetStyle(var1);
            return textureFor(var5 == null ? var0 : var5);
         }
      }
   }

   static ResourceLocation textureFor(NeoFavoriteItemsConfig.OverlayStyle var0) {
      OverlayTextureCatalog.BuiltinMaterial var1 = OverlayTextureCatalog.BuiltinMaterial.fromLegacyStyle(var0);
      return var1 == null ? null : texture(var1.filename);
   }

   private static ResourceLocation texture(String var0) {
      return new ResourceLocation("neo_favorite_items", "textures/" + var0 + ".png");
   }

   private static enum BuiltinMaterial {
      BORDER("border", NeoFavoriteItemsConfig.OverlayStyle.BORDER),
      BRACKETS("brackets", NeoFavoriteItemsConfig.OverlayStyle.BRACKETS),
      CLASSIC("classic", NeoFavoriteItemsConfig.OverlayStyle.CLASSIC),
      FRAMEWORK("framework", NeoFavoriteItemsConfig.OverlayStyle.FRAMEWORK),
      HEART_0("heart_0", null),
      HEART_1("heart_1", null),
      HEART_2("heart_2", null),
      HEART("heart", null),
      HIGHLIGHT("highlight", NeoFavoriteItemsConfig.OverlayStyle.HIGHLIGHT),
      LOCK_0("lock_0", null),
      LOCK_1("lock_1", null),
      LOCK_2("lock_2", null),
      LOCK_3("lock_3", null),
      LOCK("lock", NeoFavoriteItemsConfig.OverlayStyle.LOCK),
      LOCK_FLAT("lock_flat", null),
      MARK("mark", NeoFavoriteItemsConfig.OverlayStyle.MARK),
      STAR_1("star_1", null),
      STAR("star", NeoFavoriteItemsConfig.OverlayStyle.STAR),
      TAG("tag", NeoFavoriteItemsConfig.OverlayStyle.TAG),
      ARROW_DOWN("arrow_down", null);

      private final String id;
      private final String filename;
      private final NeoFavoriteItemsConfig.OverlayStyle legacyStyle;

      private BuiltinMaterial(String var3, NeoFavoriteItemsConfig.OverlayStyle var4) {
         this.id = "preset:" + var3;
         this.filename = var3;
         this.legacyStyle = var4;
      }

      private static OverlayTextureCatalog.BuiltinMaterial fromId(String var0) {
         if ("preset:arrow".equals(var0)) {
            return ARROW_DOWN;
         } else {
            for (OverlayTextureCatalog.BuiltinMaterial var4 : values()) {
               if (var4.id.equals(var0)) {
                  return var4;
               }
            }

            return null;
         }
      }

      private static OverlayTextureCatalog.BuiltinMaterial fromLegacyStyle(NeoFavoriteItemsConfig.OverlayStyle var0) {
         for (OverlayTextureCatalog.BuiltinMaterial var4 : values()) {
            if (var4.legacyStyle == var0) {
               return var4;
            }
         }

         return null;
      }
   }
}
