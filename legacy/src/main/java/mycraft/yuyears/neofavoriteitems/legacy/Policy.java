package mycraft.yuyears.neofavoriteitems.legacy;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import com.google.common.hash.Hashing;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.domain.InteractionRules;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.items.ItemHandlerHelper;

public final class Policy {
   static final int COUNT = 96;
   public static final Policy client = new Policy();
   public int tier = 0;
   public int match;
   public int bypass;
   public int delay = 500;
   public boolean handy = COMMUNITY_FEATURES;
   public boolean trace;
   private static final int SPLIT_INPUT = 268435456;
   private static final int STRICT = 1073741824;
   private static final int MANUAL = 536870912;
   public int defaults;
   public final int[] yes = new int[96];
   public final int[] no = new int[96];
   final String[] memory = new String[41];
   public long version;

   public boolean strict() {
      return (this.defaults & 1073741824) != 0;
   }

   public void strict(boolean var1) {
      this.defaults = var1 ? this.defaults | 1073741824 : this.defaults & -1073741825;
   }

   public boolean autoReport() {
      return (this.defaults & 536870912) == 0;
   }

   public void autoReport(boolean var1) {
      this.defaults = var1 ? this.defaults & -536870913 : this.defaults | 536870912;
   }

   public Policy() {
      this.defaults = 268435456;

      for (Policy.Action var4 : Policy.Action.values()) {
         if (var4.initial) {
            this.defaults = this.defaults | var4.bit();
         }
      }
   }

   public void reset(int var1) {
      this.version++;
      if (var1 >= 0) {
         this.yes[var1] = this.no[var1] = 0;
         this.memory[var1] = null;
      } else {
         Policy var2 = new Policy();
         this.tier = var2.tier;
         this.match = this.bypass = 0;
         this.delay = 500;
         this.defaults = var2.defaults | this.defaults & 536870912;
      }
   }

   public void change(int var1, Policy.Action var2, int var3) {
      this.version++;
      int var4 = var2.bit();
      if (var1 < 0) {
         this.defaults = var3 == 1 ? this.defaults | var4 : this.defaults & ~var4;
      } else {
         this.yes[var1] = this.yes[var1] & ~var4;
         this.no[var1] = this.no[var1] & ~var4;
         if (var3 == 1) {
            this.yes[var1] = this.yes[var1] | var4;
         }

         if (var3 == 2) {
            this.no[var1] = this.no[var1] | var4;
         }
      }
   }

   public int mode(int var1, Policy.Action var2) {
      if (var1 >= 0 && var1 < 96) {
         return (this.yes[var1] & var2.bit()) != 0 ? 1 : ((this.no[var1] & var2.bit()) != 0 ? 2 : 0);
      } else {
         return this.allow(var1, var2) ? 1 : 0;
      }
   }

   boolean remembers(int var1, ItemStack var2) {
      if (this.allow(var1, Policy.Action.MEMORY) && !var2.func_190926_b()) {
         String var3 = this.identity(var2);
         if (var3.equals(this.memory[var1])) {
            return false;
         } else {
            this.memory[var1] = var3;
            this.version++;
            return true;
         }
      } else {
         return false;
      }
   }

   void write(ByteBuf var1) {
      var1.writeByte(this.tier)
         .writeByte(this.match)
         .writeByte(this.bypass)
         .writeShort(this.delay)
         .writeBoolean(this.handy)
         .writeBoolean(this.trace)
         .writeInt(this.defaults | Policy.Action.RESERVED_20.bit());

      for (int var2 = 0; var2 < 41; var2++) {
         var1.writeInt(this.yes[var2] & ~Policy.Action.RESERVED_20.bit())
            .writeInt(this.no[var2] & ~Policy.Action.RESERVED_20.bit())
            .writeBoolean(this.memory[var2] != null);
         if (this.memory[var2] != null) {
            var1.writeBytes(this.memory[var2].getBytes(StandardCharsets.US_ASCII));
         }
      }
   }

   void read(ByteBuf var1) {
      this.tier = var1.readUnsignedByte();
      this.match = var1.readUnsignedByte();
      this.bypass = var1.readUnsignedByte();
      this.delay = var1.readUnsignedShort();
      if (this.tier <= 2
         && this.match <= 2
         && this.bypass <= 2
         && (this.delay == 250 || this.delay == 500 || this.delay == 750 || this.delay == 1000 || this.delay == 1500 || this.delay == 2000)) {
         this.handy = var1.readBoolean();
         this.trace = var1.readBoolean();
         this.defaults = var1.readInt() | Policy.Action.RESERVED_20.bit();
         if (this.tier == 2) {
            this.tier = 1;
         }

         if ((this.defaults & 268435456) == 0) {
            this.defaults = this.defaults & ~Policy.Action.STACK.bit() | 268435456;
         }

         for (int var2 = 0; var2 < 41; var2++) {
            this.yes[var2] = var1.readInt() & ~Policy.Action.RESERVED_20.bit();
            this.no[var2] = var1.readInt() & ~Policy.Action.RESERVED_20.bit();
            this.memory[var2] = null;
            if (var1.readBoolean()) {
               byte[] var3 = new byte[64];
               var1.readBytes(var3);
               this.memory[var2] = new String(var3, StandardCharsets.US_ASCII);
               if (!this.memory[var2].matches("[0-9a-f]{64}")) {
                  throw new IllegalArgumentException("memory");
               }
            }
         }
      } else {
         throw new IllegalArgumentException("policy");
      }
      if (!COMMUNITY_FEATURES) {
         tier = match = bypass = 0;
         delay = 500;
         handy = trace = false;
         defaults = new Policy().defaults;
         java.util.Arrays.fill(yes, 0);
         java.util.Arrays.fill(no, 0);
         java.util.Arrays.fill(memory, null);
      }
   }

   boolean same(Policy var1) {
      return this.tier == var1.tier
         && this.match == var1.match
         && this.bypass == var1.bypass
         && this.delay == var1.delay
         && this.handy == var1.handy
         && this.trace == var1.trace
         && this.defaults == var1.defaults
         && Arrays.equals(this.yes, var1.yes)
         && Arrays.equals(this.no, var1.no)
         && Arrays.equals((Object[])this.memory, (Object[])var1.memory);
   }

   public void from(Policy var1) {
      ByteBuf var2 = Unpooled.buffer();

      try {
         var1.write(var2);
         this.read(var2);
         this.version++;
      } finally {
         var2.release();
      }
   }

   public boolean allow(int var1, Policy.Action var2) {
      boolean var3 = var1 >= 0 && var1 < 96;
      return InteractionRules.allows(var2.bit(), this.defaults, var3 ? this.yes[var1] : 0, var3 ? this.no[var1] : 0);
   }

   boolean accepts(int var1, ItemStack var2, ItemStack var3, NeoFavoriteItemsConfig var4) {
      if (var3 == null || var3.func_190926_b()) {
         return false;
      } else if (!var2.func_190926_b()) {
         return var2.func_190916_E() < var2.func_77976_d() && ItemHandlerHelper.canItemStacksStack(var2, var3);
      } else {
         return var1 >= 0 && var1 < 41 && this.allow(var1, Policy.Action.MEMORY) && this.memory[var1] != null
            ? this.memory[var1].equals(this.identity(var3))
            : var4.general.allowItemsIntoLockedEmptySlots;
      }
   }

   String identity(ItemStack var1) {
      String var2 = String.valueOf(Item.field_150901_e.func_177774_c(var1.func_77973_b()));
      if (this.match < 2) {
         var2 = var2 + ":" + var1.func_77960_j();
      }

      if (this.match == 0) {
         NBTTagCompound var3 = var1.func_77955_b(new NBTTagCompound());
         var3.func_82580_o("Count");
         var2 = var2 + var3.toString();
      }

      return Hashing.sha256().hashString(var2, StandardCharsets.UTF_8).toString();
   }

   boolean block(NeoFavoriteItemsConfig var1, int var2, Slot var3, ClickType var4, int var5, ItemStack var6, boolean var7) {
      Policy.Action var8;
      switch (var4) {
         case THROW:
            var8 = var5 == 1 ? Policy.Action.THROW : Policy.Action.DROP;
            break;
         case SWAP:
            var8 = Policy.Action.SWAP;
            break;
         case PICKUP_ALL:
            var8 = Policy.Action.DOUBLE;
            break;
         case QUICK_MOVE:
            var8 = Policy.Action.SHIFT;
            break;
         case QUICK_CRAFT:
            var8 = Policy.Action.DRAG;
            break;
         case PICKUP:
            var8 = var5 == 1 ? Policy.Action.RIGHT : Policy.Action.LEFT;
            if (var3 != null && (var5 == 0 || var5 == 1) && var6 != null && !var6.func_190926_b()) {
               ItemStack var9 = var3.func_75211_c();
               if (!var9.func_190926_b() && ItemHandlerHelper.canItemStacksStack(var9, var6)) {
                  if (!this.allow(var2, Policy.Action.STACK)) {
                     return true;
                  }

                  if (var2 >= 0 && var2 < 41 && this.mode(var2, Policy.Action.STACK) == 0 && this.mode(var2, var8) == 2) {
                     return true;
                  }

                  return !var3.func_75214_a(var6) || var9.func_190916_E() >= Math.min(var9.func_77976_d(), var3.func_178170_b(var6));
               }

               if (var9.func_190926_b()
                  && this.mode(var2, var8) != 2
                  && (!var7 || !Rules.enforced(var1.lockBehavior, var8))
                  && this.accepts(var2, var9, var6, var1)
                  && var3.func_75214_a(var6)
                  && var3.func_178170_b(var6) > 0) {
                  return false;
               }
            }
            break;
         default:
            return var1.lockBehavior.preventClick;
      }

      return this.denies(var2, var8, Rules.enforced(var1.lockBehavior, var8), var7);
   }

   boolean denies(int var1, Policy.Action var2, boolean var3, boolean var4) {
      if (!COMMUNITY_FEATURES) {
         switch (var2) {
            case LEFT: case RIGHT: case DOUBLE: case DROP: case THROW:
            case SHIFT: case DRAG: case SWAP: case OFF:
               return var3;
            default:
               return !var2.initial;
         }
      }
      boolean var5 = var1 >= 0 && var1 < 41;
      return InteractionRules.decide(var2.bit(), this.defaults, var5 ? this.yes[var1] : 0, var5 ? this.no[var1] : 0, var3, var4).denied();
   }

   public static enum Action {
      LEFT("左键取放"),
      RIGHT("右键取放"),
      DOUBLE("双击收集"),
      DRAG("拖动"),
      SHIFT("快速转移"),
      SWAP("快捷换位"),
      OFF("副手交换"),
      DROP("单个丢弃"),
      THROW("整组丢弃"),
      STACK("手动同类叠加"),
      PICK("地面拾取同类", true),
      SORT("自动整理"),
      REFILL("自动补货"),
      EXTRACT("自动抽取"),
      PLACE("放置方块", true),
      FOOD("食用和饮用", true),
      USE("右键使用", true),
      ATTACK("攻击", true),
      BREAK("挖掘", true),
      CRAFT("配方填充取材"),
      RESERVED_20("", true),
      RESERVED_21("", true),
      RESERVED_22("", true),
      RESERVED_23("", true),
      RESERVED_24("", true),
      CONVERT("容器转换", true),
      MEMORY("耗尽后记忆"),
      BYPASS("临时绕过", true);

      public final String label;
      final boolean initial;

      private Action(String var3) {
         this(var3, false);
      }

      private Action(String var3, boolean var4) {
         this.label = var3;
         this.initial = var4;
      }

      public int bit() {
         return 1 << this.ordinal();
      }
   }
}
