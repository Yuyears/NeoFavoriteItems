package mycraft.yuyears.neofavoriteitems;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.HashSet;
import java.util.Set;

public final class FavoritePackets {
    private FavoritePackets() {}

    public record ToggleFavoritePayload(int inventoryIndex) {
        public static final ResourceLocation ID = new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "toggle_favorite");

        public void write(FriendlyByteBuf buffer) {
            buffer.writeInt(inventoryIndex);
        }

        public static ToggleFavoritePayload read(FriendlyByteBuf buffer) {
            return new ToggleFavoritePayload(buffer.readInt());
        }
    }

    public record RequestFavoriteSyncPayload() {
        public static final ResourceLocation ID = new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "request_favorite_sync");
        public static final RequestFavoriteSyncPayload INSTANCE = new RequestFavoriteSyncPayload();

        public void write(FriendlyByteBuf buffer) {}

        public static RequestFavoriteSyncPayload read(FriendlyByteBuf buffer) {
            return INSTANCE;
        }
    }

    public record BypassKeyStatePayload(boolean held) {
        public static final ResourceLocation ID = new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "bypass_key_state");

        public void write(FriendlyByteBuf buffer) {
            buffer.writeBoolean(held);
        }

        public static BypassKeyStatePayload read(FriendlyByteBuf buffer) {
            return new BypassKeyStatePayload(buffer.readBoolean());
        }
    }

    public record HotbarRowSwapPayload(int rowIndex, int columnMask) {
        public static final ResourceLocation ID = new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "hotbar_row_swap");

        public void write(FriendlyByteBuf buffer) {
            buffer.writeByte(rowIndex);
            buffer.writeVarInt(columnMask);
        }

        public static HotbarRowSwapPayload read(FriendlyByteBuf buffer) {
            return new HotbarRowSwapPayload(buffer.readByte(), buffer.readVarInt());
        }
    }

    public record RequestServerConfigPayload() {
        public static final ResourceLocation ID = new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "request_server_config");
        public static final RequestServerConfigPayload INSTANCE = new RequestServerConfigPayload();

        public void write(FriendlyByteBuf buffer) {}

        public static RequestServerConfigPayload read(FriendlyByteBuf buffer) {
            return INSTANCE;
        }
    }

    public record UpdateServerConfigPayload(ServerRulesSnapshot rules) {
        public static final ResourceLocation ID = new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "update_server_config");

        public void write(FriendlyByteBuf buffer) {
            rules.write(buffer);
        }

        public static UpdateServerConfigPayload read(FriendlyByteBuf buffer) {
            return new UpdateServerConfigPayload(ServerRulesSnapshot.read(buffer));
        }
    }

    public record ServerConfigStatusPayload(boolean allowed, ServerRulesSnapshot rules) {
        public static final ResourceLocation ID = new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "server_config_status");

        public void write(FriendlyByteBuf buffer) {
            buffer.writeBoolean(allowed);
            if (allowed) rules.write(buffer);
        }

        public static ServerConfigStatusPayload read(FriendlyByteBuf buffer) {
            boolean allowed = buffer.readBoolean();
            return new ServerConfigStatusPayload(allowed, allowed ? ServerRulesSnapshot.read(buffer) : null);
        }
    }

    public record SyncFavoritesPayload(long revision, Set<Integer> favoriteSlots, int lockedCursorMenu, boolean followItems) {
        public static final ResourceLocation ID = new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "sync_favorites");

        public void write(FriendlyByteBuf buffer) {
            buffer.writeLong(revision);
            writeSlots(buffer, favoriteSlots);
            buffer.writeInt(lockedCursorMenu);
            buffer.writeBoolean(followItems);
        }

        public static SyncFavoritesPayload read(FriendlyByteBuf buffer) {
            return new SyncFavoritesPayload(buffer.readLong(), readSlots(buffer), buffer.readInt(), buffer.readBoolean());
        }
    }

    public record SyncFavoriteChangesPayload(long revision, Set<Integer> addedSlots, Set<Integer> removedSlots) {
        public static final ResourceLocation ID = new ResourceLocation(NeoFavoriteItemsMod.MOD_ID, "sync_favorite_changes");

        public void write(FriendlyByteBuf buffer) {
            buffer.writeLong(revision);
            writeSlots(buffer, addedSlots);
            writeSlots(buffer, removedSlots);
        }

        public static SyncFavoriteChangesPayload read(FriendlyByteBuf buffer) {
            return new SyncFavoriteChangesPayload(buffer.readLong(), readSlots(buffer), readSlots(buffer));
        }
    }

    private static void writeSlots(FriendlyByteBuf buffer, Set<Integer> slots) {
        buffer.writeInt(slots.size());
        for (int slot : slots) {
            buffer.writeInt(slot);
        }
    }

    private static Set<Integer> readSlots(FriendlyByteBuf buffer) {
        int size = buffer.readInt();
        if (size < 0 || size > 41) throw new IllegalArgumentException("Invalid slot count: " + size);
        Set<Integer> slots = new HashSet<>();
        for (int i = 0; i < size; i++) {
            slots.add(buffer.readInt());
        }
        return slots;
    }
}
