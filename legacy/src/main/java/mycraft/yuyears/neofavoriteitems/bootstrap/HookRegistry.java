package mycraft.yuyears.neofavoriteitems.bootstrap;

import static mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants.COMMUNITY_FEATURES;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

final class HookRegistry {
   private static final Map<String, HookAdapter> targets = new LinkedHashMap<>();

   private static void add(String var0, int var1, HookAdapter.Patch var2, String... var3) {
      if (!COMMUNITY_FEATURES && (var0.startsWith("baubles.") || var0.endsWith(".ItemHandyBag"))) return;
      HookAdapter var4 = new HookAdapter(var0, var1, var2, var3);
      if (targets.put(var0, var4) != null) {
         throw new IllegalStateException(var0);
      }
   }

   static HookAdapter get(String var0) {
      return targets.get(var0);
   }

   static Collection<HookAdapter> all() {
      return Collections.unmodifiableCollection(targets.values());
   }

   static {
      add("net.minecraft.entity.item.EntityItem", 1, (var0x, var1) -> CoreHooks.ground(var0x));
      add("net.minecraft.entity.player.InventoryPlayer", 10, (var0x, var1) -> CoreHooks.inventory(var0x));
      add("net.minecraft.inventory.Container", 2, (var0x, var1) -> CoreHooks.merge(var0x) || CoreHooks.collect(var0x), "nfi15$merge");
      add("net.minecraft.inventory.Slot", 4, CoreHooks::slot, "nfi20$slot");
      add("net.minecraftforge.items.SlotItemHandler", 2, (var0x, var1) -> CoreHooks.slotProbe(var0x));
      add("net.minecraft.item.ItemArmor", 1, (var0x, var1) -> CoreHooks.armor(var0x));
      add("net.minecraft.item.ItemElytra", 1, (var0x, var1) -> CoreHooks.armor(var0x));
      add("baubles.common.container.ContainerPlayerExpanded", 1, (var0x, var1) -> CoreHooks.equipTransfer(var0x), "nfi18$equip");
      add("baubles.common.items.ItemRing", 1, (var0x, var1) -> CoreHooks.equipConsumer(var0x));
      add("slimeknights.mantle.inventory.BaseContainer", 2, (var0x, var1) -> CoreHooks.splitMerge(var0x), "nfi18$splitMerge");
      add("net.minecraft.client.multiplayer.PlayerControllerMP", 2, CoreHooks::controller);
      add("net.minecraft.client.gui.inventory.GuiContainerCreative", 1, CoreHooks::gui);
      add("net.minecraft.network.NetHandlerPlayServer", 4, CoreHooks::packets);
      add("net.minecraftforge.items.wrapper.InvWrapper", 3, StorageHooks::wrapper);
      add("mezz.jei.transfer.BasicRecipeTransferHandler", 1, RecipeHooks::client);
      add("mezz.jei.transfer.PlayerRecipeTransferHandler", 1, RecipeHooks::client);
      add("ae2.container.me.items.ContainerCraftingTerm", 1, RecipeHooks::terminal);
      add("ae2.integration.modules.hei.CraftingRecipeTransferHandler", 2, RecipeHooks::terminal);
      add("ae2.core.network.serverbound.FillCraftingGridFromRecipePacket", 3, RecipeHooks::terminal);
      add("ae2.integration.modules.hei.StandardRecipeTransferHandler", 2, (var0x, var1) -> RecipeHooks.availability(var0x, var1) || RecipeHooks.partial(var0x));
      add("ae2.integration.modules.itemlists.transfer.RecipeTransferSources", 1, RecipeHooks::playerSource);
      add("mezz.jei.transfer.BasicRecipeTransferHandlerServer", 1, RecipeHooks::server);
      add("ae2.util.inv.PlayerInternalInventory", 1, StorageHooks::playerView);
      add("ae2.api.inventories.InternalInventory", 2, StorageHooks::wrapper);
      add("ae2.container.AEBaseContainer", 2, (var0x, var1) -> StorageHooks.supergiant(var0x), "nfi151$region", "nfi152$destinations");
      add("ae2.client.gui.AEBaseGui", 1, CoreHooks::gui);
      add("appeng.container.AEBaseContainer", 1, StorageHooks::uel, "nfi151$region");
      add("appeng.client.gui.AEBaseGui", 1, CoreHooks::gui);
      add("net.blay09.mods.farmingforblockheads.container.ContainerMarket", 1, StorageHooks::market);
      add("forestry.storage.PickupHandlerStorage", 1, (var0x, var1) -> StorageHooks.forestry(var0x));
      add("fi.dy.masa.enderutilities.inventory.container.base.ContainerEnderUtilities", 1, (var0x, var1) -> StorageHooks.euMerge(var0x), "nfi151$merge");
      add("fi.dy.masa.enderutilities.item.ItemHandyBag", 1, StorageHooks::bag, "nfi151$handy");
      add("fi.dy.masa.enderutilities.gui.client.base.GuiEnderUtilities", 1, CoreHooks::gui);
      String var0 = "com.cleanroommc.bogosorter.";
      add(var0 + "ShortcutHandler", 3, (var0x, var1) -> BogoHooks.shortcut(var0x));
      add(var0 + "common.HotbarSwap", 1, (var0x, var1) -> BogoHooks.extraHud(var0x));
      add(var0 + "common.network.NetworkHandler", 1, BogoHooks::network);
      add(var0 + "common.network.CHotbarSwap", 1, BogoHooks::bogoHotbarSwap);
      add(var0 + "common.refill.RefillHandler", 1, BogoHooks::bogo);
      add(var0 + "common.sort.SortHandler", 1, BogoHooks::bogo);
      add("yalter.mousetweaks.Main", 2, SorterHooks::mouse);
      add("vazkii.quark.base.handler.SortingHandler", 1, (var0x, var1) -> SorterHooks.quarkRange(var0x));
      add("vazkii.quark.base.handler.DropoffHandler$Dropoff", 1, SorterHooks::quarkDropoff);
      add("vazkii.quark.management.feature.FToSwitchItems", 1, (var0x, var1) -> SorterHooks.quarkSwap(var0x, true));
      add("vazkii.quark.base.network.message.MessageChangeHotbar", 1, (var0x, var1) -> SorterHooks.quarkSwap(var0x, false));
      add("invtweaks.InvTweaksHandlerSorting", 1, SorterHooks::sort);
      add("invtweaks.container.DirectContainerManager", 3, SorterHooks::invTweaks);
      add("invtweaks.container.MirroredContainerManager", 3, SorterHooks::invTweaks);
   }
}
