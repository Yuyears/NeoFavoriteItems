package mycraft.yuyears.neofavoriteitems.legacy;

import java.util.Objects;
import mycraft.yuyears.neofavoriteitems.ServerConfigAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;

final class ClientLockSync {
   private Object lastConnection;
   private ServerLocks sent;
   private long revision;
   private long lastVersion;
   boolean extensions;

   void enable(Object var1) {
      if (var1 == this.lastConnection) {
         this.extensions = true;
      }
   }

   long revision() {
      return this.revision;
   }

   boolean stale(long var1) {
      return var1 < this.revision;
   }

   void restored(long var1) {
      this.revision = var1;
      this.sent = null;
   }

   void sync(Nfi var1) {
      Favorites var2 = var1.favorites;
      EnderSlots var3 = var1.ender;
      Minecraft var4 = Minecraft.func_71410_x();
      NetHandlerPlayClient var5 = var4.func_147114_u();
      if (var4.field_71439_g != null && var5 != null) {
         if (var4.func_71387_A() || Entry.remote) {
            if (this.lastConnection != var5) {
               var2.update(var4);
               this.revision = 0L;
               this.extensions = false;
               CreativePick.Client.attach(var5);
               if (!var4.func_71387_A()) {
                  ServerConfigAccess.request();
               } else {
                  Entry.network.sendToServer(new Rules());
               }
            }

            CreativePick.Client.renew(var5);
            int var6 = Nfi.bypassHeld() ? 0 : 3;
            int var7 = var2.bagBits == 0L ? -1 : var4.field_71439_g.field_71070_bA.field_75152_c;
            int var8 = var3.page();
            if (this.lastConnection != var5
               || this.sent == null
               || this.sent.bits != var2.bits
               || this.sent.extended != this.extensions
               || this.extensions && this.sent.extra != var2.extra
               || this.sent.bag != var2.bagBits
               || this.sent.window != var7
               || this.sent.page != var8
               || this.sent.flags != var6
               || this.lastVersion != Policy.client.version
               || !Objects.equals(this.sent.bagId, var3.id())) {
               if (var4.func_71387_A()) {
                  var1.sorting.bypass(var1, var6 == 0);
               }

               this.lastConnection = var5;
               this.sent = new ServerLocks(var2.bits, var2.bagBits, var7, var8, var6);
               this.sent.extended = this.extensions;
               if (this.extensions) {
                  this.sent.extra = var2.extra;
               }

               this.sent.revision = ++this.revision;
               this.sent.bagId = var3.id();
               this.sent.policy.from(Policy.client);
               this.lastVersion = Policy.client.version;
               Entry.network.sendToServer(this.sent);
            }
         }
      } else {
         if (this.lastConnection != null) {
            ServerConfigAccess.reset();
         }

         Batch.destinationConnection = null;
         Batch.supergiantConnection = null;
         this.lastConnection = null;
         this.sent = null;
         this.extensions = false;
         CreativePick.Client.clear();
      }
   }
}
