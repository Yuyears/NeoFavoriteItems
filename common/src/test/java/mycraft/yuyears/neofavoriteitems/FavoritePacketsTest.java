package mycraft.yuyears.neofavoriteitems;

import io.netty.buffer.Unpooled;
import mycraft.yuyears.neofavoriteitems.FavoritePackets.*;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FavoritePacketsTest {
    @Test
    void syncAndRulesRoundTripWithoutTrailingBytes() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            var full = new SyncFavoritesPayload(17L, Set.of(0, 9, 40), 3, true);
            var delta = new SyncFavoriteChangesPayload(18L, Set.of(12), Set.of(9));
            var rules = new ServerConfigStatusPayload(true, ServerRulesSnapshot.from(new NeoFavoriteItemsConfig()));
            var denied = new ServerConfigStatusPayload(false, null);
            full.write(buffer);
            delta.write(buffer);
            rules.write(buffer);
            denied.write(buffer);
            assertEquals(full, SyncFavoritesPayload.read(buffer));
            assertEquals(delta, SyncFavoriteChangesPayload.read(buffer));
            assertEquals(rules, ServerConfigStatusPayload.read(buffer));
            assertEquals(denied, ServerConfigStatusPayload.read(buffer));
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    @Test
    void rejectsInvalidSlotCountsBeforeReadingEntries() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            for (int size : new int[]{-1, 42}) {
                buffer.writeLong(1L).writeInt(size);
                assertThrows(IllegalArgumentException.class, () -> SyncFavoritesPayload.read(buffer));
            }
        } finally {
            buffer.release();
        }
    }
}
