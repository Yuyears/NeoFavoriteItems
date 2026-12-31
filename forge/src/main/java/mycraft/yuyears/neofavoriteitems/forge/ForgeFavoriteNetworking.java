package mycraft.yuyears.neofavoriteitems.forge;

import mycraft.yuyears.neofavoriteitems.DebugLogger;
import mycraft.yuyears.neofavoriteitems.FavoritePackets.*;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConstants;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsMod;
import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.ServerConfigAccess;
import mycraft.yuyears.neofavoriteitems.ServerRulesSnapshot;
import mycraft.yuyears.neofavoriteitems.application.ClientFavoriteSyncService;
import mycraft.yuyears.neofavoriteitems.application.FollowItemMove;
import mycraft.yuyears.neofavoriteitems.application.ServerFavoriteService;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Set;

public final class ForgeFavoriteNetworking {
    private static final String VERSION = NeoFavoriteItemsConstants.NETWORK_PROTOCOL_VERSION_STRING;
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "favorites"), () -> VERSION,
        NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION)
    );

    private ForgeFavoriteNetworking() {}

    public static void registerPackets() {
        ServerFavoriteService.setCorrectionSyncSender(ForgeFavoriteNetworking::sendFullSync);
        CHANNEL.messageBuilder(ToggleFavoritePayload.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder(ToggleFavoritePayload::write)
            .decoder(ToggleFavoritePayload::read)
            .consumerNetworkThread((payload, context) -> { handleToggleFavorite(payload, context.get()); })
            .add();
        CHANNEL.messageBuilder(RequestFavoriteSyncPayload.class, 1, NetworkDirection.PLAY_TO_SERVER)
            .encoder(RequestFavoriteSyncPayload::write)
            .decoder(RequestFavoriteSyncPayload::read)
            .consumerNetworkThread((payload, context) -> { handleRequestSync(payload, context.get()); })
            .add();
        CHANNEL.messageBuilder(SyncFavoritesPayload.class, 2, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(SyncFavoritesPayload::write)
            .decoder(SyncFavoritesPayload::read)
            .consumerNetworkThread((payload, context) -> { handleFullSync(payload, context.get()); })
            .add();
        CHANNEL.messageBuilder(SyncFavoriteChangesPayload.class, 3, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(SyncFavoriteChangesPayload::write)
            .decoder(SyncFavoriteChangesPayload::read)
            .consumerNetworkThread((payload, context) -> { handleIncrementalSync(payload, context.get()); })
            .add();
        CHANNEL.messageBuilder(BypassKeyStatePayload.class, 4, NetworkDirection.PLAY_TO_SERVER)
            .encoder(BypassKeyStatePayload::write)
            .decoder(BypassKeyStatePayload::read)
            .consumerNetworkThread((payload, context) -> { handleBypassKeyState(payload, context.get()); })
            .add();
        CHANNEL.messageBuilder(RequestServerConfigPayload.class, 5, NetworkDirection.PLAY_TO_SERVER)
            .encoder(RequestServerConfigPayload::write)
            .decoder(RequestServerConfigPayload::read)
            .consumerNetworkThread((payload, context) -> { handleRequestServerConfig(payload, context.get()); })
            .add();
        CHANNEL.messageBuilder(UpdateServerConfigPayload.class, 6, NetworkDirection.PLAY_TO_SERVER)
            .encoder(UpdateServerConfigPayload::write)
            .decoder(UpdateServerConfigPayload::read)
            .consumerNetworkThread((payload, context) -> { handleUpdateServerConfig(payload, context.get()); })
            .add();
        CHANNEL.messageBuilder(ServerConfigStatusPayload.class, 7, NetworkDirection.PLAY_TO_CLIENT)
            .encoder(ServerConfigStatusPayload::write)
            .decoder(ServerConfigStatusPayload::read)
            .consumerNetworkThread((payload, context) -> { handleServerConfigStatus(payload, context.get()); })
            .add();
        CHANNEL.messageBuilder(HotbarRowSwapPayload.class, 8, NetworkDirection.PLAY_TO_SERVER)
            .encoder(HotbarRowSwapPayload::write)
            .decoder(HotbarRowSwapPayload::read)
            .consumerNetworkThread((payload, context) -> { handleHotbarRowSwap(payload, context.get()); })
            .add();
    }

    public static void configureClient() {
        ServerConfigAccess.configureClient(
            ForgeFavoriteNetworking::isServerPresent,
            () -> CHANNEL.sendToServer(RequestServerConfigPayload.INSTANCE),
            rules -> CHANNEL.sendToServer(new UpdateServerConfigPayload(rules))
        );
    }

    public static boolean trySendToggle(int inventoryIndex) {
        if (!isServerPresent()) {
            DebugLogger.debug("Forge toggle packet not sent: server_channel_unavailable inventoryIndex={}", inventoryIndex);
            return false;
        }
        CHANNEL.sendToServer(new ToggleFavoritePayload(inventoryIndex));
        DebugLogger.debug("Forge sent toggle favorite packet: inventoryIndex={}", inventoryIndex);
        return true;
    }

    public static void sendBypassKeyState(boolean held) {
        if (!isServerPresent()) {
            DebugLogger.debug("Forge bypass key state packet not sent: server_channel_unavailable held={}", held);
            return;
        }
        CHANNEL.sendToServer(new BypassKeyStatePayload(held));
        DebugLogger.debug("Forge sent bypass key state: held={}", held);
    }

    public static void sendFullSync(ServerPlayer player) {
        if (!canSendTo(player)) {
            DebugLogger.debug("Forge full sync skipped: client_channel_unavailable player={}", player.getGameProfile().getName());
            return;
        }
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), createFullSyncPayload(player));
    }

    private static SyncFavoritesPayload createFullSyncPayload(ServerPlayer player) {
        return new SyncFavoritesPayload(ServerFavoriteService.currentRevision(player), ServerFavoriteService.getFavoritesFor(player), ServerFavoriteService.lockedCursorMenu(player), FollowItemMove.enabled());
    }

    private static void requestFullSync() {
        if (!isServerPresent()) {
            DebugLogger.debug("Forge full sync request not sent: server_channel_unavailable");
            return;
        }
        CHANNEL.sendToServer(RequestFavoriteSyncPayload.INSTANCE);
        DebugLogger.debug("Forge requested full favorite sync");
    }

    public static boolean isServerPresent() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.getConnection() != null
            && CHANNEL.isRemotePresent(minecraft.getConnection().getConnection());
    }

    public static boolean canSendHotbarRowSwap() {
        return isServerPresent();
    }

    public static void sendHotbarRowSwap(int rowIndex, int columnMask) {
        CHANNEL.sendToServer(new HotbarRowSwapPayload(rowIndex, columnMask));
    }

    private static void handleToggleFavorite(ToggleFavoritePayload payload, NetworkEvent.Context context) {
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }

            var result = ServerFavoriteService.toggleFavorite(player, payload.inventoryIndex());
            if (result.accepted()) {
                Set<Integer> addedSlots = result.nowFavorite() ? Set.of(result.changedSlot()) : Set.of();
                Set<Integer> removedSlots = result.nowFavorite() ? Set.of() : Set.of(result.changedSlot());
                sendIncrementalSync(player, new SyncFavoriteChangesPayload(result.revision(), addedSlots, removedSlots));
            } else {
                sendFullSync(player);
            }
        });
        context.setPacketHandled(true);
    }

    private static void handleRequestSync(RequestFavoriteSyncPayload payload, NetworkEvent.Context context) {
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                sendFullSync(player);
            }
        });
        context.setPacketHandled(true);
    }

    private static void handleFullSync(SyncFavoritesPayload payload, NetworkEvent.Context context) {
        context.enqueueWork(() -> ClientFavoriteSyncService.applyFullSync(payload.revision(), payload.favoriteSlots(), payload.lockedCursorMenu(), payload.followItems()));
        context.setPacketHandled(true);
    }

    private static void handleIncrementalSync(SyncFavoriteChangesPayload payload, NetworkEvent.Context context) {
        context.enqueueWork(() -> {
            var result = ClientFavoriteSyncService.applyIncrementalSync(payload.revision(), payload.addedSlots(), payload.removedSlots());
            if (result == ClientFavoriteSyncService.ApplyResult.GAP) {
                requestFullSync();
            }
        });
        context.setPacketHandled(true);
    }

    private static void handleBypassKeyState(BypassKeyStatePayload payload, NetworkEvent.Context context) {
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                ServerFavoriteService.updateBypassState(player, payload.held());
            }
        });
        context.setPacketHandled(true);
    }

    private static void handleHotbarRowSwap(HotbarRowSwapPayload payload, NetworkEvent.Context context) {
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                ServerFavoriteService.executeHotbarRowSwap(player, payload.rowIndex(), payload.columnMask());
                sendFullSync(player);
            }
        });
        context.setPacketHandled(true);
    }

    private static void handleRequestServerConfig(RequestServerConfigPayload payload, NetworkEvent.Context context) {
        context.enqueueWork(() -> sendServerConfigStatus(context.getSender()));
        context.setPacketHandled(true);
    }

    private static void handleUpdateServerConfig(UpdateServerConfigPayload payload, NetworkEvent.Context context) {
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.hasPermissions(2)) {
                payload.rules().applyTo(ConfigManager.getInstance().getConfig());
                ConfigManager.getInstance().saveServerConfig();
                ServerFavoriteService.refreshMoveRules(player);
            }
            sendServerConfigStatus(player);
        });
        context.setPacketHandled(true);
    }

    private static void handleServerConfigStatus(ServerConfigStatusPayload payload, NetworkEvent.Context context) {
        context.enqueueWork(() -> ServerConfigAccess.receive(true, payload.allowed(), payload.rules()));
        context.setPacketHandled(true);
    }

    private static void sendServerConfigStatus(ServerPlayer player) {
        if (!canSendTo(player)) return;
        boolean allowed = player.hasPermissions(2);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ServerConfigStatusPayload(
            allowed, allowed ? ServerRulesSnapshot.from(ConfigManager.getInstance().getConfig()) : null
        ));
    }

    private static void sendIncrementalSync(ServerPlayer player, SyncFavoriteChangesPayload payload) {
        if (!canSendTo(player)) {
            DebugLogger.debug("Forge incremental sync skipped: client_channel_unavailable player={}", player.getGameProfile().getName());
            return;
        }
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    private static boolean canSendTo(ServerPlayer player) {
        return player != null && CHANNEL.isRemotePresent(player.connection.connection);
    }
}
