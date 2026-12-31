package mycraft.yuyears.neofavoriteitems.client.ui.layout;
import mycraft.yuyears.neofavoriteitems.Compat;

import java.util.List;

/** Leaf node wrapping existing config row; keeps widget implementation out of tree layout. */
public final class NfiConfigRowNode implements NfiConfigNode {
    private final String stableKey;
    private final NfiConfigRow row;
    private final int depth;
    public NfiConfigRowNode(String stableKey, NfiConfigRow row, int depth) {
        if (stableKey == null || row == null) throw new NullPointerException("row node fields");
        depth = Math.max(0, depth);

        this.stableKey = stableKey;
        this.row = row;
        this.depth = depth;
    }
    public String stableKey(){ return stableKey; }
    public NfiConfigRow row(){ return row; }
    public int depth(){ return depth; }
    @Override public int hashCode(){return java.util.Objects.hash(stableKey,row,depth);}
    @Override public boolean equals(Object o){if(!(o instanceof NfiConfigRowNode))return false; NfiConfigRowNode that=(NfiConfigRowNode)o;return java.util.Objects.equals(stableKey,that.stableKey) && java.util.Objects.equals(row,that.row) && java.util.Objects.equals(depth,that.depth);}



    @Override public List<NfiConfigNode> children() { return java.util.Arrays.asList(); }
    @Override public int headerHeight() { return 0; }
    @Override public int contentHeight() { return NfiConfigPanel.ROW_HEIGHT; }
    @Override public boolean expanded() { return true; }
}
