package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.lang.reflect.Method;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import net.minecraftforge.fml.common.Loader;

final class Sorting {
   private static final Policy.Action[] MIRRORED = new Policy.Action[]{
      Policy.Action.DROP, Policy.Action.THROW, Policy.Action.SHIFT, Policy.Action.RIGHT, Policy.Action.LEFT, Policy.Action.DRAG, Policy.Action.SWAP
   };
   private Method cap;
   private Method read;
   private Method write;
   private Method sync;
   private boolean failed;
   private boolean suspended;

   void bypass(Nfi var1, boolean var2) {
      if (var2 != this.suspended) {
         this.suspended = var2;
         if (var1.options.sync || var1.favorites.mirrored != 0L) {
            var1.refreshMirrors();
            if (!var2) {
               var1.favorites.persistMirrors();
            }
         }
      }
   }

   boolean available() {
      if (!COMMUNITY_FEATURES) return false;
      return !this.failed && Loader.isModLoaded("bogosorter");
   }

   void change(Favorites var1, int var2, boolean var3) {
      this.changeAll(var1, Favorites.mask(var2), var3);
   }

   void changeAll(Favorites var1, long var2, boolean var4) {
      if (this.available()) {
         try {
            boolean var5 = false;

            for (long var6 = var2 & 68719476735L; var6 != 0L; var6 &= var6 - 1L) {
               var5 |= this.update(var1, Long.numberOfTrailingZeros(var6), var4);
            }

            if (var5) {
               this.sync.invoke(null);
            }
         } catch (RuntimeException | LinkageError | ReflectiveOperationException var8) {
            this.failed = true;
            Nfi.LOG.warn("BogoSorter integration disabled. Local slot protection stays active.", var8);
         }
      }
   }

   private boolean update(Favorites var1, int var2, boolean var3) throws ReflectiveOperationException {
      long var4 = Favorites.mask(var2);
      Policy var6 = Policy.client;
      if (this.suspended) {
         var3 = false;
      }

      if (var3) {
         NeoFavoriteItemsConfig.LockBehavior var7 = Nfi.rules().lockBehavior;
         var3 = !var6.allow(var2, Policy.Action.SORT);

         for (Policy.Action var11 : MIRRORED) {
            if (!var3 || !var6.denies(var2, var11, Rules.enforced(var7, var11), false)) {
               var3 = false;
               break;
            }
         }
      }

      boolean var12 = (var1.mirrored & var4) != 0L;
      if (!var3 && !var12) {
         return false;
      } else {
         if (this.cap == null) {
            String var13 = "com.cleanroommc.bogosorter.common.lock.";
            Class var15 = Class.forName(var13 + "LockSlotCapability");
            Class var17 = Class.forName(var13 + "SlotLock");
            this.cap = var17.getMethod("getClientCap");
            this.read = var15.getMethod("isSlotLocked", int.class);
            this.write = var15.getMethod("setSlotLocked", int.class, boolean.class);
            this.sync = var17.getMethod("sendChangesToServer");
         }

         Object var14 = this.cap.invoke(null);
         boolean var16 = (Boolean)this.read.invoke(var14, var2);
         boolean var18 = var3 && var1.locked(var2);
         if (var16 != var18 && (var12 || var18)) {
            this.write.invoke(var14, var2, var18);
            if (var18) {
               var1.mirrored |= var4;
            }
         }

         if (!var18) {
            var1.mirrored &= ~var4;
         }

         return var16 != var18 && (var12 || var18);
      }
   }
}
