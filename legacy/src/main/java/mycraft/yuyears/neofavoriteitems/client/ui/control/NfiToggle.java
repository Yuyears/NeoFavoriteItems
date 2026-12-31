package mycraft.yuyears.neofavoriteitems.client.ui.control;
import mycraft.yuyears.neofavoriteitems.Compat;

import java.util.function.Function;
import mycraft.yuyears.neofavoriteitems.client.ui.binding.NfiValueBinding;

public final class NfiToggle {
    private final NfiValueBinding<Boolean> binding;
    private final Function<Boolean, String> messageFactory;
    private final NfiButton button;

    public NfiToggle(int x, int y, int width, int height, NfiValueBinding<Boolean> binding,
                     Function<Boolean, String> messageFactory) {
        this.binding = binding;
        this.messageFactory = messageFactory;
        this.button = new NfiButton(x, y, width, height, "", ignored -> toggle());
        button.setReverse(ignored -> toggle());
        syncFromBinding();
    }

    public NfiButton widget() {
        return button;
    }

    public void syncFromBinding() {
        button.setMessage(messageFactory.apply(binding.get()));
        button.setSelected(binding.get());
    }

    private void toggle() {
        binding.set(!binding.get());
        syncFromBinding();
    }
}
