package mycraft.yuyears.neofavoriteitems.client.ui.control;
import mycraft.yuyears.neofavoriteitems.Compat;

import org.lwjgl.input.Keyboard;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiWidget;

import java.util.function.Function;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiUiRenderer;
import mycraft.yuyears.neofavoriteitems.client.ui.binding.NfiValueBinding;
import net.minecraft.client.Minecraft;

public class NfiSlider extends NfiWidget {
    protected double value;
    private final double minimum;
    private final double maximum;
    private final NfiValueBinding<Double> binding;
    private final Function<Double, String> messageFactory;

    public NfiSlider(
        int x,
        int y,
        int width,
        int height,
        double minimum,
        double maximum,
        NfiValueBinding<Double> binding,
        Function<Double, String> messageFactory
    ) {
        super(x, y, width, height, "");
        this.value = normalize(binding.get(), minimum, maximum);
        this.minimum = minimum;
        this.maximum = maximum;
        this.binding = binding;
        this.messageFactory = messageFactory;
        updateMessage();
    }

    @Override
    public void onClick(double x, double y) {
        value = Compat.clamp((x - getX() - 5) / Math.max(1, getWidth() - 10), 0.0, 1.0);
        binding.set(currentValue());
        updateMessage();
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (button != 0) return false;
        onClick(x, y);
        return true;
    }

    @Override
    public boolean keyTyped(char c, int key) {
        if (key != Keyboard.KEY_LEFT && key != Keyboard.KEY_RIGHT) return false;
        value = Compat.clamp(value + (key == Keyboard.KEY_LEFT ? -0.01 : 0.01), 0.0, 1.0);
        binding.set(currentValue());
        updateMessage();
        return true;
    }

    private void updateMessage() {
        if (messageFactory != null) {
            setMessage(messageFactory.apply(currentValue()));
        }
    }

    @Override
    public void renderWidget(NfiGraphics graphics, int mouseX, int mouseY, float delta) {
        NfiUiRenderer.slider(graphics, getX(), getY(), getWidth(), getHeight(), value, isHoveredOrFocused(), active);
        net.minecraft.client.gui.FontRenderer fontRenderer = Minecraft.func_71410_x().field_71466_p;
        graphics.enableScissor(getX() + 2, getY(), getX() + getWidth() - 2, getY() + getHeight());
        NfiUiRenderer.centeredText(graphics, fontRenderer, getMessage(), getX() + getWidth() / 2,
            getY() + (getHeight() - fontRenderer.field_78288_b) / 2 + 1, NfiUiRenderer.controlTextColor(active));
        graphics.disableScissor();
    }

    public void syncFromBinding() {
        value = normalize(binding.get(), minimum, maximum);
        updateMessage();
    }

    private double currentValue() {
        return minimum + value * (maximum - minimum);
    }

    private static double normalize(double value, double minimum, double maximum) {
        if (maximum <= minimum) {
            throw new IllegalArgumentException("maximum must be greater than minimum");
        }
        return Compat.clamp((value - minimum) / (maximum - minimum), 0.0D, 1.0D);
    }
}
