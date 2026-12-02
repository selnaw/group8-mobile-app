# 校园自习空间决策助手

> 移动应用开发课程项目 · 第 8 组

以「时间轴 + 热力图」为核心，帮学生在 10 秒内回答三个问题：

- 现在哪里有自习座位？
- 接下来两小时哪里连续有空？
- 离我最近的空教室在哪、怎么去？

---

## 一、项目简介

校园里查空教室的现有流程是：打开教务系统 → 查课表 → 逐个教学楼翻 → 自己推算 → 去现场碰运气，通常需要 6—8 步、3—5 分钟，而且经常到了才发现没座。

本项目把这条链路压缩为：

**打开 App → 默认展示「现在有空」→ 一键切换「未来两小时」→ 点开教室详情**

目标是将查找步骤降到 1—2 步、决策时间降到 10 秒以内。项目重点不在「堆功能」，而在把 **查询 — 决策 — 行动** 这条主链路做到极致顺滑。

---

## 二、背景与痛点

- **应用碎片化**：签到、接水、洗衣、教务各自一个 App，互不相通。
- **体验割裂**：广告弹窗多、信息滞后，查到的空教室经常已经有人。
- **决策成本高**：课表是原始数据，学生需要自己推算「哪间教室、能坐多久」。
- **现场碰运气**：缺少「当前是否可用 / 还能坐多久」的直接结论。

---

## 三、功能规划

### P0：MVP 必须完成（当前迭代范围，v0.1）

| 编号 | 功能模块 | 具体功能 | 验收标准 |
| --- | --- | --- | --- |
| F1 | 首页空教室列表 | 默认展示「现在有空」的教室，按距离 + 容量排序 | 打开 App 3 秒内看到列表；卡片含教学楼、教室号、空闲时段、容量、设备标签、距离 |
| F2 | 时间筛选 | 支持「现在有空 / 1 小时内 / 2 小时内连续有空」 | 切换后列表实时更新；无结果有明确空状态 |
| F3 | 教学楼热力图 | 按教学楼聚合空闲率，红黄绿展示 | 点教学楼可进入楼层/房间视图；颜色与空闲率对应 |
| F4 | 教室详情页 | 今日占用时间轴、容量、设备、下一节有课时间、收藏按钮 | 能清楚看到「现在能不能坐、能坐多久」 |
| F5 | 教室收藏 | 收藏常用教室，首页可筛选「只看收藏」 | 收藏状态本地持久化，重启不丢 |
| F6 | 模拟数据与数据层 | 本地 JSON/SQLite 模拟课程占用，Repository 接口可替换 | 断网可看当天缓存；可说明「替换数据源即可接真实教务」 |
| F7 | 离线缓存与骨架屏 | 首次加载后缓存当天数据；冷启动骨架屏 | 断网打开不白屏；有缓存时秒开 |
| F8 | 推荐解释 | 每张卡片给一句推荐理由 | 如「离你 120 米，接下来 2 小时无课」 |

### P1：建议完成（体验加分）

| 编号 | 功能 | 说明 |
| --- | --- | --- |
| F9 | 筛选记忆 | 记住上次选择的教学楼、设备偏好（插座/空调） |
| F10 | 设备筛选 | 按插座、空调、投影等标签过滤 |
| F11 | 当前位置选择 | 定位失败时可手动选择「我在哪栋楼」，用于距离估算 |
| F12 | 空状态引导 | 无结果时提示「扩大范围 / 看 1 小时后 / 去收藏」 |
| F13 | 暗色模式与无障碍 | 大字、对比度、语义标签，体现体验设计完整度 |
| F14 | 桌面小组件 | 显示最近的 3 间空教室 |

### P2：可选扩展（不纳入 MVP 验收）

| 编号 | 功能 | 说明 |
| --- | --- | --- |
| F15 | 食堂拥挤度卡片 | 用历史时段模拟数据做「错峰推荐」，作为首页独立卡片 |
| F16 | 步行路线提示 | 先做文字距离 / 楼层指引，不接真实地图导航 |
| F17 | 众包反馈 | 「这间教室实际有人/没人」轻量上报，仅作演示 |

### 明确不做（控制范围）

- 不做社交、聊天、论坛
- 不做真实校园地图导航
- 不强制接入学校教务接口
- 不做账号体系（MVP 使用本地偏好即可）
- 不做食堂拥挤度众包冷启动

---

## 四、页面结构

| 页面 | 主要内容 |
| --- | --- |
| 首页 | 空教室列表、时间筛选、教学楼热力图入口、收藏筛选 |
| 筛选页 / 底部弹层 | 时间范围、教学楼、设备、只看收藏 |
| 热力图 / 楼层页 | 教学楼聚合视图 → 楼层房间网格 |
| 教室详情页 | 占用时间轴、设备、容量、下一节有课时间、收藏、推荐理由 |
| 收藏页 | 收藏教室列表 |
| 设置 / 数据页 | 当前位置选择、数据刷新、缓存管理、暗色模式 |
| 扩展卡片 | 食堂拥挤度（首页独立模块，P2） |

---

## 五、核心业务规则

- **现在有空**：当前时间片未被课程占用。
- **未来两小时连续有空**：目标区间内所有时间片均未被占用。
- **排序权重**：距离 + 容量匹配 + 设备匹配 + 空闲时长。
- **数据层分层**：`UI → ViewModel → UseCase → Repository → LocalDataSource / RemoteDataSource`。
- **数据可替换**：MVP 使用 `MockRepository`，预留 `RemoteRepository`，后续替换数据源即可接入真实教务系统。

```
freeRooms(start, end):
  result = []
  for room in rooms:
    occupied = sessions where room.id == session.roomId
               and session.day == today
               and overlaps(session.start, session.end, start, end)
    if occupied is empty:
      result.add(room)
  return sortBy(distance, capacity, equipment, freeDuration)
```

---

## 六、数据模型（规划）

```
Building(id, name, location)

Classroom(id, buildingId, floor, roomNo, capacity, equipment[])

CourseSession(id, classroomId, courseName, dayOfWeek, startSlot, endSlot, weeks)

RoomCard(
  roomId, buildingName, roomNo, floor, capacity,
  equipment[], distance, freeUntil, nextCourseTime,
  recommendReason, isFavorite
)
```

---

## 七、技术架构

```
UI → ViewModel → UseCase → Repository → LocalDataSource / RemoteDataSource
```

- **Repository 接口先行**：A 成员先产出接口与 Mock 数据，其余成员并行开发，避免互相等待。
- **离线优先**：本地缓存当天数据，断网可查看。
- **可替换数据源**：`MockDataSource` 与 `RemoteDataSource` 共用同一接口。

### 技术栈

项目采用 **Android 原生 + Kotlin**，具体选型如下：

| 类别 | 选型 | 说明 |
| --- | --- | --- |
| 语言 / 平台 | Kotlin + Android | minSdk 26，targetSdk / compileSdk 35 |
| UI | Jetpack Compose + Material 3 | 单 Activity + Navigation Compose |
| 架构 | MVVM + Repository | ViewModel 暴露 `StateFlow<UiState>` |
| 本地存储 | Room + DataStore | Room 存教室/课程数据，DataStore 存收藏与筛选偏好 |
| 异步 | Kotlin Coroutines + Flow | 禁止在 UI 层直接开线程 |
| 序列化 | kotlinx.serialization | Mock JSON 与预留远程接口共用 |
| 图表 | Compose Canvas 自绘 | 热力图、教室时间轴，不引入第三方图表库 |
| 测试 | JUnit4 + kotlinx-coroutines-test | 重点覆盖空闲判断与排序算法 |
| 构建 | Gradle Kotlin DSL + Version Catalog | 依赖版本统一在 `libs.versions.toml` |
| 包名 | `com.group8.campusspace` | 全组统一，不再变更 |

---

## 八、团队统一约定

> 目的：四个人并行开发时，接口、命名、数据格式与提交记录保持一致。以下条目默认生效，变更需全员同意并同步更新本节。

### 8.1 统一事项速查

| 统一项 | 结论 |
| --- | --- |
| 平台 / 语言 | Android / Kotlin |
| UI 框架 | Jetpack Compose + Material 3 |
| 最低版本 | minSdk 26 |
| 包名 / Application ID | `com.group8.campusspace` |
| 架构 | MVVM + Repository（UI → ViewModel → UseCase → Repository） |
| 分支模型 | `main` + `feat/*` / `fix/*` |
| 提交规范 | Conventional Commits |
| 时间类型 | domain 层用 `LocalTime / LocalDate`，JSON 用 ISO-8601 |
| 数据源 | `assets/mock` + MockRepository，预留 RemoteRepository |
| 工程模块 | 单 `app` 模块，前期不拆分多模块 |

### 8.2 工程结构与命名

- 包结构统一如下，新增目录需在组内说明：

```
com.group8.campusspace
├── data/          # local（Room Entity/DAO/Database）、remote、repository
├── domain/        # model、usecase
├── ui/            # home、heatmap、detail、favorites、settings、theme、components
├── navigation/    # 路由与导航图
└── MainActivity.kt
```

- 命名规则：
  - 类 `PascalCase`；函数、变量 `camelCase`；常量 `UPPER_SNAKE_CASE`；资源文件 `snake_case`
  - 页面统一 `XxxScreen` + `XxxViewModel` + `XxxUiState`
  - Repository 接口 `XxxRepository`，实现 `XxxRepositoryImpl`；用例 `GetXxxUseCase`
  - 导航路由 `XxxRoute`，UI 事件 `XxxEvent`
- 一个文件只放一个 Screen；可复用组件放 `ui/components`。

### 8.3 分支与提交

- `main` 始终保持可编译、可运行；功能开发在 `feat/F1-home-list`、`fix/detail-time-axis` 等分支进行。
- 禁止直接向 `main` 提交功能代码；合并前至少 1 人 Review，并先同步最新 `main`。
- 提交信息使用 Conventional Commits，格式 `type(scope): 描述`：

```
feat(home): 首页空教室列表
fix(data): 修正跨天课程覆盖判断
refactor(detail): 拆分时间轴组件
test(domain): 补充连续空闲判断用例
docs: 更新接口说明
```

- `type` 取值：`feat` / `fix` / `refactor` / `style` / `test` / `docs` / `chore`。
- 每个 P0 功能对应一个 Issue，任务拆分到 1 天以内；提交信息关联 Issue 编号，如 `feat(home): 首页列表 #12`。
- push 前本地必须通过 `./gradlew assembleDebug` 和相关单元测试。

### 8.4 代码风格

- 遵循 Kotlin 官方编码规范，缩进 4 空格，单行不超过 120 字符。
- ViewModel 不持有 `Context` / `View`；UI 只消费 `UiState`，不直接访问 Repository。
- 空闲判断、排序、时间推算等业务逻辑必须放在 `domain` 层，禁止写在 Composable 中。
- 注释只解释「为什么」；业务规则（如「2 小时连续有空」）必须写注释。
- 不提交注释掉的旧代码；调试日志提交前删除或统一封装。

### 8.5 接口与数据契约

- `RoomCard` 字段与类型固定，任何改动必须通知 B/C/D 并更新本节：

```
RoomCard(
  roomId: String,
  buildingId: String,
  buildingName: String,
  roomNo: String,
  floor: Int,
  capacity: Int,
  equipment: List<Equipment>,
  distanceMeters: Int,
  freeUntil: LocalTime,
  nextCourseTime: LocalTime?,
  recommendReason: String,
  isFavorite: Boolean
)
```

- 时间统一：domain 层使用 `java.time.LocalTime / LocalDate`，JSON 与数据库使用 ISO-8601 字符串，禁止混用时间戳。
- 节次映射由 A 统一定义（1—12 节及对应起止时间），全组引用同一份常量，不得各自定义。
- 周次 `weeks` 统一在数据层解析，UI 层不直接处理原始字段。
- 设备枚举固定为 `SOCKET, AIR_CONDITIONER, PROJECTOR, WINDOW, WHITEBOARD`，新增需组内确认。
- 空值语义：无课、无下一节课统一用 `null`，禁止用 `-1`、`""` 代替。

### 8.6 UI 与设计统一

- 使用 Material 3 主题，颜色、字号、间距全部引用 `Theme` / `Dimens`，禁止硬编码色值。
- 间距采用 4dp 网格：4 / 8 / 12 / 16 / 24 / 32。
- 每个列表页必须实现四态：Loading（骨架屏）、Success、Empty（带下一步引导）、Error（可重试）。
- 热力图颜色语义固定：绿 = 空闲率高，黄 = 一般，红 = 接近满；同时用数字/图标标注，兼顾色盲用户。
- 文案统一放 `strings.xml`，不写死在 Composable 中；中文文案由组内统一审定。
- 展示格式统一：时间 `14:30-16:30`，距离 `约 120 米`，剩余时长 `剩余 45 分钟`。

### 8.7 数据与资源

- Mock 数据统一放在 `app/src/main/assets/mock/`，命名为 `buildings.json`、`classrooms.json`、`sessions.json`。
- Mock 数据由 A 维护，其他人只读；每个文件带 `version` 字段。
- 不提交 `local.properties`、`*.jks`、`*.apk`、`.idea/`（已在 `.gitignore` 中）。
- 图片资源放 `res/drawable`，优先 WebP；图标优先使用 Material Icons。

### 8.8 协作节奏

- 每日 10 分钟站会：昨天完成 / 今天计划 / 阻塞点。
- 接口或数据结构变更当天同步到群，并更新 8.5 节。
- 每周五为合并节点，合并前跑通主流程。
- `MainActivity`、导航、主题、`build.gradle.kts` 等公共文件变更需提前在群内说明，避免冲突。
- 演示录屏、答辩材料统一归档到 `docs/`，由 D 维护。

## 九、团队分工（P0）

| 成员 | 角色 | 主责功能 | 主要交付物 |
| --- | --- | --- | --- |
| A | 数据与算法 / 架构接口 | F6 模拟数据与数据层、F8 推荐解释规则、F1 排序算法 | 数据模型、Repository 接口、Mock 数据、`freeRooms()` 算法、推荐理由生成器、单元测试 |
| B | 首页与筛选 | F1 首页列表、F2 时间筛选、F8 推荐理由展示、F7 骨架屏 UI | 首页页面、筛选组件、教室卡片、空状态、骨架屏 |
| C | 热力图与详情 | F3 教学楼热力图、F4 教室详情页 | 热力图页面、楼层视图、详情页、时间轴组件 |
| D | 收藏缓存与集成测试 | F5 教室收藏、F7 离线缓存、集成联调、验收测试 | 收藏模块、缓存模块、路由/设置页、集成测试记录、可用性测试数据 |

### 关键接口约定

```
RoomRepository.getRooms()
RoomRepository.getSessionsByRoom(roomId, date)
RoomRepository.getBuildings()

UseCase.getFreeRooms(startTime, endTime, filters) -> List<RoomCard>
```

- **F8**：A 产出推荐理由（字符串/结构化），B 只负责展示，避免重复实现。
- **F7**：B 做骨架屏 UI，D 做缓存策略与断网逻辑，A 负责数据序列化。

---

## 十、开发排期（4 周）

| 周次 | 目标 | 主要内容 |
| --- | --- | --- |
| 第 1 周 | 接口与骨架并行 | A：数据模型、Mock 数据、Repository 接口、空教室算法雏形；B：首页布局、卡片、筛选控件静态版；C：热力图原型、详情页布局；D：项目路由、收藏/缓存方案、集成环境 |
| 第 2 周 | P0 主体功能 | A：`freeRooms()`、排序权重、推荐理由、单元测试；B：首页接接口、时间筛选、空状态、骨架屏；C：热力图聚合、楼层视图、详情时间轴；D：收藏持久化、离线缓存、设置页 |
| 第 3 周 | 联调与体验优化 | A：修接口、补边界测试；B：列表性能、筛选记忆；C：热力图与时间轴优化；D：主导集成联调、断网测试、导航检查 |
| 第 4 周 | 测试与答辩 | D 主导可用性测试（5—8 人，2 个任务）；全员修 P0 bug；汇总步骤数、完成时间、SUS；A 负责报告中架构与算法部分 |

---

## 十一、验收标准

| 成员 | 验收标准 |
| --- | --- |
| A | 算法单元测试通过；断网时本地数据可读；接口文档清晰；推荐理由能解释排序 |
| B | 打开 App 3 秒内看到列表；切换「现在 / 1 小时 / 2 小时」实时更新；无结果有空状态 |
| C | 热力图颜色与空闲率对应；点教学楼能进楼层；详情页能看出「能不能坐、能坐多久」 |
| D | 收藏重启不丢；断网不白屏；集成后主流程无阻塞；可用性测试有数据 |

**可用性测试任务**：

1. 找一间现在能自习的教室。
2. 找一间接下来两小时有插座的空教室。

记录完成时间、步骤数、成功率与 SUS 问卷，并对比原有流程。

---

## 十二、项目状态

当前迭代范围只包含 P0（F1—F8），P1 / P2 暂不开发，待 P0 验收通过后再评估。

项目处于初始化阶段，代码尚未提交；仓库当前仅包含项目说明与工程配置。

---

## 十三、设计讨论记录

选题与功能规划讨论来源：[DeepSeek 对话分享](https://chat.deepseek.com/share/cja1erfnfit063fkz3)
