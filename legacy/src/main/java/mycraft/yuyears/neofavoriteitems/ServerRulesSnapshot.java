package mycraft.yuyears.neofavoriteitems;
import mycraft.yuyears.neofavoriteitems.Compat;

import io.netty.buffer.ByteBuf;

public final class ServerRulesSnapshot {
    private final boolean autoUnlockEmptySlots;
    private final boolean lockEmptySlots;
    private final boolean allowItemsIntoLockedEmptySlots;
    private final boolean preventClick;
    private final boolean preventDrop;
    private final boolean preventQuickMove;
    private final boolean preventShiftClick;
    private final boolean preventDrag;
    private final boolean preventSwap;
    private final boolean allowBypassWithKey;
    private final NeoFavoriteItemsConfig.SlotMoveBehavior moveBehavior;
    private final boolean preserveLockedSlotContents;
    private final boolean debugEnabled;
    private final boolean lockSplitStacks;
    public ServerRulesSnapshot(
    boolean autoUnlockEmptySlots,
    boolean lockEmptySlots,
    boolean allowItemsIntoLockedEmptySlots,
    boolean preventClick,
    boolean preventDrop,
    boolean preventQuickMove,
    boolean preventShiftClick,
    boolean preventDrag,
    boolean preventSwap,
    boolean allowBypassWithKey,
    NeoFavoriteItemsConfig.SlotMoveBehavior moveBehavior,
    boolean preserveLockedSlotContents,
    boolean debugEnabled,
    boolean lockSplitStacks
) {
        this.autoUnlockEmptySlots = autoUnlockEmptySlots;
        this.lockEmptySlots = lockEmptySlots;
        this.allowItemsIntoLockedEmptySlots = allowItemsIntoLockedEmptySlots;
        this.preventClick = preventClick;
        this.preventDrop = preventDrop;
        this.preventQuickMove = preventQuickMove;
        this.preventShiftClick = preventShiftClick;
        this.preventDrag = preventDrag;
        this.preventSwap = preventSwap;
        this.allowBypassWithKey = allowBypassWithKey;
        this.moveBehavior = moveBehavior;
        this.preserveLockedSlotContents = preserveLockedSlotContents;
        this.debugEnabled = debugEnabled;
        this.lockSplitStacks = lockSplitStacks;
    }
    public boolean autoUnlockEmptySlots(){ return autoUnlockEmptySlots; }
    public boolean lockEmptySlots(){ return lockEmptySlots; }
    public boolean allowItemsIntoLockedEmptySlots(){ return allowItemsIntoLockedEmptySlots; }
    public boolean preventClick(){ return preventClick; }
    public boolean preventDrop(){ return preventDrop; }
    public boolean preventQuickMove(){ return preventQuickMove; }
    public boolean preventShiftClick(){ return preventShiftClick; }
    public boolean preventDrag(){ return preventDrag; }
    public boolean preventSwap(){ return preventSwap; }
    public boolean allowBypassWithKey(){ return allowBypassWithKey; }
    public NeoFavoriteItemsConfig.SlotMoveBehavior moveBehavior(){ return moveBehavior; }
    public boolean preserveLockedSlotContents(){ return preserveLockedSlotContents; }
    public boolean lockSplitStacks(){ return lockSplitStacks; }
    public boolean debugEnabled(){ return debugEnabled; }
    @Override public int hashCode(){return java.util.Objects.hash(autoUnlockEmptySlots,lockEmptySlots,allowItemsIntoLockedEmptySlots,preventClick,preventDrop,preventQuickMove,preventShiftClick,preventDrag,preventSwap,allowBypassWithKey,moveBehavior,preserveLockedSlotContents,debugEnabled,lockSplitStacks);}
    @Override public boolean equals(Object o){if(!(o instanceof ServerRulesSnapshot))return false; ServerRulesSnapshot that=(ServerRulesSnapshot)o;return java.util.Objects.equals(autoUnlockEmptySlots,that.autoUnlockEmptySlots) && java.util.Objects.equals(lockEmptySlots,that.lockEmptySlots) && java.util.Objects.equals(allowItemsIntoLockedEmptySlots,that.allowItemsIntoLockedEmptySlots) && java.util.Objects.equals(preventClick,that.preventClick) && java.util.Objects.equals(preventDrop,that.preventDrop) && java.util.Objects.equals(preventQuickMove,that.preventQuickMove) && java.util.Objects.equals(preventShiftClick,that.preventShiftClick) && java.util.Objects.equals(preventDrag,that.preventDrag) && java.util.Objects.equals(preventSwap,that.preventSwap) && java.util.Objects.equals(allowBypassWithKey,that.allowBypassWithKey) && java.util.Objects.equals(moveBehavior,that.moveBehavior) && java.util.Objects.equals(preserveLockedSlotContents,that.preserveLockedSlotContents) && java.util.Objects.equals(debugEnabled,that.debugEnabled) && lockSplitStacks == that.lockSplitStacks;}

    public static ServerRulesSnapshot from(NeoFavoriteItemsConfig config) {
        return new ServerRulesSnapshot(
            config.general.autoUnlockEmptySlots,
            config.general.lockEmptySlots,
            config.general.allowItemsIntoLockedEmptySlots,
            config.lockBehavior.preventClick,
            config.lockBehavior.preventDrop,
            config.lockBehavior.preventQuickMove,
            config.lockBehavior.preventShiftClick,
            config.lockBehavior.preventDrag,
            config.lockBehavior.preventSwap,
            config.lockBehavior.allowBypassWithKey,
            config.slotBehavior.moveBehavior,
            config.deathBehavior.preserveLockedSlotContents,
            config.debug.enabled,
            config.slotBehavior.lockSplitStacks
        );
    }

    public void applyTo(NeoFavoriteItemsConfig config) {
        config.general.autoUnlockEmptySlots = autoUnlockEmptySlots;
        config.general.lockEmptySlots = lockEmptySlots;
        config.general.allowItemsIntoLockedEmptySlots = allowItemsIntoLockedEmptySlots;
        config.lockBehavior.preventClick = preventClick;
        config.lockBehavior.preventDrop = preventDrop;
        config.lockBehavior.preventQuickMove = preventQuickMove;
        config.lockBehavior.preventShiftClick = preventShiftClick;
        config.lockBehavior.preventDrag = preventDrag;
        config.lockBehavior.preventSwap = preventSwap;
        config.lockBehavior.allowBypassWithKey = allowBypassWithKey;
        config.slotBehavior.moveBehavior = moveBehavior;
        config.deathBehavior.preserveLockedSlotContents = preserveLockedSlotContents;
        config.debug.enabled = debugEnabled;
        config.slotBehavior.lockSplitStacks = lockSplitStacks;
    }

    public void write(ByteBuf buffer) {
        buffer.writeBoolean(autoUnlockEmptySlots);
        buffer.writeBoolean(lockEmptySlots);
        buffer.writeBoolean(allowItemsIntoLockedEmptySlots);
        buffer.writeBoolean(preventClick);
        buffer.writeBoolean(preventDrop);
        buffer.writeBoolean(preventQuickMove);
        buffer.writeBoolean(preventShiftClick);
        buffer.writeBoolean(preventDrag);
        buffer.writeBoolean(preventSwap);
        buffer.writeBoolean(allowBypassWithKey);
        // Keep the 13-byte snapshot so optional community capability fields stay aligned.
        int movement = moveBehavior == NeoFavoriteItemsConfig.SlotMoveBehavior.FOLLOW_ITEM ? 1 : 0;
        buffer.writeByte(movement | (lockSplitStacks ? 2 : 0));
        buffer.writeBoolean(preserveLockedSlotContents);
        buffer.writeBoolean(debugEnabled);
    }

    public static ServerRulesSnapshot read(ByteBuf buffer) {
        boolean autoUnlock = buffer.readBoolean();
        boolean lockEmpty = buffer.readBoolean();
        boolean allowInsert = buffer.readBoolean();
        boolean click = buffer.readBoolean();
        boolean drop = buffer.readBoolean();
        boolean quickMove = buffer.readBoolean();
        boolean shift = buffer.readBoolean();
        boolean drag = buffer.readBoolean();
        boolean swap = buffer.readBoolean();
        boolean bypass = buffer.readBoolean();
        int movement = buffer.readUnsignedByte();
        if (movement > 3) throw new IllegalArgumentException("Invalid slot movement flags");
        return new ServerRulesSnapshot(autoUnlock, lockEmpty, allowInsert, click, drop, quickMove,
            shift, drag, swap, bypass, (movement & 1) != 0 ? NeoFavoriteItemsConfig.SlotMoveBehavior.FOLLOW_ITEM
                : NeoFavoriteItemsConfig.SlotMoveBehavior.STAY_AT_POSITION,
            buffer.readBoolean(), buffer.readBoolean(), (movement & 2) != 0);
    }
}
