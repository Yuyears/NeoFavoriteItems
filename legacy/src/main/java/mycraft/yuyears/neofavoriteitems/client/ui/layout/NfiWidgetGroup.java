package mycraft.yuyears.neofavoriteitems.client.ui.layout;
import mycraft.yuyears.neofavoriteitems.Compat;

import mycraft.yuyears.neofavoriteitems.client.ui.NfiWidget;

import java.util.ArrayList;
import java.util.List;

/** Positions widgets and nested groups without owning their rendering or input lifecycle. */
public final class NfiWidgetGroup {
    private final List<Child> children = new ArrayList<>();
    private int x;
    private int y;

    public NfiWidgetGroup(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        children.forEach(this::place);
    }

    public void addRelative(NfiWidget widget, int x, int y) {
        add(new Child(widget, null, x, y, true));
    }

    public void addAbsolute(NfiWidget widget, int x, int y) {
        add(new Child(widget, null, x, y, false));
    }

    public void addRelative(NfiWidgetGroup group, int x, int y) {
        requireChild(group);
        add(new Child(null, group, x, y, true));
    }

    public void addAbsolute(NfiWidgetGroup group, int x, int y) {
        requireChild(group);
        add(new Child(null, group, x, y, false));
    }

    public List<NfiWidget> widgets() {
        List<NfiWidget> result = new ArrayList<>();
        collectWidgets(result);
        return Compat.copy(result);
    }

    public void clear() { children.clear(); }

    private void add(Child child) {
        children.add(child);
        place(child);
    }

    private void place(Child child) {
        int childX = child.relative ? x + child.x : child.x;
        int childY = child.relative ? y + child.y : child.y;
        if (child.widget != null) {
            child.widget.setX(childX);
            child.widget.setY(childY);
        } else {
            child.group.setPosition(childX, childY);
        }
    }

    private void collectWidgets(List<NfiWidget> result) {
        for (Child child : children) {
            if (child.widget != null) {
                result.add(child.widget);
            } else {
                child.group.collectWidgets(result);
            }
        }
    }

    private void requireChild(NfiWidgetGroup group) {
        if (group == this) {
            throw new IllegalArgumentException("group cannot contain itself");
        }
    }

    private static final class Child {
        private final NfiWidget widget;
        private final NfiWidgetGroup group;
        private final int x;
        private final int y;
        private final boolean relative;
        public Child(NfiWidget widget, NfiWidgetGroup group, int x, int y, boolean relative) {
            this.widget = widget;
            this.group = group;
            this.x = x;
            this.y = y;
            this.relative = relative;
        }
        public NfiWidget widget(){ return widget; }
        public NfiWidgetGroup group(){ return group; }
        public int x(){ return x; }
        public int y(){ return y; }
        public boolean relative(){ return relative; }
        @Override public int hashCode(){return java.util.Objects.hash(widget,group,x,y,relative);}
        @Override public boolean equals(Object o){if(!(o instanceof Child))return false; Child that=(Child)o;return java.util.Objects.equals(widget,that.widget) && java.util.Objects.equals(group,that.group) && java.util.Objects.equals(x,that.x) && java.util.Objects.equals(y,that.y) && java.util.Objects.equals(relative,that.relative);}
}
}
