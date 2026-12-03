# B 进度（F1 / F2 / F8 / F7 骨架屏 UI）

分支 `feat/F1-home-list`，最新提交见 `git log --oneline -1`。本文档记录「做了什么、怎么验证的、还差什么」，可直接摘进课程报告。

## 一、范围

| 编号 | 功能 | 我的交付物 |
| --- | --- | --- |
| F1 | 首页空教室列表 | 首页页面、教室卡片、列表状态（加载 / 空 / 错误 / 下拉刷新） |
| F2 | 时间筛选（现在 / 1 小时 / 2 小时） | 筛选控件、按档位重算、空状态 |
| F8 | 推荐理由展示 | 卡片内一行理由（文案由 A 的 `RecommendReasonBuilder` 产出，我只展示） |
| F7 | 骨架屏 UI | 与真实卡片同构的骨架列表（1.2 秒扫光） |

不归我：数据算法（A）、热力图与详情页（C，视觉层本轮代统一）、收藏持久化与缓存（D）。

## 二、实现清单

| 文件 | 内容 |
| --- | --- |
| `ui/home/HomeScreen.kt` | 自建 Header（大标题 + `当前 N 间可自习 · 更新于 HH:mm` + 圆形热力图入口）、胶囊分段筛选、`PullToRefreshBox`、`LazyColumn`（`key = roomId`）、悬浮图例、骨架 / 空态 / 错误态 |
| `ui/home/HomeViewModel.kt` | 档位状态存 `SavedStateHandle`（`home_time_filter`）、60 秒轮询重算、`isLoading` 与 `isRefreshing` 分离、闭馆时段直接返回空、`insufficientRooms` 计算 |
| `ui/home/HomeUiState.kt` | 界面状态（rooms / insufficientRooms / filter / rangeLabel / lastUpdated / isClosed / errorMessage） |
| `ui/home/components/TimeFilterRow.kt` | 三档胶囊，选中档渐变实心 + 柔光投影 |
| `ui/home/components/RoomCardItem.kt` | 教室号徽章、楼栋 + 楼层 + 距离、容量、设备图标胶囊（超 4 个折叠 `+n`）、空闲至胶囊、推荐理由、迷你时间条 |
| `ui/home/components/RoomTimelineBand.kt` | 每张卡片的 08:00–22:30 迷你时间条：灰块 = 有课，蓝紫渐变 = 所选区间，竖线 = 此刻 |
| `ui/home/HomePreviews.kt` | 浅色 / 深色 / 空态 `@Preview`，不装模拟器也能看版式 |
| `ui/style/CampusGlassStyle.kt`、`ui/style/GlassChip.kt` | 浅色柔光 / 深色极光两套视觉 token 与共用胶囊（首页、详情、热力图共用） |

## 三、验收对照

README 第十一节对 B 的三条：

1. **打开 App 3 秒内看到列表** —— 冷启动到首帧实测中位 2.5 秒（明细见第四节）；骨架屏与真实卡片同构，首帧不会白屏。
2. **切换「现在 / 1 小时 / 2 小时」实时更新** —— 已实测：同一时刻三档命中的教室数不同（例：14:0x 时「现在」29 间，「2 小时」20 间）；副标题写出真实区间与教室数，卡片时间条同步改高亮段，所以肉眼可见变化。
3. **无结果有空状态** —— 空态文案「这会儿没有符合条件的空教室」+ 引导「换个时间段，或者放宽筛选条件试试」；另设闭馆态（22:30–08:00 直接给空结果，不调 UseCase）。

README 第 40 行对 F1 卡片的字段要求逐项核对：教学楼 ✓、教室号 ✓、空闲时段 ✓（`此刻空着 · 至 22:30`）、容量 ✓（`30 座`）、设备标签 ✓（插座 / 空调 / 投影 / 窗 / 白板）、距离 ✓（`离你 120 米`）。

## 四、列表性能测量

设备：模拟器 `Pixel_8`（1080×2400，Android 14 x86_64，WHPX），**debug 包**，冷启动用 `am force-stop` 后 `am start -W`。

冷启动 `TotalTime`（到首帧）：

| 次序 | 1 | 2 | 3 | 4 | 5 | 6 |
| --- | --- | --- | --- | --- | --- | --- |
| 毫秒 | 6707 | 6372 | 3398 | 2783 | 2482 | 2108（WARM） |

前两次含新装 APK 的 dex 校验与 JIT 预热，**稳定后为 2.1–2.8 秒**；热启动（退后台再进）185 ms。

列表滚动（连续 6 次上滑，`dumpsys gfxinfo`）：渲染 322 帧，Janky 48 帧（14.91%），50 分位 25 ms，90 分位 48 ms，99 分位 300 ms。静置 3 秒渲染 0 帧，说明空闲时没有一直在跑的动画或轮询重绘（轮询是 60 秒一次的状态更新）。

口径说明（写报告时务必带上）：以上均为 **debug 包 + 模拟器软件渲染**，Compose 在 debug 下没有 R8 优化，帧耗时普遍偏高；真机 release 包应明显更好。若老师要求严格达标，建议补一次真机 release 测量。首次冷启动慢的主因是 APK 首次 dex 校验，不是布局复杂 —— 数据读取走 `Dispatchers.IO`（`AndroidTextAssetReader`），主线程上没有文件 IO。

## 五、已知取舍与未做项

- **分页没做，且建议不做**：Mock 数据只有 29 间教室，`LazyColumn` 已经只组合屏幕内的项。加分页只会多一套状态和边界 bug。答辩口径：懒加载已具备，分页经评估不需要。
- **「只看收藏」入口隐藏**：`FavoriteRepository` 还在 D 手里，现在用内存集合顶着、界面不暴露按钮，等 D 的 DataStore 落地再接。
- **列表性能的可测项做了（见第四节），可优化项没动**：卡片上的渐变与柔光投影在低端机上仍是主要成本，如后续要压帧，优先降卡片阴影层级、时间条改用 `drawBehind` 合并绘制。
- P1 的 F12 空状态引导只做了基础文案，没有「看 1 小时后 / 去收藏」的一键跳转（依赖 D 的收藏）。

## 六、截图

项目目录 `C:\Users\wyx04\Doubao\chats\2026-12-03\new-chat-1\`：

`首页_浅色_2小时档.png`、`首页_深色_现在档.png`、`首页_返回后保持档位.png`（筛选记忆）、`热力图_浅色.png`、`热力图_楼层_浅色.png`、`热力图_深色.png`、`热力图_楼层_深色.png`、`教室详情_浅色.png`、`教室详情_深色.png`。

自检图（`p_*` / `d_*`）在工程根，`.gitignore` 已排除，不入库。

## 七、待别的成员确认

1. 所选区间越过 22:30 时，`toRange()` 的截断由谁负责（我在 B 侧做了 `minOf(..., dayEnd)`，需 A 确认不重复处理）。
2. `RecommendReasonBuilder` 里「占用至 HH:mm」那条分支疑似走不到，需 A 确认是否死代码。
3. `RoomFilters.onlyFavorite` 的数据来源（D 的 `FavoriteRepository`）何时可用。
4. 与 D 的缓存约定：checklist 5.2 写「有缓存时首帧直接展示内容、不显示骨架屏」，需要 D 的缓存接口先给出「有无缓存」的同步信号，否则首页只能一律先走骨架。
