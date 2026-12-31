package mycraft.yuyears.neofavoriteitems;
import mycraft.yuyears.neofavoriteitems.Compat;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import mycraft.yuyears.neofavoriteitems.render.CustomAssetRegistry;
import mycraft.yuyears.neofavoriteitems.render.CustomTextureManager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Client assets belong to the active resource manager, never to the integrated server. */
@SideOnly(Side.CLIENT)
public final class PlatformFavoriteSupport {
    private static CustomAssetRegistry registry;
    private static CustomTextureManager textures;

    private PlatformFavoriteSupport() {}

    public static void initializeClient(Path gameDirectory) {
        registry = new CustomAssetRegistry(gameDirectory);
        textures = new CustomTextureManager(registry);
        if (Minecraft.func_71410_x().func_110442_L() instanceof IReloadableResourceManager) {
            IReloadableResourceManager resources=(IReloadableResourceManager)Minecraft.func_71410_x().func_110442_L();
            resources.func_110542_a(manager -> {
                textures.close();
                refreshCustomTextures();

            });
        } else {
            refreshCustomTextures();
        }
    }

    public static CustomAssetRegistry getCustomAssetRegistry() { return registry; }
    public static CustomTextureManager getCustomTextureManager() { return textures; }

    public static CustomTextureManager.RefreshResult refreshCustomTextures() {
        if (textures == null) return null;
        CustomTextureManager.RefreshResult result = textures.refresh();
        if (!result.loaded().isEmpty() || !result.removed().isEmpty()) {
            // Invalidate both successful and failed preset lookups without discarding the user's material IDs.

            ConfigManager.getInstance().markRuntimeConfigChanged();
        }
        return result;
    }

    public static void openCustomAssetsDirectory() {
        if (registry == null) return;
        try {
            Files.createDirectories(registry.directory());
            Desktop.getDesktop().open(registry.directory().toFile());
        } catch (IOException | RuntimeException failure) {
            DebugLogger.warn("Could not open NFI Assets: {}", failure.getMessage());
        }
    }
}
