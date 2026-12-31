# Neo Favorite Items · Minecraft 1.12.2

此分支面向 **Forge 1.12.2 / Java 8**，实测 Forge 14.23.5.2860。请仅安装一个 `neo_favorite_items` JAR。客户端和服务端使用同一构建才能启用配对保护。独立客户端仍可使用本地锁定。

默认锁定键为左 Alt，旁路键为 Tab。配置位于 `config/NFI/`。核心保护加载记录位于 `logs/nfi-hooks.log`。未安装的可选模组显示为 ABSENT，尚未加载的类显示为 PENDING。

## 构建

使用 JDK 21 运行 Gradle Wrapper，编译目标为 Java 8。需要 Python 3 和 curl。

```powershell
.\gradlew.bat build
python .github/verify_packages.py
```

产物位于 `build/result/`。第一次构建按 [依赖清单](legacy/tools/dependencies.txt) 下载并验证编译依赖。构建工具使用 Forge 自带映射生成临时 SRG 编译接口，发行包不包含游戏、映射或依赖库。1.12.2 分支编译 [legacy](legacy/) 及原项目的 [ItemLockTransfer](common/src/main/java/mycraft/yuyears/neofavoriteitems/application/ItemLockTransfer.java)。

## 移植来源和验证范围

本分支只移植原项目功能。跟随物品模式下，`lockSplitStacks` 默认关闭。服务端可通过 `SlotLockApi` 查询玩家物品栏索引 0 至 40 的锁定和存取权限。社区版独有功能的源码保留，当前构建禁用。来源、许可证和实测范围见 [移植记录](legacy/README.md)。
