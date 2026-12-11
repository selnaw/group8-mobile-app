package com.group8.campusspace.ui.home

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.group8.campusspace.domain.model.CampusSnapshot
import com.group8.campusspace.domain.model.MachineStatus
import com.group8.campusspace.domain.model.OrderStage
import com.group8.campusspace.domain.model.User
import com.group8.campusspace.domain.repository.CampusRepository
import com.group8.campusspace.ui.common.AppCard
import com.group8.campusspace.ui.common.CircleIconButton
import com.group8.campusspace.ui.common.MyStatusCard
import com.group8.campusspace.ui.common.SectionTitle
import com.group8.campusspace.ui.common.UpdatedHint
import com.group8.campusspace.ui.theme.AccentOrange
import com.group8.campusspace.ui.theme.AccentOrangeContainer
import com.group8.campusspace.ui.theme.AccentTeal
import com.group8.campusspace.ui.theme.AccentTealContainer
import com.group8.campusspace.ui.theme.HeroGradientEnd
import com.group8.campusspace.ui.theme.HeroGradientStart
import com.group8.campusspace.ui.theme.StatusFree
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(repository: CampusRepository) : ViewModel() {
    val snapshot: StateFlow<CampusSnapshot?> = repository.observeSnapshot()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val user: StateFlow<User?> = repository.observeUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@Composable
fun HomeScreen(
    repository: CampusRepository,
    onOpenCanteen: () -> Unit,
    onOpenLaundry: () -> Unit,
    onOpenMy: () -> Unit
) {
    val viewModel: HomeViewModel = viewModel(
        factory = viewModelFactory { initializer { HomeViewModel(repository) } }
    )
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()

    val now = LocalTime.now()
    val greeting = when (now.hour) {
        in 5..10 -> "早上好"
        in 11..13 -> "中午好"
        in 14..17 -> "下午好"
        else -> "晚上好"
    }
    val dateLabel = LocalDate.now().format(
        DateTimeFormatter.ofPattern("M 月 d 日 EEEE", Locale.CHINA)
    )
    val timeLabel = now.format(DateTimeFormatter.ofPattern("HH:mm"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$greeting，同学",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$dateLabel · $timeLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CircleIconButton(
                icon = Icons.Filled.Person,
                contentDescription = "我的",
                onClick = onOpenMy,
                showBadge = snapshot?.myOrder?.stage == OrderStage.READY ||
                    snapshot?.myLaundry?.finished == true
            )
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            HeroCard(snapshot = snapshot)
            Spacer(Modifier.height(16.dp))
            MyStatusCard(
                snapshot = snapshot,
                loggedIn = user != null,
                onClick = onOpenMy
            )
            if (user != null) {
                Spacer(Modifier.height(16.dp))
                ReminderCard(snapshot = snapshot, onClick = onOpenMy)
            }
            Spacer(Modifier.height(22.dp))
            SectionTitle(title = "今天去哪儿")
            Spacer(Modifier.height(12.dp))
            CanteenEntryCard(snapshot = snapshot, onClick = onOpenCanteen)
            Spacer(Modifier.height(12.dp))
            LaundryEntryCard(snapshot = snapshot, onClick = onOpenLaundry)
            Spacer(Modifier.height(12.dp))
            UpdatedHint(
                text = "数据每分钟自动刷新 · 更新于 ${snapshot?.updatedAtLabel ?: "加载中…"}"
            )
        }
    }
}

@Composable
private fun HeroCard(snapshot: CampusSnapshot?) {
    val stores = snapshot?.canteenStores.orEmpty()
    val quietest = stores.minByOrNull { it.queueCount }
    val averageQueue = if (stores.isEmpty()) 0
    else (stores.sumOf { it.queueCount }.toFloat() / stores.size).roundToInt()
    val freeMachines = snapshot?.let { snap ->
        snap.washers.count { it.status == MachineStatus.IDLE } +
            snap.dryers.count { it.status == MachineStatus.IDLE }
    } ?: 0
    val animatedAverage by animateIntAsState(
        targetValue = averageQueue,
        animationSpec = tween(durationMillis = 700),
        label = "averageQueue"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(HeroGradientStart, HeroGradientEnd)))
    ) {
        Box(
            modifier = Modifier
                .offset(x = 246.dp, y = (-42).dp)
                .size(150.dp)
                .background(Color.White.copy(alpha = 0.12f), CircleShape)
        )
        Box(
            modifier = Modifier
                .offset(x = 196.dp, y = 108.dp)
                .size(96.dp)
                .background(Color.White.copy(alpha = 0.10f), CircleShape)
        )
        Box(
            modifier = Modifier
                .offset(x = 292.dp, y = 52.dp)
                .size(44.dp)
                .background(Color.White.copy(alpha = 0.16f), CircleShape)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.20f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "实时播报",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = if (freeMachines > 0) "洗衣房 $freeMachines 台空闲" else "洗衣房较忙",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "现在去食堂，不用排长队",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = quietest?.let { "最空档口 · ${it.name}  前方 ${it.queueCount} 人" }
                    ?: "正在获取实时数据…",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f)
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroStat(label = "平均排队", value = "$animatedAverage 人")
                HeroStat(label = "空闲设备", value = "$freeMachines 台")
            }
        }
    }
}

@Composable
private fun HeroStat(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
    }
}

@Composable
private fun ReminderCard(snapshot: CampusSnapshot?, onClick: () -> Unit) {
    val order = snapshot?.myOrder
    val laundry = snapshot?.myLaundry
    if (order == null && laundry == null) return

    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "提醒",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "查看我的",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(10.dp))
        if (order != null) {
            val ready = order.stage == OrderStage.READY
            ReminderRow(
                icon = Icons.Filled.Restaurant,
                title = "取餐提醒",
                message = if (ready) "餐好了，请凭 ${order.orderNo} 到取餐口"
                else "外带订单还有 ${order.remainingMinutes} 分钟可取",
                color = if (ready) StatusFree else AccentOrange,
                onClick = onClick
            )
        }
        if (laundry != null) {
            if (order != null) Spacer(Modifier.height(8.dp))
            ReminderRow(
                icon = Icons.Filled.LocalLaundryService,
                title = "洗衣提醒",
                message = if (laundry.finished) "${laundry.machineId} 已洗完，请及时取出衣物"
                else "${laundry.machineId} 还有 ${laundry.remainingMinutes} 分钟完成",
                color = if (laundry.finished) StatusFree else AccentTeal,
                onClick = onClick
            )
        }
    }
}

@Composable
private fun ReminderRow(
    icon: ImageVector,
    title: String,
    message: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = message,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CanteenEntryCard(snapshot: CampusSnapshot?, onClick: () -> Unit) {
    val stores = snapshot?.canteenStores.orEmpty()
    val quietest = stores.minByOrNull { it.queueCount }
    val averageWait = if (stores.isEmpty()) 0
    else (stores.sumOf { it.waitMinutes }.toFloat() / stores.size).roundToInt()

    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AccentIconBox(
                icon = Icons.Filled.Restaurant,
                color = AccentOrange,
                container = AccentOrangeContainer
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "食堂",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "堂食排队 · 外带进度",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EntryStat(
                label = "当前最空",
                value = quietest?.name ?: "加载中",
                caption = quietest?.let { "前方 ${it.queueCount} 人" } ?: " ",
                color = AccentOrange,
                modifier = Modifier.weight(1f)
            )
            EntryStat(
                label = "平均等待",
                value = "$averageWait 分钟",
                caption = "共 ${stores.size} 家档口",
                color = AccentTeal,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LaundryEntryCard(snapshot: CampusSnapshot?, onClick: () -> Unit) {
    val washers = snapshot?.washers.orEmpty()
    val dryers = snapshot?.dryers.orEmpty()
    val freeWashers = washers.count { it.status == MachineStatus.IDLE }
    val freeDryers = dryers.count { it.status == MachineStatus.IDLE }
    val freeIds = washers.filter { it.status == MachineStatus.IDLE }.map { it.id }.take(3)

    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AccentIconBox(
                icon = Icons.Filled.LocalLaundryService,
                color = AccentTeal,
                container = AccentTealContainer
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "洗衣房",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "洗衣机 · 烘干机",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EntryStat(
                label = "洗衣机",
                value = "空闲 $freeWashers/${washers.size}",
                caption = "1F · 2F 均有",
                color = AccentTeal,
                modifier = Modifier.weight(1f)
            )
            EntryStat(
                label = "烘干机",
                value = "空闲 $freeDryers/${dryers.size}",
                caption = "1F · 2F 烘干区",
                color = AccentOrange,
                modifier = Modifier.weight(1f)
            )
        }
        if (freeIds.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                freeIds.forEach { id -> MachinePill(id) }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "可立即使用",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MachinePill(id: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(AccentTeal.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = id,
            style = MaterialTheme.typography.labelSmall,
            color = AccentTeal
        )
    }
}

@Composable
private fun AccentIconBox(
    icon: ImageVector,
    color: Color,
    container: Color
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun EntryStat(
    label: String,
    value: String,
    caption: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
