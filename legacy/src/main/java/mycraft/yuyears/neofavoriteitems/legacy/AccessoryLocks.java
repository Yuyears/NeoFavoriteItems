package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.zip.CRC32;

final class AccessoryLocks {
   static final AccessoryLocks EMPTY = new AccessoryLocks(Collections.emptyMap(), 0);
   private static final int LIMIT = 256;
   private static final int MAGIC = 1313227009;
   private final Map<String, BitSet> locks;
   private final int count;

   private AccessoryLocks(Map<String, BitSet> var1, int var2) {
      this.locks = var1;
      this.count = var2;
   }

   boolean same(AccessoryLocks var1) {
      return this == var1 || this.locks.equals(var1.locks);
   }

   boolean any() {
      return this.count != 0;
   }

   boolean has(int var1) {
      if (this.any() && AccessorySlots.extra(var1)) {
         BitSet var2 = this.locks.get(AccessorySlots.name(var1));
         return var2 != null && var2.get(AccessorySlots.index(var1));
      } else {
         return false;
      }
   }

   AccessoryLocks change(int var1, boolean var2) {
      if (!AccessorySlots.extra(var1) || this.has(var1) == var2) {
         return this;
      } else if (var2 && this.count >= 256) {
         Audit.log("扩展饰品锁位已达上限", true);
         return this;
      } else {
         String var3 = AccessorySlots.name(var1);
         TreeMap var4 = new TreeMap<>(this.locks);
         BitSet var5 = var4.containsKey(var3) ? (BitSet)((BitSet)var4.get(var3)).clone() : new BitSet();
         var5.set(AccessorySlots.index(var1), var2);
         if (var5.isEmpty()) {
            var4.remove(var3);
         } else {
            var4.put(var3, var5);
         }

         return var4.isEmpty() ? EMPTY : new AccessoryLocks(var4, this.count + (var2 ? 1 : -1));
      }
   }

   void encode(ByteBuf var1) {
      var1.writeInt(1313227009).writeShort(this.count);

      for (java.util.Map.Entry var3 : this.locks.entrySet()) {
         byte[] var4 = ((String)var3.getKey()).getBytes(StandardCharsets.US_ASCII);
         BitSet var5 = (BitSet)var3.getValue();

         for (int var6 = var5.nextSetBit(0); var6 >= 0; var6 = var5.nextSetBit(var6 + 1)) {
            var1.writeByte(var4.length).writeBytes(var4).writeShort(var6);
         }
      }
   }

   static AccessoryLocks decode(ByteBuf var0) {
      if (var0.readInt() != 1313227009) {
         throw new IllegalArgumentException("accessory version");
      } else {
         int var1 = var0.readUnsignedShort();
         if (var1 > 256) {
            throw new IllegalArgumentException("accessory count");
         } else {
            TreeMap<String, BitSet> var2 = new TreeMap<>();
            int var3 = 0;

            while (var3 < var1) {
               short var4 = var0.readUnsignedByte();
               if (var4 <= 64 && var4 >= 3) {
                  byte[] var5 = new byte[var4];
                  var0.readBytes(var5);
                  String var6 = new String(var5, StandardCharsets.US_ASCII);
                  int var7 = var0.readUnsignedShort();
                  if (AccessorySlots.validName(var6) && (!var6.equals("baubles:wearable") || var7 >= 22)) {
                     BitSet var8 = var2.computeIfAbsent(var6, var0x -> new BitSet());
                     if (var8.get(var7)) {
                        throw new IllegalArgumentException("duplicate accessory");
                     }

                     var8.set(var7);
                     var3++;
                     continue;
                  }

                  throw new IllegalArgumentException("accessory identity");
               }

               throw new IllegalArgumentException("accessory key");
            }

            return var1 == 0 ? EMPTY : new AccessoryLocks(var2, var1);
         }
      }
   }

   static Path path(Path var0) {
      return var0 == null ? null : var0.resolveSibling(var0.getFileName() + ".accessories");
   }

   void save(Path var1) {
      if (!COMMUNITY_FEATURES) return;
      Path var2 = path(var1);
      if (var2 != null && (this.any() || Files.exists(var2) || Files.exists(Vault.bak(var2)))) {
         ByteBuf var3 = Unpooled.buffer();

         try {
            this.encode(var3);
            CRC32 var4 = new CRC32();
            var4.update(var3.array(), 0, var3.writerIndex());
            var3.writeInt((int)var4.getValue());
            Vault.atomic(var2, Arrays.copyOf(var3.array(), var3.writerIndex()));
         } finally {
            var3.release();
         }
      }
   }

   static AccessoryLocks read(Path var0) {
      if (!COMMUNITY_FEATURES) return EMPTY;
      Path var1 = path(var0);
      if (var1 == null) {
         return null;
      } else {
         for (Path var5 : new Path[]{var1, Vault.bak(var1)}) {
            if (Files.isRegularFile(var5)) {
               try {
                  if (Files.size(var5) > 18000L) {
                     throw new IllegalArgumentException("accessory size");
                  }

                  byte[] var6 = Files.readAllBytes(var5);
                  CRC32 var7 = new CRC32();
                  var7.update(var6, 0, var6.length - 4);
                  ByteBuf var8 = Unpooled.wrappedBuffer(var6);

                  AccessoryLocks var10;
                  try {
                     if (var8.getInt(var6.length - 4) != (int)var7.getValue()) {
                        throw new IllegalArgumentException("accessory checksum");
                     }

                     AccessoryLocks var9 = decode(var8);
                     if (var8.readableBytes() != 4) {
                        throw new IllegalArgumentException("accessory trailing data");
                     }

                     if (!var1.equals(var5)) {
                        if (Files.exists(var1)) {
                           Files.move(var1, var1.resolveSibling(var1.getFileName() + ".invalid-" + UUID.randomUUID()));
                        }

                        Files.copy(var5, var1);
                     }

                     Vault.damaged.remove(var1);
                     var10 = var9;
                  } finally {
                     var8.release();
                  }

                  return var10;
               } catch (Exception var15) {
                  Vault.warn("Unreadable accessory record " + var5, var15);
               }
            }
         }

         if (Files.exists(var1) || Files.exists(Vault.bak(var1))) {
            Vault.damaged.add(var1);
         }

         return null;
      }
   }
}
