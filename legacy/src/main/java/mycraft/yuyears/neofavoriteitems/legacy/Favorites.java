package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.server.integrated.IntegratedServer;

final class Favorites {
   private final Path dir;
   private Object session;
   private Path path;
   long bits;
   long mirrored;
   AccessoryLocks extra = AccessoryLocks.EMPTY;
   private long savedMirrors;
   private Path bagPath;
   long bagBits;
   private Path socketPath;
   static final long PAGE = 36028797018963967L;
   static final long SOCKETS = 540431955284459520L;

   boolean any() {
      return (this.bits | this.bagBits) != 0L || this.extra.any();
   }

   void persistMirrors() {
      if (this.path != null && this.mirrored != this.savedMirrors) {
         this.save();
      }
   }

   Favorites(File var1) {
      this.dir = var1.toPath().resolve("NFI/slots");
   }

   static long mask(int var0) {
      return PlayerSlots.bit(var0);
   }

   static long socket(int var0) {
      return var0 >= 118 && var0 < 122 ? 1L << 55 + var0 - 118 : 0L;
   }

   void useSockets(Path var1) {
      if (!Objects.equals(var1, this.socketPath)) {
         this.socketPath = var1;
         this.bagBits &= 36028797018963967L;
         if (var1 != null && Files.isRegularFile(var1)) {
            try {
               this.bagBits = this.bagBits | (Long.parseLong(Files.readAllLines(var1, StandardCharsets.UTF_8).get(0), 16) & 15L) << 55;
            } catch (RuntimeException | IOException var3) {
               this.socketPath = null;
               Audit.log("手提包卡座记录损坏", true);
            }
         }
      }
   }

   Path scope() {
      return this.path;
   }

   static long bagMask(int var0) {
      return var0 >= 41 && var0 < 96 ? 1L << var0 - 41 : socket(var0);
   }

   boolean locked(int var1) {
      if (!COMMUNITY_FEATURES && (var1 < 0 || var1 >= 41)) return false;
      return (this.bits & mask(var1)) != 0L || (this.bagBits & bagMask(var1)) != 0L || this.extra.has(var1);
   }

   void useBag(Path var1) {
      if (var1 == null) {
         this.useSockets(null);
      }

      if (!Objects.equals(var1, this.bagPath)) {
         this.bagBits &= 540431955284459520L;
         this.bagPath = var1;
         if (var1 != null && Files.isRegularFile(var1)) {
            try {
               this.bagBits = this.bagBits | Long.parseLong(Files.readAllLines(var1, StandardCharsets.UTF_8).get(0), 16) & 36028797018963967L;
            } catch (RuntimeException | IOException var3) {
               this.bagPath = null;
               Nfi.LOG.warn("Invalid Handy Bag record. Original file retained.", var3);
            }
         }
      }
   }

   void toggleBag(int var1) {
      this.bagBits = this.bagBits ^ bagMask(var1);
      if (socket(var1) != 0L) {
         this.write(this.socketPath, Collections.singletonList(Long.toHexString(this.bagBits >>> 55)));
      } else {
         this.write(this.bagPath, Collections.singletonList(Long.toHexString(this.bagBits & 36028797018963967L)));
      }
   }

   void update(Minecraft var1) {
      if (var1.field_71439_g != null && var1.field_71441_e != null) {
         if (var1.field_71441_e != this.session) {
            IntegratedServer var2 = var1.func_71401_C();
            ServerData var3 = var1.func_147104_D();
            if (var2 != null || var3 != null) {
               String var4 = (var2 != null ? "save/" + var2.func_71270_I() : "server/" + var3.field_78845_b.toLowerCase(Locale.ROOT))
                  + "/"
                  + var1.field_71439_g.func_110124_au();
               this.session = var1.field_71441_e;
               Path var5 = this.dir.resolve(UUID.nameUUIDFromBytes(var4.getBytes(StandardCharsets.UTF_8)) + ".txt");
               if (!var5.equals(this.path)) {
                  this.useBag(null);
                  this.path = var5;
                  AccessoryLocks var6 = AccessoryLocks.read(Vault.local(this.path));
                  this.extra = var6 == null ? AccessoryLocks.EMPTY : var6;
                  this.bits = this.mirrored = this.savedMirrors = 0L;
                  ServerLocks var7 = Vault.read(Vault.local(this.path));
                  if (var7 != null) {
                     this.bits = var7.bits;
                     Policy.client.from(var7.policy);
                  } else {
                     Vault.loadDefaults();
                  }

                  if (Files.isRegularFile(this.path)) {
                     try {
                        Path var8 = this.path.resolveSibling(this.path.getFileName() + ".v14.bak");
                        if (!Files.exists(var8)) {
                           Files.copy(this.path, var8);
                        }

                        List var9 = Files.readAllLines(this.path, StandardCharsets.UTF_8);
                        if (var7 == null) {
                           this.bits = Long.parseLong((String)var9.get(0), 16) & Long.MAX_VALUE;
                        }

                        if (var9.size() > 1) {
                           this.savedMirrors = this.mirrored = Long.parseLong((String)var9.get(1), 16) & this.bits;
                        }
                     } catch (RuntimeException | IOException var10) {
                        Nfi.LOG.warn("Cannot read slot data. Keeping original file intact.", var10);
                        this.path = null;
                     }
                  }
               }
            }
         }
      } else {
         if (this.path != null) {
            Vault.loadDefaults();
         }

         this.useBag(null);
         this.session = null;
         this.path = null;
         this.extra = AccessoryLocks.EMPTY;
         this.bits = this.mirrored = 0L;
      }
   }

   void save() {
      if (this.path != null) {
         Vault.write(Vault.local(this.path), this.bits, Policy.client);
      }

      if (this.write(this.path, Arrays.asList(Long.toHexString(this.bits), Long.toHexString(this.mirrored)))) {
         this.savedMirrors = this.mirrored;
      }
   }

   private boolean write(Path var1, List<String> var2) {
      if (var1 == null) {
         return false;
      } else {
         try {
            Files.createDirectories(this.dir);
            Path var3 = Files.createTempFile(this.dir, "nfi", ".tmp");

            boolean var4;
            try {
               Files.write(var3, var2, StandardCharsets.UTF_8);

               try {
                  Files.move(var3, var1, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
               } catch (AtomicMoveNotSupportedException var9) {
                  Files.move(var3, var1, StandardCopyOption.REPLACE_EXISTING);
               }

               var4 = true;
            } finally {
               Files.deleteIfExists(var3);
            }

            return var4;
         } catch (IOException var11) {
            Nfi.LOG.warn("Cannot persist favorite slots.", var11);
            return false;
         }
      }
   }
}
