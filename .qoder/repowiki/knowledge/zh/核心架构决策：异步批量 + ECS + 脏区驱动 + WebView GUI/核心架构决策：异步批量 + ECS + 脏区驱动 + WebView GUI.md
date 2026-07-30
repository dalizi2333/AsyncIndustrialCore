---
kind: design
name: 核心架构决策：异步批量 + ECS + 脏区驱动 + WebView GUI
source: user
category: adr
---

## 背景
项目目标是以 320 Hz（Minecraft Tick 的 1/16）频率实时模拟 10000+ 机器实体，.NET 后端需扛住平均 3.2 MHz+ 的模拟吞吐。

## 决策 1：Rust → .NET 选型
最初考虑用 Rust 做极致性能优化，但为了便于分发（Mod 生态对 .NET 更友好、跨平台部署更简单），最终选择 .NET 8。

## 决策 2：异步批量通信 + 双缓冲传输
机器实时访问 .NET 后端是不可能的。改为：
- Java 前端每 Minecraft Tick 向 .NET 后端**批量发布事实**（fact）
- 每 Minecraft Tick 从 .NET 后端**批量获取更新**
- 两端都不阻塞对方
这是项目名中 "Async" 的由来。

**传输层策略——双缓冲（double buffer）：**
- 两对缓冲区 A/B 交替：Java 往 A 写事实时 .NET 从 B 读上一轮；Tick 边界 swap
- 完全消除锁竞争——两端永远不碰同一个 buffer
- 脏区 bitmap 嵌入缓冲区头部，接收端只扫描脏位

**传输层选型（从激进到保守）：**
1. **共享内存 + mmap 双缓冲（首选）**：零拷贝，延迟最低；Java/.NET 同机运行时通过内存映射文件开辟共享区；数据结构需保证对齐（x86_64 两端一致，问题不大）
2. **Unix Domain Socket**：比 TCP 快（不走网络栈），但仍需序列化；适合两端必须独立进程的场景
3. **gRPC/protobuf**：通用但序列化开销最大；作为降级方案或仅用于与原版兼容的通道

## 决策 3：ECS 架构
10000+ 实体 × 320 Hz ≈ 3.2 MHz+ 吞吐需求。为最大化 CPU 缓存命中率，.NET 仿真引擎采用 ECS（Entity-Component-System）架构，数据连续内存布局。

ECS 与 TS 机器定义的映射关系：
- **机器基本定义类 TS** = Component 模板（定义机器具有哪些组件及初始参数）
- **Entity** 仅在收到“创建了一个实体”的事实后才根据 Component 模板组装
- **机器模拟类 TS** = System 的自定义扩展（接收一批同类实体的 Component 数据，执行自定义逻辑，写回结果）

## 决策 4：脏区驱动
批量发布事实与批量应用更新均采用脏区标记机制。脏区标记同时适用于：
- Minecraft 客户端-服务端通信
- GUI 渲染更新
因此 .NET 后端在模拟过程中**不经过原版序列化/反序列化**（即使存在也仅用于与原版兼容，不在模拟路径中使用）。

## 决策 5：WebView GUI + 帧表 + 原版表面/网页背板分层
GUI 替代的是 Minecraft 原版的**所有** GUI 交互（不仅仅是机器界面，还包括熔炉物品槽等一切原版 GUI）：

**Screen 拦截层（Java 侧）：**
- 参考 ModernUI-MC 的 **Screen 拦截模式**
- `MenuScreen<T extends AbstractContainerMenu>` 继承 `AbstractContainerScreen<T>` + `MenuScreenFactory` 注册机制劫持原版 GUI 打开流程
- 继承 `AbstractContainerScreen` 是关键：保留 Minecraft 容器菜单基础设施（slot 逻辑、shift-click、JEI/其他 Mod 的 `instanceof` 检测），即使渲染完全由我们接管

**渲染分层（原版表面 + 网页背板）：**
- **背板（背景层）**：Web 内容铺满整个 GUI 区域（机器 UI、配方面板、状态显示），由 .NET 侧 **OSR 渲染器**离屏渲染为帧缓冲，再作为纹理嵌入 Minecraft 渲染管线（技术选型见决策 12）
- **表面（前景层）**：原版渲染浮在网页之上——**所有槽位（玩家槽 + 机器槽）**与标准 chrome，由 Java 侧原版 Slot 渲染代码绘制
- 网页作者无需为槽位“打洞”：网页自由铺满，槽位由原版盖在上面；槽位坐标来自机器定义（Component 模板），Java 容器菜单与网页布局同源对齐
- **槽位交互全部直通 Java**：Java 的 Screen 拥有输入分发权，命中槽位的点击 → 原版 slotClick（网页看不到）；未命中的点击 → “漏”给背景，经桥接转发给网页（.NET 管理）
- 远程浏览器端（数字孪生）无原版槽，如需槽交互由网页自绘机器槽并经桥接实现（可选扩展，非默认路径）

**帧表差异同步：**
- 前端维护**帧表**（frame table），后端只发**脏页差异**（dirty page diff）
- 这避免了手写 UI 编辑器，直接利用 Web 生态

**异步交互模型（交互层/状态层分离）：**
- 核心原则：**异步批量只约束机器世界状态的同步频率，不约束用户操作反馈的响应速度**
- 依据：Minecraft 的渲染循环与游戏 tick 循环是解耦的——游戏逻辑固定 20 TPS，渲染按显示器刷新率跑（60/144Hz+）。ModernUI-MC 正是挂 `RenderFrameEvent`（每帧）而非 tick 事件来驱动动画，所以 UI 能远超 20Hz 流畅
- **交互层（实时，渲染帧率）**：按钮 hover/点击动画、物品拖拽、滚动——由 WebView 浏览器引擎或 Java 容器菜单本地即时处理，零延迟
- **状态层（异步，tick 频率）**：机器进度、配方结果、槽位内容——走 Java↔.NET 批量通道，最多滞后 1 tick（50ms），进度条本来就是 tick 粒度
- 实时插槽交互（拖拽物品）→ Java Screen 直接路由到容器菜单 slotClick，不经过网页、不经过 .NET 异步通道，保证即时反馈
- 非实时操作（按钮、滑块、配方选择）→ 作为事实走异步批量通道 → .NET 处理 → 下个帧表更新
- 状态值要更顺滑时，Web 侧用 CSS transition 在两个 tick 值间插值（等价于 ModernUI 用 deltaTick 插值）

## 决策 6：原生抗区块卸载与数字孪生
- 机器权威状态在 .NET 侧，区块加载时获取即可——天然抗区块卸载
- 支持通过浏览器进行简单机器管理（开关机、调节流阀）
- 对标数字孪生项目需求

## 决策 7：TypeScript 机器定义层（非独立脚本引擎）
TS 的定位是**定义机器**的跨语言描述层，Java 端（GraalJS）和 .NET 端（QuickJS，P/Invoke C API）都需要读取。JS 挂载点按机器类型批处理，每类型一线程一引擎实例，不需要多线程支持。严格区分三类作用域：
- **机器基本定义类 TS**：纯静态注册，相当于 ECS Component 模板（槽位、面属性、模型纹理路径），Entity 在收到创建事实后才组装
- **机器模拟类 TS**：类似 ECS System 的自定义扩展，挂载到 .NET 高效模拟管线（配方烘焙、产出弹出等挂载点）
- **机器交互类 TS**：挂载到 Java 侧与 Minecraft Level 的交互逻辑

## 影响
- proto/ 中的 gRPC/WebSocket 定义仍作为跨语言接口契约，但模拟路径不走序列化
- Java 层需要实现 Tick 级的批量事实发布与更新获取逻辑
- .NET 仿真引擎需要 ECS 数据布局
- GUI 需要 WebView 嵌入 + 帧表差异同步机制
- Java 端需集成 GraalJS、.NET 端需集成 QuickJS（P/Invoke）以执行 TS 机器定义脚本
- TS 编译管线：/reload 时 tsc/esbuild → JS → QuickJS 字节码，运行时直接加载

## 决策 8：.NET 侧嵌入式数据库（自管存档）——选型：LiteDB
由于 .NET 后端绕开了原版序列化/反序列化，机器权威状态不走 MC 存档格式，因此需要自行管理持久化：
- 选型：**LiteDB**（纯 C# 文档数据库，零原生依赖，单文件）
- 文档模型天然映射 Component 数据，无需拆关系表
- 负责保存/加载所有机器实体的 Component 数据、配方注册表、模拟管线状态
- /reload 时重新加载 TS 定义和配方数据，但机器实体状态从数据库恢复
- 数据库不在模拟热路径上（ECS 数据在内存中跑 320Hz），仅启动加载/定期存档/关机保存
- 备选：如后期 LiteDB 写入成为瓶颈，可换 SQLite 或 LMDB，接口层抽象好即可

## 决策 9：配方匹配系统（Tag 筛选 + 倒排索引 + 变动缓存）——归属 InputBus
配方匹配是**子集匹配**（input ⊇ recipe），不能用特征码精确匹配（输入包含额外物品时哈希不匹配）。**配方匹配 + 烘焙参数计算下放到 InputBus**（计算重但 InputBus 数量少，总开销可控）。配方注册表存 LiteDB，运行时加载到内存倒排索引：

**第一级：Tag 筛选**
- InputBus 持有一个 tag（空 tag = 机器不可运行），配方也持有一个 tag（一般继承自配方类型）
- 匹配时先用 tag 筛选掉不可能的配方类型

**第二级：倒排索引 + 候选验证**
- 维护 `Dict<ItemId, Set<RecipeId>>` 倒排索引
- 输入变动时提取所有 ItemId，取候选集交集，逐个验证数量约束（输入 ≥ 配方需求）
- 复杂度 O(k + m)，k=输入物品种类，m=配方原料数，通常微秒级

**第三级：xxHash3 变动检测缓存**
- 对 InputBus 完整输入内容算 xxHash3 64-bit 哈希，作为缓存 key
- 输入未变动 → 直接返回缓存结果，跳过倒排+验证
- xxHash3 的角色是变动检测，不是配方匹配键

## 决策 10：IO 与机器所有权反转模型 + 职责划分
不是“机器持有输入/输出”，而是“IO 持有机器”。核心动机：**消除竞争和冗余计算**。若机器持有输入，多台机器共享输入时配方匹配要算多遍且存在消耗竞争；若机器持有输出，多台机器重复检查输出是否为空。反转后裁决权归一，逻辑上无竞争。

- **InputBus**（配方匹配 + 烘焙参数计算，计算重但数量少）：被动接收 Java 侧推送的物品事实，.NET 不主动扫描 Level；输入变动时执行配方匹配（决策 9 三级策略）+ 计算烘焙参数，将结果传递给关联的 MachineCore
- **MachineCore**（只管运行中状态）：接受 InputBus 传递的配方和烘焙参数执行烘焙、缓存烘焙出的输出结果、存储各种“机器能否正常工作”的状态；进度完成时标记“输出堵塞”脏状态，等待被拉取
- **OutputBus**（尝试弹出）：检测堵塞缓存 → 有空间则按顺序拉取（成功则重置机器）→ 尝试向关联 InputBus 推送
- 推送失败不回退，下个 sub-tick 自然重试
- 多方块机器（GregTech 风格）：多 InputBus/OutputBus 通过 Java 事实建立关联，N:M:K 关系

## 决策 11：投机执行与回退仲裁（Sub-tick 快照机制）
16 个 sub-tick 是在“假设没有外部事件”前提下的**投机执行**，MC Tick 边界是提交点。Java 事实到达后，受影响的实体回退+重放，不受影响的直接提交。

**管线流程（每个 MC Tick）：**
1. **Phase -1: Snapshot** — 对所有活跃实体做 per-entity 快照（双缓冲交替写，只保留当前 Tick 的一份）
2. **Phase 0~2: BSP 管线** — 16 sub-tick 投机执行（Ingest → Simulate → Commit）
3. **Phase 3: Reconcile** — Java 事实到达，定位受影响实体，回退到快照，应用事实，重新触发匹配/状态转换
4. **Phase 4: Commit** — 聚合最终脏快照 → Java 输出 Ring Buffer，释放快照 Buffer

**回退粒度：per-entity，不是全局。** 10000 台机器中一个 MC Tick 可能只有 5~10 台收到 Java 事实，回退成本 = O(受影响实体数)。

**回退场景示例：**
- 机器被拆掉：回退快照 → 标记删除 → 清理关联（InputBus/OutputBus/TransferQueue）
- 漏斗推入物品：回退快照 → 应用输入变动 → 重新触发配方匹配 → 下轮 sub-tick 自然推进

**sub-tick 逻辑复用：** 回退机制做好后，sub-tick 模拟逻辑是纯函数（给定输入状态产出输出状态），正常执行和回退后重放用同一套代码，无需特殊处理。

## 决策 12：OSR WebView 技术选型（拍板 CEF/CefSharp）+ GUI 进程分离
“原版表面 + 网页背板”分层要求网页内容作为纹理嵌入 Minecraft 渲染管线，即 WebView 必须支持**离屏渲染（OSR, Offscreen Rendering）**。

**原生 WebView 抽象不支持 OSR（Photino 出局）：**
- Photino 底层是平台原生 WebView（WebView2/WebKitGTK/WKWebView），均为窗口式控件，无连续离屏渲染能力
- WebView2 明确“仅支持窗口式渲染”，无 OSR API，甚至无法透明（分层窗口方案也走不通）；WebKitGTK/WKWebView 同样窗口式
- 因此原 Photino 选型与背板分层模型不兼容，必须改用支持 OSR 的渲染器

**候选评估：**
1. **CefSharp/CEF（拍板采用）**：Chromium 内核，一等 OSR 支持（CefSharp.OffScreen：OnPaint 给 BGRA 位图，OnAcceleratedPaint 给 D3D11 共享纹理）。完整 Web 标准、久经考验、BSD 许可（商用无限制，契合项目 BSL 商用保护）。代价：~100MB+ 体积
2. **Ultralight（已评估，弃选）**：WebKit fork + JavaScriptCore + 轻量自研渲染器，专为“HTML 渲染到游戏内纹理”设计。CPU 渲染器输出离屏像素缓冲，GPU 渲染器输出显示列表（D3D11/D3D12/Metal/OpenGL），Surface API 可渲染到用户提供的缓冲。~40-55MB 分发、9-17MB 内存。C/C++ API + 社区 C# 绑定。短板：无 WebGL/WebAudio/IndexedDB、成熟度较低；核心专有，商用超 $100K 营收需商业授权
3. **Sciter（不推荐）**：~5MB 最轻、支持 OSR，但非标准 Web（私有 HTML/CSS 子集 + TIScript/Sciter.JS），与“只要它是个网页就行”冲突

**拍板：采用 CefSharp/CEF（Chromium OSR）。** 关键理由：GUI 已拆为独立 .NET 服务进程（见下），Chromium ~100MB+ 的体积/内存代价不再敏感（独立进程本就要承载完整运行时）；换来完整 Web 标准、最高成熟度与 BSD 商用无限制，规避 Ultralight 的成熟度/兼容性/专有授权风险。机器 UI 虽用不到 WebGL，但“只要它是个网页就行”的定位让完整 Web 生态更稳妥。

**GUI 进程分离（CEF 拍板的支撑前提）：**
- GUI 拆为独立 .NET 进程承载 CEF OSR 渲染器，与仿真进程解耦（GUI 崩溃不影响仿真）；正是进程分离让 CEF 的重量级代价可接受
- 帧缓冲走共享内存（mmap）传给 Java 上传纹理（高带宽，不走 RPC）
- 交互（点击/按钮）走 RPC（GUI 交互非极限延迟敏感，RPC 够用）；状态由仿真侧推送给 GUI 进程