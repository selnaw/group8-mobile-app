# C 模块进度与方案（热力图 + 教室详情）

> 负责人：C
> 分支：`feat/c-heatmap-detail`
> 最后更新：2026-12-02

## 一、职责范围

| 编号 | 功能 | 状态 |
| --- | --- | --- |
| F3 | 教学楼热力图（教学楼聚合 + 楼层房间网格） | 示例已完成 |
| F4 | 教室详情页（状态、时间轴、设备、推荐理由） | 示例已完成 |

不包含：首页列表与筛选（B）、数据层与算法主实现（A）、收藏持久化与离线缓存（D）。

## 二、已完成

- 创建 C 的功能分支 `feat/c-heatmap-detail`
- 搭建可直接用 Android Studio 打开的 Android 工程（Kotlin + Compose + Material 3）
- 落地 README 中的视觉规范：颜色 Token、字号层级、间距、圆角、状态色
- 热力图页面：
  - 教学楼聚合卡片：空闲率、空/总间数、绿黄红状态条
  - 楼层 Tab + 房间网格，格子颜色表示当前是否空闲
  - 图例、顶部刷新按钮 + 下拉刷新、最后更新时间
  - 房间网格列数按屏宽自适应（手机 2 列 / 平板 3 列 / 超宽 4 列）
- 教室详情页：
  - 当前状态（可自习 / 上课中）与可自习至几点
  - 按真实时间比例绘制的占用时间轴，含当前时间指针
  - 容量、设备 Chip、距离、推荐理由
  - 收藏按钮（本地交互演示，持久化待 D 接入）
- Mock 数据：3 栋教学楼 × 3 层 × 6 间教室，按星期生成课程占用
- 骨架屏：教学楼列表、楼层网格、详情页三种骨架
- 下拉刷新（PullToRefreshBox），刷新时保留已有内容
- 页面每 60 秒静默刷新；时间轴指针每 30 秒更新
- 骨架屏 / 正常 / 空数据 / 错误四态
- Compose Preview：教学楼卡片、教室格子、时间轴
- 单元测试：空闲率阈值、节次映射、当前/未来空闲判断

## 三、进行中 / 待办

| 事项 | 说明 | 依赖 |
| --- | --- | --- |
| 接入真实 Repository | 当前使用 `MockRoomRepository`，需替换为 A 提供的接口实现 | A |
| 收藏持久化 | 目前只做页面内状态，需接 DataStore | D |
| 周次过滤 | Mock 未处理 `weeks`，由 A 在数据层过滤 | A |
| 深色模式检查 | 颜色已走 Theme，仍需真机逐页检查对比度 | C |
| 无障碍 | 图标 contentDescription 已补，需做一次 TalkBack 走查 | C |
| 平板/横屏验证 | 列数已自适应，仍需真机确认布局与点击区域 | C |

## 四、页面与组件

```
ui/heatmap/
  HeatmapScreen.kt          # 聚合页 + 楼层页
  HeatmapViewModel.kt       # 页面状态与楼层切换
  components/
    BuildingOccupancyCard.kt
    RoomGridCell.kt
    HeatmapLegend.kt
ui/detail/
  RoomDetailScreen.kt
  RoomDetailViewModel.kt
  components/
    RoomTimeline.kt
ui/components/
  EquipmentChip.kt
```

## 五、数据契约（与 README 8.5 对齐）

- 依赖 A 提供：
  - `RoomRepository.getBuildings()`
  - `RoomRepository.getClassrooms()`
  - `RoomRepository.getSessions(classroomId, dayOfWeek)`
  - `RoomRepository.getClassroom(roomId)`
- C 侧新增的聚合模型：
  - `BuildingOccupancy(buildingId, buildingName, freeRate, freeRoomCount, totalRoomCount, lastUpdated)`
  - `RoomAvailability(room, isFreeNow, freeUntil, nextCourseTime)`
- 时间计算统一走 `ClassSlots`（1—12 节），不在 UI 中硬编码时间。

## 六、验收自查

- [x] 热力图颜色与空闲率对应（≥50% 绿、20%—49% 黄、<20% 红）
- [x] 点击教学楼可进入楼层视图
- [x] 详情页能回答「现在能不能坐、能坐多久」
- [x] 加载/错误/空数据有对应界面
- [ ] 断网可看缓存（待 D）
- [ ] 收藏重启不丢（待 D）
- [ ] 深色模式与字体放大检查
- [ ] 与 A 的接口联调

## 七、风险与规避

| 风险 | 规避方式 |
| --- | --- |
| Mock 数据与 A 的字段不一致 | 以 README 8.5 的 `RoomCard` 为准，先按接口编程 |
| 空闲率阈值被各处重复实现 | 统一使用 `OccupancyLevel.fromRate()` |
| 跨天/跨周课程判断错误 | 交给 A 的 UseCase，C 不自行解析 `weeks` |
| 房间过多导致网格卡顿 | `LazyVerticalGrid` + 固定 key，仅渲染可见项 |
| 颜色作为唯一信息载体 | 图例与格子同时显示数字/文字 |

## 八、更新记录

| 日期 | 内容 |
| --- | --- |
| 2026-12-02 | 建立分支，完成工程骨架、热力图与详情页示例、Mock 数据与阈值单测 |
| 2026-12-02 | 补充骨架屏、下拉刷新、按比例时间轴与当前时间指针、60 秒静默刷新、自适应网格、Compose Preview 与节次单测 |
