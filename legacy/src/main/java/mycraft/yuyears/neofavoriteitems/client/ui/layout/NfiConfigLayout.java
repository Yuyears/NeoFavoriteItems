package mycraft.yuyears.neofavoriteitems.client.ui.layout;
import mycraft.yuyears.neofavoriteitems.Compat;

import java.util.ArrayList;
import java.util.List;

/** Single recursive layout pass source for viewport and hit-test rectangles. */
public final class NfiConfigLayout {
    public static final class Entry {
        private final NfiConfigNode node;
        private final int y;
        private final int height;
        private final boolean structuralVisible;
        private final boolean viewportVisible;
        public Entry(NfiConfigNode node, int y, int height,
                        boolean structuralVisible, boolean viewportVisible) {
            this.node = node;
            this.y = y;
            this.height = height;
            this.structuralVisible = structuralVisible;
            this.viewportVisible = viewportVisible;
        }
        public NfiConfigNode node(){ return node; }
        public int y(){ return y; }
        public int height(){ return height; }
        public boolean structuralVisible(){ return structuralVisible; }
        public boolean viewportVisible(){ return viewportVisible; }
        @Override public int hashCode(){return java.util.Objects.hash(node,y,height,structuralVisible,viewportVisible);}
        @Override public boolean equals(Object o){if(!(o instanceof Entry))return false; Entry that=(Entry)o;return java.util.Objects.equals(node,that.node) && java.util.Objects.equals(y,that.y) && java.util.Objects.equals(height,that.height) && java.util.Objects.equals(structuralVisible,that.structuralVisible) && java.util.Objects.equals(viewportVisible,that.viewportVisible);}

        public boolean visible() { return structuralVisible && viewportVisible; }
    }

    private NfiConfigLayout() {}

    public static List<Entry> layout(List<NfiConfigNode> roots, int viewportTop, int viewportBottom, int scrollOffset) {
        List<Entry> entries = new ArrayList<>();
        int y = viewportTop - scrollOffset;
        for (NfiConfigNode root : roots) y = append(root, y, viewportTop, viewportBottom, entries, true);
        return Compat.copy(entries);
    }

    private static int append(NfiConfigNode node, int y, int top, int bottom, List<Entry> entries, boolean parentVisible) {
        int height = node.contentHeight();
        int visibleHeight = node instanceof NfiConfigSection ? node.headerHeight() : height;
        boolean visible = y >= top && y + visibleHeight <= bottom;
        boolean structuralVisible = parentVisible;
        entries.add(new Entry(node, y, height, structuralVisible, visible));
        int next = y + node.headerHeight();
        if (node.expanded()) {
            // Viewport clipping is local to each entry. A parent leaving the viewport must
            // not hide children that are still visible; collapsed parents are not traversed.
            for (NfiConfigNode child : node.children()) next = append(child, next, top, bottom, entries, structuralVisible);
        }
        return y + height;
    }
}
