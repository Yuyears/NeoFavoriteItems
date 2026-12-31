package mycraft.yuyears.neofavoriteitems;

import mycraft.yuyears.neofavoriteitems.application.ServerFavoriteService;
import mycraft.yuyears.neofavoriteitems.persistence.DataPersistenceManager;
import net.minecraft.world.level.GameRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.nio.file.Path;
import java.util.UUID;
import java.util.function.Consumer;

public final class PlatformFavoriteSupport {
    private PlatformFavoriteSupport() {}

    public static boolean isSyntheticPlayer(Player player) {
        if (player == null) {
            return false;
        }
        for (Class<?> type = player.getClass(); type != null; type = type.getSuperclass()) {
            if (isSyntheticPlayerClassName(type.getName())) {
                return true;
            }
        }
        return false;
    }

    static boolean isSyntheticPlayerClassName(String className) {
        return "net.neoforged.neoforge.common.util.FakePlayer".equals(className)
            || "net.minecraftforge.common.util.FakePlayer".equals(className);
    }

    public static void initializeServer(Path serverDirectory) {
        initializeServer(serverDirectory, serverDirectory);
    }

    public static void initializeServer(Path gameDirectory, Path worldDirectory) {
        initializeServer(gameDirectory, worldDirectory, true);
    }

    public static void initializeServer(Path gameDirectory, Path worldDirectory, boolean initializeLocalConfig) {
        DebugLogger.debug("Platform server persistence init: gameDirectory={} worldDirectory={}", gameDirectory, worldDirectory);
        if (initializeLocalConfig) {
            ConfigManager.getInstance().initialize(gameDirectory.resolve("config"));
        }
        DataPersistenceManager.getInstance().initialize(gameDirectory, worldDirectory, true);
    }

    public static void onServerStopping(Iterable<? extends Player> players) {
        for (Player player : players) {
            FavoritesManager.getStateService().setPlayer(player.getUUID());
            DataPersistenceManager.getInstance().saveData(player.getUUID());
        }
        DataPersistenceManager.getInstance().saveAllData();
    }

    public static void onPlayerLoggedIn(Player player, Consumer<ServerPlayer> fullSyncSender) {
        if (player.level().isClientSide()) {
            return;
        }

        DebugLogger.debug("Platform player login: name={} uuid={}", player.getName().getString(), player.getUUID());
        FavoritesManager.getStateService().setPlayer(player.getUUID());
        DataPersistenceManager.getInstance().loadData(player.getUUID());

        if (player instanceof ServerPlayer serverPlayer) {
            ServerFavoriteService.resetRevision(serverPlayer);
            ServerFavoriteService.validateFollowLocks(serverPlayer);
            DebugLogger.debug(
                "Platform player login full sync: name={} uuid={} slots={}",
                player.getName().getString(),
                player.getUUID(),
                FavoritesManager.getStateService().getFavoriteSlots()
            );
            fullSyncSender.accept(serverPlayer);
        }
    }

    public static void onPlayerLoggedOut(Player player) {
        if (player.level().isClientSide()) {
            return;
        }

        FavoritesManager.getStateService().setPlayer(player.getUUID());
        DebugLogger.debug(
            "Platform player logout save: name={} uuid={} slots={}",
            player.getName().getString(),
            player.getUUID(),
            FavoritesManager.getStateService().getFavoriteSlots()
        );
        DataPersistenceManager.getInstance().saveData(player.getUUID());
        ServerFavoriteService.clearPlayerState(player);
        FavoritesManager.getStateService().removePlayer(player.getUUID());
        FavoritesManager.getStateService().clearPlayer();
    }

    public static void onPlayerCloned(Player originalPlayer, Player newPlayer, boolean wasDeath, Consumer<ServerPlayer> fullSyncSender) {
        if (!wasDeath || newPlayer == null || newPlayer.level().isClientSide()) {
            return;
        }

        UUID playerUUID = newPlayer.getUUID();
        FavoritesManager.getStateService().setPlayer(playerUUID);
        boolean keepInventory = newPlayer.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY);
        if (keepInventory && originalPlayer != null) {
            ServerFavoriteService.runWithInventoryGuardsBypassed(newPlayer, () ->
                newPlayer.getInventory().replaceWith(originalPlayer.getInventory())
            );
            DataPersistenceManager.getInstance().cacheData(playerUUID);
        } else if (originalPlayer != null && ServerFavoriteService.shouldPreserveLockedSlotContentsAfterDeath(newPlayer)) {
            ServerFavoriteService.restorePreservedLockedSlotsAfterDeath(originalPlayer, newPlayer);
            DataPersistenceManager.getInstance().cacheData(playerUUID);
        } else if (!keepInventory) {
            FavoritesManager.getStateService().clearFavorites();
            DataPersistenceManager.getInstance().cacheData(playerUUID);
        } else {
            DataPersistenceManager.getInstance().cacheData(playerUUID);
        }

        if (newPlayer instanceof ServerPlayer serverPlayer) {
            ServerFavoriteService.onRespawn(playerUUID);
            ServerFavoriteService.validateFollowLocks(serverPlayer);
            if (fullSyncSender != null) {
                fullSyncSender.accept(serverPlayer);
            }
        }
    }

    static String selectClientStorageNamespace(String serverDataIp, String remoteAddress) {
        if (serverDataIp != null && !serverDataIp.isBlank()) {
            return serverDataIp;
        }

        if (remoteAddress != null && !remoteAddress.isBlank()) {
            String normalized = remoteAddress.trim();
            if (normalized.startsWith("/")) {
                normalized = normalized.substring(1);
            }
            return normalized;
        }

        return NeoFavoriteItemsConstants.DEFAULT_SERVER_DIRECTORY;
    }

    static boolean usesClientLocalPersistence(boolean serverAuthoritative) {
        return !serverAuthoritative;
    }

    static boolean isServerAuthoritative(boolean serverChannelPresent, boolean singleplayerServerPresent) {
        return serverChannelPresent || singleplayerServerPresent;
    }

}
