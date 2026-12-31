package mycraft.yuyears.neofavoriteitems.client.ui;
import mycraft.yuyears.neofavoriteitems.Compat;

import org.lwjgl.input.Keyboard;

/** Shared hit testing and focus for the scrolling panel, popups and their child controls. */
public abstract class NfiWidget {
    public boolean active = true, visible = true;
    private int x, y, width;
    private final int height;
    private boolean hovered, focused;
    private String message, tooltip;

    protected NfiWidget(int x, int y, int width, int height, String message) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.message = message;
    }

    public final void render(NfiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (!visible) return;
        hovered = isMouseOver(mouseX, mouseY);
        renderWidget(graphics, mouseX, mouseY, delta);
        if (hovered) {
            String help=tooltip();
            if (help!=null) graphics.tooltip(help);
        }
    }

    protected abstract void renderWidget(NfiGraphics graphics, int mouseX, int mouseY, float delta);

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public void setWidth(int width) { this.width = Math.max(1, width); }
    public void setPosition(int x, int y) { setX(x); setY(y); }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String tooltip() { return tooltip; }
    public void setTooltip(String tooltip) { this.tooltip = tooltip; }
    public void setFocused(boolean focused) { this.focused = focused; }
    public boolean isFocused() { return focused; }
    public boolean isHoveredOrFocused() { return hovered || focused; }
    public boolean isActive() { return visible && active; }

    public boolean isMouseOver(double mx, double my) {
        return visible && mx >= x && mx < x + width && my >= y && my < y + height;
    }

    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || !isActive() || !isMouseOver(mx, my)) return false;
        onClick(mx, my);
        return true;
    }

    public void onClick(double x, double y) {}
    public boolean mouseReleased(double x, double y, int button) { return button == 0; }
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) { return false; }

    public boolean keyTyped(char character, int key) {
        if (isActive() && (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER || key == Keyboard.KEY_SPACE)) {
            onClick(x + width / 2.0, y + height / 2.0);
            return true;
        }
        return false;
    }
}
