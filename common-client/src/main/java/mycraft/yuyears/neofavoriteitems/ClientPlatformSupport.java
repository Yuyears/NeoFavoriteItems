package mycraft.yuyears.neofavoriteitems;

import mycraft.yuyears.neofavoriteitems.application.ClientFavoriteSyncService;
import mycraft.yuyears.neofavoriteitems.domain.LogicalSlotIndex;
import mycraft.yuyears.neofavoriteitems.persistence.DataPersistenceManager;
import mycraft.yuyears.neofavoriteitems.render.CustomAssetRegistry;
import mycraft.yuyears.neofavoriteitems.render.CustomTextureManager;
import mycraft.yuyears.neofavoriteitems.render.OverlayTextureCatalog;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.net.SocketAddress;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.Util;

public final class ClientPlatformSupport {
    private static UUID activeClientPlayerId;
    private static boolean clientWorldActive;
    private static boolean clientServerAuthoritative;
    private static Path activeClientWorldDirectory;
    private static String activeClientStorageNamespace = NeoFavoriteItemsConstants.DEFAULT_SERVER_DIRECTORY;
    private static CustomAssetRegistry customAssetRegistry;
    private static CustomTextureManager customTextureManager;
    private static Path gameDirectory;

    private ClientPlatformSupport() {}

    public static void initializeClient(Path gameDirectory) {
        initializeClient(gameDirectory, true);
    }

    public static void initializeClient(Path gameDirectory, boolean initializeLocalConfig) {
        ClientPlatformSupport.gameDirectory = gameDirectory;
        if (initializeLocalConfig) {
            ConfigManager.getInstance().initialize(gameDirectory.resolve("config"));
        }
        DataPersistenceManager.getInstance().initialize(gameDirectory, null, false);
        customAssetRegistry = new CustomAssetRegistry(gameDirectory);
        if (customTextureManager != null) customTextureManager.close();
        customTextureManager = new CustomTextureManager(customAssetRegistry);
        refreshCustomTextures();
    }

    public static void openCustomAssetsDirectory() {
        Path root = gameDirectory;
        if (Minecraft.getInstance().gameDirectory != null) root = Minecraft.getInstance().gameDirectory.toPath();
        if (root == null) return;
        Path directory = root.resolve(NeoFavoriteItemsConstants.CUSTOM_ASSETS_DIRECTORY);
        try { java.nio.file.Files.createDirectories(directory); Util.getPlatform().openFile(directory.toFile()); }
        catch (java.io.IOException | RuntimeException exception) { DebugLogger.warn("Failed to open custom assets directory: {}", exception.getMessage()); }
    }

    public static void reloadClientConfigIfChanged() {
        ConfigManager.getInstance().reloadIfChanged();
    }

    public static CustomAssetRegistry getCustomAssetRegistry() {
        return customAssetRegistry;
    }

    public static CustomTextureManager getCustomTextureManager() {
        return customTextureManager;
    }

    public static CustomTextureManager.RefreshResult refreshCustomTextures() {
        if (customTextureManager == null) return null;
        CustomTextureManager.RefreshResult result = customTextureManager.refresh();
        boolean changed = normalizeMissingCustomMaterial(config -> customTextureManager.contains(config.materialId));
        if (changed) ConfigManager.getInstance().saveConfig();
        return result;
    }

    private static boolean normalizeMissingCustomMaterial(java.util.function.Predicate<OverlayProfileConfig> exists) {
        boolean changed = false;
        var overlay = ConfigManager.getInstance().getConfig().overlay;
        for (OverlayProfileConfig profile : java.util.List.of(
            overlay.locked, overlay.bypass, overlay.lockable, overlay.unlockable
        )) {
            if (profile.materialId != null && profile.materialId.startsWith("custom:") && !exists.test(profile)) {
                profile.materialId = OverlayTextureCatalog.presetId(profile.style);
                changed = true;
            }
        }
        return changed;
    }

    public static void synchronizeClientPersistence(Minecraft minecraft, boolean serverAuthoritative) {
        FavoritesManager.getStateService().useClientState();
        boolean effectiveServerAuthoritative = PlatformFavoriteSupport.isServerAuthoritative(serverAuthoritative, minecraft.getSingleplayerServer() != null);
        ClientStorageTarget storageTarget = resolveClientStorageTarget(minecraft);
        boolean storageChanged = !Objects.equals(activeClientWorldDirectory, storageTarget.worldDirectory())
            || !Objects.equals(activeClientStorageNamespace, storageTarget.namespace());

        if (minecraft.player != null && minecraft.level != null) {
            UUID playerUUID = minecraft.player.getUUID();
            boolean worldChanged = !clientWorldActive || !playerUUID.equals(activeClientPlayerId);
            boolean authorityChanged = clientServerAuthoritative != effectiveServerAuthoritative;

            if (worldChanged || authorityChanged || storageChanged) {
                DebugLogger.debug(
                    "Client persistence context change: uuid={} serverChannel={} singleplayerServer={} effectiveServerAuthoritative={} storageWorld={} storageNamespace={} worldChanged={} authorityChanged={} storageChanged={}",
                    playerUUID,
                    serverAuthoritative,
                    minecraft.getSingleplayerServer() != null,
                    effectiveServerAuthoritative,
                    storageTarget.worldDirectory(),
                    storageTarget.namespace(),
                    worldChanged,
                    authorityChanged,
                    storageChanged
                );
                if (clientWorldActive && activeClientPlayerId != null && !clientServerAuthoritative) {
                    DataPersistenceManager.getInstance().saveData(activeClientPlayerId);
                }

                if (PlatformFavoriteSupport.usesClientLocalPersistence(effectiveServerAuthoritative)) {
                    ClientFavoriteSyncService.resetSession();
                    FavoritesManager.getStateService().clearFavorites();
                    applyClientStorageTarget(storageTarget);
                    DataPersistenceManager.getInstance().loadData(playerUUID);
                }

                activeClientPlayerId = playerUUID;
                clientWorldActive = true;
                clientServerAuthoritative = effectiveServerAuthoritative;
                activeClientWorldDirectory = storageTarget.worldDirectory();
                activeClientStorageNamespace = storageTarget.namespace();
            }
            return;
        }

        if (!clientWorldActive) {
            return;
        }

        if (activeClientPlayerId != null && !clientServerAuthoritative) {
            DataPersistenceManager.getInstance().saveData(activeClientPlayerId);
        }

        FavoritesManager.getStateService().clearPlayer();
        ClientFavoriteSyncService.resetSession();
        ServerConfigAccess.reset();
        if (PlatformFavoriteSupport.usesClientLocalPersistence(clientServerAuthoritative)) {
            applyClientStorageTarget(storageTarget);
        }
        activeClientPlayerId = null;
        clientWorldActive = false;
        clientServerAuthoritative = false;
        activeClientWorldDirectory = storageTarget.worldDirectory();
        activeClientStorageNamespace = storageTarget.namespace();
    }

    public static void showSlotToggleMessage(LogicalSlotIndex slot) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        boolean isFavorite = FavoritesManager.getStateService().isSlotFavorite(slot);
        String translationKey = isFavorite
            ? "text.neo_favorite_items.slot_marked"
            : "text.neo_favorite_items.slot_unmarked";
        minecraft.player.displayClientMessage(
            Component.translatable(translationKey).withStyle(isFavorite ? ChatFormatting.GOLD : ChatFormatting.GRAY),
            true
        );
    }

    private static ClientStorageTarget resolveClientStorageTarget(Minecraft minecraft) {
        if (minecraft.level != null && minecraft.getSingleplayerServer() != null) {
            return new ClientStorageTarget(
                minecraft.getSingleplayerServer().getServerDirectory().toPath(),
                NeoFavoriteItemsConstants.DEFAULT_SERVER_DIRECTORY
            );
        }

        ServerData currentServer = minecraft.getCurrentServer();
        String remoteAddress = null;
        if (minecraft.getConnection() != null && minecraft.getConnection().getConnection() != null) {
            SocketAddress socketAddress = minecraft.getConnection().getConnection().getRemoteAddress();
            remoteAddress = socketAddress == null ? null : socketAddress.toString();
        }

        return new ClientStorageTarget(null, PlatformFavoriteSupport.selectClientStorageNamespace(currentServer == null ? null : currentServer.ip, remoteAddress));
    }

    private static void applyClientStorageTarget(ClientStorageTarget storageTarget) {
        DataPersistenceManager.getInstance().setWorldSaveDirectory(storageTarget.worldDirectory());
        DataPersistenceManager.getInstance().setClientStorageNamespace(storageTarget.namespace());
    }

    private record ClientStorageTarget(Path worldDirectory, String namespace) {}
}
