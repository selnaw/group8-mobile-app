# P0 技术对接清单（C ↔ A / B / D）

> 范围：P0（F1—F8）
> 基线分支：`feat/c-heatmap-detail`（commit `417cde3`）
> 用途：联调前逐项确认；确认后把「状态」改为「已定」，并同步到 README 8.5。

## 一、当前基线

- 技术栈：Android + Kotlin + Compose + Material 3，minSdk 26 / compileSdk 37。
- 数据源：`MockRoomRepository`（3 栋楼 × 3 层 × 6 间教室，按星期生成课程）。
- 已实现：F3 热力图（聚合 + 楼层网格）、F4 教室详情（状态、比例时间轴、推荐理由）。
- 已有公共能力：主题 Token、`EquipmentChip`、`StateViews`、`Skeleton`、`ClassSlots`、`OccupancyLevel`、`formatHm`、导航骨架。
- 未实现：F1 首页列表、F2 时间筛选、F5 收藏持久化、F6 真实数据层、F7 缓存、F8 首页推荐解释。

## 二、全员先拍板的 6 件事

| 编号 | 决策 | 建议 | 状态 |
| --- | --- | --- | --- |
| D1 | Repository 返回方式 | P0 用 `suspend` 一次性返回；暂不改 Flow，后续有需要再统一替换 | 待确认 |
| D2 | 错误模型 | Repository 抛异常，ViewModel 用 `runCatching` 转 UI 状态；Repository 不吞异常 | 待确认 |
| D3 | 依赖注入 | 手动构造单例（当前 `MainActivity`），P0 不引入 Hilt | 待确认 |
| D4 | 刷新机制 | P0 各页面 60 秒轮询；若 A 提供 Flow，则删除轮询 | 待确认 |
| D5 | App 入口 | 最终入口为 B 的首页；热力图作为首页入口进入 | 待确认 |
| D6 | 合并顺序 | 先合 C（可独立运行）→ A 替换 Repository → B/D 接入 | 待确认 |

## 三、与 A 的接口契约

### 3.1 当前 Repository 接口

```kotlin
interface RoomRepository {
    suspend fun getBuildings(): List<Building>
    suspend fun getClassrooms(): List<Classroom>
    suspend fun getSessions(classroomId: String, dayOfWeek: Int): List<CourseSession>
    suspend fun getClassroom(roomId: String): Classroom?
}
```

### 3.2 需要确认的事项

| 编号 | 事项 | 当前实现 | 需要 A 确认 |
| --- | --- | --- | --- |
| A1 | 查询参数 | `getSessions(classroomId, dayOfWeek)` | 是否改为传 `LocalDate`，便于处理调课、单双周、节假日 |
| A2 | 聚合职责 | C 的 `GetBuildingOccupancyUseCase` 计算空闲率 | 是否移到 A；若移动，保持入参/返回值不变 |
| A3 | 数据更新时间 | C 暂时用 `Instant.now()` | 改为数据实际更新时间（Room 写入时间或缓存时间） |
| A4 | 推荐理由 | C 在 `GetRoomDetailUseCase` 拼字符串 | 由 A 接管，格式固定（见 3.3） |
| A5 | 排序 | 热力图按空闲率降序；F1 未实现 | A 的 `GetFreeRoomsUseCase` 负责 距离+容量+设备+空闲时长 |
| A6 | 周次 `weeks` | Mock 忽略；字段是 `"1-16"` | 返回前过滤；是否支持单双周、非连续周 |
| A7 | 节次映射 | `ClassSlots`（1—12 节） | A 必须引用同一份，不得另定义时间 |
| A8 | 距离 | Mock 固定值 | 距离由谁算：Repository 返回，还是 UseCase 接收「我在哪栋楼」后计算 |
| A9 | 收藏字段 | `RoomCard.isFavorite` 默认 false | 由 D 的 `FavoriteRepository` 在展示层合并，还是 A 的 UseCase 合并 |
| A10 | 空值语义 | `nextCourseTime = null` 表示今天无课 | 全组统一用 `null`，禁止 `-1` / `""` |
| A11 | JSON 字段 | 尚未落地 | 统一 camelCase + `kotlinx.serialization`；assets 放 `buildings/classrooms/sessions.json` |
| A12 | 刷新 | C 的 `refresh()` 直接读 Repository | 是否需要 `forceRefresh` 参数绕过缓存 |
| A13 | 详情模型 | C 组装 `RoomDetail(room, sessions, freeUntil, nextCourseTime)` | 若 A 提供 UseCase，保持字段一致 |
| A14 | 算法归属 | `ClassSlots` / 空闲判断目前在 domain | 是否迁移到 A 负责的算法模块；C 只负责渲染 |

### 3.3 推荐理由格式（建议固定）

| 条件 | 文案 |
| --- | --- |
| 未来连续空闲 ≥ 2 小时 | 「离你约 {distance} 米 · 未来 2 小时无课」 |
| 有其他课，但当前空闲 | 「离你约 {distance} 米 · 下一节课 {HH:mm}」 |
| 今天没有后续课程 | 「离你约 {distance} 米 · 今天剩余时间无课」 |
| 正在上课 | 「离你约 {distance} 米 · 占用至 {HH:mm}」 |

### 3.4 时间与周次约定

- `dayOfWeek`：1 = 周一 … 7 = 周日，取 `LocalDate.now().dayOfWeek.value`。
- domain 层用 `LocalTime` / `LocalDate`，JSON 用 ISO-8601，禁止混用 epoch millis。
- `weeks` 建议统一为：`"1-16"`、`"1-16/odd"`、`"1-16/even"`、`"1-8,10-16"`；由数据层解析，UI 不碰原始字段。
- 单双周、节假日调课必须在 Repository 返回前处理完。

## 四、与 B 的对接

### 4.1 导航与路由

建议最终结构：

```
home（B，启动页）
 ├── detail/{roomId}      ← 首页列表点击
 └── heatmap             ← 首页「空教室热力图」入口
       └── detail/{roomId}
```

- 当前 `AppNavHost` 由 C 维护，B 接入时可接管，C 保留 `HeatmapScreen(repository, onRoomClick)`。
- 路由参数统一 `roomId: String`。
- 首页与热力图都跳到同一个详情页，避免两套详情。

### 4.2 公共组件复用

| 组件 | 位置 | B 是否复用 |
| --- | --- | --- |
| 主题 / 颜色 / 字体 | `ui/theme` | 必须复用，禁止另建色板 |
| `EquipmentChip` | `ui/components` | 复用 |
| `EmptyState` / `ErrorState` | `ui/components` | 复用 |
| `Skeleton` | `ui/components` | 复用 |
| `ClassSlots` | `domain/time` | 复用，禁止硬编码节次 |
| `OccupancyLevel` | `domain/model` | 复用阈值 |
| `formatHm()` | `ui/common` | 复用时间格式 |

### 4.3 需要确认

- 首页卡片与热力图网格是否共用状态色，还是首页用文字标签。
- 时间筛选（现在 / 1 小时 / 2 小时）只作用于首页，还是热力图也要带筛选参数。
- 首页排序（距离 + 容量）与热力图排序（空闲率）不同，需在报告里说明。
- 首页与热力图都会 60 秒刷新，是否改为共享一份数据 Flow，避免重复查询。
- `strings.xml` 按模块加前缀：`home_` / `heatmap_` / `detail_`，减少合并冲突。

## 五、与 D 的对接

### 5.1 收藏接口建议

```kotlin
interface FavoriteRepository {
    val favoriteRoomIds: Flow<Set<String>>
    suspend fun toggleFavorite(roomId: String)
    suspend fun isFavorite(roomId: String): Boolean
}
```

- C 的详情页收藏按钮目前是 `rememberSaveable` 本地状态，D 提供接口后改为读写 DataStore。
- 需要确认 `RoomCard.isFavorite` 由谁填充：建议展示层把 `FavoriteRepository` 与 `RoomCard` 合并，数据层统一返回 false。

### 5.2 缓存与刷新

- `refresh()` 需要区分「读缓存」与「强制刷新」，建议 Repository 增加 `forceRefresh: Boolean` 或单独方法。
- `lastUpdated` 必须来自缓存/数据库，不能用 UI 当前时间。
- 有缓存时首次进入应直接展示内容并后台刷新，而不是先显示骨架屏。
- 断网时返回缓存数据，页面显示「更新于 HH:mm」，不要整页报错。

### 5.3 收藏筛选归属

- F5「只看收藏」在 B 的首页实现；C 的热力图暂不做收藏筛选。
- 如果后续热力图也要筛选，需要提前约定参数。

## 六、联调验收场景

| 场景 | 预期 |
| --- | --- |
| 工作日 10:30 打开热力图 | 同时出现绿 / 黄 / 红教学楼 |
| 课间 09:45 打开 | 大部分教室空闲，可自习截止时间正确 |
| 停留在详情页跨节次 | 1 分钟内状态自动更新 |
| 下拉刷新 | 保留内容，仅顶部指示器，不闪骨架 |
| 断网但有缓存 | 显示缓存 + 更新时间，可继续浏览 |
| 收藏后杀进程重开 | 收藏状态保留 |
| 平板 / 横屏 | 房间网格 3—4 列，触摸区域 ≥48dp |
| 深色模式 | 状态色仍可区分，图例与数字同时存在 |

## 七、待确认问题（可直接复制到群里）

- [ ] A：`getSessions` 用 `dayOfWeek` 还是 `LocalDate`？
- [ ] A：`weeks` 字符串格式是否按 3.4 执行？
- [ ] A：空闲率聚合、排序、推荐理由是否由 A 接管？
- [ ] A：`lastUpdated` 的数据来源是什么？
- [ ] A：距离计算放在 Repository 还是 UseCase？
- [ ] A：`assets/mock` 的 JSON 字段命名与样例何时提供？
- [ ] D：`FavoriteRepository` 是否按 5.1 的接口实现？
- [ ] D：刷新是否支持 `forceRefresh`？离线是否返回缓存？
- [ ] D：有缓存时是否跳过骨架屏？
- [ ] B：最终导航入口与路由参数是否按 4.1？
- [ ] B：热力图是否需要时间筛选参数？
- [ ] 全员：是否引入 Hilt / Flow，还是维持 D1—D4 的建议？
