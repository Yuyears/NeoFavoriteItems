package mycraft.yuyears.neofavoriteitems.render;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import mycraft.yuyears.neofavoriteitems.Compat;
import mycraft.yuyears.neofavoriteitems.OverlayProfileConfig;

public final class OverlayLayerList {
   public static final int MAX_LAYERS = 4;

   private OverlayLayerList() {
   }

   public static List<OverlayProfileConfig> normalize(List<OverlayProfileConfig> var0, Supplier<OverlayProfileConfig> var1) {
      ArrayList var2 = new ArrayList();
      if (var0 != null) {
         for (OverlayProfileConfig var4 : var0) {
            if (var4 != null) {
               var2.add(var4.copy());
               if (var2.size() == 4) {
                  break;
               }
            }
         }
      }

      if (var2.isEmpty()) {
         var2.add(var1.get());
      }

      return Compat.copy(var2);
   }

   public static List<OverlayProfileConfig> copyOf(List<OverlayProfileConfig> var0) {
      return normalize(var0, () -> OverlayProfileConfig.defaultLocked());
   }
}
