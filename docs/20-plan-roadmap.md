# Neo Favorite Items Roadmap

# Neo Favorite Items 路线图

Last updated: 2026-09-06

最后更新：2026-09-06

## Version Plan

## 版本计划

- Minecraft 1.21.1 (Java 21) supports Fabric and NeoForge. Forge 1.21.1 is archived at `907361f`.
- 当前维护 `1.21.1-dev` 和 `1.21.1-release`。Forge 1.21.1 停止维护，历史版本保留。
- Next port is 1.20.1. Check the branch, switch to `1.20.1-dev`, merge recent `1.21.1-dev` work, then port. Publish from `1.20.1-release`.
- 下一目标为 1.20.1。先核对分支，切到 `1.20.1-dev` 后合入近期改动，再开始移植。
- Defer 26.x (`26.1-dev`, `26.1-release`) pending dependency checks. Defer 1.12.x until version, scope, Java baseline and owner are confirmed.
- 26.x 等待依赖确认。1.12.x 暂缓，需先确定具体版本、功能范围、Java 基线和维护人。
- Each branch owns mappings, loader versions, Mixin signatures, and resources.
- 每个分支独立维护映射、加载器版本、Mixin 签名和资源。
- Port pure rules and tests first; port version-sensitive adapters separately.
- 先移植纯规则和测试，再单独移植版本敏感适配层。

## Artifact Naming

## 产物命名

```text
neo_favorite_items-<minecraft>-<loader>-<modVersion>.jar
```

## P0: Release And Porting

## P0：发布与版本移植

- [ ] Port and compile on `1.20.1-dev` after confirming loader support for that version.
- [ ] 确认 1.20.1 加载器范围后，在 `1.20.1-dev` 移植并编译。
- [ ] Run Fabric and NeoForge multiplayer matrix: client-only, server-only, both sides.
- [ ] 实测 Fabric、NeoForge 多人矩阵：仅客户端、仅服务端、双端安装。
- [ ] Validate Mouse Tweaks drag-click lock toggling on both supported loaders.
- [ ] 实测两个受支持加载器的 Mouse Tweaks 拖动点击锁定。
- [ ] Implement and validate Mouse Tweaks' public custom-screen interface for Beyond Dimensions storage screens, without depending on Mouse Tweaks private state.
- [ ] 为 Beyond Dimensions 存储界面实现并验证 Mouse Tweaks 公开自定义界面接口，不依赖 Mouse Tweaks 私有状态。
- [ ] Confirm the Industrial Foregoing filter-coordinate defect against the reported screen, prepare an upstream issue, and leave its repository unchanged.
- [ ] 对照实际界面确认 Industrial Foregoing 过滤坐标缺陷，准备上游 issue，并保持其仓库不变。
- [ ] Reproduce and diagnose Farmer's Delight cutting-board tool duplication and inventory-slot replacement with locked and unlocked hotbar slots.
- [ ] 分别使用锁定和未锁定快捷栏槽位，复现并诊断 Farmer's Delight 砧板工具重复和库存槽位顶替问题。
- [ ] Validate creative mode, containers, hotbar swaps, dragging, and external transfers on each branch.
- [ ] 在每个分支验证创造模式、容器、快捷栏交换、拖拽和外部转移。

Completed private runtime validation: Quark sorting/hotbar changer, Inventory Tweaks ReFoxed sorting, and Sophisticated Backpacks lock interaction. These are recorded in verification reports, not active TODOs.

已完成私下实机验证：Quark 整理/快捷栏切换、Inventory Tweaks ReFoxed 整理、Sophisticated Backpacks 锁定交互。结果记录在验证报告，不再作为待办。

## P1: Core Stability

## P1：核心稳定性

- [ ] Split `ServerFavoriteService` by responsibility: toggle, protection, transaction, and death handling.
- [ ] 按职责拆分 `ServerFavoriteService`：切换、保护、事务、死亡处理。
- [ ] Keep `InteractionGuardService` as the single interaction decision entrypoint.
- [ ] 保持 `InteractionGuardService` 为唯一交互判定入口。
- [ ] Add persistence schema version and fixture tests, retaining one-time legacy migration.
- [ ] 增加持久化 schema 版本和 fixture 测试，保留旧格式一次性迁移。
- [ ] Add invalid slot, revision, and player-context network tests.
- [ ] 增加非法槽位、revision 和玩家上下文网络测试。
- [ ] Define bypass-key semantics for complex moves and test `FOLLOW_ITEM`/`STAY_AT_POSITION`.
- [ ] 明确复杂移动旁路键语义并测试 `FOLLOW_ITEM`/`STAY_AT_POSITION`。
- [x] Check resources and Mixin registration for both loaders in CI.
- [x] 在 CI 增加双加载器资源和 Mixin 配置清单校验。

## P2: Maintenance And UX

## P2：维护与体验

- [ ] Remove unused helpers and repeated platform code only with concrete file-level scope.
- [ ] 仅在明确文件范围后清理未使用 helper 和平台重复代码。
- [ ] Gradually modernize overlay rendering during version ports.
- [ ] 在版本移植过程中渐进式现代化 Overlay 渲染。
- [ ] Evaluate feedback triggers and config UI only after core porting is stable.
- [ ] 核心版本移植稳定后再评估反馈触发和配置界面。

## Deferred

## 暂缓

- MixinExtras: reconsider only after measured cross-loader conflict or dependency convergence.
- MixinExtras：仅在实测跨加载器冲突或依赖收敛后重新评估。
- Custom overlay texture system: wait until renderer and version branches stabilize.
- 自定义 Overlay 纹理系统：待渲染和版本分支稳定后再评估。
- Generic compatibility for untested third-party mods: require a reproducible case.
- 未实测第三方模组的泛化兼容：必须先有可复现问题。

## Known Limitations

## 已知限制

- Favorite state covers player inventory slots only; container-owned slots remain unsupported.
- 收藏状态目前只覆盖玩家物品栏槽位，不支持容器自身槽位。
- Sophisticated empty-slot drag marking remains limited when Mouse Tweaks emits no drag-enter sample.
- 当 Mouse Tweaks 不发出拖动进入采样时，Sophisticated 空槽拖动标记仍有限制。
