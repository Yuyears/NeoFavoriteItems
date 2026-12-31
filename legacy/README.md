# Forge 1.12.2 移植记录

2026-12-31，基于 Yuyears 的 Neo Favorite Items、[QiuShuo 的 Forge 移植版](https://github.com/QiuShuo2233/Neo_favorite_items_Unofficial/tree/ba0ff6b) 和 [beipuo 的 Nova CLR](https://github.com/beipuo/NeoFavoriteItems-Nova/tree/d4ebd19) 适配。沿用仓库的 [GPL-3.0 许可证](../LICENSE)。

以维护者提供的 `neo_favorite_items-1.12.2-forge-2.0.0-dev.jar` 为功能基准，SHA-256 为 `ff25f746851dfdc2543815a2ab827a7c9b840e533d9e8e806ae379d1fb7f087b`。公开的社区源码仅到 1.5.3。两份 JAR 使用 Vineflower 1.11.1 对比后，54 个顶层类的反编译文本一致，直接复用公开源码。其余 67 个顶层类由提供的 JAR 恢复，部分局部变量名无法还原。修正了泛型、类型转换和槽位守卫的返回值，保留原包名、ASM 入口和资源。编译接口生成器改编自社区版的 Srg.java 和 build.py。

模组版本由 Gradle 的 minecraft_version 和 mod_version 生成，网络连接继续使用精确版本匹配。与社区开发版混装时不会启用同版本配对。移植沿用 NFI 配置和存档路径，切换版本前建议备份。

## 功能范围

本分支沿用原项目的槽位锁定、交互保护、渲染、服务端规则与死亡保留设置。物品跟随复用 common 中的 ItemLockTransfer，拆分锁定默认关闭。规则同步使用移动方式字段的第 2 位表示拆分锁定，快照仍占 13 字节。SlotLockApi 使用 1.12.2 的 EntityPlayer 参数。

NeoFavoriteItemsConstants.COMMUNITY_FEATURES 为 false。社区移植版的独立权限页、逐槽覆盖、饰品及随身包内部锁定、额外持久化与死亡模式、诊断界面及命令均不作为本分支功能开放。相关源码留待后续统一处理。Forge 事件、ASM 和第三方容器内的玩家槽位保护仍用于移植。

## 验证

- 在 Java 8、Forge 14.23.5.2860 下使用发行包。隔离专服仅绑定回环地址，完成启动、保存和停服。
- 隔离客户端打开配置界面，进入单人世界和背包。11 个核心目标全部应用。临时测试模组检查了快捷栏槽位 0 的 THROW、PICKUP，锁定时拒绝，解锁时放行。普通及扩展饰品槽位查询均已禁用。
- 内置服将 8 件物品拆分到两个槽位后，关闭拆分锁定时仅原槽锁定，开启时两槽都锁定。SlotLockApi 查询已锁槽返回 true，拒绝取出，允许插入另一未锁槽。
- 33 个可选兼容目标未安装。未验证整合包交互、独立专服多人联机与社区旧存档迁移。临时测试模组不随发行包分发。
