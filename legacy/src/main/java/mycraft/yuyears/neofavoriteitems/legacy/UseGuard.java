package mycraft.yuyears.neofavoriteitems.legacy;

import java.util.Arrays;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.EntityEquipmentSlot.Type;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Start;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.items.IItemHandler;

public final class UseGuard {
   public static boolean extract(Object var0, int var1) {
      InventoryPlayer var2 = InventoryOperation.owner(var0);
      Policy var3 = InventoryHooks.policy(var2, var1);
      return RecipeGuard.recipeView(var0)
         ? var3 != null && !var3.allow(var1, Policy.Action.CRAFT)
         : var3 != null && InventoryOperation.blockExtract(var2, var1, var3);
   }

   public static boolean insert(Object var0, int var1, ItemStack var2) {
      return insert(var0, var1, var2, false);
   }

   public static boolean insert(Object var0, int var1, ItemStack var2, boolean var3) {
      InventoryPlayer var4 = InventoryOperation.owner(var0);
      Policy var5 = InventoryHooks.policy(var4, var1);
      if (SlotProbe.allowsSimulation(var4, var1, var2, var3)) {
         return false;
      } else {
         return RecipeGuard.recipeView(var0)
            ? var5 != null && !var5.allow(var1, Policy.Action.CRAFT)
            : var5 != null && InventoryOperation.blockInsert(var4, var1, var2, var5);
      }
   }

   public static boolean write(Object var0, int var1, ItemStack var2) {
      InventoryPlayer var3 = InventoryOperation.owner(var0);
      int var4 = SlotProbe.write(var3, var1, var2);
      if (var4 != 0) {
         return var4 > 0;
      } else if (!RecipeGuard.recipeView(var0)) {
         return InventoryOperation.blockWrite(InventoryOperation.owner(var0), var1, var2);
      } else {
         Policy var5 = InventoryHooks.policy(InventoryOperation.owner(var0), var1);
         return var5 != null && !var5.allow(var1, Policy.Action.CRAFT);
      }
   }

   public static boolean rejectExplicit(InventoryPlayer var0, int var1, ItemStack var2) {
      return var1 >= 0 && var1 < 41 && !InventoryHooks.accepts(var0, var1, var2, true);
   }

   private static boolean denied(EntityPlayer var0, EnumHand var1, Policy.Action var2) {
      InventoryPlayer var3 = var0.field_71071_by;
      int var4 = var1 == EnumHand.OFF_HAND ? 40 : var3.field_70461_c;
      Policy var5 = InventoryHooks.policy(var3, var4);
      return var5 != null && !var5.allow(var4, var2);
   }

   @SubscribeEvent
   public void attack(AttackEntityEvent var1) {
      if (denied(var1.getEntityPlayer(), EnumHand.MAIN_HAND, Policy.Action.ATTACK)) {
         var1.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void mine(LeftClickBlock var1) {
      if (denied(var1.getEntityPlayer(), var1.getHand(), Policy.Action.BREAK)) {
         var1.setCanceled(true);
      }
   }

   private static boolean denyUse(PlayerInteractEvent var0) {
      ItemStack var1 = var0.getItemStack();
      EnumAction var2 = var1.func_77975_n();
      boolean var3 = var2 == EnumAction.DRINK;
      Policy.Action var4 = var2 != EnumAction.EAT && !var3
         ? (var1.func_77973_b() instanceof ItemBlock ? Policy.Action.PLACE : Policy.Action.USE)
         : Policy.Action.FOOD;
      return denied(var0.getEntityPlayer(), var0.getHand(), var4)
         || (var3 || var1.func_77973_b() instanceof ItemBucket) && denied(var0.getEntityPlayer(), var0.getHand(), Policy.Action.CONVERT);
   }

   @SubscribeEvent
   public void block(RightClickBlock var1) {
      if (denyUse(var1)) {
         var1.setUseItem(Result.DENY);
      }
   }

   public static int[] baubleTransfer(int[] var0, EntityPlayer var1, Container var2, int var3) {
      if (var0 != null && var3 >= 0 && var3 < var2.field_75151_b.size()) {
         IItemHandler var4 = PlayerSlots.baublesInventory(var1);
         if (var4 == null) {
            return var0;
         } else {
            ItemStack var5 = var2.func_75139_a(var3).func_75211_c();
            int[] var6 = new int[var0.length];
            int var7 = 0;

            for (int var11 : var0) {
               if (var11 >= 0 && var11 < var4.getSlots() && baubleCandidate(true, var4, var11, var5, var1)) {
                  var6[var7++] = var11;
               }
            }

            return var7 == var0.length ? var0 : Arrays.copyOf(var6, var7);
         }
      } else {
         return new int[0];
      }
   }

   public static boolean baubleCandidate(boolean var0, IItemHandler var1, int var2, ItemStack var3, EntityLivingBase var4) {
      return baubleCandidate(var0, var1, var2, var3, var4, null);
   }

   public static boolean baubleCandidate(boolean var0, IItemHandler var1, int var2, ItemStack var3, EntityLivingBase var4, EnumHand var5) {
      if (var0 && var4 instanceof EntityPlayer && var2 >= 0 && var2 < 65536 && var2 < var1.getSlots()) {
         EntityPlayer var6 = (EntityPlayer)var4;
         if (!PlayerSlots.baublesOwner(var1, var6)) {
            return var0;
         } else if (var5 != null && !EndpointPolicy.source(var6, var5)) {
            return false;
         } else {
            int var7 = AccessorySlots.bauble(var2);
            Policy.Action var8 = InventoryOperation.type(var6.field_71071_by) == ClickType.QUICK_MOVE ? Policy.Action.SHIFT : Policy.Action.RIGHT;
            return EndpointPolicy.equip(var6, var7, var1.getStackInSlot(var2), var3, var8);
         }
      } else {
         return var0;
      }
   }

   public static boolean armorEligible(boolean var0, EntityPlayer var1, EntityEquipmentSlot var2, EnumHand var3) {
      if (var0 && var2.func_188453_a() == Type.ARMOR) {
         int var4 = 36 + var2.func_188454_b();
         return EndpointPolicy.source(var1, var3) && EndpointPolicy.equip(var1, var4, ItemStack.field_190927_a, var1.func_184586_b(var3), Policy.Action.RIGHT);
      } else {
         return var0;
      }
   }

   public static void armorCommitted(EntityPlayer var0, EntityEquipmentSlot var1, EnumHand var2) {
      if (var1.func_188453_a() == Type.ARMOR && var0.func_184586_b(var2).func_190926_b() && !var0.func_184582_a(var1).func_190926_b()) {
         int var3 = var2 == EnumHand.OFF_HAND ? 40 : var0.field_71071_by.field_70461_c;
         if (EndpointPolicy.at(var0, var3) != null) {
            FavoriteMove.swapped(var0.field_71071_by, var3, 36 + var1.func_188454_b());
         }
      }
   }

   @SubscribeEvent
   public void use(RightClickItem var1) {
      if (denyUse(var1)) {
         var1.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void consume(Start var1) {
      if (var1.getEntityLiving() instanceof EntityPlayer) {
         EntityPlayer var2 = (EntityPlayer)var1.getEntityLiving();
         EnumHand var3 = var2.func_184592_cb() == var1.getItem() ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND;
         EnumAction var4 = var1.getItem().func_77975_n();
         if ((var4 == EnumAction.DRINK || var4 == EnumAction.EAT) && denied(var2, var3, Policy.Action.FOOD)
            || var4 == EnumAction.DRINK && denied(var2, var3, Policy.Action.CONVERT)) {
            var1.setCanceled(true);
         }
      }
   }
}
