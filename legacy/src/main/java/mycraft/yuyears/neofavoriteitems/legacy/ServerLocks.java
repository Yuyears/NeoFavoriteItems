package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import io.netty.buffer.ByteBuf;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.CPacketClickWindow;
import net.minecraft.network.play.client.CPacketCreativeInventoryAction;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.network.play.client.CPacketPlayerDigging.Action;
import net.minecraft.network.play.server.SPacketConfirmTransaction;
import net.minecraft.network.play.server.SPacketSetSlot;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public final class ServerLocks implements IMessage {
   private static final Map<NetHandlerPlayServer, ServerLocks> states = Collections.synchronizedMap(new WeakHashMap<>());
   long bits;
   long bag;
   Policy policy = new Policy();
   boolean remote;
   int window;
   int page;
   int flags;
   long revision;
   AccessoryLocks extra = AccessoryLocks.EMPTY;
   boolean extended;
   UUID bagId;

   static void accept(NetHandlerPlayServer var0, ServerLocks var1) {
      if (var0.field_147369_b.field_71135_a == var0 && var0.func_147362_b().func_150724_d()) {
         long var2 = var1.bits;
         ServerLocks var4 = state(var0);
         var1.remote = !var0.func_147362_b().func_150731_c();
         Path var5 = Vault.server(var0);
         boolean var6 = false;
         if (var4 != null && var4.extended && !var1.extended) {
            var1.extended = true;
            var1.extra = var4.extra;
         }

         if (var1.extended && (var4 == null || !var4.extended)) {
            AccessoryLocks var7 = AccessoryLocks.read(var5);
            if (var7 != null) {
               var1.extra = var7;
               var6 = true;
            }
         }

         if (var4 == null) {
            if (!Vault.persistent) {
               Vault.clientOnly(var0);
            }

            ServerLocks var10 = Vault.read(var5);
            if (var10 != null) {
               var1.policy = var10.policy;
               var1.bits = var10.bits;
               var1.flags = 3;
               var1.revision = System.currentTimeMillis();
               states.put(var0, var1);
               if (var1.extended && !var6) {
                  var1.extra.save(var5);
               }

               Entry.network.sendTo(var1, var0.field_147369_b);
               return;
            }
         } else if (var1.revision != var4.revision + 1L) {
            Audit.log("同步版本冲突 · 重新下发", true);
            Entry.network.sendTo(var4, var0.field_147369_b);
            return;
         }

         if (var4 != null) {
            for (long var11 = var1.bits & ~var4.bits & 2199023255551L; var11 != 0L; var11 &= var11 - 1L) {
               int var9 = Long.numberOfTrailingZeros(var11);
               if ((Rules.local().general.autoUnlockEmptySlots || !Rules.local().general.lockEmptySlots)
                  && var0.field_147369_b.field_71071_by.func_70301_a(var9).func_190926_b()) {
                  var1.bits &= ~(1L << var9);
               }
            }
         }

         states.put(var0, var1);
         if (var6 || var1.bits != var2) {
            Entry.network.sendTo(var1, var0.field_147369_b);
         }

         if (var1.extended && !var6 && (var4 == null || !var4.extended || !var4.extra.same(var1.extra))) {
            var1.extra.save(var5);
         }

         if (var4 == null || var4.bits != var1.bits || !var4.policy.same(var1.policy)) {
            Vault.write(var5, var1.bits, var1.policy);
         }
      }
   }

   public ServerLocks() {
   }

   ServerLocks(long var1, long var3, int var5, int var6, int var7) {
      this.bits = var1;
      this.bag = var3;
      this.window = var5;
      this.page = var6;
      this.flags = var7;
   }

   public void toBytes(ByteBuf var1) {
      var1.writeLong(this.bits)
         .writeLong(this.bag)
         .writeInt(this.window)
         .writeByte(this.page)
         .writeByte(this.flags)
         .writeLong(this.revision)
         .writeBoolean(this.bagId != null);
      if (this.bagId != null) {
         var1.writeLong(this.bagId.getMostSignificantBits()).writeLong(this.bagId.getLeastSignificantBits());
      }

      this.policy.write(var1);
      if (this.extended) {
         this.extra.encode(var1);
      }
   }

   public void fromBytes(ByteBuf var1) {
      if (var1.readableBytes() > 22000) {
         throw new IllegalArgumentException("size");
      } else {
         this.bits = var1.readLong() & Long.MAX_VALUE;
         this.bag = var1.readLong() & 576460752303423487L;
         this.window = var1.readInt();
         this.page = var1.readByte();
         this.flags = var1.readUnsignedByte() & 3;
         this.revision = var1.readLong();
         if (var1.readBoolean()) {
            this.bagId = new UUID(var1.readLong(), var1.readLong());
         }

         this.policy.read(var1);
         if (!COMMUNITY_FEATURES) {
            this.bits &= (1L << 41) - 1;
            this.bag = 0;
            this.bagId = null;
         }
         if (var1.isReadable()) {
            this.extra = AccessoryLocks.decode(var1);
            if (!COMMUNITY_FEATURES) this.extra = AccessoryLocks.EMPTY;
            this.extended = COMMUNITY_FEATURES;
         }

         if (var1.isReadable()) {
            throw new IllegalArgumentException("trailing");
         }
      }
   }

   public static boolean storedLock(EntityPlayerMP player, int index) {
      ServerLocks locks = state(player.field_71135_a);
      return locks != null && locks.locked(index);
   }

   public static boolean allowsTransfer(EntityPlayerMP player, int index, boolean inserting) {
      if (InventoryHooks.policy(player.field_71071_by, index) == null) return true;
      if (inserting && player.field_71071_by.func_70301_a(index).func_190926_b()
            && Rules.local().general.allowItemsIntoLockedEmptySlots) return true;
      return !EndpointPolicy.denied(player, index, Policy.Action.SHIFT);
   }

   static ServerLocks state(NetHandlerPlayServer var0) {
      return states.get(var0);
   }

   boolean locked(int var1) {
      return (this.bits & PlayerSlots.bit(var1)) != 0L || this.extra.has(var1);
   }

   boolean guard() {
      return this.flags != 0 || !Rules.local().lockBehavior.allowBypassWithKey;
   }

   private static Slot get(Container var0, int var1) {
      return var1 >= 0 && var1 < var0.field_75151_b.size() ? (Slot)var0.field_75151_b.get(var1) : null;
   }

   long bagLocks(Container var1) {
      if (this.policy.handy
         && this.bag != 0L
         && this.window == var1.field_75152_c
         && this.page >= 0
         && this.page <= 3
         && var1.getClass().getName().equals("fi.dy.masa.enderutilities.inventory.container.ContainerHandyBag")) {
         try {
            Object var2 = var1.getClass().getField("inventoryItemModular").get(var1);
            if (this.bagId == null || !this.bagId.equals(var2.getClass().getMethod("getContainerUUID").invoke(var2))) {
               return 0L;
            } else if ((Integer)var2.getClass().getMethod("getSelectedModuleIndex").invoke(var2) != this.page) {
               return this.bag & 540431955284459520L;
            } else {
               ItemStack var3 = (ItemStack)var2.getClass().getMethod("getContainerItemStack").invoke(var2);
               return var3.func_190926_b() ? this.bag & 540431955284459520L : this.bag;
            }
         } catch (RuntimeException | ReflectiveOperationException var4) {
            return 0L;
         }
      } else {
         return 0L;
      }
   }

   static int index(EntityPlayer var0, Container var1, Slot var2) {
      if (var2 == null) {
         return -1;
      } else {
         int var3 = var2.getSlotIndex();
         if (var3 < 0) {
            return -1;
         } else {
            int var4 = PlayerSlots.resolve(var2, var0.field_71071_by);
            if (var4 >= 0) {
               return var4;
            } else {
               if (var2 instanceof SlotItemHandler && var1.getClass().getName().startsWith("fi.dy.masa.enderutilities.")) {
                  try {
                     IItemHandler var5 = ((SlotItemHandler)var2).getItemHandler();
                     if (var5 == null || var1.getClass().getField("player").get(var1) != var0) {
                        return -1;
                     }

                     if (var1.getClass().getName().endsWith(".ContainerHandyBag") && var3 < 4) {
                        Object var6 = var1.getClass().getField("inventoryItemModular").get(var1);
                        if (var5 == var6.getClass().getMethod("getModuleInventory").invoke(var6)) {
                           return 118 + var3;
                        }
                     }

                     if (var5 == var1.getClass().getField("inventory").get(var1) && var1.getClass().getName().endsWith(".ContainerHandyBag") && var3 < 55) {
                        return 41 + var3;
                     }

                     for (Class var9 = var1.getClass(); var9 != null; var9 = var9.getSuperclass()) {
                        if (var9.getName().endsWith(".ContainerEnderUtilities")) {
                           Field var7 = var9.getDeclaredField("playerInv");
                           var7.setAccessible(true);
                           if (var7.get(var1) == var5 && var3 < 41) {
                              return var3;
                           }
                        }
                     }
                  } catch (RuntimeException | ReflectiveOperationException var8) {
                  }
               }

               return -1;
            }
         }
      }
   }

   boolean protects(int var1, long var2) {
      return this.locked(var1)
         || var1 >= 118 && var1 < 122 && (var2 & 1L << var1 - 118 + 55) != 0L
         || var1 >= 41 && var1 < 96 && (var2 & 1L << var1 - 41) != 0L;
   }

   private boolean blocked(EntityPlayerMP var1, Container var2, Slot var3, int var4, ClickType var5) {
      if (!this.guard()) {
         return false;
      } else {
         long var6 = this.bagLocks(var2);
         return ContainerGuard.blocks(
            var1,
            var2,
            var3,
            var4,
            var5,
            this.policy,
            Rules.local(),
            this.remote,
            true,
            var6 != 0L || this.extra.any() || this.bits >>> 41 != 0L,
            var2x -> index(var1, var2, var2x),
            var3x -> this.protects(var3x, var6)
         );
      }
   }

   static void syncCreative(EntityPlayerMP var0, int var1, int var2, ClickType var3) {
      if (var1 >= 0 && var1 < 41 && var0.field_71135_a != null) {
         var0.field_71135_a.func_147359_a(new SPacketSetSlot(-2, var1, var0.field_71071_by.func_70301_a(var1)));
         if (var3 == ClickType.SWAP && var2 >= 0 && var2 < 9 && var1 != var2) {
            var0.field_71135_a.func_147359_a(new SPacketSetSlot(-2, var2, var0.field_71071_by.func_70301_a(var2)));
         }
      }
   }

   private static boolean refresh(EntityPlayerMP var0) {
      var0.func_71120_a(var0.field_71070_bA);
      return true;
   }

   public static boolean packet(NetHandlerPlayServer var0, Object var1) {
      ServerLocks var2 = state(var0);
      if (var2 != null && var2.guard() && ((var2.bits | var2.bag) != 0L || var2.extra.any())) {
         EntityPlayerMP var3 = var0.field_147369_b;
         if (var3.func_184102_h().func_152345_ab() && var3.field_71135_a == var0) {
            if (var1 instanceof CPacketCreativeInventoryAction) {
               if (CreativePick.approved(var1)) {
                  return false;
               }

               int var9 = ((CPacketCreativeInventoryAction)var1).func_149627_c();
               Slot var11 = get(var3.field_71069_bz, var9);
               int var6 = index(var3, var3.field_71069_bz, var11);
               if (var2.locked(var6)
                  && (Rules.local().lockBehavior.preventClick || var6 >= 0 && var6 < 9 && EndpointPolicy.denied(var3, var6, var2.policy, Policy.Action.SWAP))) {
                  var0.func_147359_a(new SPacketSetSlot(0, var9, var11.func_75211_c()));
                  int var7 = index(var3, var3.field_71069_bz, var11);
                  if (var7 >= 0 && var7 < 41) {
                     var0.func_147359_a(new SPacketSetSlot(-2, var7, var3.field_71071_by.func_70301_a(var7)));
                  }

                  return true;
               }
            } else if (var1 instanceof CPacketClickWindow) {
               CPacketClickWindow var8 = (CPacketClickWindow)var1;
               Container var10 = var3.field_71070_bA;
               if (var8.func_149548_c() == var10.field_75152_c
                  && var2.blocked(var3, var10, get(var10, var8.func_149544_d()), var8.func_149543_e(), var8.func_186993_f())) {
                  Audit.log("拒绝 " + var8.func_186993_f() + " #" + var8.func_149544_d() + " " + var10.getClass().getName(), false);
                  var0.func_147359_a(new SPacketConfirmTransaction(var10.field_75152_c, var8.func_149547_f(), false));
                  if (var3.field_71075_bZ.field_75098_d
                     && var10 == var3.field_71069_bz
                     && (var8.func_186993_f() == ClickType.SWAP || var8.func_186993_f() == ClickType.THROW)) {
                     syncCreative(var3, index(var3, var10, get(var10, var8.func_149544_d())), var8.func_149543_e(), var8.func_186993_f());
                  }

                  return refresh(var3);
               }
            } else if (var1 instanceof CPacketPlayerDigging) {
               Action var4 = ((CPacketPlayerDigging)var1).func_180762_c();
               boolean var5 = var2.locked(var3.field_71071_by.field_70461_c);
               if ((var4 == Action.DROP_ITEM || var4 == Action.DROP_ALL_ITEMS)
                  && var5
                  && var2.policy
                     .denies(
                        var3.field_71071_by.field_70461_c,
                        var4 == Action.DROP_ALL_ITEMS ? Policy.Action.THROW : Policy.Action.DROP,
                        Rules.local().lockBehavior.preventDrop,
                        var2.remote
                     )) {
                  return refresh(var3);
               }

               if (var4 == Action.SWAP_HELD_ITEMS
                  && var2.guard()
                  && (
                     var5 && var2.policy.denies(var3.field_71071_by.field_70461_c, Policy.Action.OFF, Rules.local().lockBehavior.preventSwap, var2.remote)
                        || var2.locked(40) && var2.policy.denies(40, Policy.Action.OFF, Rules.local().lockBehavior.preventSwap, var2.remote)
                  )) {
                  return refresh(var3);
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean bogoHotbarSwap(NetHandlerPlayServer var0, int var1, int var2) {
      ServerLocks var3 = state(var0);
      if (var3 != null && var3.guard()) {
         boolean var4 = Rules.local().lockBehavior.preventSwap;
         return var3.locked(var1) && var3.policy.denies(var1, Policy.Action.SWAP, var4, var3.remote)
            || var3.locked(var2) && var3.policy.denies(var2, Policy.Action.SWAP, var4, var3.remote);
      } else {
         return false;
      }
   }

   public static boolean aeSource(Slot var0, EntityPlayer var1, boolean var2) {
      if (var2 && var1 instanceof EntityPlayerMP && var0.field_75224_c == var1.field_71071_by) {
         ServerLocks var3 = state(((EntityPlayerMP)var1).field_71135_a);
         return var3 == null || !var3.guard() || !var3.locked(var0.getSlotIndex());
      } else {
         return var2;
      }
   }

   public static boolean ae(Container var0, EntityPlayerMP var1, Object var2, int var3) {
      ServerLocks var4 = state(var1.field_71135_a);
      if (var4 != null && var4.guard() && var4.bits != 0L && var1.field_71070_bA == var0 && var1.func_184102_h().func_152345_ab()) {
         Slot var5 = get(var0, var3);
         if (var5 == null) {
            return false;
         } else if (var2 instanceof Enum && ((Enum)var2).name().equals("MOVE_REGION") && Transfer.aePlayer(var5)) {
            boolean var6 = false;
            ArrayList<Slot> var7 = new ArrayList<>();

            for (Slot var9 : var0.field_75151_b) {
               if (var9.getClass() == var5.getClass()) {
                  int var10 = index(var1, var0, var9);
                  if (var10 < 0 || var10 >= 36) {
                     return refresh(var1);
                  }

                  if (var4.locked(var10)) {
                     var6 = true;
                  } else {
                     var7.add(var9);
                  }
               }
            }

            if (!var6) {
               return false;
            } else {
               for (Slot var12 : var7) {
                  if (var1.field_71070_bA != var0 || state(var1.field_71135_a) != var4 || get(var0, var12.field_75222_d) != var12) {
                     break;
                  }

                  if (var12.func_75216_d()) {
                     var0.func_82846_b(var1, var12.field_75222_d);
                  }
               }

               return refresh(var1);
            }
         } else {
            return var4.locked(index(var1, var0, var5)) && refresh(var1);
         }
      } else {
         return false;
      }
   }

   public static boolean handy(EntityPlayer var0, int var1, int var2) {
      if (!COMMUNITY_FEATURES) return false;
      if (var0 instanceof EntityPlayerMP && (var1 == 1 || var1 == 2)) {
         EntityPlayerMP var3 = (EntityPlayerMP)var0;
         ServerLocks var4 = state(var3.field_71135_a);
         if (!Rules.local().lockBehavior.preventQuickMove || var4 == null || !var4.policy.handy || !var4.guard() || !var3.func_184102_h().func_152345_ab()) {
            return false;
         } else {
            return var4.bag != 0L && var4.bagLocks(var3.field_71070_bA) != var4.bag ? refresh(var3) : false;
         }
      } else {
         return false;
      }
   }

   public static final class Client implements IMessageHandler<ServerLocks, IMessage> {
      public IMessage onMessage(ServerLocks var1, MessageContext var2) {
         Nfi.restore(var1, var2);
         return null;
      }
   }

   public static final class Receive implements IMessageHandler<ServerLocks, IMessage> {
      public IMessage onMessage(ServerLocks var1, MessageContext var2) {
         NetHandlerPlayServer var3 = var2.getServerHandler();
         var3.field_147369_b.func_184102_h().func_152344_a(() -> ServerLocks.accept(var3, var1));
         return null;
      }
   }
}
