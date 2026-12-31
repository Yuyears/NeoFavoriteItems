package mycraft.yuyears.neofavoriteitems.render;
import mycraft.yuyears.neofavoriteitems.Compat;

import java.util.Objects;

import mycraft.yuyears.neofavoriteitems.domain.LogicalSlotIndex;

/** Common slot geometry passed from platform screen adapters to render code. */
public final class SlotRenderTarget {
    private final LogicalSlotIndex logicalSlot;
    private final boolean hasItem;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    public SlotRenderTarget(
    LogicalSlotIndex logicalSlot,
    boolean hasItem,
    int x,
    int y,
    int width,
    int height
) {
        Objects.requireNonNull(logicalSlot, "logicalSlot");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Slot render target dimensions must be positive");
        }

        this.logicalSlot = logicalSlot;
        this.hasItem = hasItem;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    public LogicalSlotIndex logicalSlot(){ return logicalSlot; }
    public boolean hasItem(){ return hasItem; }
    public int x(){ return x; }
    public int y(){ return y; }
    public int width(){ return width; }
    public int height(){ return height; }
    @Override public int hashCode(){return java.util.Objects.hash(logicalSlot,hasItem,x,y,width,height);}
    @Override public boolean equals(Object o){if(!(o instanceof SlotRenderTarget))return false; SlotRenderTarget that=(SlotRenderTarget)o;return java.util.Objects.equals(logicalSlot,that.logicalSlot) && java.util.Objects.equals(hasItem,that.hasItem) && java.util.Objects.equals(x,that.x) && java.util.Objects.equals(y,that.y) && java.util.Objects.equals(width,that.width) && java.util.Objects.equals(height,that.height);}



    public static SlotRenderTarget standard(LogicalSlotIndex logicalSlot, boolean hasItem, int x, int y) {
        return new SlotRenderTarget(logicalSlot, hasItem, x, y, 16, 16);
    }
}
