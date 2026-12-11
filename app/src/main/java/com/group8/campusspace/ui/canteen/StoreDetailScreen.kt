package com.group8.campusspace.ui.canteen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.group8.campusspace.domain.model.CampusSnapshot
import com.group8.campusspace.domain.model.HourlyLoad
import com.group8.campusspace.domain.model.StoreDetail
import com.group8.campusspace.domain.model.User
import com.group8.campusspace.domain.repository.CampusRepository
import com.group8.campusspace.ui.common.AppCard
import com.group8.campusspace.ui.common.MyStatusCard
import com.group8.campusspace.ui.common.ScreenHeader
import com.group8.campusspace.ui.common.StatusPill
import com.group8.campusspace.ui.common.UpdatedHint
import com.group8.campusspace.ui.common.storeVisual
import com.group8.campusspace.ui.theme.StatusFree
import com.group8.campusspace.ui.theme.busyColor
import com.group8.campusspace.ui.theme.busyContainerColor
import com.group8.campusspace.ui.theme.freeContainerColor
import java.time.LocalTime
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class StoreDetailViewModel(
    repository: CampusRepository,
    storeId: String
) : ViewModel() {
    val detail: StateFlow<StoreDetail?> = repository.observeStoreDetail(storeId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val snapshot: StateFlow<CampusSnapshot?> = repository.observeSnapshot()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val user: StateFlow<User?> = repository.observeUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@Composable
fun StoreDetailScreen(
    repository: CampusRepository,
    storeId: String,
    onBack: () -> Unit,
    onOpenMy: () -> Unit
) {
    val viewModel: StoreDetailViewModel = viewModel(
        key = "store-$storeId",
        factory = viewModelFactory { initializer { StoreDetailViewModel(repository, storeId) } }
    )
    val detail by viewModel.detail.collectAsStateWithLifecycle()
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = "档口详情",
            subtitle = detail?.store?.name ?: "加载中…",
            onBack = onBack,
            onOpenMy = onOpenMy
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            MyStatusCard(
                snapshot = snapshot,
                loggedIn = user != null,
                onClick = onOpenMy
            )
            Spacer(Modifier.height(16.dp))
            val current = detail
            if (current == null) {
                Text(
                    text = "正在获取实时排队信息…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 32.dp)
                )
                return@Column
            }
            StoreHeroCard(detail = current)
            Spacer(Modifier.height(12.dp))
            MenuCard(storeId = current.store.id)
            Spacer(Modifier.height(12.dp))
            TrendCard(
                trend = current.hourlyTrend,
                quietHours = current.quietSlots.flatMap { slot ->
                    (slot.startHour until slot.endHour).toList()
                }
            )
            Spacer(Modifier.height(12.dp))
            QuietSlotCard(detail = current)
            Spacer(Modifier.height(8.dp))
            UpdatedHint(
                text = "数据每分钟自动刷新 · 更新于 ${snapshot?.updatedAtLabel ?: "加载中…"}"
            )
        }
    }
}

@Composable
private fun MenuCard(storeId: String) {
    val items = storeMenu(storeId)
    val visual = storeVisual(storeId)
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "今日菜单",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            StatusPill(
                text = "共 ${items.size} 道",
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        }
        Text(
            text = "菜品与价格为模拟数据，仅供参考",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        items.forEachIndexed { index, item ->
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(visual.container),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.content,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (item.tag != null) {
                        Text(
                            text = item.tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = visual.content
                        )
                    }
                }
                Text(
                    text = "¥ ${item.price}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private data class MenuEntry(
    val name: String,
    val price: Int,
    val tag: String? = null
)

private fun storeMenu(storeId: String): List<MenuEntry> = when (storeId) {
    "c1" -> listOf(
        MenuEntry("麻辣香锅套餐", 18, "人气"),
        MenuEntry("香锅拌饭", 15),
        MenuEntry("加份肥牛", 6, "新品"),
        MenuEntry("酸梅汤", 4, "解辣")
    )
    "c2" -> listOf(
        MenuEntry("牛肉拉面", 14, "人气"),
        MenuEntry("番茄鸡蛋面", 11),
        MenuEntry("鲜肉水饺", 12),
        MenuEntry("小笼包", 8, "新品")
    )
    "c3" -> listOf(
        MenuEntry("番茄炒蛋盖饭", 12, "人气"),
        MenuEntry("青椒肉丝盖饭", 13),
        MenuEntry("土豆烧牛肉", 16),
        MenuEntry("紫菜蛋花汤", 3)
    )
    "c4" -> listOf(
        MenuEntry("鸡胸沙拉", 16, "低脂"),
        MenuEntry("牛油果沙拉", 18, "人气"),
        MenuEntry("全麦三明治", 12),
        MenuEntry("无糖酸奶", 6, "新品")
    )
    "c5" -> listOf(
        MenuEntry("蜜汁叉烧饭", 16, "人气"),
        MenuEntry("烧鸭饭", 15),
        MenuEntry("双拼烧腊饭", 20),
        MenuEntry("例汤", 3)
    )
    "c6" -> listOf(
        MenuEntry("自助午餐", 22, "人气"),
        MenuEntry("自助晚餐", 25),
        MenuEntry("半份自助", 13),
        MenuEntry("水果拼盘", 6, "新品")
    )
    else -> listOf(
        MenuEntry("招牌套餐", 16, "人气"),
        MenuEntry("特色小吃", 9),
        MenuEntry("饮品", 5)
    )
}

@Composable
private fun StoreHeroCard(detail: StoreDetail) {
    val store = detail.store
    val visual = storeVisual(store.id)
    AppCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(visual.container),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = null,
                tint = visual.content,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = store.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${store.location} · ${store.cuisine}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(
                text = busyLabel(store.busyLevel),
                contentColor = busyColor(store.busyLevel),
                containerColor = busyContainerColor(store.busyLevel)
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HeroMetric(
                label = "前方排队",
                value = "${store.queueCount}",
                unit = "人",
                modifier = Modifier.weight(1f)
            )
            HeroMetric(
                label = "预计等待",
                value = "${store.waitMinutes}",
                unit = "分钟",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HeroMetric(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(14.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = unit,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun TrendCard(trend: List<HourlyLoad>, quietHours: List<Int>) {
    AppCard {
        Text(
            text = "今日排队趋势",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "按整点统计的排队人数，绿色为推荐低峰",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        QueueTrendChart(trend = trend, quietHours = quietHours)
    }
}

@Composable
private fun QueueTrendChart(trend: List<HourlyLoad>, quietHours: List<Int>) {
    if (trend.isEmpty()) {
        Text(
            text = "暂无趋势数据",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    val maxValue = trend.maxOf { it.queueCount }.coerceAtLeast(1)
    val currentHour = LocalTime.now().hour
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        trend.forEach { item ->
            val isQuiet = item.hour in quietHours
            val isCurrent = item.hour == currentHour
            val fraction by animateFloatAsState(
                targetValue = item.queueCount.toFloat() / maxValue,
                animationSpec = tween(durationMillis = 650),
                label = "trendBar-${item.hour}"
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((fraction * 96f).dp.coerceAtLeast(4.dp))
                        .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                        .background(
                            when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                isQuiet -> StatusFree
                                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
                            }
                        )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isCurrent) "现在" else "${item.hour}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCurrent) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun QuietSlotCard(detail: StoreDetail) {
    AppCard {
        Text(
            text = "推荐人少时段",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "根据历史排队数据统计推断",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        if (detail.quietSlots.isEmpty()) {
            Text(
                text = "暂无推荐时段",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@AppCard
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            detail.quietSlots.forEachIndexed { index, slot ->
                val savedMinutes = (detail.store.waitMinutes - slot.averageQueue * 1.5)
                    .roundToInt()
                    .coerceAtLeast(1)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (index == 0) freeContainerColor()
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "%02d:00 – %02d:00".format(slot.startHour, slot.endHour),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "平均排队 ${slot.averageQueue} 人",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(
                        text = if (index == 0) "最推荐 · 省约 $savedMinutes 分钟"
                        else "错峰省约 $savedMinutes 分钟",
                        contentColor = StatusFree,
                        containerColor = if (index == 0) MaterialTheme.colorScheme.surface
                        else freeContainerColor()
                    )
                }
            }
        }
    }
}
