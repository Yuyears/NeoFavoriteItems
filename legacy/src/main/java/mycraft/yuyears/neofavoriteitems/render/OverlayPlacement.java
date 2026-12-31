package mycraft.yuyears.neofavoriteitems.render;
import mycraft.yuyears.neofavoriteitems.Compat;

public final class OverlayPlacement {
    private final Anchor anchor;
    private final float offsetX;
    private final float offsetY;
    private final float width;
    private final float height;
    private final float scale;
    private final float rotationDegrees;
    private final boolean allowOverflow;
    public OverlayPlacement(
    Anchor anchor,
    float offsetX,
    float offsetY,
    float width,
    float height,
    float scale,
    float rotationDegrees,
    boolean allowOverflow
) {
        if (anchor == null) {
            throw new NullPointerException("anchor");
        }
        if (!Float.isFinite(offsetX) || !Float.isFinite(offsetY)
            || !Float.isFinite(width) || !Float.isFinite(height) || !Float.isFinite(scale)
            || !Float.isFinite(rotationDegrees)
            || width <= 0.0f || height <= 0.0f || scale <= 0.0f) {
            throw new IllegalArgumentException("Overlay placement values must be finite and positive");
        }

        this.anchor = anchor;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.width = width;
        this.height = height;
        this.scale = scale;
        this.rotationDegrees = rotationDegrees;
        this.allowOverflow = allowOverflow;
    }
    public Anchor anchor(){ return anchor; }
    public float offsetX(){ return offsetX; }
    public float offsetY(){ return offsetY; }
    public float width(){ return width; }
    public float height(){ return height; }
    public float scale(){ return scale; }
    public float rotationDegrees(){ return rotationDegrees; }
    public boolean allowOverflow(){ return allowOverflow; }
    @Override public int hashCode(){return java.util.Objects.hash(anchor,offsetX,offsetY,width,height,scale,rotationDegrees,allowOverflow);}
    @Override public boolean equals(Object o){if(!(o instanceof OverlayPlacement))return false; OverlayPlacement that=(OverlayPlacement)o;return java.util.Objects.equals(anchor,that.anchor) && java.util.Objects.equals(offsetX,that.offsetX) && java.util.Objects.equals(offsetY,that.offsetY) && java.util.Objects.equals(width,that.width) && java.util.Objects.equals(height,that.height) && java.util.Objects.equals(scale,that.scale) && java.util.Objects.equals(rotationDegrees,that.rotationDegrees) && java.util.Objects.equals(allowOverflow,that.allowOverflow);}

    public static final float MAX_RENDER_SIZE = 64.0f;



    public OverlayPlacement(Anchor anchor, float offsetX, float offsetY, float width, float height,
                            float scale, boolean allowOverflow) {
        this(anchor, offsetX, offsetY, width, height, scale, 0.0f, allowOverflow);
    }

    public static OverlayPlacement slot() {
        return new OverlayPlacement(Anchor.SLOT_TOP_LEFT, 0.0f, 0.0f, 16.0f, 16.0f, 1.0f, 0.0f, false);
    }

    public Resolved resolve(SlotRenderTarget target) {
        float renderWidth = Math.min(width * scale, MAX_RENDER_SIZE);
        float renderHeight = Math.min(height * scale, MAX_RENDER_SIZE);
        if (!allowOverflow) {
            renderWidth = Math.min(renderWidth, target.width());
            renderHeight = Math.min(renderHeight, target.height());
        }
        int resolvedWidth = Math.max(1, Math.round(renderWidth));
        int resolvedHeight = Math.max(1, Math.round(renderHeight));
        float baseX = ((anchor == Anchor.SLOT_TOP_LEFT || anchor == Anchor.SLOT_CENTER_LEFT || anchor == Anchor.SLOT_BOTTOM_LEFT) ? (target.x()) :
            (anchor == Anchor.SLOT_CENTER || anchor == Anchor.SLOT_TOP_CENTER || anchor == Anchor.SLOT_BOTTOM_CENTER) ? (target.x() + (target.width() - resolvedWidth) / 2.0f) :
            target.x() + target.width() - resolvedWidth);
        float baseY = ((anchor == Anchor.SLOT_TOP_LEFT || anchor == Anchor.SLOT_TOP_CENTER || anchor == Anchor.SLOT_TOP_RIGHT) ? (target.y()) :
            (anchor == Anchor.SLOT_CENTER_LEFT || anchor == Anchor.SLOT_CENTER || anchor == Anchor.SLOT_CENTER_RIGHT) ? (target.y() + (target.height() - resolvedHeight) / 2.0f) :
            target.y() + target.height() - resolvedHeight);
        int resolvedX = Math.round(baseX + offsetX);
        int resolvedY = Math.round(baseY + offsetY);
        if (!allowOverflow) {
            resolvedX = Math.max(target.x(), Math.min(resolvedX, target.x() + target.width() - resolvedWidth));
            resolvedY = Math.max(target.y(), Math.min(resolvedY, target.y() + target.height() - resolvedHeight));
        }
        return new Resolved(resolvedX, resolvedY, resolvedWidth, resolvedHeight, rotationDegrees);
    }

    public enum Anchor {
        SLOT_TOP_LEFT,
        SLOT_TOP_CENTER,
        SLOT_TOP_RIGHT,
        SLOT_CENTER_LEFT,
        SLOT_CENTER,
        SLOT_CENTER_RIGHT,
        SLOT_BOTTOM_LEFT,
        SLOT_BOTTOM_CENTER,
        SLOT_BOTTOM_RIGHT
    }

    public static final class Resolved {
        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final float rotationDegrees;
        public Resolved(int x, int y, int width, int height, float rotationDegrees) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.rotationDegrees = rotationDegrees;
        }
        public int x(){ return x; }
        public int y(){ return y; }
        public int width(){ return width; }
        public int height(){ return height; }
        public float rotationDegrees(){ return rotationDegrees; }
        @Override public int hashCode(){return java.util.Objects.hash(x,y,width,height,rotationDegrees);}
        @Override public boolean equals(Object o){if(!(o instanceof Resolved))return false; Resolved that=(Resolved)o;return java.util.Objects.equals(x,that.x) && java.util.Objects.equals(y,that.y) && java.util.Objects.equals(width,that.width) && java.util.Objects.equals(height,that.height) && java.util.Objects.equals(rotationDegrees,that.rotationDegrees);}
}
}
