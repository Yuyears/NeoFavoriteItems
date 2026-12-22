# Neo Favorite Items 配置界面与可扩展渲染方案

> 历史临时方案文档（2026-09-06）。关键信息已整合到 `10-design-architecture.md`、`20-plan-roadmap.md`、`30-report-tests.md`、`31-report-verification.md` 和 `32-report-implementation-summary.md`；后续不再在此文档追加计划。

状态（2026-09-06）：配置 UI、递归 Section、四层 Layer 编辑、渲染管线、兼容层和音效反馈已实现并完成构建验证。Step 22 拒绝操作提示视效仍暂缓；Step 23 实机矩阵仍待执行。以下早期计划中的“当前限制/未完成”属于历史记录，以本节审查结论为准。

## 1. 目标

- 增加游戏内配置界面。
- 增加打开配置界面的可绑定按键。
- 客户端视觉配置尽量即时生效。
- 支持手动 Reload 和自动检测配置文件变化。
- 支持任意受限尺寸纹理、缩放、位置、颜色模式、裁剪和 z 层。
- 背景、边框、图标、文字和提示分别可配置。
- 主要逻辑放在 common，Fabric、Forge、NeoForge 平台代码保持薄。
- 渲染逻辑数据驱动、可批处理、低分配、便于未来 Minecraft 版本迁移。

## 2. 参考模组结论

参考 JAR 的可学习部分：

- 菜单、布局、控件、主题、动画分层。
- 自动布局、滚动面板、下拉框、滑块和 Toggle 控件。
- 菜单主题集中管理。
- 预览和实际渲染使用相同视觉概念。
- 槽位特效独立为专用渲染器。

不直接复制的部分：

- 静态全局配置字段。
- 控件点击后立即频繁写磁盘。
- 通过反射和静态状态维护页面栈。
- 平台、配置和渲染强耦合。
- 参考 JAR 资源标记为 All Rights Reserved，不复制代码和纹理。

## 3. 当前项目问题

当前项目已经具备：

- `NeoFavoriteItemsConfig`。
- common/client 配置文件管理。
- `OverlayStyle`、颜色、透明度、前后景配置。
- `OverlayRenderer` 和多个平台渲染器。
- 多种内置纹理。

当前限制：

- 配置界面不存在。
- 没有打开配置界面的按键。
- `OverlayStyle` 固定枚举，新增样式需要修改 `switch`。
- 输出绘制尺寸固定为 `16x16`。
- 位置固定为槽位左上角。
- 前景/背景只有一个布尔值，没有连续 z 层。
- 没有可组合的背景、边框、纹理、文字图层。
- 不同提示模式不能完全独立配置。
- Fabric、Forge、NeoForge 重复了大量绘制逻辑。
- 配置对象和平台 `ModConfigSpec` 存在双重来源风险。

## 4. 总体架构

```text
客户端按键/菜单入口
        |
        v
配置界面 -> ConfigDraft -> ConfigRuntime
                              |
                              v
槽位状态 -> OverlayRuleResolver -> OverlayInstance
                                      |
                                      v
                              Layout / Material / Layer
                                      |
                                      v
                              Render Command Pipeline
                                      |
                                      v
                            Common OverlayDrawEngine
                                      |
                                      v
                            Fabric / Forge / NeoForge 事件适配
```

common 负责：

- 配置模型和迁移。
- 状态解析。
- Profile、Layer、Placement、Material。
- 尺寸、位置、裁剪、可见性计算。
- 渲染命令收集、排序、缓存和绘制。

平台负责：

- 注册客户端事件。
- 注册按键。
- 获取屏幕和槽位。
- 获取平台按键状态。
- 将 `GuiGraphics` 和槽位适配器传给 common。

common 不依赖 Fabric、Forge、NeoForge API。

## 5. 配置界面

### 5.1 打开方式

新增客户端按键：

```text
neo_favorite_items.key.open_config
```

建议默认按键：`O`，用户可在 Minecraft 控制设置中重新绑定。

按键仅客户端注册。按下后打开：

```text
NeoFavoriteItemsConfigScreen(previousScreen)
```

平台事件优先使用原生屏幕事件，不新增 TitleScreen 或 SelectWorld mixin，除非平台事件无法插入入口。

### 5.2 页面分组

```text
Neo Favorite Items
├── General
├── Lock Behavior
├── Slot Behavior
├── Death Behavior
├── Overlay
│   ├── Locked
│   ├── Bypass Locked
│   ├── Lockable
│   ├── Unlockable
│   ├── Background
│   ├── Border
│   └── Preview
├── Feedback
└── Debug
```

第一版控件：

- StyledButton。
- StyledToggle。
- StyledSlider。
- StyledDropdown。
- ScrollPanel。
- ConfigSection。

先使用 Minecraft GUI 基础 API，动画和主题集中在少量控件中，不复制参考模组完整控件体系。

### 5.3 配置草稿和即时生效

```text
打开界面
  -> 创建 draft
  -> 修改控件
  -> 更新 draft
  -> 允许 live apply 的字段立即生效
  -> debounce 保存
  -> Apply 提交剩余字段
  -> Cancel 丢弃 draft
```

客户端视觉字段即时生效：

- Overlay 样式。
- 颜色和透明度。
- 缩放和位置。
- 背景和边框。
- 渲染顺序。
- 视觉反馈。
- 客户端音量和音调。

服务端权威字段：

- 锁定规则。
- 掉落和交互限制。
- 死亡保留。
- 槽位移动规则。

单机或本地服务端可以修改 common 配置；连接远程服务器时 common 配置只读。

### 5.4 保存策略

滑块拖动期间不逐帧写文件。用户停止修改约 300-500ms 后保存一次。

需要区分：

```text
loadedConfig
draftConfig
dirty
lastLoadedTimestamp
lastSavedTimestamp
externalChangeDetected
```

## 6. 配置 Reload

### 6.1 手动 Reload

配置页面提供 `Reload Config` 按钮：

1. 丢弃未提交 draft。
2. 调用 `ConfigManager.loadConfig()`。
3. 同步平台配置。
4. 刷新运行时配置、Overlay renderer 和预览。
5. 重新绑定控件值。

第一版不增加独立 Reload 按键，避免按键冲突；后续可增加：

```text
neo_favorite_items.key.reload_config
```

### 6.2 自动 Reload

使用客户端主线程 Tick 轮询，不引入后台 `WatchService` 线程。

每约 20 tick 检查 common/client 配置文件的 `lastModified`：

```text
文件变化 + 没有未保存修改 -> 自动 reload
文件变化 + 有未保存修改   -> 保留 draft，显示外部变化提示
```

保存成功后更新已知时间戳，避免把自身保存误判为外部变化。

## 7. 渲染模型

不继续扩展单一 `OverlayStyle` 枚举，改成 Profile + Layer。

### 7.1 OverlayProfile

模式：

```text
LOCKED
BYPASS_LOCKED
LOCKABLE
UNLOCKABLE
```

未来可增加：

```text
EMPTY_LOCKED
HOVERED
DISABLED
CUSTOM
```

每个 Profile 独立配置：

```text
enabled
layers
soundFeedback
```

### 7.2 OverlayLayer

```text
OverlayLayer
├── enabled
├── type
├── zIndex
├── placement
├── material
├── visibility
└── overflow
```

第一版图层类型：

```text
FILL       格子背景色
TEXTURE    图片
BORDER     格子边框
TEXT       提示文字
```

示例：

```text
LOCKED
├── FILL
├── BORDER
└── TEXTURE(lock.png)
```

### 7.3 Placement

```text
Placement
├── anchor
├── offsetX
├── offsetY
├── width
├── height
├── scale
├── allowOverflow
└── clipToSlot
```

锚点：

```text
SLOT_TOP_LEFT
SLOT_CENTER
SLOT_BOTTOM_RIGHT
SLOT_CENTER_LEFT
SLOT_CENTER_RIGHT
```

支持任意受限尺寸、非等比缩放、偏移、超出格子绘制和槽位裁剪。

建议上限：

```text
纹理源尺寸：128x128
单次绘制尺寸：64x64
scale：4.0
```

配置加载和运行时都进行 clamp。

### 7.4 Material 和颜色模式

```text
ColorMode
├── ORIGINAL
├── TINT
├── MULTIPLY
├── SOLID_ALPHA
├── GRAYSCALE
└── REPLACE
```

第一阶段实现 `ORIGINAL`、`TINT`、`MULTIPLY`、`SOLID_ALPHA`。`GRAYSCALE` 和 `REPLACE` 预留接口，必要时增加专用材质或 shader。

### 7.5 z 层和裁剪

用 `zIndex` 取代单一 `renderInFront`：

```text
背景色   z=0
格子内容 z=10
边框     z=20
锁定图标 z=30
提示文字 z=40
```

旧 `renderInFront` 配置加载时映射成默认 z 值，保持兼容。

`clipToSlot=false` 时允许溢出；开启时使用槽位矩形裁剪。裁剪状态需要按批次切换，避免每个图层重复启停 scissor。

GUI 层级契约：`zIndex` 只表达 NFI 内部排序，不参与全局 GUI 层竞争。`z=0` 在物品下；`z>=2` 共用固定的物品上方深度，数值继续增大不会接近或越过 tooltip。容器上层 overlay 必须在槽位/物品绘制完成后、tooltip 开始前提交，禁止使用 Screen Post/afterRender 回调。每条命令独立 `pushPose/popPose`，并在 `finally` 恢复 scissor 和 shader color，避免 overlay 与 tooltip 的背景、阴影、边缘效果相互污染。

## 8. 渲染管线和性能

```text
Collect
  -> Resolve
  -> Layout
  -> Cull
  -> Sort
  -> Emit
  -> Flush
```

### 8.1 RenderCommand

```text
OverlayDrawCommand
├── type
├── texture
├── destination rectangle
├── source rectangle
├── color
├── opacity
├── zIndex
├── clipToSlot
└── material flags
```

先收集命令，再按以下顺序排序：

```text
zIndex
  -> clip state
  -> draw type
  -> texture
  -> color mode
```

目标是减少：

- shader color 切换。
- 纹理切换。
- RenderType 切换。
- scissor 切换。
- pose push/pop。

每帧复用命令列表，避免每个槽位创建 Map 或大量短命对象。配置没有变化时复用已编译 Profile 和 Material。

不要一开始引入 GPU 实例化或复杂自定义管线。Minecraft GUI 场景先使用命令收集、排序和缓冲批处理；只有性能测试证明不足时，再增加自定义 RenderType。

### 8.2 纹理缓存

```text
TextureRegistry
├── ResourceLocation -> TextureMetadata
├── width
├── height
└── load status
```

三个平台共用纹理尺寸缓存。资源包重载时清理缓存；缺失纹理使用默认回退；超过尺寸上限的纹理拒绝或缩放。

## 9. Common 与平台边界

建议目录：

```text
common/render/model
  OverlayProfile
  OverlayLayer
  OverlayPlacement
  OverlayMaterial

common/render/logic
  OverlayRuleResolver
  OverlayLayoutResolver
  OverlayVisibilityResolver

common/render/pipeline
  OverlayFrameCollector
  OverlayCommandSorter
  OverlayDrawEngine

common/render/platform
  OverlayRenderBackend
  SlotRenderTarget
```

平台实现只提供：

```text
SlotRenderTarget
├── isPlayerInventorySlot
├── getLogicalSlotIndex
├── hasItem
├── getScreenLeft
└── getScreenTop
```

公共绘制逻辑不依赖平台事件 API。Fabric、Forge、NeoForge 渲染类只保留事件注册、槽位遍历和上下文传递。

## 10. 现有配置迁移

保留旧字段读取：

```text
lockedStyle
holdingKeyLockedStyle
highlightStyle
lockedOverlayColor
lockedOverlayOpacity
...
```

加载旧配置时转换成默认 Profile：

```text
lockedStyle -> lockedProfile.layers[texture]
highlightStyle -> lockable/unlockable profile.layers[texture]
```

不删除旧字段，避免升级丢失用户配置。

NeoForge/Forge 的 `ModConfigSpec` 与 `ConfigManager` 需要确定同步方向。推荐：

```text
ConfigManager = 运行时配置来源
ModConfigSpec = 平台启动和同步适配层
```

UI Apply 后必须同步平台配置，否则平台重载可能覆盖 UI 修改。

## 11. 实施阶段

### 阶段一：公共绘制引擎

- 抽出 `OverlayDrawEngine`。
- 抽出 `SlotRenderTarget`。
- 三平台复用同一套固定样式绘制。
- 保持现有配置行为不变。

验收：三平台显示结果一致，平台渲染类只剩事件和槽位适配。

### 阶段二：渲染命令管线

- 增加命令收集、排序、缓存。
- 增加纹理元数据缓存。
- 增加状态恢复和异常安全。

验收：固定样式功能不回归，命令数量和状态切换可通过 debug 日志检查。

### 阶段三：任意尺寸和图层

- 增加 Placement、锚点、缩放、偏移。
- 增加 zIndex、裁剪和 overflow。
- 增加 FILL、BORDER、TEXTURE。

验收：16x16、24x24、32x16、48x48 均正确；溢出和裁剪符合配置。

### 阶段四：配置界面和按键

- 增加配置屏幕。
- 增加打开配置按键。
- 增加 Overlay 预览。
- 增加独立 Profile 编辑。

验收：按键能打开界面，预览和真实槽位使用同一绘制引擎。

### 阶段五：即时生效和 Reload

- 增加 ConfigDraft。
- client 字段 live apply。
- debounce 保存。
- 手动 Reload。
- Tick 轮询自动 Reload。

验收：外部修改可被发现；未保存修改不会被静默覆盖；联机时 common 配置只读。

### 阶段六：颜色、动画和扩展材质

- 增加颜色模式。
- 增加 Profile 动画。
- 增加文字和提示层。
- 需要时增加自定义 RenderType。

验收：视觉扩展不修改平台代码，旧配置继续可读。

## 12. 测试和性能检查

纯逻辑测试：

- Placement 尺寸和缩放 clamp。
- 锚点和偏移计算。
- zIndex 排序。
- Profile 状态选择。
- clip/overflow 判定。
- 旧配置迁移。
- 外部配置变化与 dirty 状态冲突。

运行验证：

- Fabric、Forge、NeoForge 各启动一次。
- 窗口缩放和 GUI Scale 变化。
- 低分辨率、宽屏、容器类屏幕。
- 资源包纹理变化和缺失纹理。
- 热键打开、返回、Reload、Cancel。

性能关注：

- 每帧命令数量。
- 临时对象分配。
- 纹理/材质切换次数。
- scissor 切换次数。
- 配置 Reload 后缓存是否正确失效。

## 13. 非目标

第一版不做：

- 完整通用 ECS 框架。
- 自定义脚本语言。
- 任意外部文件路径纹理加载。
- GPU 实例化绘制。
- 复杂节点编辑器。
- 远程服务器配置修改。

先完成数据驱动图层、common 绘制管线、薄平台适配和稳定配置同步，再按性能和实际需求增加材质与动画。

## 14. 可实践的分步骤实现计划

以下步骤按依赖关系排列。每一步完成后都应能独立编译或运行验证，避免一次性重写全部渲染代码。

### Step 0：建立基线

目标：确认重构前项目状态可验证。

检查：

```text
common test
fabric compileJava
forge compileJava
neoforge compileJava
```

记录：

- 三个平台当前构建结果。
- 当前 Overlay 配置默认值。
- 当前 Overlay 样式截图。
- 当前三平台渲染器行为差异。

完成条件：基线测试结果保存；后续失败可以区分旧问题和新问题。

#### Step 0 执行记录（2026-08-22）

构建结果：

| 检查 | 命令 | 结果 |
|---|---|---|
| Common 测试 | `gradle.bat --configure-on-demand --no-daemon --no-build-cache :common:test` | `BUILD SUCCESSFUL`，4 个任务均为 `UP-TO-DATE` |
| Fabric 编译 | `gradle.bat --configure-on-demand --no-daemon --no-build-cache :fabric:compileJava` | `BUILD SUCCESSFUL` |
| Forge 编译 | `gradle.bat --configure-on-demand --no-daemon --no-build-cache :forge:compileJava` | `BUILD SUCCESSFUL` |
| NeoForge 编译 | `gradle.bat --configure-on-demand --no-daemon --no-build-cache :neoforge:compileJava` | `BUILD SUCCESSFUL`，任务为 `UP-TO-DATE` |

构建环境提示：

- Architectury Loom `1.13.469`。
- Architect Plugin `3.4.162`。
- Gradle 报告存在面向 Gradle 9 的弃用项；本次没有新增警告。

当前配置默认值（来源：`common/.../NeoFavoriteItemsConfig.java`）：

```text
general:
  lockEmptySlots = true
  autoUnlockEmptySlots = false
  allowItemsIntoLockedEmptySlots = false

lockBehavior:
  preventClick = true
  preventDrop = true
  preventQuickMove = true
  preventShiftClick = true
  preventDrag = true
  preventSwap = true
  allowBypassWithKey = true

slotBehavior:
  moveBehavior = STAY_AT_POSITION

deathBehavior:
  preserveLockedSlotContents = false

overlay:
  lockedStyle = MARK
  holdingKeyLockedStyle = MARK
  highlightStyle = BORDER
  lockedOverlayColor = 0xFAFF413C
  lockedOverlayOpacity = 0.70
  lockableHighlightColor = 0xC823E600
  lockableHighlightOpacity = 0.55
  unlockableHighlightColor = 0xB4FFC335
  unlockableHighlightOpacity = 0.65
  colorOverlayOpacity = 0.35
  bypassOverlayOpacityMultiplier = 0.35
  renderLockedOverlayInFront = true
  renderLockableHighlightInFront = true
  renderUnlockableHighlightInFront = true
```

当前渲染入口：

```text
Fabric:
  ScreenEvents.afterRender
  HudRenderCallback.EVENT

Forge:
  ScreenEvent.Render.Post
  Forge hotbar layered draw

NeoForge:
  ScreenEvent.Render.Post
  RegisterGuiLayers hotbar layer
```

当前共同基线：

- 三个平台均按玩家槽位遍历并绘制 Overlay。
- 普通槽位坐标来自屏幕左上角加槽位坐标。
- 热键栏坐标使用固定的 `20px` 槽间距。
- 纹理目标绘制尺寸固定为 `16x16`。
- 前后景通过 z 偏移布尔值选择。
- 当前没有独立背景层、边框层和命令批处理。

未完成项目：

- 本轮未启动客户端，因此未生成游戏内截图。
- 需要在后续 Step 1 或 Step 2 完成后，使用相同 GUI Scale 和窗口尺寸补充三平台截图基线。
- 本次只运行构建和只读检查，没有修改源码。

### Step 1：冻结现有渲染行为

目标：先把现有配置解释和状态判断固定下来，不在第一步同时改视觉效果。

涉及文件：

```text
common/src/main/java/.../render/OverlayRenderer.java
common/src/main/java/.../render/OverlayRenderDescriptor.java
common/src/main/java/.../NeoFavoriteItemsConfig.java
```

动作：

1. 保留现有 `OverlayStyle` 和旧配置字段。
2. 明确锁定、旁路、可锁定、可解锁四种状态的优先级。
3. 为颜色、透明度、前后景计算增加纯逻辑测试。
4. 不改变现有默认渲染结果。

完成条件：旧样式和旧配置行为有测试覆盖，后续新模型可以对照旧结果。

### Step 2：抽取 common 槽位目标

目标：让平台渲染器只负责获取槽位数据。

新增建议文件：

```text
common/src/main/java/.../render/platform/SlotRenderTarget.java
common/src/main/java/.../render/platform/SlotRenderTargetResolver.java
```

接口只描述渲染需要的数据：

```text
logicalSlot
hasItem
x
y
slotWidth
slotHeight
```

平台修改范围：

```text
fabric/.../FabricOverlayRenderer.java
forge/.../ForgeOverlayRenderer.java
neoforge/.../NeoForgeOverlayRenderer.java
```

保留平台特有内容：

- 事件注册。
- 玩家槽位识别。
- 屏幕坐标获取。
- 平台交互拦截。

删除平台特有内容：

- 颜色计算。
- 纹理绘制。
- Overlay 样式 `switch`。

完成条件：三个平台都能向 common 提供相同的 `SlotRenderTarget`。

### Step 3：建立统一材质和纹理缓存

目标：消除三平台重复的纹理尺寸读取和颜色处理。

新增建议文件：

```text
common/src/main/java/.../render/TextureMetadata.java
common/src/main/java/.../render/TextureRegistry.java
common/src/main/java/.../render/OverlayMaterial.java
```

动作：

1. `TextureRegistry` 按 `ResourceLocation` 缓存尺寸和加载状态。
2. 设置纹理源尺寸上限为 `128x128`。
3. 缺失纹理使用默认回退并记录一次日志。
4. 统一计算 tint、opacity 和 multiplier。
5. 使用 try/finally 恢复 RenderSystem 状态。

完成条件：纹理元数据只读取一次；现有样式绘制结果不变。

### Step 4：引入 Overlay Profile 和 Layer

目标：在不删除旧配置的前提下支持可组合图层。

新增建议文件：

```text
common/src/main/java/.../render/OverlayMode.java
common/src/main/java/.../render/OverlayProfile.java
common/src/main/java/.../render/OverlayLayer.java
common/src/main/java/.../render/OverlayPlacement.java
common/src/main/java/.../render/OverlayLayerType.java
```

第一版只支持：

```text
FILL
TEXTURE
BORDER
```

动作：

1. 为 `LOCKED`、`BYPASS_LOCKED`、`LOCKABLE`、`UNLOCKABLE` 创建默认 Profile。
2. 将旧 `OverlayStyle` 映射为单个 `TEXTURE` Layer。
3. 将旧 `renderInFront` 映射为默认 `zIndex`。
4. 增加宽高、偏移、缩放、锚点和 `clipToSlot`。
5. 对所有尺寸和缩放值做 clamp。

完成条件：旧配置无需迁移文件即可生成等价 Profile。

### Step 5：实现 common 渲染命令管线

目标：把“决定画什么”和“实际画”分开，并为批处理做准备。

新增建议文件：

```text
common/src/main/java/.../render/pipeline/OverlayDrawCommand.java
common/src/main/java/.../render/pipeline/OverlayFrameCollector.java
common/src/main/java/.../render/pipeline/OverlayCommandSorter.java
common/src/main/java/.../render/pipeline/OverlayDrawEngine.java
```

执行顺序：

```text
收集槽位 -> 解析 Profile -> 计算矩形 -> 可见性裁剪
         -> 按 z/裁剪/类型/纹理排序 -> 提交绘制
```

性能要求：

- 每帧复用命令列表。
- 配置不变时复用 Profile 和 Material。
- 不在槽位循环中读取文件或解析配置。
- 不为不可见图层创建绘制命令。
- 尽量合并相同纹理、颜色模式和裁剪状态。

完成条件：三平台调用同一 `OverlayDrawEngine` 后，固定样式表现一致。

### Step 6：加入任意尺寸、边界和颜色能力

目标：实现用户要求的实际定制能力。

先实现：

- 任意目标宽高。
- 锚点和偏移。
- `scale`。
- `allowOverflow`。
- `clipToSlot`。
- `zIndex`。
- FILL 背景。
- BORDER 边框。
- `ORIGINAL`、`TINT`、`MULTIPLY`、`SOLID_ALPHA`。

暂缓：

- 自定义 shader。
- GPU 实例化。
- 复杂材质编辑器。

完成条件：使用同一 Profile 可渲染 `16x16`、`24x24`、`32x16` 和 `48x48`，且裁剪和溢出行为正确。

### Step 7：配置状态和 Reload 服务

目标：让配置修改和外部文件 Reload 可控、可恢复。

新增建议文件：

```text
common/src/main/java/.../ConfigRuntimeState.java
common/src/main/java/.../ConfigReloadService.java
```

修改：

```text
common/.../ConfigManager.java
```

动作：

1. 增加配置快照或深拷贝能力。
2. 增加 dirty、已加载时间戳和已保存时间戳。
3. 增加 debounce 保存。
4. 增加显式 `reload()` 入口。
5. 每 20 tick 检查配置文件时间戳。
6. dirty 时不静默覆盖 draft。
7. Reload 后通知 Overlay renderer 清理运行时缓存。

平台同步：

- NeoForge/Forge：将 UI Apply 结果同步到 `ModConfigSpec`。
- Fabric：直接通过 common 配置文件和运行时对象同步。
- common 配置在远程服务器上只读。

完成条件：手动 Reload、自动 Reload、Cancel 和外部文件变化冲突都有确定行为。

### Step 8：实现配置界面基础框架

目标：先完成可用界面，再增加视觉装饰。

新增建议文件：

```text
common/src/main/java/.../client/gui/NeoFavoriteItemsConfigScreen.java
common/src/main/java/.../client/gui/ConfigSection.java
common/src/main/java/.../client/gui/StyledButton.java
common/src/main/java/.../client/gui/StyledToggle.java
common/src/main/java/.../client/gui/StyledSlider.java
common/src/main/java/.../client/gui/StyledDropdown.java
common/src/main/java/.../client/gui/ScrollPanel.java
```

第一版页面：

- General。
- Lock Behavior。
- Overlay。
- Feedback。
- Reload/Apply/Cancel。

控件先绑定 ConfigDraft；Overlay 页面先绑定四种 Profile 和预览，不一次性暴露全部高级字段。

完成条件：页面可打开、滚动、修改、预览、Apply、Cancel 和 Reload。

### Step 9：注册打开配置按键

修改：

```text
fabric/.../NeoFavoriteItemsFabricClient.java
forge/.../NeoFavoriteItemsForge.java
neoforge/.../NeoFavoriteItemsNeoForge.java
common/.../NeoFavoriteItemsConstants.java
common/src/main/resources/assets/neo_favorite_items/lang/en_us.json
common/src/main/resources/assets/neo_favorite_items/lang/zh_cn.json
```

动作：

1. 增加 `open_config` 按键 ID 和默认按键。
2. 三个平台分别注册按键。
3. 在客户端 Tick 检测按键点击边沿。
4. 已在配置界面时不重复打开。
5. 通过统一的客户端入口创建 Screen。

完成条件：三平台均可使用按键打开配置界面，控制设置中显示并可改绑。

### Step 10：加入主题、提示和预览

目标：让 UI 和 Overlay 具备定制化反馈，但不阻塞核心功能。

动作：

1. 增加 `ConfigUiTheme`，先提供 Default、Dark、High Contrast。
2. Profile 分别配置 tooltip、反馈音效和动画开关。
3. 使用真实 `OverlayDrawEngine` 绘制预览槽位。
4. 增加 TEXT Layer 前先完成文字裁剪和宽度限制。
5. 配置主题变更即时刷新控件。

完成条件：预览和游戏内槽位使用同一绘制引擎，主题切换不会改变业务状态。

### Step 11：删除重复代码并做兼容收尾

目标：确认平台薄化和旧行为没有回退。

动作：

1. 删除平台渲染器中已经迁移到 common 的绘制方法。
2. 删除重复纹理尺寸缓存和颜色计算。
3. 保留平台交互拦截代码。
4. 保留旧配置读取和 Profile 转换。
5. 检查 common 是否误引用平台 API。
6. 检查客户端类是否被服务端初始化路径加载。

完成条件：平台文件只保留事件、槽位解析和平台特有交互；旧配置可正常读取。

### Step 12：最终验证

构建：

```text
common test
fabric compileJava
forge compileJava
neoforge compileJava
```

功能验证：

- 按键打开、返回和重复打开保护。
- client 配置即时生效。
- common 配置联机只读。
- 手动 Reload。
- 自动文件变化检测。
- dirty draft 不被静默覆盖。
- Apply、Cancel、Reload 行为一致。
- 旧配置迁移。
- 缺失和超大纹理回退。

渲染验证：

- 16x16、24x24、32x16、48x48。
- 不同锚点和偏移。
- 槽内裁剪和溢出绘制。
- 背景、边框、纹理 z 顺序。
- 不同颜色模式。
- 宽屏、低分辨率和不同 GUI Scale。
- 普通容器、玩家背包和热键栏。

性能验证：

- 统计每帧命令数。
- 统计纹理和材质切换次数。
- 检查配置未变化时是否重复创建 Profile。
- 检查渲染循环是否产生明显临时对象。
- 检查资源包重载后纹理缓存是否失效。

每一步只推进到当前验收条件通过，再进入下一步。若某阶段引入平台兼容问题，优先回退到上一阶段的公共接口，不在平台类中复制实现。

## 15. Step 1-3 实施记录

### 已完成

- 新增 common `SlotRenderTarget`，统一承载逻辑槽位、物品状态、屏幕坐标和槽位尺寸。
- Fabric、Forge、NeoForge 的普通槽位绘制都通过 `SlotRenderTarget.standard(...)` 进入现有绘制逻辑。
- 保留现有 `OverlayStyle`、状态优先级、颜色计算和 `16x16` 输出行为。
- 新增 common `TextureRegistry`，统一纹理尺寸读取和缓存。
- 删除三个平台渲染器中的重复 `NativeImage` 读取、纹理尺寸 Map 和本地 `TextureSize` 记录。
- 纹理元数据增加 `128x128` 源纹理上限，超限回退到默认 `16x16` 元数据并记录警告。
- 新增 `SlotRenderTargetTest`，覆盖标准槽位尺寸和非法尺寸拒绝。

### 验证结果

```text
:fabric:compileJava       BUILD SUCCESSFUL
:forge:compileJava        BUILD SUCCESSFUL
:neoforge:compileJava     BUILD SUCCESSFUL
SlotRenderTargetTest      BUILD SUCCESSFUL
```

完整 `:common:test` 在当前 Windows 环境中被既有 `@TempDir` 测试阻塞：16 个测试无法创建 `C:\Users\24814\AppData\Local\Temp\junit*`，均为 `AccessDeniedException`。该失败发生在测试临时目录创建阶段，与本次渲染代码无关；新增测试已单独通过。

### 配置目录约束

Step 1-3 没有新增配置字段，因此没有改变现有配置路径。后续新增配置或拆分配置文件时统一使用：

```text
config/NFI/
├── common/
├── client/
├── overlay/
└── ui/
```

迁移规则：

1. 新文件只写入 `config/NFI/`。
2. 读取时先读 `config/NFI/`，再兼容旧的 config 根目录文件。
3. 旧文件只有在新文件成功写入后才删除。
4. 文件名和目录名集中放在 `NeoFavoriteItemsConstants`，不在 UI 或渲染器中硬编码。
5. 现有 common/client 配置在真正迁移时单独增加迁移测试，不与渲染重构混在同一个提交中。

## 16. Step 4-6 实施记录

### 已完成

- 新增 `OverlayProfile`、`OverlayLayer`、`OverlayPlacement`、`OverlayMaterial`，支持锁定状态、填充/纹理/边框层、任意宽高、锚点、偏移、缩放、溢出和 z 顺序。
- 新增 `OverlayFrameCollector` 和 `OverlayDrawEngine`。平台渲染器先批量提交槽位命令，再统一排序和绘制；平台侧只保留事件、槽位解析和交互状态。
- 新增颜色模式 `ORIGINAL`、`TINT`、`MULTIPLY`、`SOLID_ALPHA`。旧 `OverlayRenderDescriptor` 自动转换为默认 Profile，保持旧配置兼容。
- 新增 `CustomAssetRegistry`。客户端初始化时创建游戏根目录 `NFI Assets/`，扫描 `.png`、`.jpg`、`.jpeg` 并按 ID 稳定排序。
- 自定义材质只持久化文件名 ID，不持久化绝对路径。`resolveOrDefault` 在文件删除或不可用时返回默认材质 ID。

### 尚未接入 UI

刷新按钮、材质下拉框和本地图片上传到 `TextureManager` 属于配置界面阶段。UI 调用 `CustomAssetRegistry.refresh()` 后读取 `entries()`；选择保存前调用 `resolveOrDefault(selectedId, defaultId)`。本地图片上传必须在平台客户端层完成，并复用 `TextureRegistry` 的尺寸上限校验。

### 验证

`:common:compileJava`、`:fabric:compileJava`、`:forge:compileJava`、`:neoforge:compileJava` 已通过。资产单测使用项目 `build` 临时目录；完整 common 测试仍可能受当前环境禁止创建系统 JUnit Temp 目录影响。

## 17. Step 7 实施记录

### 已完成

- `ConfigManager.reload()` 提供手动即时重载入口，供配置界面的 Reload/Apply 按钮调用。
- `ConfigManager.reloadIfChanged()` 检测 common/client 配置文件的存在性、修改时间和大小变化；检测到外部编辑后立即替换运行时配置。
- 自动检测限制为每 500ms 最多一次，避免每帧重复文件系统查询。
- Fabric、Forge、NeoForge 客户端 Tick 统一调用 common reload 入口；渲染和交互继续通过 `getConfig()` 读取当前配置，因此重载后无需重启客户端。
- Reload 完成后刷新文件快照，模组自身写配置不会触发重复 reload。

### 行为约束

- 当前配置界面尚未建立 dirty draft，因此自动 reload 不会覆盖未提交的 UI 状态。配置界面加入草稿后，必须在 dirty 时暂停自动 reload，并由 UI 决定 Apply/Discard。
- 手动 Reload 只重读文件，不写回用户选择；无效字段继续沿用现有默认值并记录 load issue。

## 18. Step 8-10 实施记录

### 已完成

- 新增 common `NeoFavoriteItemsConfigScreen`，提供锁定/旁路/提示三类样式循环选择、Reload、Apply、Cancel 和材质目录刷新入口。
- 配置界面通过 `OverlayDrawEngine` 绘制预览槽位，预览和游戏内 Overlay 共用 Profile/Command 管线。
- 新增 Default、Dark、High Contrast 三种 `ConfigUiTheme`，主题切换即时改变界面背景、文字、控件和强调色。
- 三平台新增配置界面按键，默认 `O`，可在游戏控制设置中改绑。按键重复触发时不会打开多个配置界面。
- Apply 直接更新运行时 client 配置并写回文件；Reload 丢弃当前 Screen 草稿并重读文件；Cancel 不写入。

### 当前边界

材质刷新已接入 common 资产注册表并显示资产数量；本地图片上传为 Minecraft 动态纹理、材质 ID 持久化和真正下拉选择，留在后续 Overlay Material 配置步骤，避免本轮引入平台纹理生命周期代码。

## 19. Step 11-12 实施记录

### 兼容收尾

- 三个平台渲染器不再持有纹理尺寸缓存、NativeImage 读取或重复颜色/边框绘制逻辑；统一通过 common `OverlayDrawEngine`。
- common 代码未新增 loader API 依赖；Forge/NeoForge 特殊 FakePlayer 判断仍使用已有类名兼容逻辑。
- 旧 `OverlayRenderDescriptor` 和旧配置字段继续保留，Profile/Layer 管线通过兼容转换接入。
- `OverlayFrameCollector` 改为原地排序并复用命令列表，避免每帧复制排序缓冲。

### 验证结果

通过：

```text
:common:compileJava
:fabric:compileJava
:forge:compileJava
:neoforge:compileJava
指定渲染/资产单测
```

完整 `:common:test` 仍有 16 个既有临时目录测试受 Windows 环境限制失败：无法创建 `C:\Users\24814\AppData\Local\Temp\junit*`，错误为 `AccessDeniedException`。指定 `CustomAssetRegistryTest` 和 `SlotRenderTargetTest` 已通过。

`build -x test` 已完成编译、打包前任务；四个 `remapJar` 因同一系统 Temp 权限失败，不是 Java 编译或源码错误。

### 尚未进行的运行时验证

未启动实际 Minecraft 客户端，因此按键打开、不同 GUI Scale、资源包热重载和真实动态材质上传仍需运行时手测。当前静态构建和 common 逻辑测试通过。

## 21. 测试环境补救记录

系统 `C:\Users\24814\AppData\Local\Temp` 对当前沙盒账号不可写，导致 JUnit `@TempDir` 和 Loom `remapJar` 临时文件失败。将 `JAVA_TOOL_OPTIONS` 设置为：

```text
-Djava.io.tmpdir=D:\\MC\\ModProjects\\CodexWorkSpace\\NeoFavoriteItems\\build\\test-tmp
```

后，完整 `:common:test` 的 113 项测试全部通过，完整 `build`（含 common、Fabric、Forge、NeoForge remapJar）也通过。该限制是执行环境权限问题，不是项目测试或源码问题。

## 22. malilib 参考修正

参考 `malilib-neoforge` 的 `GuiBase`、`GuiConfigsBase`、`WidgetConfigOption`、`ConfigButtonOptionList`、`ConfigColor` 和 `ConfigFloat` 后，配置页修正为：

- 配置标签与控件分离，采用行式布局，不再只显示无上下文的循环按钮。
- 预览区域独立于配置控件，使用槽位背景、物品图标和 Overlay 管线共同绘制。
- Ctrl/Alt 按键状态直接读取 Screen 当前修饰键状态；Ctrl 映射旁路样式，Alt 映射锁定样式。
- 颜色和透明度具有独立控件，透明度使用原生滑块，颜色使用可循环的颜色预设控件。
- 所有新增标题、标签、按钮和按键名称均进入 `en_us`/`zh_cn` lang 文件。

当前仍未复制 malilib 的完整滚动配置列表和通用 Widget 框架；后续扩展配置分组时应沿用“配置行 + 专用控件 + 说明文本”的模式。

## 23. 配置页与 HUD 修正

- 三平台 Hotbar Overlay 现在检查 `Minecraft.options.hideGui`；F1 隐藏 HUD 时不再绘制快捷栏 Overlay，容器 Screen 内 Overlay 仍按原规则绘制。
- 配置 Screen 覆盖 `renderBackground`，禁用 Screen 默认模糊背景；仅绘制有边界的配置面板，标题、标签和控件不再落在模糊层下。
- 配置页增加 Profile 分页切换：常态、Ctrl 旁路、Alt 锁定提示。每页独立选择样式；颜色和透明度控件仍可在当前页继续扩展为完整 Profile 参数。
- 预览优先读取真实 Ctrl/Alt 修饰键状态，未按键时使用当前 Profile 的默认预览状态。
- 颜色按钮打开 RGB 三滑块弹层；Profile 选项页可循环切换常态、Ctrl 旁路和 Alt 锁定提示。

## 20. 最终审计与查漏补缺

### 本轮补修

- 修复 `OverlayPlacement.allowOverflow` 只存字段、不参与布局的问题。关闭溢出时，目标矩形现在限制在槽位内；开启时保留偏移并受 `64x64` 绘制上限约束。
- 配置界面保存父 Screen，Cancel/关闭后返回原页面，不再强制回到空 Screen。
- 增加 dirty draft 标记。配置界面修改期间自动 reload 暂停；Apply/Cancel/Reload 后清除 dirty，避免外部文件变化静默覆盖未提交选择。
- 自动 reload 后配置界面在非 dirty 状态同步控件和预览。
- 增加 `OverlayPlacementTest` 覆盖溢出限制、偏移和尺寸上限。

### 已覆盖范围

- common 槽位目标、Profile/Layer、Placement、Material、颜色模式、z 排序、批量命令收集、纹理元数据缓存。
- 三平台渲染适配、配置按键、配置 Screen、主题、预览、手动 Reload、自动 Reload。
- `NFI Assets` 目录创建、图片扫描、稳定排序和缺失材质默认 ID 回退。
- 旧配置字段和旧 `OverlayRenderDescriptor` 兼容转换。

### 仍未完成且已明确记录

- Screen 目前是首版 Overlay 控制页，不是计划中的完整 General/Lock/Death/Feedback/Debug 分组编辑器。
- 自定义图片尚未上传为 `DynamicTexture`、映射 `ResourceLocation` 或真正参与 Overlay Material；当前只有目录刷新和资产发现层。
- 主题暂为 Screen 会话级状态，尚未写入 `config/NFI/ui/`。
- TEXT/tooltip 与动画仍未接入 Overlay Layer；GRAYSCALE/REPLACE、配置 debounce 保存、联机 common 只读和运行时材质切换已具备基础实现，Step 23 仍需实机确认。
- 未启动实际 Minecraft 客户端，GUI Scale、低分辨率、资源包热重载和三平台按键/返回流程仍需人工运行验证。

### 决策审计

- 没有引入 ECS、WatchService、GPU 实例化或新依赖；符合 common 高复用、平台薄化和低复杂度目标。
- `OverlayFrameCollector` 原地排序减少分配，但 scissor 和 pose 仍按命令切换；当前规模可接受，只有 profiling 证明瓶颈时再批处理状态段。
- Forge/NeoForge 平台配置规范仍与 `ConfigManager` 并存；本轮未扩展新配置字段，避免新增同步冲突。后续真正引入 Profile 配置时必须先统一同步方向。

## 24. 后续未实现功能计划

以下步骤继续使用 Step 0-12 的编号，按依赖顺序执行。先完成配置数据和同步，再扩展 UI 和动态材质；不要在 Screen 内保存平台专属对象或绝对路径。

### Step 13：建立 NFI 配置控件库

目标：配置页面只负责声明分组、分页和数据绑定，通过组合公共控件完成界面，不再在 Screen 内手写每个按钮、滑块和弹层。

范围：

```text
common/client/ui/
├── layout/
│   ├── NfiConfigPanel
│   ├── NfiConfigSection
│   ├── NfiConfigRow
│   └── NfiScrollPanel
├── control/
│   ├── NfiTabs
│   ├── NfiDropdown
│   ├── NfiSlider
│   ├── NfiToggle
│   ├── NfiNumberField
│   ├── NfiColorButton
│   ├── NfiColorPicker
│   └── NfiIconButton
└── binding/
    ├── NfiValueBinding
    └── NfiValidationResult
```

动作：

1. 先从当前配置 Screen 抽出配置行、Tabs、滑块、下拉、滚动面板、颜色按钮和 RGB 弹层；不预造尚无调用方的控件。
2. `NfiConfigRow` 统一处理 label、说明 tooltip、控件区域、Reset 按钮、dirty 标记和禁用原因。
3. `NfiValueBinding<T>` 只定义 `getDraft`、`setDraft`、`getDefault`、`validate`；控件不直接依赖 `ConfigManager` 或平台配置类。
4. 控件只操作 draft。即时预览、debounce 保存、Apply/Cancel 由页面级 controller 统一协调。
5. 所有尺寸、间距、颜色和 hover/focus 状态集中到 `NfiUiTheme`；控件自身不硬编码页面坐标。
6. 支持键盘焦点、Tab 导航、Esc 关闭弹层、滚轮、tooltip 和 Narration；下拉/色盘使用最高绘制层并抢占输入。
7. 用一个 `NfiComponentGalleryScreen` 或测试页展示全部实际控件及禁用、错误、hover、focus 状态，开发环境可打开，发布入口不暴露。
8. 将当前 `NeoFavoriteItemsConfigScreen` 迁移到组件库，删除原 Screen 内重复控件实现。

设计边界：

- 不实现通用 ECS、反射表单生成器、任意插件 Widget API 或完整 malilib 克隆。
- 页面仍显式声明配置行，保证布局和行为可读、可调试。
- Minecraft 原生 `AbstractWidget` 能覆盖的交互直接复用；只封装 NFI 一致样式、绑定和组合行为。

验收：新增配置项时只需声明 binding、label、tooltip 和控件类型；Screen 不新增专用按钮类或直接操作 `ConfigManager`；组件画廊在不同 GUI Scale 下无重叠、裁剪或输入穿透。

测试：binding 默认值/校验/dirty、下拉选择和关闭语义、滑块 clamp、颜色弹层 Cancel、滚动范围和 focus 顺序。视觉与输入行为做客户端运行验证。

#### Step 13 实施记录（2026-08-25）

已完成可支撑后续配置页的基础组件库：

- `binding/NfiValueBinding`、`NfiValidationResult`：统一 draft 读写、默认值、校验和变更通知；组件层不依赖 `ConfigManager`。
- `control/NfiTabs`、`NfiCycleButton`、`NfiDropdown`、`NfiSlider`、`NfiToggle`、`NfiNumberField`、`NfiColorButton`、`NfiColorPicker`、`NfiIconButton`：复用 Minecraft 原生 Button/EditBox/Slider；下拉支持展开、有限可见项、滚轮及键盘选择，数字输入通过 binding 校验。
- `layout/NfiConfigPanel`、`NfiConfigSection`、`NfiConfigRow`、`NfiScrollPanel`：集中行坐标、label/control 分栏、分组标题、滚动 clamp、scissor 渲染和子控件输入转发。
- `layout/NfiWidgetGroup`：支持组件或子组任意嵌套；相对项随父组整体移动，绝对项保持屏幕坐标。`NfiConfigPanel` 已基于该组布局。
- `NfiUiTheme`：组件库统一主题 token；当前提供 Default、Dark、High Contrast。
- `NeoFavoriteItemsConfigScreen` 已改为组合上述组件；删除 Screen 内 `OpacitySlider`、`ColorSlider` 和各类 cycle 方法。Screen 仅保留 draft 生命周期、预览、Apply/Cancel/Reload 和资产刷新协调。
- 增加 binding、Dropdown、ScrollPanel 与嵌套组单测，覆盖有效修改、非法值拒绝、相同值不触发 dirty、默认值/reset、下拉键盘关闭、滚动 clamp，以及相对/绝对子组移动语义。

没有加入完整前端盒子模型；当前嵌套组 + 配置行已覆盖布局，Step 18 出现动态测量需求时再补最小 `padding/gap/axis/align`。组件画廊未暴露；客户端视觉验证随 Step 18 完整编辑页执行。当前 RGB 弹层支持 Esc 关闭，但 HSV、Alpha、Hex 和完整 Confirm/Cancel 颜色事务仍属于 Step 19；Dropdown 的纹理缩略图、边缘翻转和最高层输入抢占仍属于 Step 17。

验证：focused binding 测试和 `:common:compileJava` 通过；四平台完整构建结果见本轮最终验证记录。

#### Step 13 补充实现与渲染前置（2026-08-25）

- 配置已按权威性迁移到 `config/NFI/server/server-rules.toml`、`config/NFI/client/rendering.toml`、`config/NFI/client/logic.toml`；旧根目录单文件和 common/client split 文件仅作迁移源。按键继续由 Minecraft `options.txt` 管理。
- 渲染配置建立 `locked`、`bypass`、`lockable`、`unlockable` 四个独立 Profile；均可持久化 style、color、opacity、colorMode、opacityBehavior、anchor、offset、width/height、scale、rotation、zIndex、overflow、clip。
- Ctrl 旁路默认 `MULTIPLY_LOCKED`，保持旧行为 `locked.opacity × bypass.opacity`；可切换 `FIXED`，此时使用旁路 Profile 自己的固定透明度。
- `OverlayPlacement -> OverlayDrawCommand -> OverlayDrawEngine` 已贯通 rotation；ProfileCompiler 按 ConfigManager revision 缓存不可变 Profile，渲染热路径不解析配置、不构造 Profile。
- `TINT` 是亮度着色：CPU 首次按 Rec.709 亮度生成目标色动态纹理并缓存；`NATIVE` 保留材质原色；`MULTIPLY` 使用 GPU 颜色乘法。旧 `ORIGINAL` 作为 NATIVE 兼容值保留。
- TINT 变体使用 16 项 LRU，颜色拖动不会无限累计动态纹理；资源管理器变化和显式纹理缓存清理会释放所有生成纹理。
- 当前 Screen 四页已独立编辑 style、color、opacity、colorMode，预览和三平台真实渲染共用 Profile 管线。其余几何字段已可通过 `rendering.toml` 生效，完整控件排列留 Step 18。
- 任意宽高比、非 16 倍数资源在管线层可按真实纹理 UV 和独立 width/height 渲染；源图限制为最大边长 1024、最大总像素 1048576，屏幕渲染尺寸仍限制 64 GUI px。`NFI Assets` 的 PNG/JPG 动态上传、增量释放和 materialId 选择仍属 Step 16，不能误报为已完成。
- 统一语义 Z 层级：`BELOW_ITEM=0`、`ITEM=1`、`ABOVE_ITEM=2`。0 在容器 `renderSlot` HEAD 绘制，物品随后覆盖；1 保留给 item 且不能配置；>=2 在物品后批量绘制，数值只影响 NFI 内部排序。用户小数输入直接截断，负数归零，截断为 1 时提升为 2，上限 1000。

### Step 14：统一 Profile 配置来源（已完成，2026-08-25）

目标：让常态、Ctrl 旁路、Alt 锁定提示真正拥有独立且可持久化的配置，而不是只在 Screen 中切换旧字段。

动作：

1. 定义 `OverlayProfileConfig`，包含 `style/materialId`、颜色、透明度、位置、尺寸、缩放、锚点、裁剪、溢出和 zIndex。
2. 在 client 配置中建立 `locked`、`bypassLocked`、`lockable`、`unlockable` 四个 Profile；UI 第一阶段展示前三页，解锁提示页保留数据入口。
3. 旧 `lockedStyle`、`holdingKeyLockedStyle`、`highlightStyle` 字段只作为迁移源；新配置缺失时转换一次并写入新文件。
4. 明确 `ConfigManager` 是唯一运行时来源。Forge/NeoForge `ModConfigSpec` 仅负责加载事件适配，不再反向覆盖 UI Apply 后的数据。
5. 新 Profile 配置写入 `config/NFI/overlay/profiles.toml`，不继续扩充旧 config 根目录文件。

验收：重启客户端后每个 Profile 的颜色、透明度、位置、缩放和样式保持；旧配置升级结果与旧渲染一致；三平台读取结果相同。

测试：旧配置迁移、新配置 round-trip、非法范围 clamp、Forge/NeoForge 同步方向。

实现记录：

- `ConfigManager` 是唯一配置权威；四个 Profile 统一写入 `config/NFI/client/rendering.toml`，不再重复写旧 `[overlay]` 字段。该路径遵循后续客户端/服务端配置分类决策，替代早期拟定的 `config/NFI/overlay/profiles.toml`。
- 旧根配置、旧 common/client split 和旧 `[overlay]` 字段仍可读取；新 Profile 缺失时执行一次迁移并写回，之后运行时只读取 Profile。
- 四个 Profile 独立 round-trip style、color、opacity、colorMode、opacityBehavior、anchor、offset、width/height、scale、rotation、zIndex、overflow、clip。`materialId` 与动态材质有效性强相关，保留到 Step 16 一次接入，避免当前产生不可用配置值。
- 配置读取边界会拒绝 NaN/Infinity/非正尺寸，clamp 透明度，并重写有效值；zIndex 继续执行截断、负数归零、1 提升为 2。运行时编译器仍保留防御性回退。

### Step 15：编译 Profile 并接入实际渲染（已完成，2026-08-25）

目标：让 UI 修改的完整 Profile 同时影响预览、容器槽位和快捷栏。

动作：

1. 增加从 `OverlayProfileConfig` 到不可变 `OverlayProfile` 的编译步骤。
2. 配置版本未变化时复用编译结果；Reload/Apply 时才重编译。
3. `OverlayRenderer` 按状态直接选择编译后的 Profile，逐步移除 `OverlayRenderDescriptor` 兼容桥的运行时主路径。
4. 将位置、缩放、任意宽高、裁剪、溢出和 zIndex 接入真实槽位与快捷栏。
5. 配置变化后清理必要的纹理元数据和 Profile 缓存，不清理无关资源。

验收：预览和实际槽位像素布局一致；三种状态切换使用各自 Profile；每帧不解析配置、不重新创建 Profile。

测试：Profile 状态选择、配置编译、布局边界、缓存失效。

实现记录：

- `OverlayProfileCompiler` 按 `ConfigManager.revision` 缓存不可变 Profile；每帧只做状态选择和命令提交，不解析配置、不重建 Profile。
- Profile 的位置、任意宽高、缩放、旋转、锚点、裁剪、溢出、颜色模式与 zIndex 已同时进入预览、容器槽位和快捷栏管线。
- Profile 状态选择收敛到 common `OverlayRenderer.resolveProfile`，三平台适配层只提供槽位坐标、物品状态和按键状态；修复了 Fabric 空槽 Alt 提示与 Forge/NeoForge 不一致。
- 容器和快捷栏均按真实渲染阶段处理层级：`z=0` 在 vanilla item 前绘制，`z>=2` 在 item 后绘制；`z=1` 保留给 item。快捷栏物品前阶段使用三平台薄 `Gui.renderSlot` Mixin，坐标识别和布局位于 common。
- 已删除无调用的 `OverlayRenderDescriptor` 兼容桥，实际渲染只走 Profile -> Layer -> DrawCommand 管线。
- 单测覆盖配置迁移/round-trip/非法值修复、Profile 编译缓存、布局边界、Z 阶段和快捷栏坐标识别；三平台运行时视觉检查仍并入 Step 23 总验收。

### Step 16：动态自定义材质生命周期（已完成，2026-08-25）

目标：让 `NFI Assets` 中的 PNG/JPG 真正成为 Overlay Material。

动作：

1. common 保留资产扫描和稳定 ID；新增客户端 `CustomTextureManager` 负责解码、尺寸校验、上传、替换和释放动态纹理。
2. 刷新时比较资产快照，只重载新增或变化的文件，释放被删除文件对应的动态纹理。
3. 对 PNG、JPG/JPEG 做格式、最大源尺寸、像素数量和读取失败校验。
4. 将资产 ID 映射到内部 `ResourceLocation`，配置只保存资产 ID。
5. 找不到、删除、损坏或超限时回退到当前 Profile 的默认预设材质，并显示非阻塞提示。
6. 客户端资源重载和退出时释放动态纹理，避免 TextureManager 泄漏。

验收：刷新后无需重启即可使用图片；覆盖同名文件会更新；删除选中图片会自动回退；反复刷新不会增加未释放纹理。

测试：资产 diff、ID 稳定性、删除回退、格式和尺寸拒绝；实际纹理上传做客户端运行验证。

实现记录：

- `OverlayProfileConfig.materialId` 保存 `preset:<name>` 或 `custom:<filename>`；旧 style 仍作为兼容迁移源。
- `CustomTextureManager` 在客户端解码 PNG/JPG/JPEG，验证签名、1024 边长和 1,048,576 像素上限；刷新按文件 size/mtime diff，仅新增/变化文件重新上传，被删除或变化旧纹理立即 release。
- 动态纹理使用稳定 SHA-256 ResourceLocation；`TextureRegistry` 读取动态尺寸，TINT 管线可直接读取动态源图，任意宽高继续生效。
- 自定义材质不存在、损坏或超限时不阻断游戏；刷新会将 Profile materialId 回退为对应 preset，并保存配置。资源管理器变化时懒刷新并释放旧动态纹理。
- 当前退出钩子由 TextureManager 生命周期兜底；独立客户端 shutdown hook 留 Step 23 运行时收尾验证。

### Step 17：预设与自定义材质统一下拉菜单（已完成，2026-08-25）

目标：实现接近 malilib 右上角配置切换器的紧凑下拉控件。

动作：

1. 新增通用 `NfiDropdown<T>`，支持当前值、展开列表、滚动、键盘导航、Esc 关闭和屏幕边缘翻转。
2. 数据源先列预设材质，再列 `NFI Assets` 自定义材质；两类使用同一个选择模型。
3. 下拉项显示名称、来源和小型纹理缩略图；缺失项显示回退状态。
4. 下拉菜单旁放刷新图标按钮；刷新后保留仍存在的选择，否则立即回退。
5. 下拉层在其他控件之上绘制，并正确抢占鼠标事件和裁剪区域。

验收：预设/自定义材质可在同一菜单选择；刷新、滚动、键盘和小分辨率布局正常；展开列表不被面板或模糊层遮挡。

实现记录：

- `NfiDropdown` 支持动态 setValues、键盘上下/Enter/Esc、滚动窗口、选项 renderer、屏幕底部自动翻转和弹层 Z 提升。
- Profile 材质列表统一拼接 preset/custom；刷新按钮触发扫描、动态上传、删除释放及缺失回退，当前选择仍存在则保留。
- 自定义缩略图 renderer API 已提供，具体缩略图视觉由 Step 19/23 统一主题验收补齐。

### Step 18：完整 Profile 分页编辑器（已完成，2026-08-25）

目标：常态、Ctrl 旁路、Alt 锁定提示分别独立编辑全部参数。

动作：

1. 使用顶部 Tab 或左侧分页导航，不再用单按钮循环 Profile。
2. 每页使用相同配置行组件：Label、说明 tooltip、专用输入控件和 Reset 按钮。
3. 提供材质下拉、颜色、透明度、offset X/Y、width/height、scale、anchor、clip、overflow 和 layer/z 选择。
4. 页面切换只切换当前 draft 视图，不写文件、不重建动态纹理。
5. 使用滚动面板适配 GUI Scale 和低分辨率；底部 Apply/Cancel/Reload 固定可见。
6. Alt 页区分可锁定和可解锁提示；必要时拆为两个子页，避免共享一个颜色和透明度。

验收：所有 Profile 字段可编辑、Reset、Apply、Cancel、Reload；分页互不污染；窗口缩放后控件不重叠。

实现记录：

- 四个 Tab 共用同一套控件绑定，独立编辑 material、style、color、colorMode、opacity、opacityBehavior、anchor、offset X/Y、width/height、scale、rotation、zIndex、overflow、clip。
- Anchor 提供九点选择：左上、上中、右上、左中、中心、右中、左下、下中、右下，覆盖用户要求五个核心锚点并保留边中间定位。
- Reset 当前 Profile、Reload、Apply、Cancel 均写入/读取 draft 边界；材质刷新不会把页面切换成隐式共享状态。
- 控件行高压缩至 22px，底部操作栏跟随窗口高度，避免小分辨率下固定按钮覆盖配置行；几何字段继续保留运行时防御性回退。

### Step 19：完整 RGB/HSV 颜色选择器

目标：把当前 RGB 三滑块弹层升级为可精确输入的颜色控件。

动作：

1. 弹层提供 HSV 色盘、Hue 滑条、Alpha 滑条和颜色预览。
2. 提供 RGB/RGBA 数值输入与十六进制输入，输入共享同一颜色模型。
3. 支持旧值、新值对比、确认、取消和恢复默认。
4. 弹层位于最高 UI 层，点击外部关闭时不得误触下方控件。
5. 颜色修改即时更新预览，但只修改 draft；Apply 后才持久化。

验收：HSV、RGB、Hex 相互转换一致；Alpha 正确；取消恢复原值；边界输入不会产生非法颜色。

测试：颜色空间转换、Hex 解析、clamp 和取消语义。

实现记录：

- `NfiColorPicker` 改为 RGBA + HSV 滑块、Hex 输入、Apply/Cancel/Reset 的 draft 弹层；编辑只更新弹层 draft，Apply 才写回 Profile。
- 弹层按屏幕上下空间自动选择展开方向；底部操作栏下移 3px，保留底部留白。
- `NfiValueBinding` 暴露默认值读取，颜色取消和恢复默认不绕过绑定校验/dirty 回调。
- 中英文新增 Hex 标签，颜色标题更新为 RGBA/HSV。
- 完整构建暂未通过：本地 Gradle 在 Loom `Failed to provide intermediate mappings` 阶段失败，未进入 Java 编译；需修复映射缓存/网络后复跑。

### Step 20：完整配置分组与权限（已完成，2026-08-29）

目标：补齐最初计划中的 General、Lock Behavior、Slot Behavior、Death Behavior、Feedback、Debug 和 UI Theme 配置分组；不按单个配置项拆页。

动作：

1. 复用 Profile 页配置行和滚动面板，不建立第二套控件体系；Behavior、Feedback、Debug 采用同页分组或折叠区块。
2. client 视觉/反馈/UI 字段允许即时预览；common 规则字段仅在本地服务端或单机可编辑。
3. 连接远程服务器时 common 字段只读，并显示配置来源；不尝试修改远端配置。
4. UI 主题写入 `config/NFI/ui/theme.toml`，启动和 Reload 时恢复。
5. 所有 Label、tooltip、枚举显示名和错误提示使用 i18n，不直接显示 enum 名称。

验收：所有现有配置字段都有明确页面；远程联机权限正确；主题和语言切换后布局正常。

### Step 21：即时生效、debounce 保存和外部冲突（已完成，2026-08-31）

目标：完成计划中尚缺的完整 draft 生命周期。

动作：

1. 建立显式 `loadedConfig`、`draftConfig`、`dirty`、`externalChangeDetected` 和时间戳状态。
2. 视觉字段修改后即时编译 draft Profile 并刷新预览/实际渲染。
3. 滑块拖动期间不写文件；停止修改 400ms 后合并保存一次。
4. dirty 时检测到外部文件变化，暂停自动覆盖并显示 Reload/Keep Draft 选择。
5. Apply 强制保存；Cancel 恢复打开前运行时状态；Reload 丢弃 draft 并重读全部拆分配置。
6. 保存使用临时文件和原子替换，避免中断造成半文件。

实现记录：配置页在最后一次修改后 400ms 执行一次客户端 draft 合并保存；保存更新文件快照，不触发自身外部变更提示。打开页面时记录客户端快照，若 debounce 已写入后执行 Cancel，则恢复快照并保存，保证 Cancel 语义不变。Apply 复用同一合并路径，不重复写入。

收尾记录（2026-09-01）：视觉和客户端反馈字段修改时立即更新运行时配置并递增编译 revision，磁盘写入仍保持 400ms debounce。外部变化与 dirty draft 冲突时暂停自动保存，显示“保留当前修改”；Reload 丢弃 draft，Keep Draft 明确认可以当前 draft 覆盖外部版本。common、client/rendering、client/logic 三类文件统一使用同目录临时文件和原子替换，不支持原子移动的文件系统回退为同目录替换；临时文件在失败路径清理。

验收：连续拖动只产生一次最终写入；Cancel 可完全恢复；外部变化不会静默覆盖；自身保存不会触发重复 reload。

测试：debounce 时序、dirty 冲突、Apply/Cancel/Reload、原子写入失败恢复。

### Step 22：拒绝操作提示视效和剩余颜色模式（部分完成）

目标：完成颜色模式；拒绝 GUI/HUD 操作时播放一次短暂提示视效。该视效不是 Profile 常态动画。

动作：

1. 保留已完成的 `GRAYSCALE`、`REPLACE` 和 OKLab TINT 动态纹理实现。
2. 复用现有拒绝操作反馈入口，在拒绝发生时记录短生命周期客户端状态。
3. 提示视效只覆盖被拒绝的目标槽；结束后不保留每槽常驻状态。
4. 不增加 Profile 常态动画、TEXT Layer 或 Profile 悬浮提示；这些均不在当前需求内。

验收：颜色模式输出正确；拒绝点击时出现一次短暂视效，常态无动画；三平台复用同一 common 状态与绘制路径。

实现记录：GRAYSCALE、REPLACE 和 OKLab TINT 已完成并复用动态纹理缓存。误加入的 Profile 常态动画、覆盖文字和悬浮提示已撤销。拒绝操作触发式提示视效仍待实现。

### Step 23：运行、性能和兼容验收（构建/自动测试完成，实机矩阵待执行）

目标：对完整配置与渲染功能做最终交付验证。

动作：

1. Fabric、Forge、NeoForge 各启动客户端，逐项检查按键、分页、下拉、色盘、Reload、Cancel 和材质刷新。
2. 验证 F1、普通 HUD、被其他 HUD 覆盖、容器、玩家背包、快捷栏和资源包重载。
3. 覆盖 GUI Scale、低分辨率、宽屏、语言切换和窗口 resize。
4. 验证 16x16、24x24、32x16、48x48、64x64，裁剪与溢出、前后层和边界偏移。
5. 记录每帧命令数、Profile 编译次数、动态纹理数量、纹理/clip 状态切换和临时分配。
6. 使用仓库可写临时目录执行完整 `clean build`、113+ common 测试和三平台 remapJar。

验收：没有未释放动态纹理、每帧配置解析或 Profile 重编译；三平台行为一致；完整构建和运行检查清单通过。

## 25. 计划状态与后续顺序

已完成并清理为历史记录：

- Step 0–12：基线、common 槽位、纹理缓存、Profile/Layer、渲染管线、任意尺寸、Reload、配置页、按键、主题预览、兼容收尾和构建验证。
- Step 13–21：控件库、统一默认值、Profile 编译、动态材质、下拉与分页、颜色选择器、配置分组、即时生效和外部冲突处理。
- Step 26：AE2/WCWT 外部库存薄兼容；WCWT 已完成实机确认。

暂缓项：

- Step 22 中仅保留“拒绝操作时的短暂提示视效”；不实现 Profile 常态动画、覆盖文字或 Profile tooltip。

执行顺序：

优先级：

```text
P0  Step 23（实机、性能和兼容矩阵）
P1  Step 27（多渲染层 List + 嵌套配置树）
After Gate Step 23: 实现并验证 Step 27
Deferred  Step 22（拒绝操作提示视效）
```

Step 13 先稳定页面拼装方式。Step 14-18 构成用户当前请求的最小完整闭环：独立 Profile、实际渲染参数、自定义材质、统一下拉和完整分页。Step 19-22 在核心闭环稳定后推进，避免具体页面继续积累一次性控件。

## 26. 外部库存直接写入兼容方案

当前状态（2026-09-02）：common 已增加 `InventoryMutationContext`、`MutationDecision` 和 `ExternalInventoryGuard`。WCWT 直接对 `inventory.items.get(i)` 返回的 `ItemStack` 调用 `split/grow`，但其四个读写循环都会先调用 `AEBaseMenu.isPlayerInventorySlotLocked(i)`。先前 Mixin 错误注入 `MEStorageMenu`，而目标方法实际声明在 `AEBaseMenu`，因此注入未生效。三平台目标已修正为 `appeng.menu.AEBaseMenu`，只把 NFI 收藏槽并入 WCWT 已有锁槽判定；仍需实机确认。

### 26.1 问题边界

部分模组不经过 `Inventory.setItem`、`Inventory.removeItem`、`Slot` 或容器点击流程，直接操作玩家背包底层列表：

```java
inventory.items.get(slot).split(count);
inventory.items.get(slot).grow(count);
inventory.items.set(slot, stack);
```

普通事件总线无法自动捕获任意 Java 字段和 `ItemStack` 原地变更。仅替换 `Inventory.items` 列表也无法覆盖 `get(slot)` 后对 `ItemStack` 的 `split/grow`。

因此不设计全局代理。采用统一 common 守卫加少量兼容挂点，保证行为可解释、跨版本迁移成本可控。

### 26.2 统一事件与守卫模型（common）

新增轻量 `InventoryMutationContext` 和 `ExternalInventoryGuard`，不依赖 JEI、AE2 或具体加载器：

- `beforeExtract(player, inventory, slot, stack, source)`：外部逻辑从玩家槽取出物品前调用。
- `beforeInsert(player, inventory, slot, incoming, source)`：外部逻辑写入玩家槽前调用。
- `afterMutation(...)`：仅用于同步、调试和统计，不承担阻止逻辑。
- `source` 使用稳定枚举（如 `EXTERNAL_TRANSFER`、`RECIPE_TRANSFER`、`AUTOMATION`），未知来源按外部移动处理。

守卫内部只调用 `ServerFavoriteService`/`InteractionGuardService`，复用旁路键、空槽锁定、收藏锁和重路由规则。事件返回 `ALLOW`、`DENY`、`REROUTE`，不直接修改库存。

### 26.3 自动覆盖范围

common/平台现有入口继续接入统一守卫：原版 `Inventory`、`Slot`、`AbstractContainerMenu`，平台标准库存 API，以及 AE2 `InternalInventory`/ME 菜单入口。遵守这些库存契约的模组自动获得保护。

### 26.4 直接访问方的兼容适配

对直接操作 `Inventory.items` 的模组，只在其语义完整的服务端方法上添加薄 Mixin：

- WCWT：`WcwtTerminalPullService.extractFromPlayerInventory`、`insertIntoPlayerInventory`。
- AE2：配方填充服务端实际写入玩家背包的方法，而不是客户端 JEI 按钮。
- 新模组：必须先有可复现调用链，再新增对应兼容类。

优先使用 `@WrapOperation`/`@Redirect` 包住实际提取或插入操作；没有 MixinExtras 时使用最小 `@Inject` 做目标槽预检查。禁止全局 Mixin `ItemStack.split/grow`，禁止拦截所有 `Inventory.items` 访问。

兼容 Mixin 只负责解析槽位、调用 common 守卫和保留剩余堆栈；锁定规则、重路由、纠正同步全部留在 common。

### 26.5 失败与兜底策略

- 未识别来源或无法解析目标槽：不猜测槽位，不阻止正常游戏逻辑；记录一次限频 debug 日志。
- 兼容 Mixin 失效：保留原行为并在兼容报告中标记未覆盖，不启用高风险全局代理。
- 禁止 tick 轮询后回滚作为正式保护方案；它会产生同步闪烁、物品重复/丢失窗口。
- 拒绝外部写入后，按现有同步机制发送背包/容器纠正，不吞掉未处理堆栈。

### 26.6 可维护性约束

- common 只维护一套判定逻辑；平台代码只做事件注册和 Mixin 挂接。
- 每个第三方兼容类对应一个明确模组和一个服务端写入语义，目标方法与版本映射写入兼容清单。
- 目标方法变更时，启动检查报告失配；不得静默扩大注入范围。
- 兼容代码不引用客户端 JEI 类，保证服务端可加载和多人游戏安全。

### 26.7 实施步骤

1. 抽取 `InventoryMutationContext`、`MutationDecision`、`ExternalInventoryGuard` 到 common。
2. 将现有玩家背包外部移动判断迁移到统一入口，保持旧行为测试通过。
3. 接入原版 `Inventory`/`Slot` 和平台标准库存 API，增加插入、提取、重路由测试。
4. 为 WCWT 增加服务端兼容 Mixin，覆盖 `split/grow/items.set` 所在的两个高层方法。
5. 追踪 AE2 标准配方填充实际服务端写入点，确认目标为玩家背包后再增加 AE2 兼容 Mixin。
6. 建立兼容矩阵：普通点击、JEI/EMI 转移、自动合成、空槽锁、持物锁、旁路键、单人/多人。
7. 对每个适配点加入失配日志和最小回归测试；未覆盖模组记录为已知限制，不引入全局代理。

验收标准：NFI 规则只存在 common；WCWT/AE2 直接底层写入可阻止或重路由；未适配模组不改变原行为；三加载器构建和核心测试通过。

## 27. Profile 多渲染层 List 与嵌套配置树方案

状态：非 UI 核心步骤 1–6、8 已完成；Layer UI 步骤 7 已完成基础实现（2026-09-05），最终构建/实机收尾步骤 9 尚未完成。Step 28 不再作为独立计划，全部内容并入本节。

### 27.1 定位与目标

- Brainstorming 角色：general strategist。
- 目标对象：后续渲染配置重构 Phase；本节是规划和评审依据，不是运行时实现。
- 执行约束：`task` 仍是唯一执行单元；本节及其分步仅用于规划、展示和拆分后续任务。

把每个 Profile 从“一个可变渲染配置”改为“1 至 4 个有序 Layer 配置”。同一状态可叠加不同材质、颜色、位置、尺寸和层级，同时保持现有 Profile 选择、渲染命令管线和三平台薄适配结构。

核心目标：

1. 每个 Profile 始终至少有一个有效 Layer，最多四个。
2. 第一层不可删除；第二至第四层可删除；只允许尾部追加新层，暂不提供拖拽排序。
3. Add、Reset、非法配置回退和首次生成必须复用同一套 Profile 标准 Layer 工厂。
4. 配置使用真正的 TOML array-of-tables，不采用 indexed-table，也不同时维护两套新格式。
5. 配置只在加载、Apply、Reload 或 revision 变化时归一化和编译；渲染热路径只消费不可变 Layer 列表。

### 27.2 方案比较与结论

候选方案：

1. `[[profile.<name>.layers]]` TOML array-of-tables：结构与内存 List 一致，顺序天然稳定，追加和截断语义明确。采用。
2. `[profile.<name>.layers.0]` indexed-table：较容易套用当前 section 解析，但索引空洞、删除重编号和人工编辑语义较差。不采用。
3. 旧 `[profile.<name>]` 保留第一层，再增加 overlays：兼容表面简单，但第一层和其余层具有两套读写路径、Reset 和校验规则。不采用。

推荐格式示意：

```toml
schemaVersion = 2

[[profile.locked.layers]]
materialMode = "MATERIAL"
materialId = "preset:mark"
color = "rgba(255,85,85,255)"
opacity = 1.0
colorMode = "NATIVE"
anchor = "SLOT_TOP_LEFT"
offsetX = 0.0
offsetY = 0.0
width = 16.0
height = 16.0
scale = 0.5
rotationDegrees = 0.0
zIndex = 2
allowOverflow = false
clipToSlot = false

[[profile.locked.layers]]
materialMode = "MATERIAL"
materialId = "preset:heart"
color = "rgba(255,255,255,180)"
opacity = 1.0
colorMode = "NATIVE"
anchor = "SLOT_CENTER"
offsetX = 0.0
offsetY = 0.0
width = 16.0
height = 16.0
scale = 0.75
rotationDegrees = 0.0
zIndex = 3
allowOverflow = false
clipToSlot = false
```

`schemaVersion` 只标识 rendering 配置结构版本。旧文件没有该字段时走旧单层迁移；新版本写出后只保留 array-of-tables 规范格式。

### 27.3 数据模型与默认值

建议模型：

```text
OverlayConfig
  locked: ProfileConfig
  bypass: ProfileConfig
  lockable: ProfileConfig
  unlockable: ProfileConfig

ProfileConfig
  layers: List<OverlayLayerConfig>  // 归一化后 1..4
```

`OverlayLayerConfig` 承接当前单层 Profile 的可编辑渲染字段：materialMode、materialId、color、opacity、colorMode、opacityBehavior、anchor、offset、width/height、scale、rotation、zIndex、overflow 和 clip。当前 `style` 只作为旧格式兼容迁移字段保留在读取边界；v2 不再写出 `style`，材质唯一来源是 materialMode + materialId，缺失回退由对应 Profile 的标准 Layer 提供。

标准 Layer 必须由四个明确工厂提供：

- `standardLockedLayer()`：当前 Locked 模组默认配置。
- `standardBypassLayer()`：当前 Ctrl/Bypass 模组默认配置。
- `standardLockableLayer()`：当前 Alt 锁定提示模组默认配置。
- `standardUnlockableLayer()`：当前 Alt 解锁提示模组默认配置。

这些工厂是唯一默认值来源，并同时服务于：

- 新配置首次生成。
- 旧单层配置迁移。
- Profile 缺失、非 List、空 List 或归一化后无有效项时的回退。
- UI “添加 Layer”。
- UI “重置当前 Profile”；重置结果固定为仅含一个对应标准 Layer。
- 单字段非法时的字段级默认值。

Add 必须创建新的标准 Layer 实例，不得复用共享可变实例，也不得复制当前第一层。这样用户修改新增层不会污染默认对象或其他层。

### 27.4 配置读取与归一化

每个 Profile 独立执行以下流程；一个 Profile 损坏不得使其余三个回退：

1. 读取结构版本和 Profile 原始节点。
2. 若发现旧 `[profile.<name>]` 单层字段，迁移为一个候选 Layer。
3. 若新节点不是 array-of-tables、List 缺失或 List 长度为零，直接使用对应标准 Layer 组成单元素 List。
4. 顺序扫描候选项。只接受 table/object 项；非 table 项、空 table、只含未知字段的 table 视为非法项并剔除。
5. 对结构有效的项逐字段解析。单个字段非法不删除整层，而是用对应标准 Layer 的同字段修复，并记录一次聚合加载提示。
6. materialMode 与 materialId 作为一个关联字段组校验；组合矛盾、ID 语法非法或预设不存在时回退为该 Profile 标准材质。自定义文件暂时不存在不令整层非法，继续走现有自定义材质缺失回退流程。
7. opacity clamp 到 0..1；offset 和 rotation 拒绝 NaN/Infinity；width、height、scale 必须有限且大于零；zIndex 执行现有规则：负数归零、1 归一化为 2、上限 1000。
8. 非 Bypass Profile 的 opacityBehavior 强制归一化为 FIXED，规范配置不写该字段；Bypass 的每个 Layer 可独立选择 FIXED 或 MULTIPLY_LOCKED。
9. 收集有效 Layer，达到四个后停止加入；其余有效项计为“超过上限并截断”，不进入内存模型。
10. 若剔除后有效长度为零，使用对应标准 Layer 组成单元素 List。
11. 将结果复制为可变 draft；进入渲染管线前再编译为不可变 `List.copyOf(...)`。

“非法项”和“非法字段”必须区分：

- 非法项：不是 table、没有任何已知字段、无法形成 Layer 身份。整项删除。
- 非法字段：Layer 结构成立，但某个已知值类型、范围或枚举错误。只修复该字段。
- 文件级 TOML 语法错误：结构化解析器无法形成文档时，整个 rendering 文件加载失败；保留备份并使用四个 Profile 的标准单层配置，不尝试猜测损坏文本。

归一化完成后，在下一次 Apply、Reload 修复保存或自动规范写回时，以临时文件加原子替换写出规范格式。运行时仍保留现有防御性 fallback，不能因为配置边界漏检而崩溃。

### 27.5 Codec 与兼容边界

array-of-tables 不应继续散落在 `ConfigManager` 的 section 字符串分支中。新增一个 common 内聚的 rendering codec，职责仅包括：

- 旧单层与新 List 格式识别。
- Layer table 解码、字段归一化和加载问题聚合。
- `schemaVersion = 2` 规范写出。
- 每 Profile 1..4 层不变量。

优先复用当前配置解析基础设施并把 array-of-tables 支持集中到 codec；不得在四个 Profile 或三个平台复制解析逻辑，也不得扩张成通用 TOML 框架。若现有行解析无法可靠处理 array-of-tables、转义和语法错误，则改用 common 可固定版本的结构化 TOML parser；不得直接依赖 Forge/NeoForge 随加载器提供且版本不同的 NightConfig，因为 Fabric 不保证存在同一运行时。

旧格式兼容策略：

- 读取旧单层，生成一元素 List，行为与迁移前像素输出一致。
- 首次成功保存后写为 v2 array-of-tables，不再双写旧字段。
- v2 文件回到旧模组版本不保证可编辑；升级前原文件通过原子写入备份保留一次。
- 未知字段只记录并忽略；规范写回时不保留，避免未知数据进入运行时模型。

### 27.6 配置页布局与交互

Profile 页布局顺序：

1. “自定义材质”保持 Profile 页第一行，只出现一次，不复制到每个 Layer。
2. Layer 1 分组。
3. 分隔线。
4. Layer 2..4 分组。
5. 最后一个 Layer 后显示“添加 Layer”按钮；达到四层时整个按钮行不创建、不占高度。

每个 Layer 使用现有配置行控件拼装，外层增加轻量 section/group：

- 组标题显示“渲染层 1/4”等本地化文本。
- Layer 1 标题行不提供删除操作。
- Layer 2..4 的标题行右侧放删除按钮；按钮只删除该索引项，不清空其他层。
- 分隔线只位于相邻 Layer 之间，不在第一层顶部或最后层底部额外重复。
- 删除后后续索引前移；列表顺序即同 zIndex 下的稳定绘制顺序。
- 暂不添加拖拽、上移、下移、复制、折叠和 Layer UUID；这些需求出现后再扩展。

添加行为：

- 点击后 append 对应 Profile 的新标准 Layer。
- 使用单调时间计算 200ms 冷却，不依赖系统墙钟。
- 冷却期间按钮保持禁用视觉并拒绝键盘、鼠标和重复 release 事件；不能只在回调末尾做 debounce。
- 成功添加后重建当前 Profile 的行布局、保持当前 Tab、clamp 滚动位置并将新 Layer 标题滚入可见区。
- 达到四层后立即移除添加按钮；并发或重复事件仍需在数据修改入口再次检查 `< 4`。

删除行为：

- 数据入口拒绝索引 0、越界索引和删除后长度小于 1 的请求。
- 删除不需要确认弹窗，因为修改只作用于 draft，Cancel 可恢复；Apply 才持久化。
- 删除弹层已打开的 Layer 时，先关闭其下拉、颜色面板和焦点，再重建行，避免悬空控件继续接收输入。

Reset/Reload/Apply/Cancel：

- Reset 当前 Profile：替换为一个对应标准 Layer。
- Reload：重新读取、迁移并归一化磁盘 List。
- Apply：验证 draft 仍满足 1..4 后保存并递增 revision。
- Cancel：恢复打开页面前的完整四 Profile Layer 快照。

### 27.7 渲染编译与性能

`OverlayProfileCompiler` 从单个配置编译改为遍历归一化后的最多四个 Layer：

1. 每个 Layer 独立生成 `OverlayLayer` 和对应 DrawCommand。
2. 先按现有 zIndex 渲染阶段分流：0 在 item 下，1 保留给 item，2 及以上在 item 上。
3. 同一阶段按 zIndex 升序；同一 zIndex 使用 List 原始顺序稳定排序，后面的 Layer 后绘制。
4. Preview、容器槽位和 HUD 必须调用同一编译结果，禁止 UI 另写单层预览逻辑。
5. revision 未变化时复用不可变 Profile；每帧不解析配置、不归一化、不复制 List、不扫描自定义材质。
6. 单个激活状态每槽最多提交四个 NFI Layer；批处理仍按材质、颜色模式、裁剪和阶段组合，避免每层恢复全部 GPU 状态。

Layer 数量上限同时是 UI 限制、配置边界限制和运行时防御限制，三处引用同一个 common 常量，不能分别硬编码 `4`。

### 27.8 风险与缓解

- 配置迁移丢值：迁移前后编译命令和像素参数做等价测试；首次 v2 写入前保留旧文件备份。
- 部分坏项拖垮整个 Profile：结构级剔除、字段级修复，并按 Profile 独立 fallback。
- 弹层和删除后悬空输入：删除/切页前统一关闭 Layer 所属 transient UI。
- 连点器超过四层：UI 冷却只是体验层，数据入口再次执行 max check。
- 多层造成状态切换增加：最多四层，编译缓存和命令批处理保留；实机记录命令数和 GPU 状态切换。
- zIndex 顺序不稳定：显式稳定排序，以原 List 索引作为最终 tie-breaker。
- 默认值漂移：标准 Layer 工厂是配置创建、Add、Reset、迁移和修复的唯一来源。
- 平台耦合：配置模型、codec、归一化、编译和排序全部留 common；平台层不感知 List 结构。

### 27.9 验证矩阵

配置与迁移测试：

- 四个旧单层 Profile 迁移后均为一层，所有字段 round-trip 不变。
- 缺失 List、非 List、空 List、全非法项均回退为对应标准单层。
- 合法项夹杂非法项时只删除非法项，保留顺序。
- 单字段非法时只修复该字段；其他字段不变。
- 0、1、4、5、超大量候选项分别得到 1、1、4、4、4 个有效 Layer。
- 非 Bypass opacityBehavior 归一化为 FIXED；Bypass 每层正确 round-trip。
- v2 保存再加载完全等价；规范写出只使用 array-of-tables。

UI 测试：

- 第一层无删除按钮；第二至第四层可删除。
- 1..3 层显示 Add；4 层不创建 Add 行。
- 200ms 内重复 mouse/key action 只添加一次；冷却后可再次添加。
- 添加、删除、Reset、切 Tab、滚动、窗口缩放后布局和焦点正确。
- 删除打开下拉或颜色面板的 Layer 不残留弹层、不穿透点击。

渲染测试：

- 一层输出与重构前一致。
- 四层使用不同材质、颜色模式、位置、旋转和裁剪时均显示。
- z=0 在 item 下，z>=2 在 item 上；同 z 按 List 顺序稳定覆盖。
- Preview、容器和 HUD 使用同一 Layer 顺序。
- revision 不变时编译对象复用；每帧无配置解析和 List 分配。
- Fabric、Forge、NeoForge 完整构建及多快捷栏兼容回归通过。

### 27.10 分步骤实施计划

1. 建立 `ConfigNode`、`SectionNode`、`RowNode`、布局结果和 `SectionHandle`；让当前 Profile 四组先消费统一树布局，保持像素、滚动和点击行为不变。
2. 统一标题、行控件、标签、可见性、滚动范围和弹层命中测试；删除旧索引坐标计算。Section 支持有限深度嵌套，默认上限 3。
3. 定义 `MAX_PROFILE_LAYERS`、Profile List 模型和四个标准 Layer 工厂；补默认值与 1..4 不变量测试。Layer 1 不可删除，Layer 2–4 可删除。
4. 抽取 rendering codec，增加 v2 array-of-tables 读取、规范写出和旧单层迁移；完成损坏结构、非法项、字段修复、截断与原子备份测试。
5. 将 Overlay 配置、draft copy、sameValues、Reset、Apply、Reload 和外部变更检测切换到 List；保持单层行为不变。
6. 修改 `OverlayProfileCompiler`，编译最多四层并实现 zIndex + List 顺序稳定排序；Preview、容器和 HUD 共用结果。
7. 将 Profile 页面迁移为 `Layer -> 材质/颜色/几何与层级/溢出与裁剪` 嵌套树；增加分隔线、Add/Delete、200ms 冷却、焦点清理和滚动定位。
8. 删除 active-section 专用状态、旧单层桥接字段和重复序列化分支；旧格式只留在 codec migration boundary。
9. 执行配置迁移、UI、渲染、性能、三平台构建和实机矩阵；确认后将本节状态更新为实现记录。

实施记录（2026-09-02）：

- 新增递归布局基础节点 `NfiConfigNode`、`NfiConfigSectionNode`、`NfiConfigRowNode` 和统一 `NfiConfigLayout`；当前 `NfiConfigPanel` 的 Section、行、可见性、滚动范围和标签位置已消费同一布局结果。
- 新增 `OverlayLayerList`，提供标准 Layer 归一化、空列表回退、非法 null 项剔除和最多四层截断；`Overlay` 已保留四个 legacy 单层字段，并提供按 `OverlayMode` 获取有界 Layer 列表的过渡访问。
- 增加 Layer List 边界与深拷贝单测；codec、ProfileCompiler 已切换到多层模型。
- 完成 array-of-tables 过渡 codec：读取 `[[profile.<mode>.layers]]`，逐项归一化、剔除 null/非法项并截断到四层；旧 `[profile.*]` 单层格式仍可读取并迁移为第一层。
- `OverlayProfileCompiler` 已消费有界 Layer 列表，按 `zIndex` 稳定排序并复用现有命令管线；第一层继续由 legacy profile 视图兼容驱动，额外层已可进入编译结果。
- Apply/Reload/save 路径已同步 Layer 列表与第一层 legacy 视图；UI 已暴露 Layer 选择、添加和删除操作，添加/删除有 200ms 冷却，Layer 1 不可删除，最多四层。当前 Layer 行仍是选择器，四组配置尚未视觉嵌套到对应 Layer 外层 Section，列为最后 UI 收尾项。

开放问题：当前无阻塞决策。拖拽排序、复制 Layer、折叠分组和超过四层均明确留到出现实际需求后再评估。

## 28. 计划合并说明

原 Step 28“可嵌套配置 Section”已并入 Step 27，不再单独执行或验收。其结构模型、统一布局、展开状态、焦点/弹层处理和验收要求均以 Step 27 为准，避免 Layer List 与配置树各自维护一套布局系统。

### 28.1 目标

- Section 支持任意有限深度嵌套，默认限制深度为 3，避免误配置造成无限递归或过深 UI。
- 每个 Profile Layer 作为一个外层配置分组。
- 每个 Layer 分组内部固定包含四个配置组：材质、颜色、布局与层级、溢出与裁剪。
- 现有四组控件继续复用，不复制 Profile 字段、控件绑定或渲染逻辑。
- 标题、子项、滚动、裁剪、焦点和弹层都基于同一棵布局树计算。

### 28.2 结构模型

引入统一的配置节点概念，Section 和普通配置行都作为节点参与布局：

```text
ConfigNode
├── SectionNode
│   ├── title
│   ├── stableKey
│   ├── expanded
│   ├── children: List<ConfigNode>
│   └── depth
└── RowNode
    ├── label
    ├── controls
    └── widgets
```

`NfiConfigPanel` 只持有根节点列表。`SectionNode` 不再直接依赖“当前 active section”完成布局；构建页面时通过显式 `beginSection/endSection` 或等价的父节点句柄添加子节点。一个 Section 可以包含 Row，也可以包含子 Section。

Profile Layer 页面目标树：

```text
Profile page
├── Shared custom-material row
├── Layer 1
│   ├── Material
│   ├── Color
│   ├── Geometry
│   └── Bounds
├── Layer 2
│   ├── Material
│   ├── Color
│   ├── Geometry
│   └── Bounds
└── Add layer
```

Layer 1 不可删除；Layer 2 至 Layer 4 可删除。四个内部配置组使用与当前 Profile 页面相同的绑定和默认值来源。

### 28.3 统一布局算法

每次构建、展开/收起、切换 Profile、窗口缩放或滚动时执行一次树布局：

1. 从 viewport 顶部开始递归遍历根节点。
2. 每个 Section 标题占固定高度；收起时不遍历其可见内容高度。
3. 展开时递归计算所有子节点高度；子 Section 使用深度产生有限缩进。
4. 为每个节点记录实际矩形、内容起止位置和 viewport 可见状态。
5. Row 控件位置、Section 标题位置和标签绘制位置全部使用该布局结果。
6. 总内容高度由布局结果直接得到，滚动范围为 `max(0, contentHeight - viewportHeight)`。
7. 节点矩形与 viewport 不相交时，统一隐藏其标题和所有后代控件；不保留旧坐标上的可见控件。

不允许再用 `rows[index] * ROW_HEIGHT`、Section 数量推算位置，或让标题渲染路径与控件布局路径各自计算坐标。

### 28.4 展开状态

- 展开状态按 `stableKey` 保存于配置页面会话级 Map，不写入客户端配置文件。
- Key 包含页面、逻辑组和 Layer 身份；四个 Profile 按当前需求共享同一组展开状态，因此不包含 Profile 段。示例：`rendering.layer.1.color`。
- 重建控件、切换 Profile 或切换配置页时，从 Map 恢复状态。
- 打开新配置页面时默认全部收起；用户展开后在本次页面会话内保持。
- 删除 Layer 时清理该 Layer 的状态键；后续 Layer 前移时同步重映射键，避免状态错配。

### 28.5 输入、焦点和弹层

- Section 标题是唯一切换入口，点击后先更新树状态，再刷新布局、可见性和滚动范围。
- 收起包含焦点控件的 Section 前，清除焦点并关闭该子树内的下拉框、颜色面板和搜索弹层。
- 弹层打开时记录所属节点；节点不可见、收起、删除或切换 Profile 时立即关闭。
- 面板滚动不改变节点树，只更新 viewport 偏移；所有点击命中测试使用当前布局矩形。
- 面板空白点击清除焦点，但不改变展开状态。

### 28.6 三种实现选择

1. 保留 `beginSection/endSection`，增加父节点栈：改动较小，但调用顺序错误容易把行放入错误父节点。
2. 返回 `SectionHandle`，通过句柄添加行和子 Section：调用关系清晰，适合 Layer 动态增删，推荐。
3. 直接传入不可变 UI 树描述，再统一实例化控件：结构最纯，但需要重写当前页面构建代码，暂不采用。

推荐方案 2。现有方法可保留为兼容包装，内部转发到父节点句柄；新 Layer 页面只使用句柄，避免继续依赖全局 `activeSection`。

### 28.7 分步实施

1. 新增 `ConfigNode`、`SectionNode`、`RowNode` 和布局结果对象；先让当前四个顶层 Section 通过树渲染，像素与滚动行为保持不变。
2. 将标题、行控件、标签绘制、可见性和滚动条改为消费同一布局结果；删除旧索引布局分支。
3. 增加 SectionHandle 父子构建 API，保留旧 API 作为短期兼容包装。
4. 将展开状态 Map 接入稳定路径键，并覆盖切 Profile、重建、删除和收起焦点测试。
5. 将 Profile Layer List 页面迁移为 `Layer -> 四个子 Section` 树；接入 Add/Delete、最多四层和滚动定位。
6. 删除 active-section 专用状态和重复坐标计算；完成三平台构建、低分辨率/高 GUI Scale 和弹层回归验证。

### 28.8 验收标准

- 任意 Section 可包含 Row 或 Section；嵌套深度达到上限时安全拒绝继续嵌套。
- 收起节点不显示任何后代控件，不残留旧坐标，不改变其他节点位置计算。
- 标题和子项始终在同一 viewport 裁剪范围内；滚动条范围与实际展开高度一致。
- 切换四个 Profile 后，约定共享的组展开状态保持；新开页面默认收起。
- Layer 1..4 均能独立展开内部四组；删除和新增不造成焦点、弹层或状态键残留。
- 当前单层 Profile 页面行为、配置绑定和渲染结果不回归。

## 29. 未提交实现 Review（2026-09-06）

### 29.1 审查范围与证据

- 范围：工作区全部未提交 Java、资源、Mixin、测试和构建脚本改动。
- 检查：`git diff --check`、源码结构检索、common 单测、Fabric/Forge/NeoForge 编译及完整 `build`。
- 结果：工作区无 whitespace 错误；完整构建通过（28 tasks）；common 测试通过。

### 29.2 完整性

已覆盖：多 Layer 配置模型和归一化、旧配置兼容、Profile 编译、zIndex/裁剪、纹理元数据缓存、递归配置 Section、滚动与弹层基础处理、按键入口、即时生效/Reload、音效搜索与预览、多快捷栏/HotbarSwapper/AE2-WCWT 薄兼容层、三平台构建。

未覆盖或明确暂缓：

1. Step 22 的拒绝操作提示视效未实现（按要求暂缓）。
2. Step 23 三平台实机矩阵、低分辨率/高 GUI Scale、资源包热重载和性能采样尚未完成。
3. `SectionHandle` 已落地并保留 `beginSection/endSection` 兼容包装；现有页面可渐进迁移到显式父句柄。
4. Profile 控件已按 Layer 注册到 `LayerControlSet`，同步和可用性更新不再依赖单组页面字段；后续增加 Layer 控件只需扩展该集合。

### 29.3 架构质量

- 高内聚：配置归一化、渲染编译、命令收集、纹理缓存已集中在 common；平台层主要做事件和槽位适配。
- 低耦合：兼容模组通过独立服务/Mixin 接入，没有把 HotbarSwapper 或 AE2 类型泄漏到核心渲染模型。
- 可扩展：Layer 上限、默认工厂、稳定 key、命令管线和 `OverlayLayerType` 已形成扩展边界；新增 Layer 类型主要影响 common 编译/绘制，不需复制平台代码。
- 可维护性风险：配置页面仍有较多字段级控件引用和 `beginSection/endSection` 顺序依赖；建议后续以句柄 API 替代，而不是继续增加全局字段。

### 29.4 性能审查

- 低风险：纹理尺寸只在缓存未命中时读取；Profile 按 revision 缓存；单槽 Layer 上限为 4；平台无重复绘制逻辑。
- 中风险：`OverlayFrameCollector.sortedCommands()` 每次 flush 都排序；槽位数和 Layer 数增加时为 `O(n log n)`。当前规模可接受，但应在 Step 23 记录命令数/排序耗时，必要时按已排序帧或桶排序优化。
- 中风险：排序比较器反复调用 `ResourceLocation.toString()`；可缓存纹理排序键，避免高频临时字符串。
- 低风险：配置 UI 打开/展开时会递归 reflow，多次 `beginSection/add` 可能产生构建期 `O(n²)`；不在渲染帧内，当前规模可接受。
- 注意：`TextureRegistry` 首次读取纹理会解码 `NativeImage`，已放在缓存边界；需在资源包热重载实机验证缓存清理。

### 29.5 正确性与规范问题

1. `OverlayDrawEngine.isNative()` 当前将 `GRAYSCALE` 视为 native，同时又走生成纹理路径；应在 Step 23 前确认该模式的实际输出，避免无 shader 时静默退化成原色。
2. `NfiConfigPanel.diagnosticSnapshot()` 仍是公开调试接口，当前不再用于高频日志；若无外部调用，应在下一次清理中删除，避免调试状态成为稳定 API。
3. 文档早期章节仍保留“配置界面不存在”“固定 16x16”等历史限制描述；这些已由本节状态覆盖，但后续应将历史内容标记为“基线记录”，避免误读。
4. 资源文件存在旧命名删除与新命名并存的迁移痕迹；应在发布前确认资源包引用无旧路径，避免运行时 fallback 掩盖拼写错误。

### 29.6 精简性（ponytail）

- 未发现需要立即删除的第三方依赖或重复平台实现。
- `activeSection`、`diagnosticSnapshot()` 仍是兼容/诊断遗留点；页面字段仍保留作当前控件构建期别名，但运行时同步已改用 `LayerControlSet`。
- 兼容层保持薄：HotbarSwapper、AE2-WCWT 和多快捷栏逻辑均位于独立服务/Mixin，未复制到渲染管线。

### 29.7 收尾顺序

1. 完成 Step 23 实机矩阵，记录四项性能指标：每帧命令数、排序耗时、纹理切换数、scissor 切换数。
2. 修正或确认 `GRAYSCALE` 实现；补一条颜色模式回归测试。
3. 删除无调用的诊断 API 和剩余历史高频日志。
4. 将早期“当前限制”段落标注为基线/历史，保持计划状态单一来源。
5. 新增嵌套 Section 时优先使用 `SectionHandle`；旧 `beginSection/endSection` 仅作为兼容 API 保留。

### 29.8 计划清理后的唯一状态

为避免文档前后章节的历史状态冲突，后续执行只以本表和文档顶部状态为准：

| 范围 | 状态 | 说明 |
|---|---|---|
| Step 0–21 | 已完成 | 基线、common 渲染、Layer、UI、材质、颜色、即时生效和 Reload。 |
| Step 22 | 暂缓 | 仅剩拒绝操作时短暂提示视效；常态动画、覆盖文字不在范围内。 |
| Step 23 | 待实机 | 三平台启动、分辨率/GUI Scale、资源包热重载、性能指标和兼容回归。 |
| Step 26 | 已完成 | AE2/WCWT 外部库存拦截薄兼容。 |
| Step 27–28 | 已实现，待 Step 23 验证 | 多 Layer List、递归 Section、独立绑定、Add/Delete 和滚动裁剪。 |

旧章节中的“当前限制”“未完成项目”和阶段性实施记录保留作历史基线，不再作为待办清单；新增问题必须追加到本节或更新本表，禁止重新创建重复 Step 编号。
