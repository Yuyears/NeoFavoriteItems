# [NeoForge 1.21.1] 背包排序时，单个槽位拒绝写入可能导致物品重复和丢失

您好，在为 NeoFavoriteItems 适配 SophisticatedSorter 1.1.1 时，我们发现，如果其他模组取消了某个槽位的写入，排序仍会继续更新其余槽位。

## 复现步骤

1. 使用 JDK 21，将下方代码保存为 Repro.java，与 SophisticatedSorter-neoforge-1.21.1-1.1.1.jar 放在同一目录。
2. 运行 `java -cp SophisticatedSorter-neoforge-1.21.1-1.1.1.jar Repro.java`。
3. 控制台输出 `[B, B]`，随后抛出 `AssertionError: Inventory changed`。

示例直接调用发布包中的 SorterService，用模拟后端将索引 9、10 的物品从 [B, A] 排为 [A, B]。索引 9 拒绝写入，索引 10 仍被写入 B，导致 A 丢失、B 重复。预期跳过索引 9，保留 [B, A]。该示例无需启动游戏或安装 NeoFavoriteItems。

## 相关源码

- [SorterService.java 第 71–81 行](https://github.com/Tower-of-Sighs/SophisticatedSorter/blob/afbac080cb32025ef7e877e74c8c8c6342ae3d25/common/src/main/java/com/sighs/sophisticatedsorter/common/SorterService.java#L71-L81) 收集全部主背包槽位，排序后逐格写回，未确认写入结果。
- [CoreUtils.java 第 118–125 行](https://github.com/Tower-of-Sighs/SophisticatedSorter/blob/afbac080cb32025ef7e877e74c8c8c6342ae3d25/common/src/minecraft/java/com/sighs/sophisticatedsorter/utils/CoreUtils.java#L118-L125) 直接读取 Inventory.items，写回使用无返回值的 Inventory.setItem。这里没有实际的取出操作。
- [AbstractSortPlatformBackend.java 第 32–46 行](https://github.com/Tower-of-Sighs/SophisticatedSorter/blob/afbac080cb32025ef7e877e74c8c8c6342ae3d25/common/src/minecraft/java/com/sighs/sophisticatedsorter/utils/AbstractSortPlatformBackend.java#L32-L46) 在写回前校验排序结果，无法发现随后被取消的写入。

能否在排序前检查槽位的取放权限，或提供服务端槽位筛选接口，让其他模组提前排除受保护的槽位？感谢您抽时间查看。

<details>
<summary>Repro.java</summary>

```java
import com.sighs.sophisticatedsorter.common.*;
import java.lang.reflect.Proxy;
import java.util.*;

class Repro {
    public static void main(String[] args) {
        var items = new ArrayList<>(List.of("B", "A"));
        var backend = (SortBackend<?, ?, ?>) Proxy.newProxyInstance(
            SortBackend.class.getClassLoader(), new Class<?>[]{SortBackend.class},
            (proxy, method, a) -> switch (method.getName()) {
                case "inventorySize" -> 11;
                case "inventoryStack" -> items.get((int) a[1] - 9);
                case "sortStacks" -> { Collections.reverse((List<?>) a[0]); yield null; }
                case "setInventoryStack" -> {
                    if ((int) a[1] != 9) items.set((int) a[1] - 9, (String) a[2]);
                    yield null;
                }
                case "broadcastChanges" -> null;
                default -> throw new AssertionError(method);
            });
        new SorterService<>(backend).sort(null, null);
        System.out.println(items);
        if (!items.equals(List.of("B", "A"))) throw new AssertionError("Inventory changed");
    }
}
```

</details>
