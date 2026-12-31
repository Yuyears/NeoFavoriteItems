package mycraft.yuyears.neofavoriteitems.client;

import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.ServerRulesSnapshot;

final class ServerRulesDraft {
   boolean autoUnlockEmptySlots;
   boolean lockEmptySlots;
   boolean allowItemsIntoLockedEmptySlots;
   boolean preventClick;
   boolean preventDrop;
   boolean preventQuickMove;
   boolean preventShiftClick;
   boolean preventDrag;
   boolean preventSwap;
   boolean allowBypassWithKey;
   NeoFavoriteItemsConfig.SlotMoveBehavior moveBehavior;
   boolean preserveLockedSlotContents;
   boolean debugEnabled;
   boolean lockSplitStacks;

   static ServerRulesDraft from(ServerRulesSnapshot var0) {
      ServerRulesDraft var1 = new ServerRulesDraft();
      var1.autoUnlockEmptySlots = var0.autoUnlockEmptySlots();
      var1.lockEmptySlots = var0.lockEmptySlots();
      var1.allowItemsIntoLockedEmptySlots = var0.allowItemsIntoLockedEmptySlots();
      var1.preventClick = var0.preventClick();
      var1.preventDrop = var0.preventDrop();
      var1.preventQuickMove = var0.preventQuickMove();
      var1.preventShiftClick = var0.preventShiftClick();
      var1.preventDrag = var0.preventDrag();
      var1.preventSwap = var0.preventSwap();
      var1.allowBypassWithKey = var0.allowBypassWithKey();
      var1.moveBehavior = var0.moveBehavior();
      var1.preserveLockedSlotContents = var0.preserveLockedSlotContents();
      var1.debugEnabled = var0.debugEnabled();
      var1.lockSplitStacks = var0.lockSplitStacks();
      return var1;
   }

   ServerRulesSnapshot toSnapshot() {
      return new ServerRulesSnapshot(
         this.autoUnlockEmptySlots,
         this.lockEmptySlots,
         this.allowItemsIntoLockedEmptySlots,
         this.preventClick,
         this.preventDrop,
         this.preventQuickMove,
         this.preventShiftClick,
         this.preventDrag,
         this.preventSwap,
         this.allowBypassWithKey,
         this.moveBehavior,
         this.preserveLockedSlotContents,
         this.debugEnabled,
         this.lockSplitStacks
      );
   }
}
