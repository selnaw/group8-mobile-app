# 校园食堂与洗衣房实时助手

> 移动应用开发课程项目 · 第 8 组

以「实时排队 + 设备状态」为核心，帮学生在 10 秒内回答三个问题：

- 现在哪个食堂档口人最少？
- 我的外带订单做到哪一步、还有多久能取？
- 洗衣房哪台洗衣机、烘干机现在空闲？

---

## 一、项目简介

校园里吃饭和洗衣的现有流程是：走到食堂才看到排队长龙，点完外带只能反复去窗口问进度；洗衣房是否空闲全靠在群里问或亲自跑一趟。信息不透明，决策成本高。

本项目把这些信息集中到一个 App：

**打开 App → 首页看实时播报 → 进入食堂或洗衣房 → 直接做出选择**

- 食堂：堂食按排队人数排序，外带给出取餐码、制作进度与倒计时。
- 洗衣房：洗衣机 / 烘干机分楼层展示，空闲设备优先，环形进度显示剩余时间。
- 所有页面共享同一份实时快照，每分钟自动更新。

---

## 二、背景与痛点

- **排队不可见**：食堂档口人多不多，只能到现场才知道。
- **外带进度不透明**：下单后不知道还要等多久，容易错过取餐。
- **洗衣设备状态未知**：哪台空闲、哪台快洗好，没有统一入口。
- **应用碎片化**：点餐、洗衣、校园卡各自一个 App，信息互不相通。
- **决策成本高**：学生需要自己比较多个档口与设备，缺少直接结论。

---

## 三、功能清单

### P0：当前版本已实现

| 编号 | 功能模块 | 具体功能 | 验收标准 |
| --- | --- | --- | --- |
| F1 | 首页实时总览 | 实时播报卡（平均排队、空闲设备、最空档口）、我的进度卡、取餐/洗衣提醒卡、食堂与洗衣房入口 | 打开 App 即可看到当前最空档口与空闲设备数；登录后出现提醒卡 |
| F2 | 登录与我的 | 学号 + 姓名登录、演示账号一键填入、退出登录 | 账号匹配后进入个人页；错误时给出明确提示 |
| F3 | 食堂堂食 | 按分类筛选档口、切换「排队最少优先」、当前最空徽章、拥挤状态标签与拥挤色条 | 筛选与排序实时生效；卡片展示排队人数、预计等待与拥挤程度 |
| F4 | 食堂外带 | 取餐码 A108、已下单 / 制作中 / 可取餐三段进度、剩余分钟倒计时、各档口制作与完成数量 | 外带页可直接看到我的订单进度与全部外带档口状态 |
| F5 | 档口详情 | 实时排队与预计等待、今日菜单、整点排队趋势图、推荐人少时段 | 趋势图中推荐低峰高亮；给出 2 个低峰时段与平均排队人数 |
| F6 | 洗衣房 | 洗衣机 / 烘干机切换、全部楼层 / 1F / 2F 筛选、空闲与使用中统计、环形剩余进度、我的设备标记 | 设备按「我的 → 空闲 → 使用中」排列；切换楼层与设备类型实时更新 |
| F7 | 实时数据 | 内存 Mock 数据源 + 共享 StateFlow，每分钟推送一次新快照 | 各页面看到同一份数据；页面底部显示最近更新时间 |
| F8 | 视觉与状态 | 浅色 / 深色主题、卡片式布局、骨架屏、拥挤与设备状态色 | 跟随系统深浅色；加载时有骨架占位；状态不只靠颜色表达 |

### P1：后续可扩展

| 编号 | 功能 | 说明 |
| --- | --- | --- |
| F9 | 真实后端接入 | 用远程数据源替换 `MockCampusDataSource`，保持 `CampusRepository` 接口不变 |
| F10 | 消息通知 | 取餐完成、洗衣结束时推送系统通知 |
| F11 | 收藏与常用档口 | 记住常去档口与常用洗衣楼层 |
| F12 | 扫码取餐 | 取餐码升级为二维码 / 条形码 |
| F13 | 历史记录 | 展示近期订单与洗衣记录 |

### 明确不做

- 不做社交、聊天、论坛
- 不做真实支付与下单闭环
- 不接入真实校园卡、门禁或洗衣设备硬件
- 不做账号注册体系（当前使用内置演示账号）

---

## 四、页面结构

| 页面 | 主要内容 |
| --- | --- |
| 首页 | 实时播报、我的进度、提醒卡、食堂与洗衣房入口 |
| 食堂 | 堂食 / 外带切换；堂食分类筛选、排队排序、档口卡片；外带订单进度与外带档口列表 |
| 档口详情 | 实时排队、预计等待、今日菜单、整点排队趋势、推荐人少时段 |
| 洗衣房 | 洗衣机 / 烘干机切换、楼层筛选、空闲统计、设备卡片与剩余进度 |
| 我的 | 登录表单或个人信息、订单 / 生活两个标签页 |

导航关系：

```
首页 ──> 食堂 ──> 档口详情
  │        └──> 我的
  ├──> 洗衣房 ──> 我的
  └──> 我的
```

---

## 五、核心业务规则

- **拥挤程度**：按前方排队人数判断，`≤4 人` 为空闲，`5—12 人` 为一般，`>12 人` 为拥挤。
- **预计等待**：`round(排队人数 × 1.5)` 分钟，最少 1 分钟。
- **当前最空**：全部档口中排队人数最少的档口，列表与首页同步标记。
- **排队最少优先**：开启后按 `queueCount` 升序展示，否则保持原始档口顺序。
- **低峰推荐**：对 10:00—19:00 的整点排队趋势做 2 小时滑动窗口，按平均排队人数升序取前 2 个时段。
- **外带进度**：下单后显示取餐码与剩余分钟，倒计时结束进入「可取餐」。
- **洗衣排序**：我的设备置顶，其次空闲设备，最后使用中设备；同组内按设备编号排序。
- **数据刷新**：`CampusRepositoryImpl` 使用共享 `StateFlow` 每分钟生成一帧新快照，所有页面观察同一份数据，避免各页数据不一致。

---

## 六、数据模型

domain 层模型位于 `domain/model/CampusModels.kt`，不依赖 Android：

```kotlin
data class User(val studentId: String, val name: String)

enum class BusyLevel { IDLE, NORMAL, BUSY }

data class CanteenStore(
    val id: String,
    val name: String,
    val location: String,
    val cuisine: String,
    val category: String,
    val queueCount: Int,
    val waitMinutes: Int
)

data class HourlyLoad(val hour: Int, val queueCount: Int)
data class QuietSlot(val startHour: Int, val endHour: Int, val averageQueue: Int)
data class StoreDetail(
    val store: CanteenStore,
    val hourlyTrend: List<HourlyLoad>,
    val quietSlots: List<QuietSlot>
)

data class TakeoutStore(
    val id: String,
    val name: String,
    val waitMinutes: Int,
    val preparingCount: Int,
    val completedCount: Int
)

enum class MachineType { WASHER, DRYER }
enum class MachineStatus { IDLE, RUNNING }

data class LaundryMachine(
    val id: String,
    val type: MachineType,
    val status: MachineStatus,
    val remainingMinutes: Int,
    val totalMinutes: Int,
    val floor: Int,
    val isMine: Boolean
)

enum class OrderStage { PREPARING, READY, FINISHED }

data class MyOrder(
    val orderNo: String,
    val storeName: String,
    val itemSummary: String,
    val stage: OrderStage,
    val remainingMinutes: Int,
    val totalMinutes: Int,
    val takeout: Boolean
)

data class MyLaundry(
    val machineId: String,
    val type: MachineType,
    val remainingMinutes: Int,
    val totalMinutes: Int,
    val finished: Boolean,
    val startedAtLabel: String
)

data class CampusSnapshot(
    val canteenStores: List<CanteenStore>,
    val takeoutStores: List<TakeoutStore>,
    val washers: List<LaundryMachine>,
    val dryers: List<LaundryMachine>,
    val myOrder: MyOrder?,
    val myLaundry: MyLaundry?,
    val updatedAtLabel: String
)
```

---

## 七、技术架构

```
UI（Compose Screen）→ ViewModel → CampusRepository → MockCampusDataSource / SessionStore
```

- **接口先行**：UI 只依赖 `CampusRepository` 接口，替换数据源时页面无需修改。
- **单一数据源**：`CampusRepositoryImpl` 在 `Dispatchers.Default` 上共享一个 `StateFlow<CampusSnapshot>`。
- **模块解耦**：`domain` 不依赖 Android，`data` 依赖 `domain`，`app` 依赖两者。

### 7.1 工程模块

| 模块 | 职责 |
| --- | --- |
| `:app` | Compose UI、导航、主题、`MainActivity` |
| `:domain` | 数据模型、仓库接口、低峰推荐算法 |
| `:data` | 模拟数据源、仓库实现、演示账号会话 |

依赖方向固定为 `app → data → domain`，`domain` 不引用任何 Android API。

### 7.2 技术栈

| 类别 | 选型 | 说明 |
| --- | --- | --- |
| 语言 / 平台 | Kotlin + Android | minSdk 26，compileSdk / targetSdk 37 |
| UI | Jetpack Compose + Material 3 | 单 Activity + Navigation Compose |
| 架构 | MVVM + Repository | ViewModel 暴露 `StateFlow`，Screen 与 ViewModel 同文件 |
| 异步 | Kotlin Coroutines + Flow | 共享 `StateFlow`，页面通过 `stateIn` 订阅 |
| 数据 | 内存 Mock 数据源 | 无网络请求、无本地数据库，断网可用 |
| 构建 | Gradle Kotlin DSL + Version Catalog | AGP 9.3.3、Kotlin 2.2.10、Gradle 9.5 |
| 包名 | `com.group8.campusspace` | 全组统一 |

---

## 八、开发约定

- 依赖方向：`app` → `data` → `domain`，`domain` 保持纯 Kotlin。
- 页面统一 `XxxScreen` + `XxxViewModel` + `XxxUiState`（当前 ViewModel 与 Screen 放在同一文件）。
- 类 `PascalCase`，函数与变量 `camelCase`，常量 `UPPER_SNAKE_CASE`，资源文件 `snake_case`。
- 仓库接口 `CampusRepository`，实现 `CampusRepositoryImpl`；用例 `XxxUseCase`。
- 业务规则（拥挤度、等待时间、低峰推荐、洗衣排序）放在 `domain` / `data` 层，不写在 Composable 中。
- 时间在代码中使用 `java.time`；界面展示统一 `HH:mm`。
- 公共文件（`MainActivity`、导航、主题、`build.gradle.kts`）修改前先同步。
- 提交前本地必须通过 `.\gradlew.bat assembleDebug`。

---

## 九、演示账号

登录入口在「我的」页面，点击演示账号可自动填入：

| 学号 | 姓名 | 可输入的姓名别名 |
| --- | --- | --- |
| 20230001 | 张三 | `zhangsan`、`zs` |
| 20230002 | 李四 | `lisi`、`ls` |
| 20230003 | 王五 | `wangwu`、`ww` |

说明：账号与登录状态仅保存在内存中，重启 App 后需要重新登录；未登录时仍可浏览首页、食堂与洗衣房，只是不显示「我的」订单与提醒。

---

## 十、运行方式

### 环境要求

- JDK 17
- Android SDK（compileSdk 37）
- Android Studio 或命令行 Gradle

### 构建与安装

```bash
# 构建 Debug APK
.\gradlew.bat assembleDebug

# 安装到已连接的设备 / 模拟器
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

产物路径：`app/build/outputs/apk/debug/app-debug.apk`。

`local.properties` 中的 `sdk.dir` 指向本机 Android SDK，不提交到版本库。项目不申请网络权限，全部数据来自本地模拟。

---

## 十一、项目结构

```
work-d/
├── app/                                  # UI 与 Android 资源
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/group8/campusspace/
│   │   │   ├── MainActivity.kt           # 构造仓库并启动 Compose
│   │   │   ├── navigation/AppNavHost.kt  # 路由：首页 / 食堂 / 档口详情 / 洗衣房 / 我的
│   │   │   └── ui/
│   │   │       ├── home/HomeScreen.kt
│   │   │       ├── canteen/CanteenScreen.kt
│   │   │       ├── canteen/StoreDetailScreen.kt
│   │   │       ├── laundry/LaundryScreen.kt
│   │   │       ├── my/MyScreen.kt
│   │   │       ├── common/CampusComponents.kt
│   │   │       ├── common/StoreVisuals.kt
│   │   │       └── theme/{Color,Theme,Type}.kt
│   │   └── res/values/{strings,themes}.xml
│   └── build.gradle.kts
├── data/                                 # 数据实现
│   ├── src/main/java/com/group8/campusspace/data/
│   │   ├── local/MockCampusDataSource.kt # 模拟食堂与洗衣房实时数据
│   │   ├── repository/CampusRepositoryImpl.kt
│   │   └── session/SessionStore.kt       # 演示账号
│   └── build.gradle.kts
├── domain/                               # 纯 Kotlin 业务模型
│   ├── src/main/java/com/group8/campusspace/domain/
│   │   ├── model/CampusModels.kt
│   │   ├── repository/CampusRepository.kt
│   │   └── usecase/RecommendQuietSlotsUseCase.kt
│   └── build.gradle.kts
├── gradle/libs.versions.toml
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 十二、模拟数据说明

所有数据由 `MockCampusDataSource` 在本地生成，`CampusRepositoryImpl` 每分钟调用一次 `snapshot()`：

- **档口**：6 家，覆盖一食堂、二食堂、三食堂与教工餐厅；排队人数在基准值附近随机游走，并限制上下界。
- **外带**：取 4 家档口生成外带状态，包含预计等待、正在制作与已完成数量。
- **我的订单**：取餐码 `A108`，档口「麻辣香锅」，总时长 12 分钟，倒计时结束后变为可取餐。
- **洗衣机**：`W-01`—`W-06`，1F 与 2F 各 3 台；`W-03` 为「我的」设备，总时长 38 分钟。
- **烘干机**：`D-01`—`D-06`，1F 4 台、2F 2 台，单次约 40 分钟。
- **设备状态**：非「我的」设备会随机开始或结束使用，剩余时间按分钟向上取整。
- **低峰趋势**：每个档口内置 10:00—19:00 的整点排队序列，详情页据此绘制趋势并计算推荐时段。

模拟数据每次刷新都会重新生成；重启 App 后订单与洗衣计时从头开始。接入真实后端时，只需新增 `CampusRepository` 的实现并在 `MainActivity` 中替换构造参数。

---

## 十三、视觉规范

**风格**：清爽的校园工具型界面，卡片化信息、圆角与轻量渐变，无广告、无装饰性插画。

| Token | 色值 | 用途 |
| --- | --- | --- |
| Primary | `#2563EB` | 主按钮、选中态、链接 |
| HeroGradientStart | `#2563EB` | 首页播报卡渐变起点 |
| HeroGradientEnd | `#14B8A6` | 首页播报卡渐变终点 |
| AccentOrange | `#F97316` | 食堂分区与图标底 |
| AccentTeal | `#14B8A6` | 洗衣房分区与图标底 |
| StatusFree | `#16A34A` | 空闲、可取餐 |
| StatusNormal | `#F59E0B` | 一般拥挤、制作中 |
| StatusBusy | `#DC2626` | 拥挤、错误提示 |

- 圆角：大卡片 26dp，普通卡片 18dp，按钮与输入框 12dp，标签 999dp。
- 间距：4dp 网格，页面左右边距 16dp，卡片间距 12dp。
- 字体：系统字体；标题 22sp / 28sp，卡片标题 17sp，正文 15sp，辅助信息 13sp。
- 状态同时使用文字与颜色表达，避免只靠颜色传递信息；深色模式跟随系统。

---

## 十四、项目状态

当前版本已完成上述 P0 功能，并通过 `.\gradlew.bat assembleDebug` 构建验证：

- 首页、食堂堂食、外带、档口详情、洗衣房、我的页面均可正常进入。
- 演示账号登录、退出、错误提示可用。
- 数据每分钟刷新，多页面共享同一快照。
- 洗衣设备、外带订单与低峰推荐均基于本地模拟数据。

---

## 十五、测试

测试环境、测试类型、代表性用例、结果与已知问题见 [TESTING.md](TESTING.md)。

运行单元测试：

```bash
.\gradlew.bat :domain:testDebugUnitTest
```
