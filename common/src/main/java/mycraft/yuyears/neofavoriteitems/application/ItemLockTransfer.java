package mycraft.yuyears.neofavoriteitems.application;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiPredicate;

public final class ItemLockTransfer {
    private ItemLockTransfer() {}

    // The final entry represents the cursor, never a persistent inventory index.
    public static Set<Integer> resolve(Set<Integer> locks, int[] before, int[] after,
                                BiPredicate<Integer, Integer> sameItem, boolean split) {
        Set<Integer> result = new HashSet<>();
        for (int source : locks) {
            if (before[source] == 0) continue;
            int remaining = after[source] > 0 && sameItem.test(source, source) ? after[source] : 0;
            if (remaining > 0) result.add(source);
            int moved = before[source] - remaining;
            if (moved <= 0 || (remaining > 0 && !split)) continue;

            int total = 0;
            int targets = 0;
            int destination = -1;
            for (int i = 0; i < after.length; i++) {
                if (i == source || after[i] == 0 || !sameItem.test(source, i)) continue;
                int gain = after[i] - (before[i] > 0 && sameItem.test(i, i) ? before[i] : 0);
                if (gain <= 0) continue;
                if (split) result.add(i);
                targets++;
                total += gain;
                destination = i;
            }
            // Double-click collection can combine several sources into the cursor.
            if (!split && targets == 1 && (total == moved || (destination == after.length - 1 && total > moved))) {
                result.add(destination);
            }
        }
        return result;
    }
}
