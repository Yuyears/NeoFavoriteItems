package mycraft.yuyears.neofavoriteitems.render.pipeline;
import mycraft.yuyears.neofavoriteitems.Compat;

import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

import mycraft.yuyears.neofavoriteitems.render.OverlayLayerType;
import mycraft.yuyears.neofavoriteitems.render.OverlayProfile;
import mycraft.yuyears.neofavoriteitems.render.OverlayColorMode;
import mycraft.yuyears.neofavoriteitems.render.SlotRenderTarget;
import mycraft.yuyears.neofavoriteitems.render.OverlayRenderPhase;
import mycraft.yuyears.neofavoriteitems.render.OverlayZIndex;
import mycraft.yuyears.neofavoriteitems.render.TextureRegistry;
import mycraft.yuyears.neofavoriteitems.render.TintedTextureRegistry;
import mycraft.yuyears.neofavoriteitems.client.ui.NfiGraphics;
import net.minecraft.util.ResourceLocation;

public final class OverlayDrawEngine {
    // Business zIndex is local to NFI. Every above-item layer shares one GUI depth below tooltips.
    private static final float ABOVE_ITEM_DEPTH = 320.0f;

    private final TextureRegistry textureRegistry;
    private final OverlayFrameCollector collector;
    private final TintedTextureRegistry tintedTextureRegistry = new TintedTextureRegistry();

    public OverlayDrawEngine() {
        this(new TextureRegistry());
    }

    public OverlayDrawEngine(TextureRegistry textureRegistry) {
        this.textureRegistry = textureRegistry;
        this.collector = new OverlayFrameCollector();
    }

    public void beginFrame() {
        collector.clear();
    }

    public void submit(SlotRenderTarget target, OverlayProfile profile) {
        collector.submit(target, profile);
    }

    public void submit(SlotRenderTarget target, OverlayProfile profile, OverlayRenderPhase phase) {
        collector.submit(target, profile, phase);
    }

    public void renderOne(NfiGraphics graphics, SlotRenderTarget target, OverlayProfile profile) {
        beginFrame();
        submit(target, profile);
        render(graphics);
    }

    public void renderOne(NfiGraphics graphics, SlotRenderTarget target, OverlayProfile profile, OverlayRenderPhase phase) {
        beginFrame();
        submit(target, profile, phase);
        render(graphics);
    }

    public void render(NfiGraphics graphics) {
        if (collector.size() == 0) return;
        boolean light = GL11.glIsEnabled(GL11.GL_LIGHTING);
        boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean alpha = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        GlStateManager.func_179140_f();
        GlStateManager.func_179097_i();
        GlStateManager.func_179118_c();
        try {
            for (OverlayDrawCommand command : collector.sortedCommands()) renderCommand(graphics, command);
        } finally {
            collector.clear();
            if (light) GlStateManager.func_179145_e();
            if (depth) GlStateManager.func_179126_j();
            if (alpha) GlStateManager.func_179141_d();
            if (blend) GlStateManager.func_179147_l();
            else GlStateManager.func_179084_k();
            resetShaderColor();
        }
    }

    public int pendingCommandCount() {
        return collector.size();
    }

    public void clearTextureCache() {
        textureRegistry.clear();
        tintedTextureRegistry.clear();
    }

    private void renderCommand(NfiGraphics graphics, OverlayDrawCommand command) {
        GlStateManager.func_179094_E();
        if (command.zIndex() != 0) {
            GlStateManager.func_179109_b(0.0f, 0.0f, renderDepth(command.zIndex()));
        }
        if (command.rotationDegrees() != 0.0f) {
            float centerX = command.x() + command.width() / 2.0f;
            float centerY = command.y() + command.height() / 2.0f;
            GlStateManager.func_179109_b(centerX, centerY, 0.0f);
            GlStateManager.func_179114_b(command.rotationDegrees(), 0, 0, 1);
            GlStateManager.func_179109_b(-centerX, -centerY, 0.0f);
        }
        try {
            if (command.clipToSlot()) {
                graphics.enableScissor(
                    command.clipX(),
                    command.clipY(),
                    command.clipX() + command.clipWidth(),
                    command.clipY() + command.clipHeight()
                );
            }
            switch (command.type()) {
                case FILL: graphics.fill(
                    command.x(),
                    command.y(),
                    command.x() + command.width(),
                    command.y() + command.height(),
                    applyOpacity(command.color(), command.opacity())
                ); break;
                case BORDER: renderBorder(graphics, command); break;
                case TEXTURE: renderTexture(graphics, command); break;
            }
        } finally {
            if (command.clipToSlot()) {
                graphics.disableScissor();
            }
            GlStateManager.func_179121_F();
            resetShaderColor();
        }
    }

    private void renderBorder(NfiGraphics graphics, OverlayDrawCommand command) {
        int color = applyOpacity(command.color(), command.opacity());
        graphics.fill(command.x(), command.y(), command.x() + command.width(), command.y() + 1, color);
        graphics.fill(command.x(), command.y() + command.height() - 1, command.x() + command.width(), command.y() + command.height(), color);
        graphics.fill(command.x(), command.y() + 1, command.x() + 1, command.y() + command.height() - 1, color);
        graphics.fill(command.x() + command.width() - 1, command.y() + 1, command.x() + command.width(), command.y() + command.height() - 1, color);
    }


    private void renderTexture(NfiGraphics graphics, OverlayDrawCommand command) {
        ResourceLocation sourceTexture = command.texture();
        if (sourceTexture == null) {
            return;
        }
        TextureRegistry.TextureMetadata size = textureRegistry.get(sourceTexture);
        boolean generatedMode = command.colorMode() == OverlayColorMode.TINT
            || command.colorMode() == OverlayColorMode.GRAYSCALE
            || command.colorMode() == OverlayColorMode.REPLACE;
        ResourceLocation texture = generatedMode
            ? tintedTextureRegistry.resolve(sourceTexture, command.color(), command.colorMode())
            : sourceTexture;
        GlStateManager.func_179147_l();
        GlStateManager.func_179120_a(770, 771, 1, 0);
        GlStateManager.func_179131_c(
            isNative(command.colorMode()) || command.colorMode() == OverlayColorMode.TINT ? 1.0f : colorRed(command.color()),
            isNative(command.colorMode()) || command.colorMode() == OverlayColorMode.TINT ? 1.0f : colorGreen(command.color()),
            isNative(command.colorMode()) || command.colorMode() == OverlayColorMode.TINT ? 1.0f : colorBlue(command.color()),
            command.opacity() * colorAlpha(command.color())
        );
        graphics.blit(
            texture,
            command.x(),
            command.y(),
            command.width(),
            command.height(),
            0.0f,
            0.0f,
            size.width(),
            size.height(),
            size.width(),
            size.height()
        );
    }

    private static int applyOpacity(int color, float opacity) {
        int alpha = Math.round(((color >>> 24) & 0xFF) * Math.max(0.0f, Math.min(1.0f, opacity)));
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    private static float colorRed(int color) {
        return ((color >> 16) & 0xFF) / 255.0f;
    }

    private static float colorGreen(int color) {
        return ((color >> 8) & 0xFF) / 255.0f;
    }

    private static float colorBlue(int color) {
        return (color & 0xFF) / 255.0f;
    }

    private static float colorAlpha(int color) {
        return ((color >>> 24) & 0xFF) / 255.0f;
    }

    private static void resetShaderColor() {
        GlStateManager.func_179131_c(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private static boolean isNative(OverlayColorMode mode) {
        return mode == OverlayColorMode.NATIVE || mode == OverlayColorMode.ORIGINAL
            || mode == OverlayColorMode.GRAYSCALE;
    }

    static float renderDepth(int zIndex) {
        return zIndex >= OverlayZIndex.ABOVE_ITEM ? ABOVE_ITEM_DEPTH : 0.0f;
    }
}
