package com.group8.campusspace.domain.model

/** 当前登录用户。 */
data class User(
    val studentId: String,
    val name: String
)

/** 拥挤程度，由排队人数推导。 */
enum class BusyLevel {
    IDLE,
    NORMAL,
    BUSY;

    companion object {
        fun fromQueue(queue: Int): BusyLevel = when {
            queue <= 4 -> IDLE
            queue <= 12 -> NORMAL
            else -> BUSY
        }
    }
}

/** 食堂档口（堂食视角）。 */
data class CanteenStore(
    val id: String,
    val name: String,
    val location: String,
    val cuisine: String,
    val category: String,
    val queueCount: Int,
    val waitMinutes: Int
) {
    val busyLevel: BusyLevel get() = BusyLevel.fromQueue(queueCount)
}

/** 档口未来若干小时的排队趋势，用于统计推断。 */
data class HourlyLoad(
    val hour: Int,
    val queueCount: Int
)

/** 推荐的低峰时段。 */
data class QuietSlot(
    val startHour: Int,
    val endHour: Int,
    val averageQueue: Int
)

/** 档口详情：实时排队 + 小时趋势 + 推荐低峰时段。 */
data class StoreDetail(
    val store: CanteenStore,
    val hourlyTrend: List<HourlyLoad>,
    val quietSlots: List<QuietSlot>
)

/** 外带档口状态。 */
data class TakeoutStore(
    val id: String,
    val name: String,
    val waitMinutes: Int,
    val preparingCount: Int,
    val completedCount: Int
)

/** 洗衣机 / 烘干机。 */
enum class MachineType {
    WASHER,
    DRYER
}

enum class MachineStatus {
    IDLE,
    RUNNING
}

data class LaundryMachine(
    val id: String,
    val type: MachineType,
    val status: MachineStatus,
    val remainingMinutes: Int,
    val totalMinutes: Int,
    val floor: Int,
    val isMine: Boolean
)

/** 我的订单状态。 */
enum class OrderStage {
    PREPARING,
    READY,
    FINISHED
}

data class MyOrder(
    val orderNo: String,
    val storeName: String,
    val itemSummary: String,
    val stage: OrderStage,
    val remainingMinutes: Int,
    val totalMinutes: Int,
    val takeout: Boolean
)

/** 我的洗衣状态。 */
data class MyLaundry(
    val machineId: String,
    val type: MachineType,
    val remainingMinutes: Int,
    val totalMinutes: Int,
    val finished: Boolean,
    val startedAtLabel: String
)

/** 一次完整的数据快照，每分钟刷新。 */
data class CampusSnapshot(
    val canteenStores: List<CanteenStore>,
    val takeoutStores: List<TakeoutStore>,
    val washers: List<LaundryMachine>,
    val dryers: List<LaundryMachine>,
    val myOrder: MyOrder?,
    val myLaundry: MyLaundry?,
    val updatedAtLabel: String
)
