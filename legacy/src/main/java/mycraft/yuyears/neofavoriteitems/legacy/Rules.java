package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import io.netty.buffer.ByteBuf;
import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.ServerRulesSnapshot;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class Rules implements IMessage {
   ServerRulesSnapshot snapshot;
   boolean edit;
   boolean supergiant;
   boolean destinations;
   boolean accessories;
   boolean creativeQuery = true;
   long creativeToken;
   private static final int QUERY = 2;
   int death;
   boolean persist;

   public Rules() {
      this.death = Vault.death;
      this.persist = Vault.persistent;
   }

   Rules(ServerRulesSnapshot var1, boolean var2) {
      this.death = Vault.death;
      this.persist = Vault.persistent;
      this.snapshot = var1;
      this.edit = var2;
   }

   public void toBytes(ByteBuf var1) {
      var1.writeByte(this.snapshot == null ? 2 : (this.edit ? 1 : 0))
         .writeByte(this.snapshot == null ? (this.creativeQuery ? 6 : 2) : (this.persist ? 1 : 0))
         .writeByte(this.death);
      if (this.snapshot != null) {
         this.snapshot.write(var1);
         if (this.supergiant || this.creativeToken != 0L) {
            var1.writeByte((this.supergiant ? (this.destinations ? 3 : 1) : 0) | (this.creativeToken != 0L ? 4 : 0) | (this.accessories ? 8 : 0));
         }

         if (this.creativeToken != 0L) {
            var1.writeLong(this.creativeToken);
         }
      }
   }

   public void fromBytes(ByteBuf var1) {
      int var2 = var1.readableBytes();
      if (var2 != 3 && var2 != 16 && var2 != 17 && var2 != 25) {
         throw new IllegalArgumentException();
      } else {
         short var3 = var1.readUnsignedByte();
         this.edit = var3 == 1;
         short var4 = var1.readUnsignedByte();
         this.persist = var4 != 0;
         this.death = var1.readUnsignedByte();
         if (this.death > 2) {
            throw new IllegalArgumentException();
         } else {
            if (var2 > 3) {
               this.snapshot = ServerRulesSnapshot.read(var1);
            }

            short var5 = var2 >= 17 ? var1.readUnsignedByte() : 0;
            this.supergiant = var2 == 3 ? var3 == 2 : (var5 & 1) != 0;
            this.destinations = var2 == 3 ? this.supergiant && (var4 == 2 || var4 == 6) : (var5 & 3) == 3;
            this.accessories = var2 == 25 && (var5 & 8) != 0;
            this.creativeQuery = var2 == 3 && var3 == 2 && var4 == 6;
            if (var2 == 25) {
               if ((var5 & 4) == 0) {
                  throw new IllegalArgumentException("creative capability");
               }

               this.creativeToken = var1.readLong();
            } else if ((var5 & 4) != 0) {
               throw new IllegalArgumentException("creative capability length");
            }
         }
      }
   }

   static NeoFavoriteItemsConfig local() {
      return ConfigManager.getInstance().getConfig();
   }

   static boolean enforced(NeoFavoriteItemsConfig.LockBehavior var0, Policy.Action var1) {
      switch (var1) {
         case SWAP:
         case OFF:
            return var0.preventSwap;
         case DROP:
         case THROW:
            return var0.preventDrop;
         case DOUBLE:
         case LEFT:
         case RIGHT:
            return var0.preventClick;
         case SHIFT:
            return var0.preventQuickMove || var0.preventShiftClick;
         case DRAG:
            return var0.preventDrag;
         default:
            return false;
      }
   }

   static void reply(EntityPlayerMP var0, Rules var1) {
      Rules var2 = new Rules(ServerRulesSnapshot.from(local()), var0.func_70003_b(2, "gamemode"));
      var2.supergiant = var1 != null && var1.supergiant && supergiantInstalled();
      var2.destinations = var2.supergiant && var1.destinations;
      if (var1 != null && var1.creativeQuery) {
         var2.creativeToken = CreativePick.issue(var0.field_71135_a);
         var2.accessories = COMMUNITY_FEATURES;
      }

      Entry.network.sendTo(var2, var0);
   }

   private static boolean supergiantInstalled() {
      if (!Loader.isModLoaded("ae2")) {
         return false;
      } else {
         try {
            Class.forName("ae2.container.AEBaseContainer", false, Rules.class.getClassLoader()).getDeclaredField("nfi152$destinations");
            return true;
         } catch (LinkageError | ReflectiveOperationException var1) {
            return false;
         }
      }
   }

   public static class Client implements IMessageHandler<Rules, IMessage> {
      public IMessage onMessage(Rules var1, MessageContext var2) {
         Nfi.receive(var1, var2);
         return null;
      }
   }

   public static class Receive implements IMessageHandler<Rules, IMessage> {
      public IMessage onMessage(Rules var1, MessageContext var2) {
         EntityPlayerMP var3 = var2.getServerHandler().field_147369_b;
         var3.func_184102_h().func_152344_a(() -> {
            if (var3.field_71135_a == var2.getServerHandler() && var3.field_71135_a.func_147362_b().func_150724_d()) {
               if (var1.snapshot != null && var3.func_70003_b(2, "gamemode")) {
                  if (COMMUNITY_FEATURES) {
                     Vault.storage(var1.persist, var3.func_184102_h());
                     Vault.death = var1.death;
                     Vault.saveSettings();
                  }
                  var1.snapshot.applyTo(Rules.local());
                  ConfigManager.getInstance().saveServerConfig();

                  for (EntityPlayerMP var4 : var3.func_184102_h().func_184103_al().func_181057_v()) {
                     if (ServerLocks.state(var4.field_71135_a) != null) {
                        Rules.reply(var4, null);
                     }
                  }
               } else {
                  Rules.reply(var3, var1.snapshot == null ? var1 : null);
               }
            }
         });
         return null;
      }
   }
}
