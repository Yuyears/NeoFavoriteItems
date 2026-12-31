package mycraft.yuyears.neofavoriteitems.render;
import mycraft.yuyears.neofavoriteitems.Compat;

public final class OverlayLayer {
    private final OverlayLayerType type;
    private final int zIndex;
    private final OverlayPlacement placement;
    private final OverlayMaterial material;
    private final boolean enabled;
    private final boolean clipToSlot;
    public OverlayLayer(
    OverlayLayerType type,
    int zIndex,
    OverlayPlacement placement,
    OverlayMaterial material,
    boolean enabled,
    boolean clipToSlot
) {
        if (type == null || placement == null || material == null) {
            throw new NullPointerException("Overlay layer fields must not be null");
        }

        this.type = type;
        this.zIndex = zIndex;
        this.placement = placement;
        this.material = material;
        this.enabled = enabled;
        this.clipToSlot = clipToSlot;
    }
    public OverlayLayerType type(){ return type; }
    public int zIndex(){ return zIndex; }
    public OverlayPlacement placement(){ return placement; }
    public OverlayMaterial material(){ return material; }
    public boolean enabled(){ return enabled; }
    public boolean clipToSlot(){ return clipToSlot; }
    @Override public int hashCode(){return java.util.Objects.hash(type,zIndex,placement,material,enabled,clipToSlot);}
    @Override public boolean equals(Object o){if(!(o instanceof OverlayLayer))return false; OverlayLayer that=(OverlayLayer)o;return java.util.Objects.equals(type,that.type) && java.util.Objects.equals(zIndex,that.zIndex) && java.util.Objects.equals(placement,that.placement) && java.util.Objects.equals(material,that.material) && java.util.Objects.equals(enabled,that.enabled) && java.util.Objects.equals(clipToSlot,that.clipToSlot);}


}
