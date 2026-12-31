package mycraft.yuyears.neofavoriteitems.client.ui.control;
import mycraft.yuyears.neofavoriteitems.Compat;

import java.util.function.Consumer;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiCanvas;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiUiRenderer;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;

/** Let vanilla own selection, clipboard, IME characters and horizontal scrolling. */
public final class NfiEditBox extends NfiWidget {
    private int boxWidth; private GuiTextField field; private boolean editable=true;
    private final FontRenderer font;
    private Consumer<String> responder;
    private NfiCanvas leading;
    private int inset;

    public NfiEditBox(FontRenderer font, int x, int y, int width, int height, String hint) {
        super(x, y, width, height, hint);
        this.font = font == null ? Minecraft.func_71410_x().field_71466_p : font;
        field = new GuiTextField(0, this.font, x, y, width, height);
        field.func_146185_a(false);
        field.func_146203_f(256);
    }

    public String getValue() { return field.func_146179_b(); }
    public void setEditable(boolean value) { field.func_146184_c(editable=value); }
    public void setResponder(Consumer<String> responder) { this.responder = responder; }

    public void setValue(String value) {
        if (field.func_146179_b().equals(value)) return;
        layout();
        field.func_146180_a(value);
        if (responder != null) responder.accept(field.func_146179_b());
    }

    public void setLeadingCanvas(NfiCanvas canvas, int width) {
        leading = canvas;
        inset = canvas == null ? 0 : Math.max(1, width);
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        field.func_146195_b(focused);
    }

    private void layout() {
        field.field_146209_f = getX() + 4 + inset;
        field.field_146210_g = getY() + (getHeight() - font.field_78288_b) / 2 + 1;
        int width = Math.max(1, getWidth() - 8 - inset);
        if (width != boxWidth) {
            boxWidth = width;
            GuiTextField old=field;
            field=new GuiTextField(0,font,old.field_146209_f,old.field_146210_g,width,getHeight());
            field.func_146185_a(false);field.func_146203_f(256);field.func_146184_c(editable);
            field.func_146180_a(old.func_146179_b());field.func_146195_b(old.func_146206_l());
            field.func_146199_i(field.func_146186_n());
        }
    }

    @Override
    public void onClick(double x, double y) {
        setFocused(true);
        layout();
        field.func_146192_a(Compat.clamp((int) x, field.field_146209_f, field.field_146209_f + boxWidth - 1), field.field_146210_g, 0);
    }

    @Override
    public boolean keyTyped(char character, int key) {
        String before = field.func_146179_b();
        boolean handled = field.func_146201_a(character, key);
        if (responder != null && !before.equals(field.func_146179_b())) responder.accept(field.func_146179_b());
        return handled;
    }

    @Override
    public void renderWidget(NfiGraphics graphics, int mouseX, int mouseY, float delta) {
        layout();
        int color = NfiUiRenderer.controlTextColor(isActive());
        NfiUiRenderer.control(graphics, getX(), getY(), getWidth(), getHeight(), isHoveredOrFocused(), isActive(), false);
        if (leading != null) leading.render(graphics, getX() + 2, getY() + 2, inset, getHeight() - 4, color);
        graphics.enableScissor(field.field_146209_f - 1, getY() + 1, field.field_146209_f + boxWidth + 1, getY() + getHeight() - 1);
        field.func_146193_g(color);
        field.func_146204_h(color);
        field.func_146178_a();
        field.func_146194_f();
        graphics.disableScissor();
    }
}
