package com.group8.campusspace.ui.my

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.group8.campusspace.domain.model.CampusSnapshot
import com.group8.campusspace.domain.model.MachineType
import com.group8.campusspace.domain.model.MyLaundry
import com.group8.campusspace.domain.model.MyOrder
import com.group8.campusspace.domain.model.OrderStage
import com.group8.campusspace.domain.model.User
import com.group8.campusspace.domain.repository.CampusRepository
import com.group8.campusspace.domain.repository.LoginResult
import com.group8.campusspace.ui.canteen.SegmentTabs
import com.group8.campusspace.ui.common.AppCard
import com.group8.campusspace.ui.common.ScreenHeader
import com.group8.campusspace.ui.common.StatusPill
import com.group8.campusspace.ui.common.UpdatedHint
import com.group8.campusspace.ui.theme.StatusBusy
import com.group8.campusspace.ui.theme.StatusFree
import com.group8.campusspace.ui.theme.StatusNormal
import com.group8.campusspace.ui.theme.freeContainerColor
import com.group8.campusspace.ui.theme.normalContainerColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MyViewModel(private val repository: CampusRepository) : ViewModel() {

    val user: StateFlow<User?> = repository.observeUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val snapshot: StateFlow<CampusSnapshot?> = repository.observeSnapshot()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _loggingIn = MutableStateFlow(false)
    val loggingIn: StateFlow<Boolean> = _loggingIn.asStateFlow()

    fun login(studentId: String, name: String) {
        if (_loggingIn.value) return
        viewModelScope.launch {
            _loggingIn.value = true
            _error.value = when (val result = repository.login(studentId, name)) {
                is LoginResult.Success -> null
                LoginResult.InvalidCredentials -> "学号和姓名不匹配，请检查后重试"
                LoginResult.InvalidInput -> "请先填写学号和姓名"
            }
            _loggingIn.value = false
        }
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    fun clearError() {
        _error.value = null
    }
}

@Composable
fun MyScreen(
    repository: CampusRepository,
    onBack: () -> Unit
) {
    val viewModel: MyViewModel = viewModel(
        factory = viewModelFactory { initializer { MyViewModel(repository) } }
    )
    val user by viewModel.user.collectAsStateWithLifecycle()
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val loggingIn by viewModel.loggingIn.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenHeader(
            title = "我的",
            subtitle = if (user == null) "登录后查看订单与生活" else "校园生活，一目了然",
            onBack = onBack
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            val currentUser = user
            if (currentUser == null) {
                LoginCard(
                    error = error,
                    loggingIn = loggingIn,
                    onLogin = viewModel::login,
                    onInputChanged = viewModel::clearError
                )
            } else {
                ProfileCard(user = currentUser, onLogout = viewModel::logout)
                Spacer(Modifier.height(16.dp))
                SegmentTabs(
                    options = listOf("订单", "生活"),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )
                Spacer(Modifier.height(16.dp))
                if (selectedTab == 0) {
                    OrderPanel(order = snapshot?.myOrder)
                } else {
                    LifePanel(laundry = snapshot?.myLaundry)
                }
            }
            Spacer(Modifier.height(8.dp))
            UpdatedHint(
                text = "数据每分钟自动刷新 · 更新于 ${snapshot?.updatedAtLabel ?: "加载中…"}"
            )
        }
    }
}

@Composable
private fun LoginCard(
    error: String?,
    loggingIn: Boolean,
    onLogin: (String, String) -> Unit,
    onInputChanged: () -> Unit
) {
    var studentId by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }

    AppCard {
        Text(
            text = "登录",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "使用学号和姓名登录，与后台账号校验",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = studentId,
            onValueChange = {
                studentId = it
                onInputChanged()
            },
            label = { Text("学号") },
            placeholder = { Text("例如 20230001") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                onInputChanged()
            },
            label = { Text("姓名") },
            placeholder = { Text("请输入姓名") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        if (error != null) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = StatusBusy
            )
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onLogin(studentId, name) },
            enabled = !loggingIn,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(text = if (loggingIn) "登录中…" else "登录")
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "演示账号 · 点击自动填入（姓名也可输入拼音 zhangsan / lisi / wangwu）",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DemoAccountRow(
                studentId = "20230001",
                name = "张三",
                onClick = {
                    studentId = "20230001"
                    name = "张三"
                    onInputChanged()
                }
            )
            DemoAccountRow(
                studentId = "20230002",
                name = "李四",
                onClick = {
                    studentId = "20230002"
                    name = "李四"
                    onInputChanged()
                }
            )
            DemoAccountRow(
                studentId = "20230003",
                name = "王五",
                onClick = {
                    studentId = "20230003"
                    name = "王五"
                    onInputChanged()
                }
            )
        }
    }
}

@Composable
private fun DemoAccountRow(
    studentId: String,
    name: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "学号 $studentId",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "填入",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ProfileCard(user: User, onLogout: () -> Unit) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user.name.take(1),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "学号 ${user.studentId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onLogout) {
                Text(text = "退出登录", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun OrderPanel(order: MyOrder?) {
    if (order == null) {
        EmptyPanel("当前没有进行中的订单")
        return
    }
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "我的点餐",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            OrderStagePill(stage = order.stage)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "${order.storeName} · ${if (order.takeout) "外带" else "堂食"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = order.itemSummary,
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
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (order.stage == OrderStage.READY) "已可取餐"
                    else "预计还有 ${order.remainingMinutes} 分钟",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (order.stage == OrderStage.READY) StatusFree
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (order.stage == OrderStage.READY) "请到取餐口领取" else "可在附近稍作等待",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun OrderStagePill(stage: OrderStage) {
    when (stage) {
        OrderStage.PREPARING -> StatusPill(
            text = "制作中", contentColor = StatusNormal, containerColor = normalContainerColor()
        )
        OrderStage.READY -> StatusPill(
            text = "可取餐", contentColor = StatusFree, containerColor = freeContainerColor()
        )
        OrderStage.FINISHED -> StatusPill(
            text = "已完成",
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun LifePanel(laundry: MyLaundry?) {
    if (laundry == null) {
        EmptyPanel("当前没有进行中的洗衣")
        return
    }
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "我的洗衣",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            StatusPill(
                text = if (laundry.finished) "已完成" else "进行中",
                contentColor = if (laundry.finished) StatusFree else MaterialTheme.colorScheme.primary,
                containerColor = if (laundry.finished) freeContainerColor() else MaterialTheme.colorScheme.primaryContainer
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "${laundry.machineId} · ${if (laundry.type == MachineType.WASHER) "洗衣机" else "烘干机"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "开始时间 ${laundry.startedAtLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (laundry.finished) "已完成，请及时取出衣物" else "还需 ${laundry.remainingMinutes} 分钟",
                style = MaterialTheme.typography.titleMedium,
                color = if (laundry.finished) StatusFree else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EmptyPanel(message: String) {
    AppCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
