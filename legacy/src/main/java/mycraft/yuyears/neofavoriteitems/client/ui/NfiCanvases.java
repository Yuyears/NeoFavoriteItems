package mycraft.yuyears.neofavoriteitems.client.ui;
import mycraft.yuyears.neofavoriteitems.Compat;

import net.minecraft.util.ResourceLocation;

/** Shared canvas drawings. Each shape has one immutable cached instance. */
public final class NfiCanvases {
    private static final int PLAY_SIZE = 9;
    private static final ResourceLocation DROPDOWN_TEXTURE = new ResourceLocation(
        "neo_favorite_items", "textures/dropdown.png");
    public static final NfiCanvas PLAY = NfiCanvas.cached("play", NfiCanvases::drawPlay);
    public static final NfiCanvas DROPDOWN = NfiCanvas.cached("dropdown", NfiCanvases::drawDropdown);

    private NfiCanvases() {}

    private static void drawPlay(NfiGraphics graphics,
                                 int x, int y, int width, int height, int color) {
        int size = playSize(width, height);
        float left = x + (width - size) / 2.0f;
        float top = y + (height - size) / 2.0f;
        // One-pixel spans keep the small play glyph aligned on every GUI scale.
        for (int row = 0; row < size; row++) {
            int span = 1 + 2 * Math.min(row, size - row - 1);
            graphics.fill((int) left, (int) top + row, (int) left + span, (int) top + row + 1, color);
        }
    }

    private static void drawDropdown(NfiGraphics graphics,
                                     int x, int y, int width, int height, int color) {
        int size = Math.max(1, Math.min(width, height) - 8);
        graphics.blit(DROPDOWN_TEXTURE, x + (width - size) / 2, y + (height - size) / 2,
            0, 0, size, size, size, size);
    }

    static int playSize(int width, int height) {
        int size = Math.max(3, Math.min(PLAY_SIZE, Math.min(width, height) - 4));
        return (size & 1) == 0 ? size - 1 : size;
    }
}
