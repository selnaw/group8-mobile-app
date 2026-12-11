package com.group8.campusspace.data.local

import com.group8.campusspace.domain.model.CampusSnapshot
import com.group8.campusspace.domain.model.CanteenStore
import com.group8.campusspace.domain.model.HourlyLoad
import com.group8.campusspace.domain.model.LaundryMachine
import com.group8.campusspace.domain.model.MachineStatus
import com.group8.campusspace.domain.model.MachineType
import com.group8.campusspace.domain.model.MyLaundry
import com.group8.campusspace.domain.model.MyOrder
import com.group8.campusspace.domain.model.OrderStage
import com.group8.campusspace.domain.model.TakeoutStore
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * 本地模拟数据源：没有后台时提供“实时”数据。
 * 每次 [snapshot] 根据当前时间与随机游走生成一帧完整快照，
 * 这样多个页面同时观察时也能拿到一致的数据。
 */
class MockCampusDataSource {

    private data class StoreSeed(
        val id: String,
        val name: String,
        val location: String,
        val cuisine: String,
        val category: String,
        val baseQueue: Int,
        val trend: List<Int>
    )

    private data class MachineState(
        val id: String,
        val type: MachineType,
        val floor: Int,
        val totalMinutes: Int,
        val isMine: Boolean = false,
        var finishAtMillis: Long? = null
    ) {
        val status: MachineStatus
            get() = if (finishAtMillis == null) MachineStatus.IDLE else MachineStatus.RUNNING
    }

    private val seeds = listOf(
        StoreSeed(
            id = "c1", name = "麻辣香锅", location = "二食堂 2F", cuisine = "川湘风味", category = "米饭",
            baseQueue = 14, trend = listOf(12, 16, 24, 28, 19, 9, 15, 22, 17, 11)
        ),
        StoreSeed(
            id = "c2", name = "面食档口", location = "一食堂 1F", cuisine = "面食 · 饺类", category = "面食",
            baseQueue = 8, trend = listOf(7, 9, 15, 18, 12, 6, 10, 14, 11, 7)
        ),
        StoreSeed(
            id = "c3", name = "家常小炒", location = "一食堂 2F", cuisine = "家常菜", category = "米饭",
            baseQueue = 6, trend = listOf(5, 7, 12, 15, 10, 5, 8, 11, 9, 6)
        ),
        StoreSeed(
            id = "c4", name = "轻食沙拉", location = "三食堂 1F", cuisine = "轻食 · 低脂", category = "轻食",
            baseQueue = 3, trend = listOf(3, 4, 7, 9, 6, 3, 5, 7, 5, 4)
        ),
        StoreSeed(
            id = "c5", name = "烧腊饭", location = "二食堂 1F", cuisine = "粤式烧腊", category = "米饭",
            baseQueue = 11, trend = listOf(9, 12, 19, 23, 16, 8, 12, 18, 14, 9)
        ),
        StoreSeed(
            id = "c6", name = "教工自助", location = "教工餐厅 1F", cuisine = "自助简餐", category = "自助",
            baseQueue = 5, trend = listOf(4, 6, 10, 12, 8, 4, 7, 9, 7, 5)
        )
    )

    private val startMillis = System.currentTimeMillis()
    private val random = Random(8)
    private val queueState = seeds.map { it.baseQueue }.toMutableList()
    private var tick = 0

    private val myOrderId = "A108"
    private val myOrderStore = "麻辣香锅"
    private val myOrderTotalMinutes = 12
    private val myOrderFinishAt = startMillis + myOrderTotalMinutes * 60_000L
    private val myLaundryTotalMinutes = 38
    private val myLaundryFinishAt = startMillis + myLaundryTotalMinutes * 60_000L

    private val washers = mutableListOf(
        MachineState("W-01", MachineType.WASHER, floor = 1, totalMinutes = 36, finishAtMillis = startMillis + 18 * 60_000L),
        MachineState("W-02", MachineType.WASHER, floor = 1, totalMinutes = 36),
        MachineState("W-03", MachineType.WASHER, floor = 1, totalMinutes = myLaundryTotalMinutes, isMine = true, finishAtMillis = myLaundryFinishAt),
        MachineState("W-04", MachineType.WASHER, floor = 2, totalMinutes = 36),
        MachineState("W-05", MachineType.WASHER, floor = 2, totalMinutes = 36, finishAtMillis = startMillis + 9 * 60_000L),
        MachineState("W-06", MachineType.WASHER, floor = 2, totalMinutes = 36)
    )

    private val dryers = mutableListOf(
        MachineState("D-01", MachineType.DRYER, floor = 1, totalMinutes = 40),
        MachineState("D-02", MachineType.DRYER, floor = 1, totalMinutes = 40, finishAtMillis = startMillis + 22 * 60_000L),
        MachineState("D-03", MachineType.DRYER, floor = 1, totalMinutes = 40),
        MachineState("D-04", MachineType.DRYER, floor = 1, totalMinutes = 40),
        MachineState("D-05", MachineType.DRYER, floor = 2, totalMinutes = 40),
        MachineState("D-06", MachineType.DRYER, floor = 2, totalMinutes = 40, finishAtMillis = startMillis + 14 * 60_000L)
    )

    companion object {
        private val labelFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    }

    fun snapshot(nowMillis: Long = System.currentTimeMillis()): CampusSnapshot {
        tick++
        advanceQueues()
        advanceMachines(nowMillis)

        val stores = seeds.mapIndexed { index, seed ->
            val queue = queueState[index]
            CanteenStore(
                id = seed.id,
                name = seed.name,
                location = seed.location,
                cuisine = seed.cuisine,
                category = seed.category,
                queueCount = queue,
                waitMinutes = (queue * 1.5).roundToInt().coerceAtLeast(1)
            )
        }

        val takeout = listOf(0, 1, 3, 4).map { index ->
            val store = stores[index]
            TakeoutStore(
                id = store.id,
                name = store.name,
                waitMinutes = (store.waitMinutes - 2).coerceAtLeast(3),
                preparingCount = 2 + (store.queueCount / 3),
                completedCount = 6 + (tick / 3 + store.queueCount) % 15
            )
        }

        return CampusSnapshot(
            canteenStores = stores,
            takeoutStores = takeout,
            washers = washers.map { it.toDomain(nowMillis) },
            dryers = dryers.map { it.toDomain(nowMillis) },
            myOrder = myOrder(nowMillis),
            myLaundry = myLaundry(nowMillis),
            updatedAtLabel = LocalTime.now().format(labelFormatter)
        )
    }

    fun hourlyTrend(storeId: String): List<HourlyLoad> {
        val seed = seeds.firstOrNull { it.id == storeId } ?: return emptyList()
        return seed.trend.mapIndexed { index, value -> HourlyLoad(hour = 10 + index, queueCount = value) }
    }

    private fun advanceQueues() {
        queueState.indices.forEach { index ->
            val delta = random.nextInt(-2, 3)
            val base = seeds[index].baseQueue
            queueState[index] = (queueState[index] + delta).coerceIn(0, base + 12)
        }
    }

    private fun advanceMachines(nowMillis: Long) {
        listOf(washers, dryers).forEach { group ->
            group.forEach { machine ->
                if (machine.isMine) return@forEach
                val finishAt = machine.finishAtMillis
                when {
                    finishAt != null && nowMillis >= finishAt -> machine.finishAtMillis = null
                    finishAt == null && random.nextInt(100) < 10 ->
                        machine.finishAtMillis = nowMillis + random.nextInt(20, 46) * 60_000L
                }
            }
        }
    }

    private fun MachineState.toDomain(nowMillis: Long): LaundryMachine {
        val remaining = remainingMinutes(nowMillis)
        return LaundryMachine(
            id = id,
            type = type,
            status = if (remaining > 0) MachineStatus.RUNNING else MachineStatus.IDLE,
            remainingMinutes = remaining,
            totalMinutes = totalMinutes,
            floor = floor,
            isMine = isMine
        )
    }

    private fun MachineState.remainingMinutes(nowMillis: Long): Int {
        val finishAt = finishAtMillis ?: return 0
        return ceil((finishAt - nowMillis).coerceAtLeast(0L) / 60_000.0).toInt()
    }

    private fun myOrder(nowMillis: Long): MyOrder {
        val remaining = ceil((myOrderFinishAt - nowMillis).coerceAtLeast(0L) / 60_000.0).toInt()
        return MyOrder(
            orderNo = myOrderId,
            storeName = myOrderStore,
            itemSummary = "麻辣香锅套餐 + 米饭",
            stage = if (remaining > 0) OrderStage.PREPARING else OrderStage.READY,
            remainingMinutes = remaining,
            totalMinutes = myOrderTotalMinutes,
            takeout = true
        )
    }

    private fun myLaundry(nowMillis: Long): MyLaundry {
        val remaining = ceil((myLaundryFinishAt - nowMillis).coerceAtLeast(0L) / 60_000.0).toInt()
        return MyLaundry(
            machineId = "W-03",
            type = MachineType.WASHER,
            remainingMinutes = remaining,
            totalMinutes = myLaundryTotalMinutes,
            finished = remaining <= 0,
            startedAtLabel = LocalTime.now().minusMinutes(14).format(DateTimeFormatter.ofPattern("HH:mm"))
        )
    }
}
