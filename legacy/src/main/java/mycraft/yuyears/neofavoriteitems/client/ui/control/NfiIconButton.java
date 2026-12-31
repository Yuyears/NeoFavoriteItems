package mycraft.yuyears.neofavoriteitems.client.ui.control;
import mycraft.yuyears.neofavoriteitems.Compat;


public final class NfiIconButton {
    private NfiIconButton() {}

    public static NfiButton create(int x, int y, int size, String icon, String tooltip, NfiButton.OnPress onPress) {
        NfiButton button = new NfiButton(x, y, size, size, icon, onPress);
        button.setTooltip((tooltip));
        return button;
    }
}
