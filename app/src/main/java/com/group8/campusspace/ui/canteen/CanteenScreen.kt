package com.group8.campusspace.ui.canteen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.group8.campusspace.domain.model.BusyLevel
import com.group8.campusspace.domain.model.CampusSnapshot
import com.group8.campusspace.domain.model.CanteenStore
import com.group8.campusspace.domain.model.MyOrder
import com.group8.campusspace.domain.model.OrderStage
import com.group8.campusspace.domain.model.TakeoutStore
import com.group8.campusspace.domain.model.User
import com.group8.campusspace.domain.repository.CampusRepository
import com.group8.campusspace.ui.common.AppCard
import com.group8.campusspace.ui.common.FilterChipRow
import com.group8.campusspace.ui.common.MyStatusCard
import com.group8.campusspace.ui.common.ScreenHeader
import com.group8.campusspace.ui.common.SkeletonBox
import com.group8.campusspace.ui.common.StatusPill
import com.group8.campusspace.ui.common.StoreThumbnail
import com.group8.campusspace.ui.common.UpdatedHint
import com.group8.campusspace.ui.theme.AccentOrange
import com.group8.campusspace.ui.theme.StatusFree
import com.group8.campusspace.ui.theme.busyColor
import com.group8.campusspace.ui.theme.busyContainerColor
import com.group8.campusspace.ui.theme.freeContainerColor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CanteenViewModel(repository: CampusRepository) : ViewModel() {
    val snapshot: StateFlow<CampusSnapshot?> = repository.observeSnapshot()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val user: StateFlow<User?> = repository.observeUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@Composable
fun CanteenScreen(
    repository: CampusRepository,
    onBack: () -> Unit,
    onOpenMy: () -> Unit,
    onStoreClick: (String) -> Unit
) {
    val viewModel: CanteenViewModel = viewModel(
        factory = viewModelFactory { initializer { CanteenViewModel(repository) } }
    )
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedCategory by rememberSaveable { mutableIntStateOf(0) }
    var sortByQueue by rememberSaveable { mutableStateOf(false) }

    val allStores = snapshot?.canteenStores.orEmpty()
    val categories = remember(allStores) {
        listOf("全部") + allStores.map { it.category }.distinct()
    }
    // 数据刷新后分类可能变少，选中下标越界会让列表凭空变空，这里兜回「全部」
    val categoryIndex = selectedCategory.coerceIn(0, categories.lastIndex)
    LaunchedEffect(categories.size) {
        if (selectedCategory != categoryIndex) selectedCategory = 0
    }
    val isLoading = snapshot == null
    val quietestId = allStores.minByOrNull { it.queueCount }?.id
    val visibleStores = allStores
        .filter { categoryIndex == 0 || it.category == categories.getOrNull(categoryIndex) }
        .let {
            // 排队人数相同时按等待时长排，避免每次刷新顺序跳动
            if (sortByQueue) it.sortedWith(compareBy({ s -> s.queueCount }, { s -> s.waitMinutes })) else it
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = "食堂",
            subtitle = "实时排队与出餐进度",
            onBack = onBack,
            onOpenMy = onOpenMy
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "my-status") {
                MyStatusCard(
                    snapshot = snapshot,
                    loggedIn = user != null,
                    onClick = onOpenMy
                )
            }
            item(key = "tabs") {
                SegmentTabs(
                    options = listOf("堂食", "外带"),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }

            if (selectedTab == 0) {
                item(key = "filters") {
                    Column {
                        FilterChipRow(
                            options = categories,
                            selectedIndex = categoryIndex,
                            onSelect = { selectedCategory = it }
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isLoading) "正在读取档口状态…" else "共 ${visibleStores.size} 家档口",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.weight(1f))
                            SortToggle(
                                enabled = sortByQueue,
                                onToggle = { sortByQueue = !sortByQueue }
                            )
                        }
                    }
                }

                when {
                    isLoading -> item(key = "skeleton") { StoreSkeletonList() }
                    visibleStores.isEmpty() -> item(key = "empty") {
                        CanteenEmptyState(
                            category = categories.getOrNull(categoryIndex).takeIf { categoryIndex != 0 },
                            onAction = { selectedCategory = 0 },
                            actionLabel = "看全部档口"
                        )
                    }
                    else -> items(visibleStores, key = { it.id }, contentType = { "dine-in" }) { store ->
                        DineInCard(
                            store = store,
                            isQuietest = store.id == quietestId,
                            onClick = { onStoreClick(store.id) }
                        )
                    }
                }
            } else {
                val order = snapshot?.myOrder
                if (order != null) {
                    item(key = "my-order") { MyTakeoutOrderCard(order = order) }
                }
                val takeoutStores = snapshot?.takeoutStores.orEmpty()
                when {
                    isLoading -> item(key = "takeout-skeleton") { StoreSkeletonList() }
                    takeoutStores.isEmpty() -> item(key = "takeout-empty") {
                        CanteenEmptyState(
                            category = null,
                            onAction = { selectedTab = 0 },
                            actionLabel = "回堂食看看"
                        )
                    }
                    else -> items(takeoutStores, key = { it.id }, contentType = { "takeout" }) { store ->
                        TakeoutCard(store = store)
                    }
                }
            }

            item(key = "updated") {
                UpdatedHint(
                    text = "数据每分钟自动刷新 · 更新于 ${snapshot?.updatedAtLabel ?: "加载中…"}"
                )
            }
        }
    }
}

/** 列表为空时的兜底：区分「还没加载」和「筛完真的没有」。 */
@Composable
private fun CanteenEmptyState(
    category: String?,
    onAction: () -> Unit,
    actionLabel: String
) {
    AppCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (category != null) "「$category」这会儿没有开着的档口" else "现在没有可点的档口",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "数据每分钟刷新，换个分类或者过几分钟再来看看",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = onAction) {
                Text(text = actionLabel)
            }
        }
    }
}

@Composable
fun SegmentTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.surface
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .clickable { onSelect(index) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SortToggle(enabled: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.SwapVert,
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = if (enabled) "排队最少优先" else "默认排序",
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DineInCard(
    store: CanteenStore,
    isQuietest: Boolean,
    onClick: () -> Unit
) {
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StoreThumbnail(storeId = store.id, size = 56.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = store.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${store.location} · ${store.cuisine}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                StatusPill(
                    text = busyLabel(store.busyLevel),
                    contentColor = busyColor(store.busyLevel),
                    containerColor = busyContainerColor(store.busyLevel)
                )
                if (isQuietest) {
                    Spacer(Modifier.height(4.dp))
                    StatusPill(
                        text = "当前最空",
                        contentColor = StatusFree,
                        containerColor = freeContainerColor()
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            MetricColumn(label = "前方排队", value = "${store.queueCount} 人", modifier = Modifier.weight(1f))
            MetricColumn(label = "预计等待", value = "${store.waitMinutes} 分钟", modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(10.dp))
        CrowdBar(store = store)
    }
}

@Composable
private fun CrowdBar(store: CanteenStore) {
    val target = (store.queueCount / 22f).coerceIn(0.06f, 1f)
    val fraction by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 600),
        label = "crowdBar"
    )
    val color = busyColor(store.busyLevel)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(color)
        )
    }
}

@Composable
private fun MetricColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MyTakeoutOrderCard(order: MyOrder) {
    val ready = order.stage == OrderStage.READY || order.remainingMinutes <= 0
    val currentStep = when {
        ready -> 2
        order.remainingMinutes > order.totalMinutes * 0.8f -> 0
        else -> 1
    }
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "我的外带订单",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.weight(1f))
            StatusPill(
                text = when (currentStep) {
                    2 -> "可取餐"
                    1 -> "制作中"
                    else -> "已下单"
                },
                contentColor = if (ready) StatusFree else AccentOrange,
                containerColor = if (ready) freeContainerColor() else AccentOrange.copy(alpha = 0.12f)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = order.storeName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(0.85f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "取餐码",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = order.orderNo,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1.15f)) {
                Text(
                    text = if (ready) "已可取餐" else "预计等待",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (ready) {
                    Text(
                        text = "去取餐口",
                        style = MaterialTheme.typography.titleLarge,
                        color = StatusFree
                    )
                } else {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${order.remainingMinutes}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = AccentOrange
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "分钟",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                }
                Text(
                    text = if (ready) "请出示取餐码" else "可在附近稍作等待",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            StepNode(
                label = "已下单",
                completed = currentStep >= 0,
                active = currentStep == 0,
                modifier = Modifier.weight(1f)
            )
            StepNode(
                label = "制作中",
                completed = currentStep >= 1,
                active = currentStep == 1,
                modifier = Modifier.weight(1f)
            )
            StepNode(
                label = "可取餐",
                completed = currentStep >= 2,
                active = currentStep == 2,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StepNode(
    label: String,
    completed: Boolean,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    if (completed) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            if (completed) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun TakeoutCard(store: TakeoutStore) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StoreThumbnail(storeId = store.id, size = 44.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                text = store.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            StatusPill(
                text = "预计 ${store.waitMinutes} 分钟",
                contentColor = MaterialTheme.colorScheme.primary,
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TakeoutStat(
                label = "正在制作",
                value = "${store.preparingCount} 份",
                valueColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            TakeoutStat(
                label = "已完成",
                value = "${store.completedCount} 份",
                valueColor = StatusFree,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TakeoutStat(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}

@Composable
private fun StoreSkeletonList(count: Int = 3) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(count) {
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SkeletonBox(modifier = Modifier.width(48.dp), height = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        SkeletonBox(modifier = Modifier.fillMaxWidth(0.5f), height = 16.dp)
                        Spacer(Modifier.height(8.dp))
                        SkeletonBox(modifier = Modifier.fillMaxWidth(0.78f), height = 11.dp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SkeletonBox(modifier = Modifier.weight(1f), height = 38.dp)
                    SkeletonBox(modifier = Modifier.weight(1f), height = 38.dp)
                }
            }
        }
    }
}

fun busyLabel(level: BusyLevel): String = when (level) {
    BusyLevel.IDLE -> "较空闲"
    BusyLevel.NORMAL -> "适中"
    BusyLevel.BUSY -> "拥挤"
}
