package mycraft.yuyears.neofavoriteitems.legacy;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketCreativeInventoryAction;
import net.minecraft.network.play.server.SPacketSetSlot;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class CreativePick implements IMessage {
   private static final long LEASE = TimeUnit.MINUTES.toNanos(10L);
   private static final SecureRandom RANDOM = new SecureRandom();
   private static final Map<NetHandlerPlayServer, CreativePick.Grant> GRANTS = Collections.synchronizedMap(new WeakHashMap<>());
   private static final ThreadLocal<CPacketCreativeInventoryAction> APPROVED = new ThreadLocal<>();
   private int index;
   private long nonce;
   private long sequence;
   private long revision;
   private ItemStack previous;
   private ItemStack stack;

   public CreativePick() {
   }

   CreativePick(int var1, long var2, long var4, long var6, ItemStack var8, ItemStack var9) {
      this.index = var1;
      this.nonce = var2;
      this.sequence = var4;
      this.revision = var6;
      this.previous = var8.func_77946_l();
      this.stack = var9.func_77946_l();
   }

   static long issue(NetHandlerPlayServer var0) {
      long var1;
      do {
         var1 = RANDOM.nextLong();
      } while (var1 == 0L);

      GRANTS.put(var0, new CreativePick.Grant(var1));
      return var1;
   }

   static boolean approved(Object var0) {
      return APPROVED.get() == var0;
   }

   public void toBytes(ByteBuf var1) {
      var1.writeByte(this.index).writeLong(this.nonce).writeLong(this.sequence).writeLong(this.revision);
      ByteBufUtils.writeItemStack(var1, this.previous);
      ByteBufUtils.writeItemStack(var1, this.stack);
   }

   public void fromBytes(ByteBuf var1) {
      if (var1.readableBytes() > 131100) {
         throw new IllegalArgumentException("creative request size");
      } else {
         this.index = var1.readUnsignedByte();
         this.nonce = var1.readLong();
         this.sequence = var1.readLong();
         this.revision = var1.readLong();
         this.previous = ByteBufUtils.readItemStack(var1);
         this.stack = ByteBufUtils.readItemStack(var1);
         if (var1.isReadable()) {
            throw new IllegalArgumentException("creative request trailing");
         }
      }
   }

   private static void sync(EntityPlayerMP var0, int var1) {
      if (var0.field_71135_a != null && var1 >= 0 && var1 < 9) {
         ItemStack var2 = var0.field_71071_by.func_70301_a(var1);
         var0.field_71135_a.func_147359_a(new SPacketSetSlot(0, 36 + var1, var2));
         var0.field_71135_a.func_147359_a(new SPacketSetSlot(-2, var1, var2));
      }
   }

   private void apply(NetHandlerPlayServer var1) {
      EntityPlayerMP var2 = var1.field_147369_b;
      if (var2 != null && var2.field_71135_a == var1 && var1.func_147362_b().func_150724_d() && var2.func_184102_h().func_152345_ab()) {
         CreativePick.Grant var3 = GRANTS.get(var1);
         if (var3 != null && var3.nonce == this.nonce && this.sequence == var3.used + 1L && this.sequence > 0L && System.nanoTime() - var3.issued < LEASE) {
            var3.used = this.sequence;
            ServerLocks var4 = ServerLocks.state(var1);
            if (this.index >= 0
               && this.index < 9
               && var4 != null
               && var4.revision == this.revision
               && var2.field_71075_bZ.field_75098_d
               && var2.field_71070_bA == var2.field_71069_bz
               && var2.field_71069_bz.field_75152_c == 0
               && var2.field_71069_bz.field_75151_b.size() > 36 + this.index
               && PlayerSlots.resolve(var2.field_71069_bz.func_75139_a(36 + this.index), var2.field_71071_by) == this.index
               && var2.field_71071_by.func_70445_o().func_190926_b()
               && this.previous != null
               && this.stack != null
               && !this.stack.func_190926_b()
               && this.stack.func_190916_E() > 0
               && this.stack.func_190916_E() == Math.min(64, this.stack.func_77976_d())
               && ItemStack.func_77989_b(this.previous, var2.field_71071_by.func_70301_a(this.index))
               && !EndpointPolicy.denied(var2, this.index, Policy.Action.SWAP)) {
               CPacketCreativeInventoryAction var5 = new CPacketCreativeInventoryAction();
               PacketBuffer var6 = new PacketBuffer(Unpooled.buffer());

               label144: {
                  try {
                     var6.writeShort(36 + this.index);
                     var6.func_150788_a(this.stack);
                     var5.func_148837_a(var6);
                     break label144;
                  } catch (RuntimeException | IOException var17) {
                     sync(var2, this.index);
                  } finally {
                     var6.release();
                  }

                  return;
               }

               APPROVED.set(var5);

               try {
                  var1.func_147344_a(var5);
               } finally {
                  APPROVED.remove();
                  sync(var2, this.index);
               }
            } else {
               sync(var2, this.index);
            }
         } else {
            sync(var2, this.index);
         }
      }
   }

   static final class Client {
      private static Object connection;
      private static long token;
      private static long sequence;
      private static long received;
      private static boolean pending;
      private static boolean oldPeer;

      static void clear() {
         connection = null;
         received = 0L;
         sequence = 0L;
         token = 0L;
         oldPeer = false;
         pending = false;
      }

      static void attach(Object var0) {
         if (connection != var0) {
            clear();
            connection = var0;
            pending = true;
         }
      }

      static void accept(Object var0, Rules var1) {
         if (connection == var0) {
            if (var1.creativeToken != 0L) {
               token = var1.creativeToken;
               sequence = 0L;
               received = System.nanoTime();
               pending = false;
               oldPeer = false;
            } else if (pending) {
               pending = false;
               oldPeer = true;
               Rules var2 = new Rules();
               var2.creativeQuery = false;
               Entry.network.sendToServer(var2);
            }
         }
      }

      static void renew(Object var0) {
         if (connection == var0 && token != 0L && !pending && !oldPeer && System.nanoTime() - received >= CreativePick.LEASE - TimeUnit.SECONDS.toNanos(15L)) {
            pending = true;
            Entry.network.sendToServer(new Rules());
         }
      }

      static boolean send(Minecraft var0, int var1, ItemStack var2, long var3) {
         if (connection == var0.func_147114_u() && !pending && token != 0L && System.nanoTime() - received < CreativePick.LEASE - TimeUnit.SECONDS.toNanos(5L)) {
            Entry.network.sendToServer(new CreativePick(var1, token, ++sequence, var3, var0.field_71439_g.field_71071_by.func_70301_a(var1), var2));
            return true;
         } else {
            if (!pending && !oldPeer) {
               pending = true;
               Entry.network.sendToServer(new Rules());
            }

            return false;
         }
      }
   }

   private static final class Grant {
      final long nonce;
      final long issued = System.nanoTime();
      long used;

      Grant(long var1) {
         this.nonce = var1;
      }
   }

   public static final class Receive implements IMessageHandler<CreativePick, IMessage> {
      public IMessage onMessage(CreativePick var1, MessageContext var2) {
         NetHandlerPlayServer var3 = var2.getServerHandler();
         var3.field_147369_b.func_184102_h().func_152344_a(() -> var1.apply(var3));
         return null;
      }
   }
}
