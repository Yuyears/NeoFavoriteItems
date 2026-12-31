package mycraft.yuyears.neofavoriteitems.client.ui.layout;
import mycraft.yuyears.neofavoriteitems.Compat;

import net.minecraft.client.gui.FontRenderer;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiWidget;

import java.util.List;
import java.util.IdentityHashMap;
import java.util.Map;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiUiRenderer;

public final class NfiConfigRow {
    private final String label;
    private final NfiWidgetGroup controls;
    private final NfiWidget primaryControl;
    private final List<NfiWidget> rowWidgets;
    private final Map<NfiWidget, Integer> baseWidths = new IdentityHashMap<>();
    private int widgetGap = 8;

    public NfiConfigRow(String label, NfiWidget control) {
        this.label = label;
        this.primaryControl = control;
        this.rowWidgets = java.util.Arrays.asList(control);
        this.controls = new NfiWidgetGroup(0, 0);
        this.controls.addRelative(control, 0, 0);
    }

    public NfiConfigRow(String label, NfiWidgetGroup controls) {
        this(label, controls, controls.widgets());
    }

    public NfiConfigRow(String label, NfiWidgetGroup controls,
                        List<NfiWidget> rowWidgets) {
        this.label = label;
        this.controls = controls;
        this.primaryControl = null;
        this.rowWidgets = Compat.copy(rowWidgets);
    }

    void resize(int controlWidth) {
        if (primaryControl != null) {
            primaryControl.setWidth(controlWidth);
        }
    }

    NfiWidgetGroup controls() {
        return controls;
    }

    List<NfiWidget> widgets() {
        // Use live group contents so composite rows restore every child after scrolling.
        if (primaryControl != null) return controls.widgets();
        return controls.widgets().isEmpty() ? rowWidgets : controls.widgets();
    }

    public void setWidgetGap(int gap) { widgetGap = Math.max(0, gap); }

    void fitIndentedWidth(int baseWidth, int depth) {
        int count = Math.max(1, rowWidgets.size());
        int reduction = Math.max(0, depth) * 12;
        int perWidget = reduction / count;
        for (NfiWidget widget : rowWidgets) {
            int original = baseWidths.computeIfAbsent(widget, ignored -> widget.getWidth());
            widget.setWidth(Math.max(1, original - perWidget));
        }
    }

    void compactWidgets(int x, int y) {
        int cursor = x;
        for (NfiWidget widget : rowWidgets) {
            widget.setX(cursor);
            widget.setY(y);
            cursor += widget.getWidth() + widgetGap;
        }
    }

    void renderLabel(NfiGraphics graphics, FontRenderer fontRenderer, int x, int y, int color) {
        int effectiveColor = rowWidgets.stream().anyMatch(widget -> widget.active) ? color : 0xFF808080;
        NfiUiRenderer.text(graphics, fontRenderer, label, x, y + 8, effectiveColor);
    }
}
