package mycraft.yuyears.neofavoriteitems.legacy;

import net.minecraft.client.Minecraft;

final class ClientLifecycle {
   private static final long PLAYER_MASK = 2199023255551L;
   private final Nfi owner;
   private Object mirrorWorld;
   private long keptAfterDeath;

   ClientLifecycle(Nfi var1) {
      this.owner = var1;
   }

   void refreshMirrors() {
      Minecraft var1 = Minecraft.func_71410_x();
      if (var1.field_71439_g != null && var1.func_71387_A() && this.owner.sorting.available()) {
         this.owner.sorting.changeAll(this.owner.favorites, this.owner.favorites.bits | this.owner.favorites.mirrored, this.owner.options.sync);
      }
   }

   void remember(boolean var1) {
      Minecraft var2 = Minecraft.func_71410_x();
      if (var2.field_71439_g != null) {
         boolean var3 = false;

         for (long var4 = this.owner.favorites.bits & 2199023255551L; var4 != 0L; var4 &= var4 - 1L) {
            int var6 = Long.numberOfTrailingZeros(var4);
            if (!Policy.client.allow(var6, Policy.Action.MEMORY)) {
               if (Policy.client.memory[var6] != null) {
                  Policy.client.memory[var6] = null;
                  Policy.client.version++;
                  var3 = true;
               }
            } else {
               var3 |= Policy.client.remembers(var6, var2.field_71439_g.field_71071_by.func_70301_a(var6));
            }
         }

         if (var1 && var3) {
            this.owner.favorites.save();
         }
      }
   }

   void tick(Minecraft var1) {
      this.owner.favorites.update(var1);
      Batch.tick(this.owner, var1);
      if (var1.field_71441_e == null) {
         if (this.mirrorWorld != null) {
            this.owner.ender.reset(this.owner.favorites);
            this.mirrorWorld = null;
         }
      } else if (var1.field_71439_g != null && var1.field_71439_g.field_70173_aa >= 20 && var1.field_71441_e != this.mirrorWorld) {
         this.mirrorWorld = var1.field_71441_e;
         long var2 = this.owner.favorites.mirrored;
         this.refreshMirrors();
         if (var2 != this.owner.favorites.mirrored) {
            this.owner.favorites.save();
         }
      }

      if (var1.field_71439_g == null) {
         this.keptAfterDeath = 0L;
      } else if (var1.field_71439_g.func_110143_aJ() <= 0.0F) {
         this.keptAfterDeath = this.owner.favorites.bits;
      } else if (this.keptAfterDeath != 0L && var1.field_71439_g.field_70173_aa > 40) {
         this.keptAfterDeath = this.keptAfterDeath & this.owner.favorites.bits;

         for (long var7 = this.keptAfterDeath & 2199023255551L; var7 != 0L; var7 &= var7 - 1L) {
            int var4 = Long.numberOfTrailingZeros(var7);
            if (!var1.field_71439_g.field_71071_by.func_70301_a(var4).func_190926_b()) {
               this.keptAfterDeath &= ~(1L << var4);
            }
         }
      }

      if (var1.field_71439_g != null && var1.field_71439_g.field_70173_aa % 10 == 0) {
         this.remember(true);
      }

      if (var1.field_71439_g != null
         && var1.field_71439_g.field_70173_aa > 40
         && var1.field_71439_g.func_110143_aJ() > 0.0F
         && Nfi.rules().general.autoUnlockEmptySlots) {
         long var8 = Nfi.death() == 0 ? 0L : this.keptAfterDeath;

         for (long var9 = this.owner.favorites.bits & 2199023255551L & ~var8; var9 != 0L; var9 &= var9 - 1L) {
            int var6 = Long.numberOfTrailingZeros(var9);
            if (var1.field_71439_g.field_71071_by.func_70301_a(var6).func_190926_b()) {
               this.owner.set(var6, false);
            }
         }
      }
   }
}
