package com.group8.campusspace.ui.laundry

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.group8.campusspace.domain.model.CampusSnapshot
import com.group8.campusspace.domain.model.LaundryMachine
import com.group8.campusspace.domain.model.MachineStatus
import com.group8.campusspace.domain.model.MachineType
import com.group8.campusspace.domain.model.User
import com.group8.campusspace.domain.repository.CampusRepository
import com.group8.campusspace.ui.canteen.SegmentTabs
import com.group8.campusspace.ui.common.AppCard
import com.group8.campusspace.ui.common.FilterChipRow
import com.group8.campusspace.ui.common.MyStatusCard
import com.group8.campusspace.ui.common.ProgressRing
import com.group8.campusspace.ui.common.ScreenHeader
import com.group8.campusspace.ui.common.SkeletonBox
import com.group8.campusspace.ui.common.StatusPill
import com.group8.campusspace.ui.common.UpdatedHint
import com.group8.campusspace.ui.theme.StatusFree
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class LaundryViewModel(repository: CampusRepository) : ViewModel() {
    val snapshot: StateFlow<CampusSnapshot?> = repository.observeSnapshot()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val user: StateFlow<User?> = repository.observeUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@Composable
fun LaundryScreen(
    repository: CampusRepository,
    onBack: () -> Unit,
    onOpenMy: () -> Unit
) {
    val viewModel: LaundryViewModel = viewModel(
        factory = viewModelFactory { initializer { LaundryViewModel(repository) } }
    )
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedFloor by rememberSaveable { mutableIntStateOf(0) }

    val machines = if (selectedTab == 0) snapshot?.washers.orEmpty() else snapshot?.dryers.orEmpty()
    val filteredMachines = machines
        .filter { selectedFloor == 0 || it.floor == selectedFloor }
        .sortedWith(
            compareByDescending<LaundryMachine> { it.isMine }
                .thenBy { it.status == MachineStatus.RUNNING }
                .thenBy { it.id }
        )
    val freeCount = filteredMachines.count { it.status == MachineStatus.IDLE }
    val runningCount = filteredMachines.count { it.status == MachineStatus.RUNNING }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = "洗衣房",
            subtitle = "洗衣机与烘干机实时状态",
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
            SegmentTabs(
                options = listOf("洗衣机", "烘干机"),
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )
            Spacer(Modifier.height(12.dp))
            FilterChipRow(
                options = listOf("全部楼层", "1F", "2F"),
                selectedIndex = selectedFloor,
                onSelect = { selectedFloor = it }
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryBox(
                    label = "空闲",
                    value = "$freeCount 台",
                    valueColor = StatusFree,
                    modifier = Modifier.weight(1f)
                )
                SummaryBox(
                    label = "使用中",
                    value = "$runningCount 台",
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            when {
                machines.isEmpty() -> MachineSkeletonGrid()
                filteredMachines.isEmpty() -> Text(
                    text = "该楼层暂无设备，试试切换楼层",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 32.dp)
                )
                else -> {
                    filteredMachines.chunked(2).forEach { rowMachines ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowMachines.forEach { machine ->
                                MachineCard(machine = machine, modifier = Modifier.weight(1f))
                            }
                            if (rowMachines.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            UpdatedHint(
                text = "数据每分钟自动刷新 · 更新于 ${snapshot?.updatedAtLabel ?: "加载中…"}"
            )
        }
    }
}

@Composable
private fun SummaryBox(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor
        )
    }
}

@Composable
private fun MachineCard(machine: LaundryMachine, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    val isIdle = machine.status == MachineStatus.IDLE
    val accent = if (isIdle) StatusFree else MaterialTheme.colorScheme.primary
    val borderColor = if (machine.isMine) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outline
    val borderWidth = if (machine.isMine) 2.dp else 1.dp
    val background = if (machine.isMine) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val progress = if (isIdle || machine.totalMinutes <= 0) 0f
    else ((machine.totalMinutes - machine.remainingMinutes).toFloat() / machine.totalMinutes)
        .coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .clip(shape)
            .background(background)
            .border(borderWidth, borderColor, shape)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = machine.id,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (machine.isMine) {
                StatusPill(
                    text = "我的",
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.LocalLaundryService,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            ProgressRing(
                progress = progress,
                color = accent,
                modifier = Modifier.size(88.dp),
                strokeWidth = 7.dp
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isIdle) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = StatusFree,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "空闲",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusFree
                        )
                    } else {
                        Text(
                            text = "${machine.remainingMinutes}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = accent
                        )
                        Text(
                            text = "分钟",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "${machineTypeLabel(machine.type)} · ${machine.floor}F",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = statusLine(machine),
            style = MaterialTheme.typography.bodyMedium,
            color = if (machine.isMine) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun statusLine(machine: LaundryMachine): String = when {
    machine.isMine && machine.status == MachineStatus.RUNNING -> "我的衣物 · 进行中"
    machine.isMine -> "我的衣物 · 已完成"
    machine.status == MachineStatus.IDLE -> "可立即使用"
    else -> "正在运行"
}

@Composable
private fun MachineSkeletonGrid() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(2) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(2) {
                    AppCard(modifier = Modifier.weight(1f)) {
                        SkeletonBox(modifier = Modifier.fillMaxWidth(0.5f), height = 18.dp)
                        Spacer(Modifier.height(14.dp))
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            SkeletonBox(modifier = Modifier.size(88.dp), height = 88.dp)
                        }
                        Spacer(Modifier.height(14.dp))
                        SkeletonBox(modifier = Modifier.fillMaxWidth(0.8f), height = 12.dp)
                    }
                }
            }
        }
    }
}

private fun machineTypeLabel(type: MachineType): String = when (type) {
    MachineType.WASHER -> "洗衣机"
    MachineType.DRYER -> "烘干机"
}
