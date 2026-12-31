import mycraft.yuyears.neofavoriteitems.domain.InteractionRules;
import mycraft.yuyears.neofavoriteitems.domain.InteractionRules.Decision;
import mycraft.yuyears.neofavoriteitems.domain.LogicalSlotIndex;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.Collections;
import java.util.HashSet;
import java.util.Arrays;
import mycraft.yuyears.neofavoriteitems.NeoFavoriteItemsConfig;
import mycraft.yuyears.neofavoriteitems.ServerRulesSnapshot;
import mycraft.yuyears.neofavoriteitems.application.ItemLockTransfer;

public final class LegacyRulesCheck {
    public static void main(String[] args) {
        int[] before = {8, 0};
        int[] after = {4, 4};
        assert ItemLockTransfer.resolve(Collections.singleton(0), before, after, (i,j) -> true, false)
            .equals(Collections.singleton(0));
        assert ItemLockTransfer.resolve(Collections.singleton(0), before, after, (i,j) -> true, true)
            .equals(new HashSet<>(Arrays.asList(0, 1)));
        assert ItemLockTransfer.resolve(Collections.singleton(1), after, new int[]{4, 0}, (i,j) -> true, true).isEmpty();
        NeoFavoriteItemsConfig config = new NeoFavoriteItemsConfig();
        assert !config.slotBehavior.lockSplitStacks;
        for (NeoFavoriteItemsConfig.SlotMoveBehavior mode : NeoFavoriteItemsConfig.SlotMoveBehavior.values()) {
            for (boolean split : new boolean[]{false, true}) {
                config.slotBehavior.moveBehavior = mode;
                config.slotBehavior.lockSplitStacks = split;
                ServerRulesSnapshot rules = ServerRulesSnapshot.from(config);
                ByteBuf packet = Unpooled.buffer();
                try {
                    rules.write(packet);
                    assert packet.readableBytes() == 13;
                    packet.writeByte(7);
                    assert rules.equals(ServerRulesSnapshot.read(packet));
                    assert packet.readUnsignedByte() == 7;
                } finally {
                    packet.release();
                }
            }
        }
        assert LogicalSlotIndex.isValid(40) && !LogicalSlotIndex.isValid(41);
        assert InteractionRules.decide(1, 1, 0, 0, false, false) == Decision.ALLOW;
        assert InteractionRules.decide(1, 1, 0, 1, false, false) == Decision.SLOT_RESTRICTION;
        assert InteractionRules.decide(1, 1, 0, 0, true, true) == Decision.SERVER_RESTRICTION;
        assert InteractionRules.decide(1, 0, 0, 0, false, false) == Decision.DEFAULT_RESTRICTION;
        assert InteractionRules.pairTouches(1L << 35, 8, 35);
        assert !InteractionRules.pairTouches(1L << 34, 8, 35);
    }
}
