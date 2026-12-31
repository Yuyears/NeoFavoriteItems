package mycraft.yuyears.neofavoriteitems.render.pipeline;
import mycraft.yuyears.neofavoriteitems.Compat;

import mycraft.yuyears.neofavoriteitems.render.OverlayLayerType;
import mycraft.yuyears.neofavoriteitems.render.OverlayColorMode;
import net.minecraft.util.ResourceLocation;

public final class OverlayDrawCommand {
    private final OverlayLayerType type;
    private final int zIndex;
    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private final float rotationDegrees;
    private final ResourceLocation texture;
    private final int color;
    private final float opacity;
    private final OverlayColorMode colorMode;
    private final boolean clipToSlot;
    private final int clipX;
    private final int clipY;
    private final int clipWidth;
    private final int clipHeight;
    public OverlayDrawCommand(
    OverlayLayerType type,
    int zIndex,
    int x,
    int y,
    int width,
    int height,
    float rotationDegrees,
    ResourceLocation texture,
    int color,
    float opacity,
    OverlayColorMode colorMode,
    boolean clipToSlot,
    int clipX,
    int clipY,
    int clipWidth,
    int clipHeight
) {
        this.type = type;
        this.zIndex = zIndex;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.rotationDegrees = rotationDegrees;
        this.texture = texture;
        this.color = color;
        this.opacity = opacity;
        this.colorMode = colorMode;
        this.clipToSlot = clipToSlot;
        this.clipX = clipX;
        this.clipY = clipY;
        this.clipWidth = clipWidth;
        this.clipHeight = clipHeight;
    }
    public OverlayLayerType type(){ return type; }
    public int zIndex(){ return zIndex; }
    public int x(){ return x; }
    public int y(){ return y; }
    public int width(){ return width; }
    public int height(){ return height; }
    public float rotationDegrees(){ return rotationDegrees; }
    public ResourceLocation texture(){ return texture; }
    public int color(){ return color; }
    public float opacity(){ return opacity; }
    public OverlayColorMode colorMode(){ return colorMode; }
    public boolean clipToSlot(){ return clipToSlot; }
    public int clipX(){ return clipX; }
    public int clipY(){ return clipY; }
    public int clipWidth(){ return clipWidth; }
    public int clipHeight(){ return clipHeight; }
    @Override public int hashCode(){return java.util.Objects.hash(type,zIndex,x,y,width,height,rotationDegrees,texture,color,opacity,colorMode,clipToSlot,clipX,clipY,clipWidth,clipHeight);}
    @Override public boolean equals(Object o){if(!(o instanceof OverlayDrawCommand))return false; OverlayDrawCommand that=(OverlayDrawCommand)o;return java.util.Objects.equals(type,that.type) && java.util.Objects.equals(zIndex,that.zIndex) && java.util.Objects.equals(x,that.x) && java.util.Objects.equals(y,that.y) && java.util.Objects.equals(width,that.width) && java.util.Objects.equals(height,that.height) && java.util.Objects.equals(rotationDegrees,that.rotationDegrees) && java.util.Objects.equals(texture,that.texture) && java.util.Objects.equals(color,that.color) && java.util.Objects.equals(opacity,that.opacity) && java.util.Objects.equals(colorMode,that.colorMode) && java.util.Objects.equals(clipToSlot,that.clipToSlot) && java.util.Objects.equals(clipX,that.clipX) && java.util.Objects.equals(clipY,that.clipY) && java.util.Objects.equals(clipWidth,that.clipWidth) && java.util.Objects.equals(clipHeight,that.clipHeight);}
}
