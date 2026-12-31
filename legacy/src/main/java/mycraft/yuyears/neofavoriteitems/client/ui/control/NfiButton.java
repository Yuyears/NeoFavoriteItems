package mycraft.yuyears.neofavoriteitems.client.ui.control;
import mycraft.yuyears.neofavoriteitems.Compat;

import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiWidget;

import mycraft.yuyears.neofavoriteitems.client.ui.NfiCanvas;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiCanvases;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiUiRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

public final class NfiButton extends NfiWidget {
    private static final int DROPDOWN_TRIGGER_WIDTH = 24;
    @FunctionalInterface
    public interface OnPress { void onPress(NfiButton button); }

    private final OnPress action;
    private OnPress reverse;
    void setReverse(OnPress reverse) { this.reverse = reverse; }
    @Override public String tooltip() {
        String help = super.tooltip();
        if (reverse == null || !active || help == null) return help;
        return help + "\n§7左键下一项   右键上一项";
    }
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button != 1 || reverse == null) return super.mouseClicked(x,y,button);
        if (!isActive() || !isMouseOver(x,y)) return false;
        press(reverse);
        return true;
    }
    private boolean selected;
    private boolean dropdown;
    private boolean primaryTab;
    private boolean segmentedTab;
    private boolean firstSegment;
    private boolean lastSegment;
    private int tabGroupWidth;
    private ResourceLocation icon;
    private NfiCanvas canvas;
    private int contentRightInset;
    private boolean embeddedDropdownTrigger;
    private boolean silent;
    private boolean sectionHeader;
    private boolean plain;

    public NfiButton(int x, int y, int width, int height, String message, OnPress onPress) {
        super(x, y, width, height, message);
        action = onPress;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public void setDropdown(boolean dropdown) {
        this.dropdown = dropdown;
    }

    public void setIcon(ResourceLocation icon) { this.icon = icon; }
    public void setCanvas(NfiCanvas canvas) { this.canvas = canvas; }
    public void setContentRightInset(int inset) { contentRightInset = Math.max(0, inset); }
    public void setEmbeddedDropdownTrigger(boolean embedded) { embeddedDropdownTrigger = embedded; }
    public void setSilent(boolean silent) { this.silent = silent; }
    public void setSectionHeader(boolean value) { sectionHeader = value; }
    public void setPlain(boolean value) { plain = value; }

    @Override
    public void onClick(double x, double y) {
        press(action);
    }
    private void press(OnPress operation) {
        if (!silent) Minecraft.func_71410_x().func_147118_V().func_147682_a(
            net.minecraft.client.audio.PositionedSoundRecord.func_184371_a(net.minecraft.init.SoundEvents.field_187909_gi, 1));
        operation.onPress(this);
    }

    public void setPrimaryTab(boolean primaryTab, boolean first, boolean last, int groupWidth) {
        this.primaryTab = primaryTab;
        this.firstSegment = first;
        this.lastSegment = last;
        this.tabGroupWidth = groupWidth;
    }

    public void setSegmentedTab(boolean segmentedTab, boolean firstSegment, boolean lastSegment, int groupWidth) {
        this.segmentedTab = segmentedTab;
        this.firstSegment = firstSegment;
        this.lastSegment = lastSegment;
        this.tabGroupWidth = groupWidth;
    }

    @Override
    protected void renderWidget(NfiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (plain) {
            NfiUiRenderer.centeredText(graphics, Minecraft.func_71410_x().field_71466_p, getMessage(),
                getX() + getWidth() / 2,
                getY() + (getHeight() - Minecraft.func_71410_x().field_71466_p.field_78288_b) / 2 + 1,
                NfiUiRenderer.controlTextColor(active || isHoveredOrFocused()));
            return;
        } else if (sectionHeader) {
            NfiUiRenderer.sectionHeader(graphics, Minecraft.func_71410_x().field_71466_p, getMessage(),
                getX(), getY(), getWidth(), getHeight(), isHoveredOrFocused(), active);
            return;
        } else if (embeddedDropdownTrigger) {
            NfiUiRenderer.dropdownTrigger(graphics, getX(), getY(), getWidth(), getHeight(),
                isHoveredOrFocused(), active);
            if (canvas == null) {
                NfiCanvases.DROPDOWN.render(graphics, getX(), getY(), getWidth(), getHeight(),
                    NfiUiRenderer.controlTextColor(active));
            } else {
                canvas.render(graphics, getX() + 2, getY() + 2, getWidth() - 4, getHeight() - 4,
                    NfiUiRenderer.controlTextColor(active));
            }
            return;
        } else if (primaryTab) {
            NfiUiRenderer.primaryTab(graphics, getX(), getY(), getWidth(), getHeight(),
                isHoveredOrFocused(), active, selected, firstSegment, lastSegment, tabGroupWidth);
        } else if (segmentedTab) {
            NfiUiRenderer.segmentedTab(graphics, getX(), getY(), getWidth(), getHeight(),
                isHoveredOrFocused(), active, selected, firstSegment, lastSegment, tabGroupWidth);
        } else if (dropdown) {
            boolean triggerHovered = active && mouseX >= getX() + getWidth() - DROPDOWN_TRIGGER_WIDTH
                && mouseX < getX() + getWidth() && mouseY >= getY() && mouseY < getY() + getHeight();
            NfiUiRenderer.control(graphics, getX(), getY(), getWidth(), getHeight(),
                isHoveredOrFocused() && !triggerHovered, active, selected);
            NfiUiRenderer.dropdownTrigger(graphics, getX() + getWidth() - DROPDOWN_TRIGGER_WIDTH,
                getY(), DROPDOWN_TRIGGER_WIDTH, getHeight(), triggerHovered, active);
        } else {
            NfiUiRenderer.control(graphics, getX(), getY(), getWidth(), getHeight(),
                isHoveredOrFocused(), active, selected);
        }
        net.minecraft.client.gui.FontRenderer fontRenderer = Minecraft.func_71410_x().field_71466_p;
        int textRight = getX() + getWidth() - Math.max(dropdown ? DROPDOWN_TRIGGER_WIDTH : 0, contentRightInset);
        graphics.enableScissor(getX() + 2, getY(), textRight - 2, getY() + getHeight());
        int contentColor = NfiUiRenderer.controlTextColor(active || selected);
        if (canvas == null) {
            NfiUiRenderer.centeredText(graphics, fontRenderer, getMessage(), (getX() + textRight) / 2,
                getY() + (getHeight() - fontRenderer.field_78288_b) / 2 + 1, contentColor);
        } else {
            canvas.render(graphics, getX() + 2, getY() + 2,
                Math.max(1, textRight - getX() - 4), getHeight() - 4, contentColor);
        }
        graphics.disableScissor();
        if (icon != null) graphics.blit(icon, getX() + (getWidth() - 16) / 2, getY() + 2, 0, 0, 16, 16, 16, 16);
        if (dropdown) {
            NfiCanvases.DROPDOWN.render(graphics, getX() + getWidth() - DROPDOWN_TRIGGER_WIDTH,
                getY(), DROPDOWN_TRIGGER_WIDTH, getHeight(), NfiUiRenderer.controlTextColor(active));
        }
    }
}
