package mycraft.yuyears.neofavoriteitems.legacy;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import mycraft.yuyears.neofavoriteitems.application.ItemLockTransfer;
import java.util.WeakHashMap;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraftforge.items.ItemHandlerHelper;

public final class FavoriteMove {
   private static final int CURSOR = 41;
   private static final Map<EntityPlayer, FavoriteMove.Mark> carried = Collections.synchronizedMap(new WeakHashMap<>());
   private final ServerLocks server;
   private final Policy policy;
   private final long original;
   private int pairFirst = -1;
   private int pairSecond = -1;
   private final ItemStack[] before = new ItemStack[42];
   private final FavoriteMove.Mark[] marks = new FavoriteMove.Mark[42];

   static FavoriteMove before(EntityPlayer var0, ClickType var1) {
      if (var1 == ClickType.CLONE) {
         return null;
      } else if (Rules.local().slotBehavior.moveBehavior != NeoFavoriteItemsConfig.SlotMoveBehavior.FOLLOW_ITEM) {
         carried.remove(var0);
         return null;
      } else {
         ServerLocks var2 = null;
         long var3;
         if (var0 instanceof EntityPlayerMP) {
            var2 = ServerLocks.state(((EntityPlayerMP)var0).field_71135_a);
            if (var2 == null) {
               return null;
            }

            var3 = var2.bits;
         } else {
            if (!var0.field_70170_p.field_72995_K || Batch.paired() || ClickGuard.active == null) {
               return null;
            }

            var3 = ClickGuard.active.favorites.bits;
         }

         return var3 == 0L && !carried.containsKey(var0) ? null : new FavoriteMove(var0, var2, var3);
      }
   }

   private FavoriteMove(EntityPlayer var1, ServerLocks var2, long var3) {
      this.server = var2;
      this.policy = var2 == null ? Policy.client : var2.policy;
      this.original = var3;

      for (int var5 = 0; var5 <= 41; var5++) {
         this.before[var5] = stack(var1, var5).func_77946_l();
         if (var5 < 41 && (var3 & 1L << var5) != 0L && !this.before[var5].func_190926_b()) {
            this.marks[var5] = new FavoriteMove.Mark(this.policy, var5, this.before[var5]);
         }
      }

      FavoriteMove.Mark var6 = carried.get(var1);
      if (var6 != null && same(var6.item, this.before[41])) {
         this.marks[41] = var6;
      }
   }

   private static ItemStack stack(EntityPlayer var0, int var1) {
      InventoryPlayer var2 = var0.field_71071_by;
      return var1 == 41 ? var2.func_70445_o() : var2.func_70301_a(var1);
   }

   private static boolean same(ItemStack var0, ItemStack var1) {
      return !var0.func_190926_b() && !var1.func_190926_b() && ItemHandlerHelper.canItemStacksStack(var0, var1);
   }

   public static void bogo(NetHandlerPlayServer var0, int var1, int var2) {
      swapped(var0.field_147369_b.field_71071_by, var1, var2);
   }

   public static void offhand(EntityPlayer var0, int var1) {
      swapped(var0.field_71071_by, var1, 40);
   }

   public static void swapped(IInventory var0, int var1, int var2) {
      if (var0 instanceof InventoryPlayer && var1 != var2 && var1 >= 0 && var2 >= 0 && var1 < 41 && var2 < 41) {
         EntityPlayer var3 = ((InventoryPlayer)var0).field_70458_d;
         FavoriteMove var4 = before(var3, ClickType.SWAP);
         if (var4 != null) {
            var4.pairFirst = var1;
            var4.pairSecond = var2;
            var4.before[var1] = stack(var3, var2).func_77946_l();
            var4.before[var2] = stack(var3, var1).func_77946_l();

            for (int var8 : new int[]{var1, var2}) {
               ItemStack var9 = var4.before[var8];
               var4.marks[var8] = (var4.original & 1L << var8) != 0L && !var9.func_190926_b() ? new FavoriteMove.Mark(var4.policy, var8, var9) : null;
            }

            var4.after(var3);
         }
      }
   }

   void after(EntityPlayer player) {
      int[] oldCounts = new int[CURSOR + 1];
      int[] counts = new int[CURSOR + 1];
      for (int slot = 0; slot <= CURSOR; slot++) {
         oldCounts[slot] = before[slot].func_190916_E();
         counts[slot] = stack(player, slot).func_190916_E();
      }

      boolean split = Rules.local().slotBehavior.lockSplitStacks;
      Mark[] next = new Mark[CURSOR + 1];
      for (int source = 0; source <= CURSOR; source++) {
         if (marks[source] == null) continue;
         // Explicit hotbar swaps can exchange indistinguishable stacks.
         if (source == pairFirst || source == pairSecond) {
            next[source == pairFirst ? pairSecond : pairFirst] = marks[source];
            continue;
         }
         Set<Integer> targets = ItemLockTransfer.resolve(Collections.singleton(source), oldCounts, counts,
            (from, to) -> same(before[from], stack(player, to)), split);
         for (int target : targets) {
            if (target == source || next[target] == null) next[target] = marks[source];
         }
      }

      if (next[CURSOR] == null) carried.remove(player);
      else carried.put(player, next[CURSOR]);

      long updated = original;
      for (int slot = 0; slot < CURSOR; slot++) {
         if (next[slot] == marks[slot]) continue;
         if (next[slot] == null) {
            updated &= ~(1L << slot);
            policy.reset(slot);
         } else {
            next[slot].apply(policy, slot);
            updated |= 1L << slot;
         }
      }
      if (updated == original) return;
      policy.version++;
      if (server != null) {
         EntityPlayerMP owner = (EntityPlayerMP) player;
         server.bits = updated;
         server.revision++;
         Vault.write(Vault.server(owner.field_71135_a), updated, policy);
         Entry.network.sendTo(server, owner);
      } else {
         ClickGuard.active.applyMovedBits(updated);
         ClickGuard.active.favorites.save();
      }
   }

   private static final class Mark {
      final int yes;
      final int no;
      final String memory;
      final ItemStack item;

      Mark(Policy var1, int var2, ItemStack var3) {
         this.yes = var1.yes[var2];
         this.no = var1.no[var2];
         this.memory = var1.memory[var2];
         this.item = var3;
      }

      void apply(Policy var1, int var2) {
         var1.yes[var2] = this.yes;
         var1.no[var2] = this.no;
         var1.memory[var2] = this.memory;
      }
   }
}
