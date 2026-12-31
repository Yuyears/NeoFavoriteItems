package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.zip.CRC32;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.DimensionManager;

public final class Vault {
   static Path root;
   public static volatile boolean persistent = true;
   public static volatile int death;
   static final Set<Path> damaged = Collections.synchronizedSet(new HashSet<>());

   static void init(File var0) {
      root = var0.toPath().resolve("NFI");
      if (!COMMUNITY_FEATURES) return;
      Path var1 = root.resolve("server/protection.properties");
      if (!Files.exists(var1)) {
         saveSettings();
      } else {
         try (InputStream var2 = Files.newInputStream(var1)) {
            Properties var4 = new Properties();
            var4.load(var2);
            persistent = Boolean.parseBoolean(var4.getProperty("persistent", "true"));
            death = Math.max(0, Math.min(2, Integer.parseInt(var4.getProperty("death", "0"))));
         } catch (Exception var15) {
            warn("Invalid server settings", var15);
         }
      }
   }

   public static void saveSettings() {
      atomic(root.resolve("server/protection.properties"), ("persistent=" + persistent + "\ndeath=" + death + "\n").getBytes(StandardCharsets.UTF_8));
   }

   static void warn(String var0, Exception var1) {
      Audit.log(var0, true, var1);
   }

   static void atomic(Path var0, byte[] var1) {
      if (var0 != null && !damaged.contains(var0)) {
         try {
            Path var2 = var0.getParent();
            Files.createDirectories(var2);
            Path var3 = Files.createTempFile(var2, "nfi-", ".tmp");

            try {
               Files.write(var3, var1);
               if (Files.isRegularFile(var0)) {
                  Files.copy(var0, bak(var0), StandardCopyOption.REPLACE_EXISTING);
               }

               try {
                  Files.move(var3, var0, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
               } catch (AtomicMoveNotSupportedException var9) {
                  Files.move(var3, var0, StandardCopyOption.REPLACE_EXISTING);
               }
            } finally {
               Files.deleteIfExists(var3);
            }
         } catch (IOException var11) {
            warn("Failed saving " + var0, var11);
         }
      }
   }

   static Path bak(Path var0) {
      return var0.resolveSibling(var0.getFileName() + ".bak");
   }

   static void loadDefaults() {
      ServerLocks var0 = read(root.resolve("client/defaults.bin"));
      Policy.client.from(var0 == null ? new Policy() : var0.policy);
   }

   static Path local(Path var0) {
      return var0.resolveSibling(var0.getFileName() + ".v15");
   }

   static void clientOnly(NetHandlerPlayServer var0) {
      Path var1 = record(var0);
      if (var1 != null) {
         try {
            for (Path var5 : new Path[]{bak(var1), var1, bak(AccessoryLocks.path(var1)), AccessoryLocks.path(var1)}) {
               if (Files.isRegularFile(var5)) {
                  Files.move(var5, var5.resolveSibling(var5.getFileName() + ".previous-" + UUID.randomUUID()));
               }
            }
         } catch (IOException var6) {
            warn("Failed archiving previous NFI record", var6);
         }
      }
   }

   static void storage(boolean var0, MinecraftServer var1) {
      if (persistent != var0) {
         persistent = var0;
         if (var1 != null) {
            var1.func_152344_a(() -> {
               for (EntityPlayerMP var3 : var1.func_184103_al().func_181057_v()) {
                  NetHandlerPlayServer var4 = var3.field_71135_a;
                  ServerLocks var5 = ServerLocks.state(var4);
                  if (var5 != null) {
                     if (var0) {
                        write(record(var4), var5.bits, var5.policy);
                        if (var5.extended) {
                           var5.extra.save(record(var4));
                        }
                     } else {
                        clientOnly(var4);
                     }
                  }
               }
            });
         }
      }
   }

   static Path server(NetHandlerPlayServer var0) {
      return persistent ? record(var0) : null;
   }

   private static Path record(NetHandlerPlayServer var0) {
      File var1 = DimensionManager.getCurrentSaveRootDirectory();
      return var1 == null ? null : var1.toPath().resolve("data/nfi/" + var0.field_147369_b.func_110124_au() + ".bin");
   }

   static void write(Path var0, long var1, Policy var3) {
      if (var0 != null) {
         ByteBuf var4 = Unpooled.buffer();

         try {
            var4.writeInt(1313229077).writeLong(var1);
            var3.write(var4);
            CRC32 var5 = new CRC32();
            var5.update(var4.array(), 0, var4.writerIndex());
            var4.writeInt((int)var5.getValue());
            atomic(var0, Arrays.copyOf(var4.array(), var4.writerIndex()));
         } finally {
            var4.release();
         }
      }
   }

   static ServerLocks read(Path var0) {
      if (var0 == null) {
         return null;
      } else {
         for (Path var4 : new Path[]{var0, bak(var0)}) {
            if (Files.isRegularFile(var4)) {
               try {
                  if (Files.size(var4) >= 16L && Files.size(var4) <= 8192L) {
                     byte[] var5 = Files.readAllBytes(var4);
                     ByteBuf var6 = Unpooled.wrappedBuffer(var5);
                     CRC32 var7 = new CRC32();
                     var7.update(var5, 0, var5.length - 4);
                     if ((int)var7.getValue() == var6.getInt(var5.length - 4) && var6.readInt() == 1313229077) {
                        ServerLocks var8 = new ServerLocks();
                        var8.bits = var6.readLong() & Long.MAX_VALUE;
                        var8.policy.read(var6);
                        if (var6.readableBytes() != 4) {
                           throw new IOException("format");
                        }

                        if (!var4.equals(var0)) {
                           Audit.log("已从备份恢复锁定记录", true);
                           if (Files.exists(var0)) {
                              Files.move(var0, var0.resolveSibling(var0.getFileName() + ".invalid-" + System.nanoTime()));
                           }

                           Files.copy(var4, var0);
                        }

                        damaged.remove(var0);
                        return var8;
                     }

                     throw new IOException("checksum");
                  }

                  throw new IOException("record size");
               } catch (Exception var9) {
                  warn("Unreadable NFI record " + var4, var9);
               }
            }
         }

         if (Files.exists(var0) || Files.exists(bak(var0))) {
            damaged.add(var0);
         }

         return null;
      }
   }
}
