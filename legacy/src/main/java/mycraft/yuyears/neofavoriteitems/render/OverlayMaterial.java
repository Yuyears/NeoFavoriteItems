package mycraft.yuyears.neofavoriteitems.render;
import mycraft.yuyears.neofavoriteitems.Compat;

import net.minecraft.util.ResourceLocation;

public final class OverlayMaterial {
    private final ResourceLocation texture;
    private final int color;
    private final float opacity;
    private final OverlayColorMode colorMode;
    public OverlayMaterial(
    ResourceLocation texture,
    int color,
    float opacity,
    OverlayColorMode colorMode
) {
        if (!Float.isFinite(opacity)) {
            throw new IllegalArgumentException("Overlay opacity must be finite");
        }
        opacity = Math.max(0.0f, Math.min(1.0f, opacity));
        if (colorMode == null) {
            throw new NullPointerException("colorMode");
        }

        this.texture = texture;
        this.color = color;
        this.opacity = opacity;
        this.colorMode = colorMode;
    }
    public ResourceLocation texture(){ return texture; }
    public int color(){ return color; }
    public float opacity(){ return opacity; }
    public OverlayColorMode colorMode(){ return colorMode; }
    @Override public int hashCode(){return java.util.Objects.hash(texture,color,opacity,colorMode);}
    @Override public boolean equals(Object o){if(!(o instanceof OverlayMaterial))return false; OverlayMaterial that=(OverlayMaterial)o;return java.util.Objects.equals(texture,that.texture) && java.util.Objects.equals(color,that.color) && java.util.Objects.equals(opacity,that.opacity) && java.util.Objects.equals(colorMode,that.colorMode);}


}
