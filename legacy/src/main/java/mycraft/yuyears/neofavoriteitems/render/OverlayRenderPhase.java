package mycraft.yuyears.neofavoriteitems.render;
import mycraft.yuyears.neofavoriteitems.Compat;

public enum OverlayRenderPhase {
    BELOW_ITEM,
    ABOVE_ITEM,
    ALL;

    public boolean includes(int zIndex) {
        return ((this == OverlayRenderPhase.BELOW_ITEM) ? (zIndex == OverlayZIndex.BELOW_ITEM) :
            (this == OverlayRenderPhase.ABOVE_ITEM) ? (zIndex >= OverlayZIndex.ABOVE_ITEM) :
            zIndex != OverlayZIndex.ITEM);
    }
}
