package mycraft.yuyears.neofavoriteitems.fabric;

import mycraft.yuyears.neofavoriteitems.DebugLogger;
import mycraft.yuyears.neofavoriteitems.FavoritePackets.*;
import mycraft.yuyears.neofavoriteitems.ConfigManager;
import mycraft.yuyears.neofavoriteitems.ServerConfigAccess;
import mycraft.yuyears.neofavoriteitems.ServerRulesSnapshot;
import mycraft.yuyears.neofavoriteitems.application.ClientFavoriteSyncService;
import mycraft.yuyears.neofavoriteitems.application.FollowItemMove;
import mycraft.yuyears.neofavoriteitems.application.ServerFavoriteService;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;

public final class FabricFavoriteNetworking {
    private FabricFavoriteNetworking() {}

    private static FriendlyByteBuf encode(java.util.function.Consumer<FriendlyByteBuf> writer) {
        var buffer = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
        writer.accept(buffer);
        return buffer;
    }

    public static void registerServerReceivers() {
        ServerFavoriteService.setCorrectionSyncSender(FabricFavoriteNetworking::sendFullSync);
        ServerPlayNetworking.registerGlobalReceiver(ToggleFavoritePayload.ID, (server, player, handler, buffer, sender) -> {
            var payload = ToggleFavoritePayload.read(buffer);
            server.execute(() -> {
                var result = ServerFavoriteService.toggleFavorite(player, payload.inventoryIndex());
                if (result.accepted()) {
                    Set<Integer> addedSlots = result.nowFavorite() ? Set.of(result.changedSlot()) : Set.of();
                    Set<Integer> removedSlots = result.nowFavorite() ? Set.of() : Set.of(result.changedSlot());
                    sendIncrementalSync(player, new SyncFavoriteChangesPayload(result.revision(), addedSlots, removedSlots));
                } else {
                    sendFullSync(player);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(RequestFavoriteSyncPayload.ID, (server, player, handler, buffer, sender) -> {
            server.execute(() -> sendFullSync(player));
        });

        ServerPlayNetworking.registerGlobalReceiver(BypassKeyStatePayload.ID, (server, player, handler, buffer, sender) -> {
            var payload = BypassKeyStatePayload.read(buffer);
            server.execute(() -> ServerFavoriteService.updateBypassState(player, payload.held()));
        });
        ServerPlayNetworking.registerGlobalReceiver(HotbarRowSwapPayload.ID, (server, player, handler, buffer, sender) -> {
            var payload = HotbarRowSwapPayload.read(buffer);
            server.execute(() -> {
                ServerFavoriteService.executeHotbarRowSwap(player, payload.rowIndex(), payload.columnMask());
                sendFullSync(player);
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(RequestServerConfigPayload.ID, (server, player, handler, buffer, sender) -> {
            server.execute(() -> sendServerConfigStatus(player));
        });
        ServerPlayNetworking.registerGlobalReceiver(UpdateServerConfigPayload.ID, (server, player, handler, buffer, sender) -> {
            var payload = UpdateServerConfigPayload.read(buffer);
            server.execute(() -> {
                if (player.hasPermissions(2)) {
                    payload.rules().applyTo(ConfigManager.getInstance().getConfig());
                    ConfigManager.getInstance().saveServerConfig();
                    ServerFavoriteService.refreshMoveRules(player);
                }
                sendServerConfigStatus(player);
            });
        });
    }

    public static void registerClientReceivers() {
        ServerConfigAccess.configureClient(
            () -> ClientPlayNetworking.canSend(RequestServerConfigPayload.ID),
            () -> ClientPlayNetworking.send(RequestServerConfigPayload.ID, encode(RequestServerConfigPayload.INSTANCE::write)),
            rules -> ClientPlayNetworking.send(UpdateServerConfigPayload.ID, encode(new UpdateServerConfigPayload(rules)::write))
        );
        ClientPlayNetworking.registerGlobalReceiver(SyncFavoritesPayload.ID, (client, handler, buffer, sender) -> {
            var payload = SyncFavoritesPayload.read(buffer);
            client.execute(() -> ClientFavoriteSyncService.applyFullSync(payload.revision(), payload.favoriteSlots(), payload.lockedCursorMenu(), payload.followItems()));
        });

        ClientPlayNetworking.registerGlobalReceiver(SyncFavoriteChangesPayload.ID, (client, handler, buffer, sender) -> {
            var payload = SyncFavoriteChangesPayload.read(buffer);
            client.execute(() -> {
                var result = ClientFavoriteSyncService.applyIncrementalSync(payload.revision(), payload.addedSlots(), payload.removedSlots());
                if (result == ClientFavoriteSyncService.ApplyResult.GAP) {
                    requestFullSync();
                }
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(ServerConfigStatusPayload.ID, (client, handler, buffer, sender) -> {
            var payload = ServerConfigStatusPayload.read(buffer);
            client.execute(() -> ServerConfigAccess.receive(true, payload.allowed(), payload.rules()));
        });
    }

    public static boolean trySendToggle(int inventoryIndex) {
        if (!isServerPresent()) {
            DebugLogger.debug("Fabric toggle packet not sent: server_receiver_unavailable inventoryIndex={}", inventoryIndex);
            return false;
        }

        ClientPlayNetworking.send(ToggleFavoritePayload.ID, encode(new ToggleFavoritePayload(inventoryIndex)::write));
        DebugLogger.debug("Fabric sent toggle favorite packet: inventoryIndex={}", inventoryIndex);
        return true;
    }

    public static void requestFullSync() {
        if (!isServerPresent()) {
            DebugLogger.debug("Fabric full sync request not sent: server_receiver_unavailable");
            return;
        }
        ClientPlayNetworking.send(RequestFavoriteSyncPayload.ID, encode(RequestFavoriteSyncPayload.INSTANCE::write));
        DebugLogger.debug("Fabric requested full favorite sync");
    }

    public static void sendBypassKeyState(boolean held) {
        if (!isServerPresent()) {
            DebugLogger.debug("Fabric bypass key state packet not sent: server_receiver_unavailable held={}", held);
            return;
        }
        ClientPlayNetworking.send(BypassKeyStatePayload.ID, encode(new BypassKeyStatePayload(held)::write));
        DebugLogger.debug("Fabric sent bypass key state: held={}", held);
    }

    public static boolean isServerPresent() {
        return ClientPlayNetworking.canSend(ToggleFavoritePayload.ID);
    }

    public static boolean canSendHotbarRowSwap() {
        return ClientPlayNetworking.canSend(HotbarRowSwapPayload.ID);
    }

    public static void sendHotbarRowSwap(int rowIndex, int columnMask) {
        ClientPlayNetworking.send(HotbarRowSwapPayload.ID, encode(new HotbarRowSwapPayload(rowIndex, columnMask)::write));
    }

    public static SyncFavoritesPayload createFullSyncPayload(ServerPlayer player) {
        return new SyncFavoritesPayload(ServerFavoriteService.currentRevision(player), ServerFavoriteService.getFavoritesFor(player), ServerFavoriteService.lockedCursorMenu(player), FollowItemMove.enabled());
    }

    public static void sendFullSync(ServerPlayer player) {
        if (!canSendTo(player, SyncFavoritesPayload.ID)) {
            DebugLogger.debug("Fabric full sync skipped: client_receiver_unavailable player={}", player.getGameProfile().getName());
            return;
        }
        ServerPlayNetworking.send(player, SyncFavoritesPayload.ID, encode(createFullSyncPayload(player)::write));
    }

    private static void sendIncrementalSync(ServerPlayer player, SyncFavoriteChangesPayload payload) {
        if (!canSendTo(player, SyncFavoriteChangesPayload.ID)) {
            DebugLogger.debug("Fabric incremental sync skipped: client_receiver_unavailable player={}", player.getGameProfile().getName());
            return;
        }
        ServerPlayNetworking.send(player, SyncFavoriteChangesPayload.ID, encode(payload::write));
    }

    private static boolean canSendTo(ServerPlayer player, ResourceLocation payloadType) {
        return player != null && ServerPlayNetworking.canSend(player, payloadType);
    }

    private static void sendServerConfigStatus(ServerPlayer player) {
        if (!canSendTo(player, ServerConfigStatusPayload.ID)) return;
        boolean allowed = player.hasPermissions(2);
        ServerPlayNetworking.send(player, ServerConfigStatusPayload.ID, encode(new ServerConfigStatusPayload(
            allowed, allowed ? ServerRulesSnapshot.from(ConfigManager.getInstance().getConfig()) : null
        )::write));
    }
}
